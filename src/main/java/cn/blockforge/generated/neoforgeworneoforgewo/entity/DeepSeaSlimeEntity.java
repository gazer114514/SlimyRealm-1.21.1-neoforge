package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * 深海史莱姆：y&lt;32 海洋里的敌对水母状史莱姆。
 * 血量26 / 防御4 / 伤害按难度 3/4/5；水中用游泳动画巡游，
 * 攻击先播捕食动画、0.5 秒后才咬中；离开水后播放搁浅动画，
 * 期间不会攻击但会跳跃挪动，搁浅太久会缺氧受伤（原版水生动物规则）。
 * 掉落：100% 水凝胶 x1-3、50% 生鳕鱼、10% 鹦鹉螺壳。
 */
public class DeepSeaSlimeEntity extends WaterAnimal implements GeoEntity {
    private static final RawAnimation SWIM =
            RawAnimation.begin().thenLoop("animation.deep_sea_slime.swim");
    private static final RawAnimation BITE =
            RawAnimation.begin().thenPlay("animation.deep_sea_slime.bite");
    private static final RawAnimation STRANDED =
            RawAnimation.begin().thenLoop("animation.deep_sea_slime.stranded");
    /** 捕食动画 0.8 秒 ≈ 16 tick；命中判定在起跳后 0.5 秒 = 10 tick */
    private static final int BITE_ANIM_TICKS = 16;
    private static final int BITE_DELAY_TICKS = 10;
    /**
     * 水中推进：每 tick 沿"当前视线方向"加的速度（Goal 给的快慢系数会乘在上面）。
     * 0.9 的水阻尼下，最终速度 ≈ accel×10：追击约 0.12 格/tick（≈2.4 格/秒，
     * 比玩家游泳略快），巡游约 0.07 格/tick。
     */
    private static final double SWIM_ACCEL = 0.012;
    /** 水中阻尼，和原版鱼一致（每刻保留 90% 速度） */
    private static final float WATER_DRAG = 0.9F;
    private static final EntityDataAccessor<Boolean> DATA_ATTACKING =
            SynchedEntityData.defineId(DeepSeaSlimeEntity.class, EntityDataSerializers.BOOLEAN);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private AnimationController<DeepSeaSlimeEntity> mainController;
    private int attackTicks;
    private int hopCooldown;

    public DeepSeaSlimeEntity(EntityType<? extends DeepSeaSlimeEntity> type, Level level) {
        super(type, level);
        // 水中推进用自定义的 DeepSeaSwimControl（直接改 deltaMovement，沿视线方向加速）。
        // 不用原版 SmoothSwimmingMoveControl：它靠给 zza 赋值、再走陆地那套 travel 来推进，
        // 这只生物自己重写了 travel，两个接不上，之前就是因此在水里几乎不动。
        this.moveControl = new DeepSeaSwimControl(this);
        // 转向控制用原版鱼类的平滑游泳版（yaw + pitch 一起转，能抬头低头，潜深就靠它）
        this.lookControl = new SmoothSwimmingLookControl(this, 60);
        if (!level.isClientSide) {
            double damage = switch (level.getDifficulty()) {
                case HARD -> 5.0;
                case NORMAL -> 4.0;
                default -> 3.0;
            };
            AttributeInstance attack = getAttribute(Attributes.ATTACK_DAMAGE);
            if (attack != null) {
                attack.setBaseValue(damage);
            }
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 26.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.1)
                
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 20.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
    }

    @Override
    protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ATTACKING, false);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new SwimBiteGoal());
        goalSelector.addGoal(2, new SwimWanderGoal());
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (attackTicks > 0) {
            attackTicks--;
            if (!level().isClientSide && attackTicks == 0) {
                entityData.set(DATA_ATTACKING, false);
            }
        }
        if (!level().isClientSide && !isInWater() && hopCooldown > 0) {
            hopCooldown--;
        }
    }

    /** 搁浅：离开水后不能攻击，只能一瘸一拐地跳跃挪动 */
    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            return;
        }
        if (!isInWater() && onGround()) {
            if (hopCooldown <= 0) {
                float angle = (float) (random.nextDouble() * Mth.TWO_PI);
                setDeltaMovement(Mth.cos(angle) * 0.12, 0.28, Mth.sin(angle) * 0.12);
                hopCooldown = 35 + random.nextInt(25);
            }
        } else if (isInWater() && onGround()) {
            // 原版鱼类也会做这件事：沉到海底趴着时给自己一个往上冒的力，
            // 否则 SmoothSwimmingMoveControl 的推进全用在"顶着地面蹭"上，看着就是不动。
            // 但正在追水面以下的目标时不冒——那是要贴着海床往前游，别把它顶起来。
            LivingEntity biteTarget = getTarget();
            boolean diving = biteTarget != null && biteTarget.getY() < getY() + 0.5;
            if (!diving) {
                setDeltaMovement(getDeltaMovement().x, 0.06, getDeltaMovement().z);
                setOnGround(false);
            }
        }
    }

    /**
     * 水中移动：速度全部走 deltaMovement（由 DeepSeaSwimControl 每 tick 叠加），
     * 这里只负责"按速度位移 + 水阻尼"。
     *
     * 原版默认的 travel 在水里是"陆地推进 + 0.8 阻力"那一套，推进力度来自 zza，
     * 水里的水生生物基本推不动，之前"在水里完全不移动"就是卡在这。
     * 写法参照原版鱼（AbstractFish#travel），但推进改成自己管。
     */
    @Override
    public void travel(net.minecraft.world.phys.Vec3 travelInput) {
        if (isEffectiveAi() && isInWater()) {
            move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(WATER_DRAG));
        } else {
            super.travel(travelInput);
        }
    }

    /** 供攻击 Goal 触发的近战命中 */
    public void attemptBite(LivingEntity target) {
        if (target != null && target.isAlive() && distanceToSqr(target) < 4.5) {
            doHurtTarget(target);
        }
    }

    /** 起播捕食动画（命中由 Goal 在 0.5 秒后安排） */
    public void beginBiteAnimation() {
        attackTicks = BITE_ANIM_TICKS;
        entityData.set(DATA_ATTACKING, true);
        if (mainController != null) {
            mainController.forceAnimationReset();
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        mainController = new AnimationController<>(this, "main", 4, this::poseMain);
        controllers.add(mainController);
    }

    private PlayState poseMain(AnimationState<DeepSeaSlimeEntity> state) {
        if (entityData.get(DATA_ATTACKING)) {
            state.setAnimation(BITE);
        } else if (!isInWater()) {
            state.setAnimation(STRANDED);
        } else {
            state.setAnimation(SWIM);
        }
        return PlayState.CONTINUE;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    /** 水中巡游：无目标时随机游动 */
    private final class SwimWanderGoal extends Goal {
        private int retargetIn;

        SwimWanderGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return isInWater();
        }

        @Override
        public boolean canContinueToUse() {
            return isInWater();
        }

        @Override
        public void tick() {
            if (--retargetIn <= 0) {
                retargetIn = 60 + random.nextInt(100);
                float angle = (float) (random.nextDouble() * Mth.TWO_PI);
                double dist = 4.0 + random.nextDouble() * 8.0;
                // 纵向目标整体偏下（-5.2 ~ +2.8 格）：深海史莱姆就该往深处游
                double tx = getX() + (double) Mth.cos(angle) * dist;
                double ty = getY() + (random.nextDouble() - 0.65) * 8.0;
                double tz = getZ() + (double) Mth.sin(angle) * dist;
                moveControl.setWantedPosition(tx, ty, tz, 0.6F);
                // 巡游也要先朝目标转头（推进沿视线方向），不然会"背对着游"
                getLookControl().setLookAt(tx, ty, tz, 40.0F, 40.0F);
            }
        }
    }

    /** 水中追击：贴近后播捕食动画，0.5 秒后才真正咬中；搁浅时整个 Goal 停用 */
    private final class SwimBiteGoal extends Goal {
        private int cooldown;
        private int hitIn;
        private boolean swinging;

        SwimBiteGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return isInWater() && getTarget() != null && getTarget().isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            cooldown = 0;
            swinging = false;
            hitIn = 0;
        }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (target == null || !target.isAlive()) {
                return;
            }
            getLookControl().setLookAt(target, 40.0F, 40.0F);
            if (swinging) {
                moveControl.setWantedPosition(target.getX(), target.getY(), target.getZ(), 0.5F);
                if (--hitIn <= 0) {
                    swinging = false;
                    attemptBite(target);
                }
                return;
            }
            if (cooldown > 0) {
                cooldown--;
            }
            double dist = distanceTo(target);
            if (dist < 1.8 && cooldown <= 0) {
                swinging = true;
                hitIn = BITE_DELAY_TICKS;
                cooldown = 40;
                beginBiteAnimation();
            } else {
                moveControl.setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0F);
            }
        }

        @Override
        public void stop() {
            swinging = false;
            hitIn = 0;
        }
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return ModLoot.DEEP_SEA_SLIME;
    }

    /**
     * 自定义游泳移动控制：Goal 用 setWantedPosition 给出目标点后，
     * 每 tick 沿生物"当前视线方向"（由 SmoothSwimmingLookControl 转向目标）加一截速度，
     * 上限由 Goal 传的快慢系数决定。方向交给视线，游起来是"先转头、再摆尾"的鱼形走位，
     * 目标在上方/下方时视线带俯仰角，上浮下潜自然就有了。
     */
    private static final class DeepSeaSwimControl extends MoveControl {
        private final DeepSeaSlimeEntity slime;

        DeepSeaSwimControl(DeepSeaSlimeEntity slime) {
            super(slime);
            this.slime = slime;
        }

        @Override
        public void tick() {
            if (this.operation != Operation.MOVE_TO) {
                return;
            }
            if (!this.slime.isInWater()) {
                // 搁浅时 Goal 会自己停；这里不推进，陆地动作由 aiStep 的跳跃挪动负责
                this.operation = Operation.WAIT;
                return;
            }
            double dx = this.wantedX - this.slime.getX();
            double dy = this.wantedY - this.slime.getY();
            double dz = this.wantedZ - this.slime.getZ();
            if (dx * dx + dy * dy + dz * dz < 0.09) {
                this.operation = Operation.WAIT;
                return;
            }
            Vec3 look = this.slime.getLookAngle();
            double accel = SWIM_ACCEL * Math.max(0.2, Math.min(this.speedModifier, 1.5));
            Vec3 vel = this.slime.getDeltaMovement().add(look.x * accel, look.y * accel, look.z * accel);
            double speed = vel.length();
            double cap = accel * 14.0;
            if (speed > cap && speed > 1.0E-6) {
                vel = vel.scale(cap / speed);
            }
            this.slime.setDeltaMovement(vel);
        }
    }
}
