package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.ModDataComponents;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 恶魔契约：
 * - 右手（主手）手持恶魔契约、左手（副手）手持"绑定了生物的契约石板"，对空右键即可复活石板绑定的、已死亡的生物；
 * - 代价：该生物最大血量 × 10 的经验值，并让玩家燃烧 0.5 秒；
 * - 生物没死 → 提示"石板绑定的生物未死亡"；经验不足 → 提示"你没有足够的筹码（需要 xx 点经验）"；
 *   左手物品不对 → 提示"需要左手手持契约石板完成交易"；
 * - 成功后消耗一份恶魔契约，生物在死亡地点满血复活（石板绑定关系保留）。
 *
 * "已死亡"的判定：契约石板记录过这只生物的死亡（生物死亡时自动把遗骸数据写进石板，见 ModEvents），
 * 表现为"不在石板里、但存有遗骸数据"。
 */
public class DemonContractItem extends Item {
    public DemonContractItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip." + GeneratedMod.MOD_ID + ".demon_contract")
                .withStyle(ChatFormatting.DARK_RED));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            // 一切判定交给服务端，成功/失败都会用快捷栏消息告知玩家
            return InteractionResultHolder.success(stack);
        }
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(stack);
        }
        ItemStack slate = player.getOffhandItem();
        if (!(slate.getItem() instanceof ContractSlateItem)) {
            tell(player, "no_slate", "");
            return InteractionResultHolder.fail(stack);
        }
        ContractData data = slate.get(ModDataComponents.CONTRACT.get());
        if (data == null) {
            tell(player, "no_slate", "");
            return InteractionResultHolder.fail(stack);
        }
        // 还在石板里（stored）或还在外面活着（没有遗骸记录）都算"未死亡"
        if (data.stored() || data.savedEntity().isEmpty()) {
            tell(player, "not_dead", "");
            return InteractionResultHolder.fail(stack);
        }
        int cost = Math.max(1, Math.round(data.maxHp() * 10));
        if (player.totalExperience < cost) {
            tell(player, "no_xp", String.valueOf(cost));
            return InteractionResultHolder.fail(stack);
        }
        CompoundTag remains = data.savedEntity().get();
        EntityType<?> type = EntityType.byString(remains.getString("id")).orElse(null);
        ServerLevel targetLevel = resolveLevel((ServerLevel) player.level(), data);
        Entity revived = type == null ? null : type.create(targetLevel);
        if (revived == null) {
            tell(player, "no_remains", data.name());
            return InteractionResultHolder.fail(stack);
        }
        revived.load(remains);
        revived.setPos(data.x(), data.y(), data.z());
        revived.setDeltaMovement(Vec3.ZERO);
        if (revived instanceof LivingEntity living) {
            living.setHealth(living.getMaxHealth());
            living.setRemainingFireTicks(0);
            living.removeAllEffects();
        }
        targetLevel.addFreshEntity(revived);

        // 石板继续绑定这只（复活的）生物：清掉遗骸数据，回到"在外面"状态
        float maxHp = revived instanceof LivingEntity living ? living.getMaxHealth() : data.maxHp();
        slate.set(ModDataComponents.CONTRACT.get(), new ContractData(
                revived.getUUID(), data.name(), targetLevel.dimension().location().toString(),
                revived.getX(), revived.getY(), revived.getZ(),
                false, Optional.empty(), maxHp, maxHp, List.of()));

        player.giveExperiencePoints(-cost);
        player.igniteForSeconds(0.5F);
        stack.shrink(1);
        targetLevel.playSound(null, revived.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 0.7F);
        tell(player, "revived", data.name());
        return InteractionResultHolder.success(stack);
    }

    /** 按石板记录的维度取目标世界（世界不存在就退回玩家所在世界）。 */
    private static ServerLevel resolveLevel(ServerLevel playerLevel, ContractData data) {
        ServerLevel level = playerLevel.getServer().getLevel(
                ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(data.dimension())));
        return level == null ? playerLevel : level;
    }

    private static void tell(Player player, String key, String arg) {
        player.displayClientMessage(
                Component.translatable("msg." + GeneratedMod.MOD_ID + ".demon_contract." + key, arg), true);
    }
}
