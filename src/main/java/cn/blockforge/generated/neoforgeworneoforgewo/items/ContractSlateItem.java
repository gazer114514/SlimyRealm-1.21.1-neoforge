package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.ModDataComponents;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/**
 * 契约石板：
 * - 右键一只被驯服的生物 → 绑定它（绑定后无法堆叠、无法二次绑定，图标带附魔闪光）；
 * - 绑定后右键同一只生物 → 把它收回石板（生物从世界消失，完整数据存进石板）；
 * - 对空右键 → 把石板里的生物放出（放回玩家脚边）；
 * - shift+右键（远程收回）→ 跨维度查找绑定的生物并收回；生物在未加载区域或已死亡则失败；
 * - 悬浮提示显示绑定生物的名字、血量、位置（维度+坐标，收回后注明"已被收回"）和身上的 buff；
 * - 隐藏功能（不写进描述）：绑定时给生物挂契约标签，免疫主人及同一主人绑定的其它生物的伤害（判定见 ModEvents）。
 */
public class ContractSlateItem extends Item {
    public ContractSlateItem(Properties properties) {
        super(properties);
    }

    // ===== 右键生物：绑定 / 收回 =====
    // 注意：这里不能走 Item#interactLivingEntity —— 原版流程里它排在生物的 mobInteract 之后，
    // 而被驯服的狼/猫等会先"消耗"掉这次右键（坐下/起身），石板就永远轮不到发言权。
    // 因此改由 ModEvents 的 PlayerInteractEvent.EntityInteract 事件调用本方法（先于生物交互）。
    public static InteractionResult handleEntityInteract(ItemStack stack, Player player, Entity rawTarget, InteractionHand hand) {
        // shift+右键（远程收回）走 use() 的空中右键路径，这里不抢
        if (player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (!(rawTarget instanceof LivingEntity target)) {
            return InteractionResult.PASS;
        }
        // "被驯服"判定走 TamableAnimal（狼、猫、马、鹦鹉……都继承它），方法名是 isTame
        if (!(target instanceof net.minecraft.world.entity.TamableAnimal tamable) || !tamable.isTame()) {
            return InteractionResult.PASS;
        }
        Mob mob = tamable;
        if (player.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ContractData data = stack.get(ModDataComponents.CONTRACT.get());
        if (data == null) {
            bind(stack, player, tamable);
            return InteractionResult.sidedSuccess(true);
        }
        if (data.stored()) {
            tell(player, "msg." + GeneratedMod.MOD_ID + ".contract_slate.stored", data.name());
            return InteractionResult.FAIL;
        }
        if (!data.uuid().equals(mob.getUUID())) {
            tell(player, "msg." + GeneratedMod.MOD_ID + ".contract_slate.other", data.name());
            return InteractionResult.FAIL;
        }
        recall(stack, player, mob);
        return InteractionResult.sidedSuccess(true);
    }

    // ===== 对空右键：放出 / shift 远程收回 =====
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            // 客户端只有确认石板"有契约"时才把这次右键交给服务器处理
            return stack.has(ModDataComponents.CONTRACT.get())
                    ? InteractionResultHolder.success(stack)
                    : InteractionResultHolder.pass(stack);
        }
        ContractData data = stack.get(ModDataComponents.CONTRACT.get());
        if (data == null) {
            tell(player, "msg." + GeneratedMod.MOD_ID + ".contract_slate.unbound", "");
            return InteractionResultHolder.fail(stack);
        }
        if (player.isShiftKeyDown()) {
            InteractionResult result = tryRemoteRecall(stack, player);
            return result == InteractionResult.FAIL
                    ? InteractionResultHolder.fail(stack)
                    : InteractionResultHolder.success(stack);
        }
        if (data.stored()) {
            release(stack, player, data);
            return InteractionResultHolder.success(stack);
        }
        // "在外面但没有遗骸记录"才是活着；带遗骸记录 = 已死亡（恶魔契约可复活）
        if (data.savedEntity().isPresent()) {
            tell(player, "msg." + GeneratedMod.MOD_ID + ".contract_slate.dead", data.name());
            return InteractionResultHolder.fail(stack);
        }
        tell(player, "msg." + GeneratedMod.MOD_ID + ".contract_slate.outside", data.name());
        return InteractionResultHolder.pass(stack);
    }

    // ===== 绑定 =====
    private static void bind(ItemStack stack, Player player, net.minecraft.world.entity.TamableAnimal mob) {
        // 隐藏功能（不写进物品描述）：绑定时给生物挂"契约标签"，
        // 让它免疫主人和同一主人绑定的其它生物的伤害，也不能伤害它们（判定见 ModEvents）。
        applyContractTag(mob, mob.getOwnerUUID());
        ContractData data = snapshot(mob, false, Optional.empty());
        apply(stack, data);
        tell(player, "msg." + GeneratedMod.MOD_ID + ".contract_slate.bound", data.name());
    }

    // ===== 契约标签（生物侧）=====
    /** 标签形如 contract_bound_<主人UUID>；UUID 转字符串只有小写字母/数字/短横，符合实体标签字符要求。 */
    public static final String CONTRACT_TAG_PREFIX = "contract_bound_";

    public static void applyContractTag(net.minecraft.world.entity.Entity entity, java.util.UUID owner) {
        if (owner != null) {
            entity.addTag(CONTRACT_TAG_PREFIX + owner);
        }
    }

    public static void removeContractTag(net.minecraft.world.entity.Entity entity) {
        for (String tag : List.copyOf(entity.getTags())) {
            if (tag.startsWith(CONTRACT_TAG_PREFIX)) {
                entity.removeTag(tag);
            }
        }
    }

    /** 取这只实体身上契约标签记录的主人 UUID；没绑过就返回 null。 */
    public static java.util.UUID boundOwnerOf(net.minecraft.world.entity.Entity entity) {
        for (String tag : entity.getTags()) {
            if (tag.startsWith(CONTRACT_TAG_PREFIX)) {
                try {
                    return java.util.UUID.fromString(tag.substring(CONTRACT_TAG_PREFIX.length()));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return null;
    }

    /** 解除绑定：抹掉契约数据，石板恢复可堆叠、去掉附魔闪光。 */
    public static void clearContract(ItemStack stack) {
        stack.remove(ModDataComponents.CONTRACT.get());
        stack.remove(net.minecraft.core.component.DataComponents.MAX_STACK_SIZE);
        stack.remove(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
    }

    // ===== 收回（面对面，或远程命中已加载生物）=====
    private static void recall(ItemStack stack, Player player, Mob mob) {
        CompoundTag tag = new CompoundTag();
        mob.saveWithoutId(tag);
        // saveWithoutId 顾名思义不写实体类型 "id"，放出时会拿不到类型而失败，这里手动补上
        tag.putString("id", mob.getEncodeId());
        apply(stack, snapshot(mob, true, Optional.of(tag)));
        mob.discard();
        tell(player, "msg." + GeneratedMod.MOD_ID + ".contract_slate.recalled", mob.getDisplayName().getString());
    }

    /** shift+右键远程收回：跨维度找生物；不在已加载区域或已死亡则失败。 */
    private InteractionResult tryRemoteRecall(ItemStack stack, Player player) {
        if (player.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ContractData data = stack.get(ModDataComponents.CONTRACT.get());
        if (data == null) {
            tell(player, "msg." + GeneratedMod.MOD_ID + ".contract_slate.unbound", "");
            return InteractionResult.FAIL;
        }
        if (data.stored()) {
            tell(player, "msg." + GeneratedMod.MOD_ID + ".contract_slate.stored", data.name());
            return InteractionResult.FAIL;
        }
        Entity target = findBoundEntity((ServerLevel) player.level(), data);
        if (target instanceof Mob mob && mob.isAlive()) {
            recall(stack, player, mob);
            return InteractionResult.sidedSuccess(true);
        }
        tell(player, "msg." + GeneratedMod.MOD_ID + ".contract_slate.recall_failed", data.name());
        return InteractionResult.FAIL;
    }

    /** 在绑定生物所在的维度里按 UUID 找它（未加载就找不到）。 */
    public static Entity findBoundEntity(ServerLevel playerLevel, ContractData data) {
        ResourceKey<Level> dimensionKey = ResourceKey.create(
                net.minecraft.core.registries.Registries.DIMENSION,
                ResourceLocation.parse(data.dimension()));
        ServerLevel level = playerLevel.getServer().getLevel(dimensionKey);
        if (level == null) {
            level = playerLevel;
        }
        return level.getEntity(data.uuid());
    }

    // ===== 放出（天使契约也复用这里，返回放出来的实体，失败返回 null）=====
    public static Entity release(ItemStack stack, Player player, ContractData data) {
        Optional<CompoundTag> saved = data.savedEntity();
        if (saved.isEmpty()) {
            tell(player, "msg." + GeneratedMod.MOD_ID + ".contract_slate.release_failed", data.name());
            return null;
        }
        CompoundTag tag = saved.get();
        EntityType<?> type = EntityType.byString(tag.getString("id")).orElse(null);
        if (type == null) {
            tell(player, "msg." + GeneratedMod.MOD_ID + ".contract_slate.release_failed", data.name());
            return null;
        }
        Level level = player.level();
        Entity entity = type.create(level);
        if (entity == null) {
            tell(player, "msg." + GeneratedMod.MOD_ID + ".contract_slate.release_failed", data.name());
            return null;
        }
        entity.load(tag);
        entity.setPos(player.getX(), player.getY(), player.getZ());
        entity.setDeltaMovement(Vec3.ZERO);
        // 放出后 UUID 会变，重新对准新实体
        level.addFreshEntity(entity);
        if (entity instanceof Mob mob) {
            apply(stack, snapshot(mob, false, Optional.empty()));
            tell(player, "msg." + GeneratedMod.MOD_ID + ".contract_slate.released", mob.getDisplayName().getString());
        } else {
            apply(stack, new ContractData(entity.getUUID(), data.name(), data.dimension(),
                    entity.getX(), entity.getY(), entity.getZ(), false, Optional.empty(),
                    data.hp(), data.maxHp(), List.of()));
            tell(player, "msg." + GeneratedMod.MOD_ID + ".contract_slate.released", data.name());
        }
        return entity;
    }

    // ===== 状态快照与组件写入 =====
    private static ContractData snapshot(Mob mob, boolean stored, Optional<CompoundTag> saved) {
        List<String> effects = new ArrayList<>();
        for (MobEffectInstance instance : mob.getActiveEffects()) {
            effects.add(instance.getEffect().value().getDescriptionId() + ";"
                    + instance.getAmplifier() + ";" + instance.getDuration());
        }
        return new ContractData(mob.getUUID(), mob.getDisplayName().getString(),
                mob.level().dimension().location().toString(),
                mob.getX(), mob.getY(), mob.getZ(),
                stored, saved,
                mob.getHealth(), mob.getMaxHealth(), effects);
    }

    /** 写入契约：同时把石板变成"不可堆叠 + 附魔闪光"。 */
    private static void apply(ItemStack stack, ContractData data) {
        stack.set(ModDataComponents.CONTRACT.get(), data);
        stack.set(DataComponents.MAX_STACK_SIZE, 1);
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
    }

    // ===== 每 10 tick 刷新缓存（生物在已加载区域时）=====
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity carrier, int slot, boolean selected) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel) || serverLevel.getGameTime() % 10 != 0) {
            return;
        }
        ContractData data = stack.get(ModDataComponents.CONTRACT.get());
        if (data == null || data.stored() || data.savedEntity().isPresent()) {
            return;
        }
        if (findBoundEntity(serverLevel, data) instanceof LivingEntity living && living.isAlive()) {
            stack.set(ModDataComponents.CONTRACT.get(), snapshotOf(living, data));
        }
    }

    private static ContractData snapshotOf(LivingEntity living, ContractData old) {
        List<String> effects = new ArrayList<>();
        for (MobEffectInstance instance : living.getActiveEffects()) {
            effects.add(instance.getEffect().value().getDescriptionId() + ";"
                    + instance.getAmplifier() + ";" + instance.getDuration());
        }
        return new ContractData(old.uuid(), living.getDisplayName().getString(),
                living.level().dimension().location().toString(),
                living.getX(), living.getY(), living.getZ(),
                false, Optional.empty(),
                living.getHealth(), living.getMaxHealth(), effects);
    }

    // ===== 悬浮提示 =====
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ContractData data = stack.get(ModDataComponents.CONTRACT.get());
        String prefix = "tooltip." + GeneratedMod.MOD_ID + ".contract_slate.";
        if (data == null) {
            tooltip.add(Component.translatable(prefix + "unbound"));
            return;
        }
        tooltip.add(Component.translatable(prefix + "bound", data.name()));
        tooltip.add(hpBar(data));
        if (data.stored()) {
            tooltip.add(Component.translatable(prefix + "position_stored"));
        } else if (data.savedEntity().isPresent()) {
            tooltip.add(Component.translatable(prefix + "dead").withStyle(ChatFormatting.DARK_RED));
            tooltip.add(Component.translatable(prefix + "position",
                    data.dimension(),
                    String.format("%.0f", data.x()), String.format("%.0f", data.y()), String.format("%.0f", data.z())));
        } else {
            tooltip.add(Component.translatable(prefix + "position",
                    data.dimension(),
                    String.format("%.0f", data.x()), String.format("%.0f", data.y()), String.format("%.0f", data.z())));
        }
        if (data.effects().isEmpty()) {
            tooltip.add(Component.translatable(prefix + "buffs_none"));
        } else {
            for (String entry : data.effects()) {
                String[] parts = entry.split(";");
                if (parts.length != 3) {
                    continue;
                }
                int amplifier;
                int duration;
                try {
                    amplifier = Integer.parseInt(parts[1]);
                    duration = Integer.parseInt(parts[2]);
                } catch (NumberFormatException ignored) {
                    continue;
                }
                tooltip.add(Component.translatable(parts[0])
                        .append(" ")
                        .append(Component.translatable("enchantment.level." + (amplifier + 1)))
                        .append(" ")
                        .append(Component.literal(secondsText(duration))));
            }
        }
    }

    /**
     * 血条行，样式（以 40 血满血为例）：
     *   HP : |||||||||||||||||||| (40.0/40.0)
     * 每格 "|" 代表 2 点血（和原版心数一个道理）；缺的部分淡灰色；
     * 有血的部分按剩余比例着色：一半以上绿色，一半到三分之一橙色，再少红色。
     */
    private static Component hpBar(ContractData data) {
        float hp = Math.max(0.0F, data.hp());
        float maxHp = Math.max(0.0F, data.maxHp());
        int bars = (int) Math.ceil(maxHp / 2.0F);
        int filled = (int) Math.min(bars, Math.ceil(hp / 2.0F));
        MutableComponent line = Component.literal("HP : ");
        if (bars > 0) {
            float ratio = maxHp > 0.0F ? hp / maxHp : 0.0F;
            ChatFormatting color = ratio > 0.5F ? ChatFormatting.GREEN
                    : ratio > 1.0F / 3.0F ? ChatFormatting.GOLD : ChatFormatting.RED;
            if (filled > 0) {
                line.append(Component.literal("|".repeat(filled)).withStyle(color));
            }
            if (bars - filled > 0) {
                line.append(Component.literal("|".repeat(bars - filled)).withStyle(ChatFormatting.GRAY));
            }
        }
        line.append(Component.literal(String.format(" (%.1f/%.1f)", data.hp(), data.maxHp()))
                .withStyle(ChatFormatting.GRAY));
        return line;
    }

    private static String secondsText(int ticks) {
        if (ticks <= 0) {
            return "0s";
        }
        int seconds = (ticks + 19) / 20;
        if (seconds >= 60) {
            return (seconds / 60) + "m" + (seconds % 60) + "s";
        }
        return seconds + "s";
    }

    private static void tell(Player player, String key, String arg) {
        player.displayClientMessage(Component.translatable(key, arg), true);
    }
}
