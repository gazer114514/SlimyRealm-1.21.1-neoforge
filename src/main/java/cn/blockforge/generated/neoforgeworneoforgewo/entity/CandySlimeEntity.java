package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * 诡糖史莱姆：敌对、罐子外壳的跳跃史莱姆。
 * 血量10 / 防御20 / 伤害按难度 1/2/3（命中附加 2 秒中毒）；
 * 待机播待机动画；跳跃播跳跃动画；碰撞箱每次接触地面播落地动画。
 * 掉落：100% 渍药凝胶 x1-4、100% 铁锭 x1-2、50% 糖 x2、10% 剧毒药水。
 * 只在夜晚生成于黑森林 / 沼泽 / 针叶林系生物群系。
 */
public class CandySlimeEntity extends HoppingHostileSlimeEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.candy_slime.idle");
    private static final RawAnimation JUMP = RawAnimation.begin().thenPlayAndHold("animation.candy_slime.jump");
    private static final RawAnimation LAND = RawAnimation.begin().thenPlay("animation.candy_slime.land");

    public CandySlimeEntity(EntityType<? extends CandySlimeEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return attributesBase(10.0, 20.0, 0.22);
    }

    @Override
    protected double difficultyDamage(Difficulty difficulty) {
        return switch (difficulty) {
            case HARD -> 3.0;
            case NORMAL -> 2.0;
            default -> 1.0;
        };
    }

    @Override
    protected void onMeleeHit(Entity target) {
        if (target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.POISON, 40)); // 2 秒中毒
        }
    }

    /** 远程攻击冷却（tick）。 */
    private int rangedCooldown;

    /** 目标在 4~16 格之外时投掷糖浆弹：伤害同接触伤害，命中附加 2 秒中毒。 */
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
        SyrupBallEntity ball = new SyrupBallEntity(level(), this, (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
        double dx = target.getX() - getX();
        double dy = target.getY(0.5) - ball.getY();
        double dz = target.getZ() - getZ();
        ball.shoot(dx, dy, dz, 0.85F, 1.5F);
        level().addFreshEntity(ball);
        rangedCooldown = 60 + random.nextInt(40);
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
        return 17; // animation.candy_slime.land 长 0.83 秒
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return ModLoot.CANDY_SLIME;
    }
}
