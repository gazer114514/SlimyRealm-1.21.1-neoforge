package cn.blockforge.generated.neoforgeworneoforgewo;

import cn.blockforge.generated.neoforgeworneoforgewo.items.ContractData;
import cn.blockforge.generated.neoforgeworneoforgewo.items.ContractSlateItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.DeepSeaDiverItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.SeaGodHelmetItem;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import cn.blockforge.generated.neoforgeworneoforgewo.items.DivingHelmetItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.SemiPermeableHelmetItem;
import cn.blockforge.generated.neoforgeworneoforgewo.recipe.IcePotionBrewing;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.minecraft.world.level.chunk.LevelChunk;

/** 游戏事件订阅：不稳定/极光幕的伤害判定、酿造配方注册、头盔耗氧减免、深海潜游者效果、契约石板的生物交互与死亡记录、药水效果介绍。 */
public final class ModEvents {
    // 原版夜视在最后 200 tick 开始闪烁，潜水期间要在这个阈值之前续上。
    private static final int DIVER_NIGHT_VISION_DURATION = 240;
    private static final int DIVER_NIGHT_VISION_REFRESH_AT = 210;
    private static final String HELMET_GRACE = GeneratedMod.MOD_ID + ".helmet_grace";
    private static final String HELMET_CONDUIT = GeneratedMod.MOD_ID + ".helmet_conduit";

    @SubscribeEvent
    public static void onHelmetEffects(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity wearer) || wearer.level().isClientSide) return;
        boolean worn = SeaGodHelmetItem.isWornBy(wearer);
        if (worn) {
            if (wearer.getTicksFrozen() > 0) wearer.setTicksFrozen(0);
            if (wearer.hasEffect(MobEffects.DIG_SLOWDOWN)) wearer.removeEffect(MobEffects.DIG_SLOWDOWN);
        }
        updateHelmetEffect(wearer, worn, MobEffects.DOLPHINS_GRACE, HELMET_GRACE);
        updateHelmetEffect(wearer, worn, MobEffects.CONDUIT_POWER, HELMET_CONDUIT);
    }

    private static void updateHelmetEffect(LivingEntity wearer, boolean worn, Holder<MobEffect> effect, String marker) {
        if (worn) {
            if (!wearer.hasEffect(effect) && wearer.addEffect(new MobEffectInstance(effect, -1, 0, true, false, true))) {
                wearer.getPersistentData().putBoolean(marker, true);
            }
        } else if (wearer.getPersistentData().getBoolean(marker)) {
            MobEffectInstance active = wearer.getEffect(effect);
            if (active == null || !active.isInfiniteDuration()) {
                wearer.getPersistentData().remove(marker);
            } else if (active.getAmplifier() == 0 && active.isAmbient() && !active.isVisible()
                    && wearer.removeEffect(effect)) {
                wearer.getPersistentData().remove(marker);
            }
        }
    }

    @SubscribeEvent
    public static void onHelmetMiningFatigue(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect().equals(MobEffects.DIG_SLOWDOWN)
                && SeaGodHelmetItem.isWornBy(event.getEntity())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    /** 旧区块里原本没有用于显示模型的方块实体，加载时就地补齐。 */
    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getChunk() instanceof LevelChunk chunk)) return;
        chunk.findBlocks(state -> state.is(ModBlocks.FROZEN_SLIME.get()), (pos, state) -> {
            if (chunk.getBlockEntity(pos) == null
                    && chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE) != null
                    && !chunk.getLevel().isClientSide) {
                chunk.setUnsaved(true);
            }
        });
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        ModEffects.onIncomingDamage(event);
        // 契约石板隐藏功能：被绑定的生物免疫"主人"和"同一主人绑定的其它生物"的伤害，
        // 反过来它打这两类目标也会被挡下（标签在绑定时挂上，见 ContractSlateItem）。
        if (isContractFriendlyFire(event)) {
            event.setCanceled(true);
        }
    }

    /** 判断这次伤害是否属于"契约内部互殴"（主人 ↔ 契约生物 / 同主人的契约生物 ↔ 契约生物）。 */
    private static boolean isContractFriendlyFire(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        java.util.UUID victimOwner = ContractSlateItem.boundOwnerOf(victim);
        Entity attacker = event.getSource().getEntity();
        Entity direct = event.getSource().getDirectEntity();
        java.util.UUID attackerOwner = attacker == null ? null : ContractSlateItem.boundOwnerOf(attacker);
        if (victimOwner != null) {
            // 受害者是契约生物：主人（含其射出的箭等）与同主人的契约生物打不动它
            if (matches(attacker, victimOwner) || matches(direct, victimOwner)) {
                return true;
            }
            return attackerOwner != null && attackerOwner.equals(victimOwner);
        }
        // 受害者就是主人本人：契约生物伤不了他
        return attackerOwner != null && victim.getUUID().equals(attackerOwner);
    }

    private static boolean matches(Entity entity, java.util.UUID owner) {
        return entity != null && entity.getUUID().equals(owner);
    }

    /**
     * 头盔的耗氧减免：
     * - 半透膜头盔：水下耗氧速度减半（单双 tick 交替 1/0，平均 0.5）；
     * - 铜/金/铁潜水头盔：耗氧变为原来的三分之一（每 3 tick 只扣 1 次）。
     * 呼吸事件每 tick 报一次"这一 tick 要消耗多少空气"（玩家正常 1，疾跑 2）。
     */
    @SubscribeEvent
    public static void onBreathe(LivingBreatheEvent event) {
        LivingEntity entity = event.getEntity();
        ItemStack head = entity.getItemBySlot(EquipmentSlot.HEAD);
        if (entity instanceof Player player && CurioEquipment.wearing(player, s -> s.getItem() instanceof DivingHelmetItem)) {
            event.setConsumeAirAmount(entity.tickCount % 3 == 0 ? event.getConsumeAirAmount() : 0);
        } else if (entity instanceof Player player && CurioEquipment.wearing(player, s -> s.getItem() instanceof SemiPermeableHelmetItem)) {
            event.setConsumeAirAmount(entity.tickCount % 2);
        } else if (head.getItem() instanceof DivingHelmetItem) {
            event.setConsumeAirAmount(entity.tickCount % 3 == 0 ? event.getConsumeAirAmount() : 0);
        } else if (head.getItem() instanceof SemiPermeableHelmetItem) {
            event.setConsumeAirAmount(entity.tickCount % 2);
        }
    }

    /**
     * 深海潜游者：戴上就无限"水下呼吸 + 海豚的恩惠"；头在水里时再补一个夜视
     * （替代原来偏白晃眼的水下提亮，看清水下环境但不刺眼）。
     * 每 tick 检查一次，效果快到期时补挂（ambient 隐藏、不显示气泡粒子和图标）。
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) {
            return;
        }
        if (!(player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof DeepSeaDiverItem)
                && !CurioEquipment.wearing(player, s -> s.getItem() instanceof DeepSeaDiverItem)) {
            return;
        }
        if (!player.hasEffect(MobEffects.WATER_BREATHING)) {
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, true, false, false));
        }
        if (!player.hasEffect(MobEffects.DOLPHINS_GRACE)) {
            player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 60, 0, true, false, false));
        }
        if (player.isEyeInFluid(FluidTags.WATER)) {
            MobEffectInstance nightVision = player.getEffect(MobEffects.NIGHT_VISION);
            if (nightVision == null) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,
                        DIVER_NIGHT_VISION_DURATION, 0, true, false, false));
            } else if (nightVision.getAmplifier() == 0 && nightVision.endsWithin(DIVER_NIGHT_VISION_REFRESH_AT)) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, DIVER_NIGHT_VISION_DURATION,
                        0, nightVision.isAmbient(), nightVision.isVisible(), nightVision.showIcon()));
            }
        }
    }

    /**
     * 契约生物死亡记录：绑定的生物死亡时，把它的遗骸（完整 NBT + 类型 + 死亡地点）
     * 写进所有石板里"在外面"状态的那份契约——之后就能用恶魔契约复活。
     */
    @SubscribeEvent
    public static void onBoundMobDeath(LivingDeathEvent event) {
        // 玩家不是 Mob，这里只会命中真正的生物
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }
        if (mob.level().isClientSide || !(mob.level() instanceof ServerLevel level)) {
            return;
        }
        String encodeId = mob.getEncodeId();
        if (encodeId == null) {
            return;
        }
        CompoundTag remains = new CompoundTag();
        mob.saveWithoutId(remains);
        remains.putString("id", encodeId);
        UUID uuid = mob.getUUID();
        for (Player player : level.players()) {
            captureDeath(player.getInventory().items, uuid, mob, remains);
            captureDeath(player.getInventory().offhand, uuid, mob, remains);
        }
    }

    private static void captureDeath(List<ItemStack> slots, UUID uuid, Mob mob, CompoundTag remains) {
        for (ItemStack stack : slots) {
            if (!(stack.getItem() instanceof ContractSlateItem)) {
                continue;
            }
            ContractData data = stack.get(ModDataComponents.CONTRACT.get());
            if (data == null || data.stored() || !data.uuid().equals(uuid)) {
                continue;
            }
            stack.set(ModDataComponents.CONTRACT.get(), new ContractData(
                    data.uuid(), data.name(), mob.level().dimension().location().toString(),
                    mob.getX(), mob.getY(), mob.getZ(),
                    false, Optional.of(remains), 0.0F, data.maxHp(), List.of()));
        }
    }

    /** 凝胶 → 药水 的酿造线（火药变喷溅、龙息变滞留由原版通用规则自动处理）。 */
    @SubscribeEvent
    public static void registerBrewing(RegisterBrewingRecipesEvent event) {
        PotionBrewing.Builder builder = event.getBuilder();
        IcePotionBrewing.register(builder);
        // 1. 粗制药水 + 各种凝胶
        builder.addMix(Potions.AWKWARD, ModItems.AURORA_GEL.get(), ModPotions.AURORA);
        builder.addMix(Potions.AWKWARD, ModItems.WEATHERED_GEL.get(), ModPotions.FRAGILITY);
        builder.addMix(Potions.AWKWARD, ModItems.SOUL_GEL.get(), ModPotions.SOUL);
        // 剧毒凝胶 → 原版中毒药水（延长/强化档由原版红石/萤石规则自动处理，不再自建药水）
        builder.addMix(Potions.AWKWARD, ModItems.TOXIC_GEL.get(), Potions.POISON);
        builder.addMix(Potions.AWKWARD, ModItems.ENDER_GEL.get(), ModPotions.DISORDER);
        // 2. 极光药水 + 发酵蛛眼 → 辐射药水（三档同步转换）
        builder.addMix(ModPotions.AURORA, Items.FERMENTED_SPIDER_EYE, ModPotions.RADIATION);
        builder.addMix(ModPotions.LONG_AURORA, Items.FERMENTED_SPIDER_EYE, ModPotions.LONG_RADIATION);
        builder.addMix(ModPotions.STRONG_AURORA, Items.FERMENTED_SPIDER_EYE, ModPotions.STRONG_RADIATION);
        // 3. 红石粉延长（瞬间效果的噬魂药水没有延长档，与原版瞬间伤害/治疗一致；
        //    剧毒凝胶产的是原版中毒药水，它的延长/强化由原版规则处理）
        builder.addMix(ModPotions.AURORA, Items.REDSTONE, ModPotions.LONG_AURORA);
        builder.addMix(ModPotions.RADIATION, Items.REDSTONE, ModPotions.LONG_RADIATION);
        builder.addMix(ModPotions.FRAGILITY, Items.REDSTONE, ModPotions.LONG_FRAGILITY);
        builder.addMix(ModPotions.DISORDER, Items.REDSTONE, ModPotions.LONG_DISORDER);
        // 4. 萤石粉升级
        builder.addMix(ModPotions.AURORA, Items.GLOWSTONE_DUST, ModPotions.STRONG_AURORA);
        builder.addMix(ModPotions.RADIATION, Items.GLOWSTONE_DUST, ModPotions.STRONG_RADIATION);
        builder.addMix(ModPotions.FRAGILITY, Items.GLOWSTONE_DUST, ModPotions.STRONG_FRAGILITY);
        builder.addMix(ModPotions.SOUL, Items.GLOWSTONE_DUST, ModPotions.STRONG_SOUL);
        builder.addMix(ModPotions.DISORDER, Items.GLOWSTONE_DUST, ModPotions.STRONG_DISORDER);
    }

    /** 契约石板：抢在生物的 mobInteract（狼坐下等）之前处理右键绑定/收回。 */
    @SubscribeEvent
    public static void onContractSlateInteract(PlayerInteractEvent.EntityInteract event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof ContractSlateItem)) {
            return;
        }
        InteractionResult result = ContractSlateItem.handleEntityInteract(
                stack, event.getEntity(), event.getTarget(), event.getHand());
        if (result != InteractionResult.PASS) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    /**
     * 药水效果介绍：模组自己的药水在悬浮提示的效果行下面补一行说明。
     * 只对本模组注册的药水生效，不影响原版药水。
     */
    @SubscribeEvent
    public static void onPotionTooltip(ItemTooltipEvent event) {
        PotionContents contents = event.getItemStack().get(DataComponents.POTION_CONTENTS);
        if (contents == null) {
            return;
        }
        String path = contents.potion()
                .flatMap(Holder::unwrapKey)
                .map(ResourceKey::location)
                .filter(loc -> loc.getNamespace().equals(GeneratedMod.MOD_ID))
                .map(loc -> loc.getPath())
                .orElse(null);
        if (path == null) {
            return;
        }
        MutableComponent desc = Component.translatable("potion." + GeneratedMod.MOD_ID + "." + path + ".desc");
        // 没有配说明的药水（translatable 未命中会原样返回键名）跳过，避免露出裸键
        if (desc.getString().startsWith("potion.")) {
            return;
        }
        event.getToolTip().add(desc.withStyle(ChatFormatting.GRAY));
    }

    /**
     * 物品特性说明：按注册名给对应物品在悬浮提示里补一行灰字
     * （各种箭的效果、防潮火把/灯笼可放水中、黏性TNT 吸附等）。
     */
    private static final Map<String, String> ITEM_TOOLTIP_KEYS = Map.of(
            "grenade_arrow", "tooltip." + GeneratedMod.MOD_ID + ".grenade_arrow",
            "explosive_arrow", "tooltip." + GeneratedMod.MOD_ID + ".explosive_arrow",
            "frozen_arrow", "tooltip." + GeneratedMod.MOD_ID + ".frozen_arrow",
            "water_arrow", "tooltip." + GeneratedMod.MOD_ID + ".water_arrow",
            "moistureproof_torch", "tooltip." + GeneratedMod.MOD_ID + ".moistureproof_torch",
            "moistureproof_lantern", "tooltip." + GeneratedMod.MOD_ID + ".moistureproof_lantern",
            "sticky_tnt", "tooltip." + GeneratedMod.MOD_ID + ".sticky_tnt");

    @SubscribeEvent
    public static void onItemFeatureTooltip(ItemTooltipEvent event) {
        String path = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem()).getPath();
        String key = ITEM_TOOLTIP_KEYS.get(path);
        if (key != null) {
            event.getToolTip().add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
        }
    }

    // 模组药水（极光/辐射/脆弱/噬魂/紊乱）不需要手动加进创造栏：
    // 1.21.1 原版构建"食物与饮料"栏时会自动遍历整个药水注册表，把包括模组药水
    // （以及喷溅/滞留变体）一并加进药水区。0.73.0 在这里又 accept 了一遍，
    // NeoForge 查重抛 "Itemstack 1 minecraft:potion already exists in the tab's list"，
    // 表现为"打开物品栏就崩溃"（本轮修复）。

    private ModEvents() {}
}
