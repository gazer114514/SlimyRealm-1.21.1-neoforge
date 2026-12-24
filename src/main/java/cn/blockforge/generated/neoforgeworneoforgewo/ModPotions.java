package cn.blockforge.generated.neoforgeworneoforgewo;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 药水注册。
 *
 * 本轮新增的酿造线（配方注册在 ModEvents#registerBrewing，火药/龙息转喷溅/滞留由原版通用规则自动处理）：
 *   1. 水瓶 + 极光凝胶        → 极光药水（极光幕 3:00，免疫小于等级的伤害）
 *   2. 极光药水 + 发酵蛛眼    → 辐射药水（辐射病 1:30）
 *   3. 水瓶 + 风化凝胶        → 脆弱药水（脆弱 3:00）
 *   4. 水瓶 + 灵魂凝胶        → 噬魂药水（灵魂腐蚀，瞬间）
 *   5. 水瓶 + 剧毒凝胶        → 原版中毒药水（剧毒药水与原版重复，直接用原版的）
 *   6. 水瓶 + 末影凝胶        → 紊乱药水（不稳定 3:00）
 * 每种都能用红石粉延长、萤石粉升级（瞬间效果的噬魂药水只有萤石粉升级，同原版规则）。
 *
 * 时长说明：原版滞留药水的药水云会把注册时长除以 4 再施加到玩家身上
 * （AreaEffectCloud#tick 里 duration / 4），所以想要"20 秒"效果，
 * 滞留线注册的是 80 秒（1600 tick）。
 *
 * 名称说明：Potion 传了 name 才会用 "potion.effect.<name>" 作为语言键，
 * 不传会退化成不带命名空间的路径，所以这里统一传 "<命名空间>.<路径>"。
 */
public final class ModPotions {
    public static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(Registries.POTION, GeneratedMod.MOD_ID);

    /** 20 秒效果需要注册的基准时长（药水云会 1/4 施加）。 */
    private static final int LINGER_BASE = 1600;

    private static Potion named(String path, MobEffectInstance... effects) {
        String name = path.startsWith("long_") ? path.substring(5)
                : path.startsWith("strong_") ? path.substring(7) : path;
        return new Potion(GeneratedMod.MOD_ID + "." + name, effects);
    }

    // ===== 旧的滞留型效果线（灵魂玻璃瓶系列）=====
    // 只保留模组自有效果的滞留药水；中毒/缓慢/虚弱/漂浮/伤害这些原版本来就有的
    // 一律不再重复注册（用户要求：原版有的直接用原版）。
    public static final DeferredHolder<Potion, Potion> LINGERING_VULNERABILITY =
            POTIONS.register("lingering_vulnerability", () -> named("lingering_vulnerability", new MobEffectInstance(ModEffects.VULNERABILITY, LINGER_BASE)));
    public static final DeferredHolder<Potion, Potion> LINGERING_SOUL_CORROSION =
            POTIONS.register("lingering_soul_corrosion", () -> named("lingering_soul_corrosion", new MobEffectInstance(ModEffects.SOUL_CORROSION, 1)));
    public static final DeferredHolder<Potion, Potion> LINGERING_RADIATION_SICKNESS =
            POTIONS.register("lingering_radiation_sickness", () -> named("lingering_radiation_sickness", new MobEffectInstance(ModEffects.RADIATION_SICKNESS, LINGER_BASE)));
    public static final DeferredHolder<Potion, Potion> LINGERING_INSTABILITY =
            POTIONS.register("lingering_instability", () -> named("lingering_instability", new MobEffectInstance(ModEffects.INSTABILITY, LINGER_BASE)));

    // ===== 极光药水（极光幕 3:00）=====
    public static final DeferredHolder<Potion, Potion> AURORA =
            POTIONS.register("aurora", () -> named("aurora", new MobEffectInstance(ModEffects.AURORA_VEIL, 3600)));
    public static final DeferredHolder<Potion, Potion> LONG_AURORA =
            POTIONS.register("long_aurora", () -> named("long_aurora", new MobEffectInstance(ModEffects.AURORA_VEIL, 9600)));
    public static final DeferredHolder<Potion, Potion> STRONG_AURORA =
            POTIONS.register("strong_aurora", () -> named("strong_aurora", new MobEffectInstance(ModEffects.AURORA_VEIL, 1800, 1)));

    // ===== 辐射药水（辐射病 1:30，由极光药水 + 发酵蛛眼而来）=====
    public static final DeferredHolder<Potion, Potion> RADIATION =
            POTIONS.register("radiation", () -> named("radiation", new MobEffectInstance(ModEffects.RADIATION_SICKNESS, 1800)));
    public static final DeferredHolder<Potion, Potion> LONG_RADIATION =
            POTIONS.register("long_radiation", () -> named("long_radiation", new MobEffectInstance(ModEffects.RADIATION_SICKNESS, 4800)));
    public static final DeferredHolder<Potion, Potion> STRONG_RADIATION =
            POTIONS.register("strong_radiation", () -> named("strong_radiation", new MobEffectInstance(ModEffects.RADIATION_SICKNESS, 900, 1)));

    // ===== 脆弱药水（脆弱 3:00）=====
    public static final DeferredHolder<Potion, Potion> FRAGILITY =
            POTIONS.register("fragility", () -> named("fragility", new MobEffectInstance(ModEffects.VULNERABILITY, 3600)));
    public static final DeferredHolder<Potion, Potion> LONG_FRAGILITY =
            POTIONS.register("long_fragility", () -> named("long_fragility", new MobEffectInstance(ModEffects.VULNERABILITY, 9600)));
    public static final DeferredHolder<Potion, Potion> STRONG_FRAGILITY =
            POTIONS.register("strong_fragility", () -> named("strong_fragility", new MobEffectInstance(ModEffects.VULNERABILITY, 1800, 1)));

    // ===== 噬魂药水（灵魂腐蚀，瞬间生效；瞬间效果没有红石延长档，同原版伤害药水）=====
    public static final DeferredHolder<Potion, Potion> SOUL =
            POTIONS.register("soul", () -> named("soul", new MobEffectInstance(ModEffects.SOUL_CORROSION, 1)));
    public static final DeferredHolder<Potion, Potion> STRONG_SOUL =
            POTIONS.register("strong_soul", () -> named("strong_soul", new MobEffectInstance(ModEffects.SOUL_CORROSION, 1, 1)));

    // ===== 剧毒药水 =====
    // 原版已有完全一样的中毒药水（Potions.POISON/LONG_POISON/STRONG_POISON），
    // 不再自建同名药水：酿造配方直接输出原版药水（见 ModEvents#registerBrewing）。

    // ===== 紊乱药水（不稳定 3:00）=====
    public static final DeferredHolder<Potion, Potion> DISORDER =
            POTIONS.register("disorder", () -> named("disorder", new MobEffectInstance(ModEffects.INSTABILITY, 3600)));
    public static final DeferredHolder<Potion, Potion> LONG_DISORDER =
            POTIONS.register("long_disorder", () -> named("long_disorder", new MobEffectInstance(ModEffects.INSTABILITY, 9600)));
    public static final DeferredHolder<Potion, Potion> STRONG_DISORDER =
            POTIONS.register("strong_disorder", () -> named("strong_disorder", new MobEffectInstance(ModEffects.INSTABILITY, 1800, 1)));

    private ModPotions() {}
}
