package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import java.util.EnumSet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 跳跃系敌对史莱姆共用骨架（南瓜龙史莱姆 / 诡糖史莱姆）：
 * - 待机播待机动画；离地播跳跃动画（保持）；碰撞箱每次接触地面播落地动画；
 * - 向目标方向跳跃追击，贴近后近战攻击；
 * - 伤害按难度取 1/2/3 档，子类可通过 hurtBonus 附加药水效果。
 */
public abstract class HoppingHostileSlimeEntity extends PathfinderMob implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private AnimationController<HoppingHostileSlimeEntity> mainController;
    /** 动画状态机中的空中标记，不能只依赖单帧 onGround。 */
    private boolean airborne;
    /** 落地动画播放剩余的 tick。 */
    private int landTicks;

    protected HoppingHostileSlimeEntity(EntityType<? extends HoppingHostileSlimeEntity> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            AttributeInstance attack = getAttribute(Attributes.ATTACK_DAMAGE);
            if (attack != null) {
                attack.setBaseValue(difficultyDamage(level.getDifficulty()));
            }
        }
    }

    /** 简单/普通/困难三档伤害，子类给出数值。 */
    protected abstract double difficultyDamage(net.minecraft.world.Difficulty difficulty);

    public static AttributeSupplier.Builder attributesBase(double health, double armor, double speed) {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, health)
                .add(Attributes.ARMOR, armor)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
    }

    protected abstract RawAnimation idleAnimation();

    protected abstract RawAnimation jumpAnimation();

    protected abstract RawAnimation landAnimation();

    /** 落地动画时长（tick），与导出的动画长度一致。 */
    protected abstract int landAnimationTicks();

    /** 命中后的附加效果钩子（诡糖：中毒 2 秒）。 */
    protected void onMeleeHit(Entity target) {
    }

    /** 远程攻击钩子：追击目标且目标在近战距离之外时，每 tick 调用一次（子类实现投掷与冷却）。 */
    protected void tickRanged(LivingEntity target) {
    }

    /** 水下不窒息：见 data/minecraft/tags/entity_type/can_breathe_under_water.json（1.21.1 该行为由标签控制，方法本身已 final）。 */

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new ChaseHopGoal(this));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) {
            onMeleeHit(target);
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (landTicks > 0) {
            landTicks--;
        }
        if (!onGround()) {
            airborne = true;
        } else if (airborne) {
            airborne = false;
            landTicks = landAnimationTicks();
            if (mainController != null) {
                mainController.forceAnimationReset();
            }
        }
    }

    public void attemptAttack() {
        LivingEntity target = getTarget();
        if (target != null && target.isAlive()) {
            doHurtTarget(target);
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        mainController = new AnimationController<>(this, "main", 4, this::poseMain);
        controllers.add(mainController);
    }

    private PlayState poseMain(AnimationState<HoppingHostileSlimeEntity> state) {
        if (airborne && !onGround()) {
            state.setAnimation(jumpAnimation());
        } else if (landTicks > 0) {
            state.setAnimation(landAnimation());
        } else {
            state.setAnimation(idleAnimation());
        }
        return PlayState.CONTINUE;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    /** 朝目标方向弹跳追击；贴近后触发近战。 */
    private static final class ChaseHopGoal extends Goal {
        private final HoppingHostileSlimeEntity mob;
        private int cooldown;

        ChaseHopGoal(HoppingHostileSlimeEntity mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        @Override public boolean canUse() { return mob.onGround() && cooldown <= 0; }
        @Override public boolean canContinueToUse() { return true; }

        @Override
        public void start() {
            cooldown = 20 + mob.getRandom().nextInt(30);
            hop();
        }

        @Override
        public void tick() {
            if (--cooldown <= 0 && mob.onGround()) {
                cooldown = 20 + mob.getRandom().nextInt(30);
                hop();
            }
            LivingEntity target = mob.getTarget();
            if (target != null && target.isAlive()) {
                if (mob.distanceToSqr(target) < 2.6) {
                    mob.attemptAttack();
                } else {
                    mob.tickRanged(target);
                }
            }
        }

        private void hop() {
            double dx;
            double dz;
            LivingEntity target = mob.getTarget();
            if (target != null && target.isAlive()) {
                dx = target.getX() - mob.getX();
                dz = target.getZ() - mob.getZ();
            } else {
                double angle = mob.getRandom().nextDouble() * (Math.PI * 2.0);
                dx = Math.cos(angle);
                dz = Math.sin(angle);
            }
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len < 1.0E-4) {
                return;
            }
            dx /= len;
            dz /= len;
            mob.setDeltaMovement(dx * 0.32, 0.42, dz * 0.32);
            float yaw = (float) (Math.atan2(-dx, dz) * 180.0 / Math.PI);
            mob.setYRot(yaw);
            mob.yRotO = yaw;
            mob.setXRot(0.0F);
        }
    }
}
