package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import java.util.EnumSet;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 漂浮系史莱姆共用骨架（极光史莱姆 / 幽灵史莱姆）：
 * - 不受重力，在半空中悬停漂浮，离地面不超过 4 格（也不低于 minHoverAboveGround）；
 * - 有目标时试图漂到目标头顶上方 1 格处，只能攻击位于自己下方的实体；
 * - 攻击动画由子类决定：幽灵史莱姆没有攻击动画，攻击时待机动画不断。
 */
public abstract class HoverSlimeBaseEntity extends PathfinderMob implements GeoEntity {
    /** 离地高度硬上限（格）。 */
    private static final double MAX_HOVER_ABOVE_GROUND = 4.0;
    private static final EntityDataAccessor<Boolean> DATA_ATTACKING =
            SynchedEntityData.defineId(HoverSlimeBaseEntity.class, EntityDataSerializers.BOOLEAN);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private AnimationController<HoverSlimeBaseEntity> mainController;
    private int attackTicks;
    private int attackCooldown;

    /** 漫游悬停点（服务端）。 */
    private Vec3 hoverPoint;
    private int hoverRetargetIn;

    protected HoverSlimeBaseEntity(EntityType<? extends HoverSlimeBaseEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
        if (!level.isClientSide) {
            net.minecraft.world.entity.ai.attributes.AttributeInstance attack =
                    getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
            if (attack != null) {
                attack.setBaseValue(difficultyDamage(level.getDifficulty()));
            }
        }
    }

    /** 简单/普通/困难三档伤害。 */
    protected abstract double difficultyDamage(net.minecraft.world.Difficulty difficulty);

    /** 最低悬停高度：模型原点到地面的距离，保证下垂的触手不插进地里。 */
    protected abstract double minHoverAboveGround();

    /** 水平攻击判定距离（格）。 */
    protected abstract double attackReach();

    /** 两次攻击的最小间隔（tick）。 */
    protected int attackIntervalTicks() {
        return 30;
    }

    /** 敌对：主动攻击玩家；中立（幽灵）只反击。 */
    protected boolean hostileToPlayers() {
        return true;
    }

    protected abstract RawAnimation idleAnimation();

    /** 没有攻击动画的（幽灵）返回 null，攻击时待机动画继续播。 */
    protected RawAnimation attackAnimation() {
        return null;
    }

    /** 攻击动画时长（tick），仅在子类有攻击动画时使用。 */
    protected int attackAnimTicks() {
        return 18;
    }

    /** 追击时的最大水平速度。 */
    protected double chaseSpeed() {
        return 0.12;
    }

    /** 漫游时的最大水平速度。 */
    protected double wanderSpeed() {
        return 0.05;
    }

    /** 水下不窒息：见 data/minecraft/tags/entity_type/can_breathe_under_water.json（1.21.1 该行为由标签控制，方法本身已 final）。 */

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ATTACKING, false);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new HoverGoal());
        if (hostileToPlayers()) {
            targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
            targetSelector.addGoal(2, new HurtByTargetGoal(this));
        } else {
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
        }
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
        if (attackCooldown > 0) {
            attackCooldown--;
        }
    }

    /** 向下扫描地面：返回脚下第一格实心方块的上表面 Y；找不到（虚空）返回 -1。 */
    private double groundLevelAt(double x, double y, double z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(
                Math.floor(x), Math.floor(y), Math.floor(z));
        int startY = p.getY();
        for (int i = 0; i < 32; i++) {
            p.setY(startY - i);
            if (level().getBlockState(p).blocksMotion()) {
                return p.getY() + 1.0;
            }
        }
        return -1.0;
    }

    /** 把期望悬停高度夹到 [地面+min, 地面+4] 之间。 */
    private double clampHoverY(double desiredY, double x, double z, double fallbackY) {
        double ground = groundLevelAt(x, Math.min(desiredY, fallbackY) + 1.0, z);
        if (ground < 0.0) {
            return desiredY; // 脚下是虚空：不做高度约束
        }
        double lo = ground + minHoverAboveGround();
        double hi = ground + MAX_HOVER_ABOVE_GROUND;
        return Math.min(Math.max(desiredY, lo), hi);
    }

    /** 朝期望位置做比例式悬停移动（每 tick 直接改写速度，手感平稳）。 */
    private void hoverTo(Vec3 desired, double maxSpeed) {
        Vec3 delta = desired.subtract(position());
        Vec3 vel = delta.scale(0.045);
        double len = vel.length();
        if (len > maxSpeed) {
            vel = vel.scale(maxSpeed / len);
        }
        setDeltaMovement(vel);
    }

    private void pickWanderPoint() {
        Level level = level();
        for (int attempt = 0; attempt < 6; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double dist = 1.5 + random.nextDouble() * 4.5;
            double x = getX() + Math.cos(angle) * dist;
            double z = getZ() + Math.sin(angle) * dist;
            double ground = groundLevelAt(x, getY() + 1.0, z);
            if (ground < 0.0) {
                continue;
            }
            double lo = ground + minHoverAboveGround();
            double hi = ground + MAX_HOVER_ABOVE_GROUND;
            double y = lo + random.nextDouble() * (hi - lo);
            hoverPoint = new Vec3(x, y, z);
            break;
        }
        if (hoverPoint == null) {
            hoverPoint = position();
        }
        hoverRetargetIn = 60 + random.nextInt(100);
    }

    /** 悬停 + 追击 + 下方攻击判定，全部集中在一个 Goal 里。 */
    private final class HoverGoal extends Goal {
        HoverGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override public boolean canUse() { return true; }
        @Override public boolean canContinueToUse() { return true; }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (target != null && target.isAlive()) {
                // 漂到目标头顶上方 1 格
                double aboveHead = target.getY() + target.getBbHeight() + 1.0;
                double y = clampHoverY(aboveHead, target.getX(), target.getZ(), aboveHead);
                hoverTo(new Vec3(target.getX(), y, target.getZ()), chaseSpeed());
                getLookControl().setLookAt(target, 30.0F, 30.0F);
                tryStrikeBelow(target);
            } else {
                if (hoverPoint == null || --hoverRetargetIn <= 0) {
                    pickWanderPoint();
                }
                hoverTo(hoverPoint, wanderSpeed());
            }
        }

        private void tryStrikeBelow(LivingEntity target) {
            if (attackCooldown > 0) {
                return;
            }
            double dx = target.getX() - getX();
            double dz = target.getZ() - getZ();
            double horiz = Math.sqrt(dx * dx + dz * dz);
            double targetTop = target.getY() + target.getBbHeight();
            // 只能攻击自身下方的实体：自己的脚底要高于（或几乎平齐）目标头顶
            boolean below = getY() >= targetTop - 0.4 && getY() - targetTop <= 2.4;
            if (horiz <= attackReach() && below) {
                attackCooldown = attackIntervalTicks();
                doHurtTarget(target);
                if (attackAnimation() != null) {
                    attackTicks = attackAnimTicks();
                    entityData.set(DATA_ATTACKING, true);
                    if (mainController != null) {
                        mainController.forceAnimationReset();
                    }
                }
            }
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        mainController = new AnimationController<>(this, "main", 4, this::poseMain);
        controllers.add(mainController);
    }

    private PlayState poseMain(AnimationState<HoverSlimeBaseEntity> state) {
        if (attackAnimation() != null && entityData.get(DATA_ATTACKING)) {
            state.setAnimation(attackAnimation());
        } else {
            state.setAnimation(idleAnimation());
        }
        return PlayState.CONTINUE;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
