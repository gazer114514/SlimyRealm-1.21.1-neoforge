package cn.blockforge.generated.neoforgeworneoforgewo;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 本轮新增的四种药水效果：
 * - 脆弱：防御（护甲）-4，每级再 -4；
 * - 灵魂腐蚀：换皮瞬间伤害，对亡灵生物也造成伤害（不会像瞬间伤害那样治疗亡灵），伤害 3，每级 +3；
 * - 辐射病：每秒 2 点魔法伤害，每级 +2；
 * - 不稳定：受到的伤害 +20%，每级再 +20%。
 */
public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, GeneratedMod.MOD_ID);

    /** 脆弱：护甲属性按等级降低。 */
    public static final DeferredHolder<MobEffect, MobEffect> VULNERABILITY =
            EFFECTS.register("vulnerability", VulnerabilityEffect::new);
    /** 灵魂腐蚀：瞬间生效的魔法伤害，亡灵也吃这份伤害。 */
    public static final DeferredHolder<MobEffect, MobEffect> SOUL_CORROSION =
            EFFECTS.register("soul_corrosion", SoulCorrosionEffect::new);
    /** 辐射病：每秒结算一次伤害。 */
    public static final DeferredHolder<MobEffect, MobEffect> RADIATION_SICKNESS =
            EFFECTS.register("radiation_sickness", RadiationSicknessEffect::new);
    /** 不稳定：受伤加深（在 LivingIncomingDamageEvent 里乘算）。 */
    public static final DeferredHolder<MobEffect, MobEffect> INSTABILITY =
            EFFECTS.register("instability", InstabilityEffect::new);
    /** 极光幕：免疫"小于药水等级"的伤害（防御等算完后的最终伤害与等级比较，在受击事件里判定）。 */
    public static final DeferredHolder<MobEffect, MobEffect> AURORA_VEIL =
            EFFECTS.register("aurora_veil", AuroraVeilEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> BRAIN_EROSION =
            EFFECTS.register("brain_erosion", BrainErosionEffect::new);

    private static final class BrainErosionEffect extends MobEffect {
        BrainErosionEffect() {
            super(MobEffectCategory.HARMFUL, 0x843665);
            addAttributeModifier(Attributes.MAX_HEALTH, GeneratedMod.loc("brain_erosion_health"),
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                    amplifier -> -Math.min(1.0, 0.2 * (amplifier + 1)));
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
            return true;
        }

        @Override
        public boolean applyEffectTick(LivingEntity entity, int amplifier) {
            // 按玩家自身的计时结算，反复踩弹刷新持续时间也不会打乱伤害节奏。
            if (entity instanceof Player && !entity.level().isClientSide && entity.tickCount % 20 == 0) {
                entity.hurt(entity.damageSources().magic(), amplifier + 1.0F);
            }
            return true;
        }
    }

    /** 不稳定效果的伤害加成：每级 +20%（1 级 +20%，2 级 +40%……）。 */
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        MobEffectInstance instance = event.getEntity().getEffect(INSTABILITY);
        if (instance != null) {
            event.setAmount(event.getAmount() * (1.0F + 0.2F * (instance.getAmplifier() + 1)));
        }
        // 极光幕：防御、抗性等都算完之后，最终伤害若小于药水等级（1 级=1、2 级=2），直接免疫。
        MobEffectInstance veil = event.getEntity().getEffect(AURORA_VEIL);
        if (veil != null && event.getAmount() < veil.getAmplifier() + 1.0F) {
            event.setAmount(0.0F);
        }
    }

    public static final class VulnerabilityEffect extends MobEffect {
        public VulnerabilityEffect() {
            super(MobEffectCategory.HARMFUL, 0x7E879C);
            // 1 级 -4 护甲，之后每级再 -4
            this.addAttributeModifier(Attributes.ARMOR,
                    GeneratedMod.loc("vulnerability_armor"),
                    AttributeModifier.Operation.ADD_VALUE,
                    amplifier -> -4.0D * (amplifier + 1));
        }
    }

    public static final class SoulCorrosionEffect extends MobEffect {
        public SoulCorrosionEffect() {
            super(MobEffectCategory.HARMFUL, 0x8FB4C8);
        }

        @Override
        public boolean isInstantenous() {
            return true;
        }

        // 食物通过普通状态效果实例施加效果，持续 1 tick 时也必须结算一次伤害。
        @Override
        public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
            return duration == 1;
        }

        @Override
        public boolean applyEffectTick(LivingEntity entity, int amplifier) {
            applyInstantenousEffect(null, null, entity, amplifier, 1.0);
            return true;
        }

        @Override
        public void applyInstantenousEffect(net.minecraft.world.entity.Entity source,
                                            net.minecraft.world.entity.Entity indirectSource,
                                            LivingEntity target, int amplifier, double health) {
            if (!target.level().isClientSide) {
                // 与瞬间伤害不同：亡灵生物（僵尸、骷髅等）同样受到伤害，不会被治疗
                target.hurt(target.damageSources().magic(), 3.0F * (amplifier + 1));
            }
        }
    }

    public static final class RadiationSicknessEffect extends MobEffect {
        public RadiationSicknessEffect() {
            super(MobEffectCategory.HARMFUL, 0xB8C428);
        }

        /** 每 20 tick（1 秒）结算一次。 */
        @Override
        public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
            return duration % 20 == 0;
        }

        @Override
        public boolean applyEffectTick(LivingEntity entity, int amplifier) {
            if (!entity.level().isClientSide) {
                entity.hurt(entity.damageSources().magic(), 2.0F * (amplifier + 1));
            }
            return true;
        }
    }

    public static final class InstabilityEffect extends MobEffect {
        public InstabilityEffect() {
            super(MobEffectCategory.HARMFUL, 0x9C5BB0);
        }
    }

    /** 极光幕：本身不做事，伤害免疫在 onIncomingDamage 里判定。 */
    public static final class AuroraVeilEffect extends MobEffect {
        public AuroraVeilEffect() {
            super(MobEffectCategory.BENEFICIAL, 0x7FE3C8);
        }
    }

    private ModEffects() {}
}
