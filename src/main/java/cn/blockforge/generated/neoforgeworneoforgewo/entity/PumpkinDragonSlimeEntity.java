package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * 南瓜龙史莱姆：敌对、跳跃追击的史莱姆。
 * 血量28 / 防御4 / 伤害按难度 1/2/3；
 * 待机播待机动画；跳跃播跳跃动画；碰撞箱每次接触地面播落地动画。
 * 掉落：100% 凝胶 x3-5、100% 南瓜派 x1-2、50% 雕刻南瓜、10% 南瓜种子 x1-3。
 * 只在夜晚生成于针叶林 / 平原 / 热带草原系生物群系。
 */
public class PumpkinDragonSlimeEntity extends HoppingHostileSlimeEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.pumpkin_dragon_slime.idle");
    private static final RawAnimation JUMP = RawAnimation.begin().thenPlayAndHold("animation.pumpkin_dragon_slime.jump");
    private static final RawAnimation LAND = RawAnimation.begin().thenPlay("animation.pumpkin_dragon_slime.land");

    public PumpkinDragonSlimeEntity(EntityType<? extends PumpkinDragonSlimeEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return attributesBase(28.0, 4.0, 0.2);
    }

    @Override
    protected double difficultyDamage(Difficulty difficulty) {
        return switch (difficulty) {
            case HARD -> 3.0;
            case NORMAL -> 2.0;
            default -> 1.0;
        };
    }

    /** 远程攻击冷却（tick）。 */
    private int rangedCooldown;

    /** 目标在 4~16 格之外时喷吐南瓜龙息：伤害同接触伤害，落点留 3 秒橙色饱和粒子云。 */
    @Override
    protected void tickRanged(LivingEntity target) {
        if (level().isClientSide) {
            return;
        }
        if (rangedCooldown > 0) {
            rangedCooldown--;
            return;
        }
        double distanceSqr = distanceToSqr(target);
        if (distanceSqr < 16.0 || distanceSqr > 256.0) {
            return;
        }
        PumpkinDragonBreathEntity breath =
                new PumpkinDragonBreathEntity(level(), this, (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
        double dx = target.getX() - getX();
        double dy = target.getY(0.5) - breath.getY();
        double dz = target.getZ() - getZ();
        breath.shoot(dx, dy, dz, 0.85F, 1.5F);
        level().addFreshEntity(breath);
        rangedCooldown = 70 + random.nextInt(50);
    }

    @Override
    protected RawAnimation idleAnimation() {
        return IDLE;
    }

    @Override
    protected RawAnimation jumpAnimation() {
        return JUMP;
    }

    @Override
    protected RawAnimation landAnimation() {
        return LAND;
    }

    @Override
    protected int landAnimationTicks() {
        return 15; // animation.pumpkin_dragon_slime.land 长 0.75 秒
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return ModLoot.PUMPKIN_DRAGON_SLIME;
    }
}
