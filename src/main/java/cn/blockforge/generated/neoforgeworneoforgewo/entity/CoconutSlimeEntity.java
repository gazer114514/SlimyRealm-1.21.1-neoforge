package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import software.bernie.geckolib.animation.RawAnimation;

import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;

import java.util.EnumSet;

/**
 * 椰子史莱姆：沙滩与海洋边的中立贝类史莱姆。
 * 血量12 / 防御15 / 伤害按难度 2/3/4。
 * 受击或进入水中会缩进椰壳；缩壳时漂在水面且不会被淹死。
 * 攻击分三步：被吸引仇恨 → 原地缩壳（先把壳缩好，此时不滚动）→ 锁定方向滚动冲锋；
 * 冲锋撞到任何东西（方块或生物）就立刻停下，一次冲锋最多结算一次伤害，之后硬直一会儿再蓄力下一次。
 * 创造模式玩家永远不会成为目标，因此不会冲撞他。
 * 血量低于一半时缩壳滚动逃跑。
 * 掉落：100% 椰果布丁 x1-3、100% 椰子 x1。
 */
public class CoconutSlimeEntity extends ForestSlimeBaseEntity {
    private static final RawAnimation IDLE =
            RawAnimation.begin().thenLoop("animation.coconut_slime.idle");
    private static final RawAnimation RETRACT =
            RawAnimation.begin().thenPlayAndHold("animation.coconut_slime.retract");
    private static final RawAnimation RECOVER =
            RawAnimation.begin().thenPlay("animation.coconut_slime.recover");
    /** 受击后保持缩壳 5 秒（100 tick）；期间不再受伤且不在水里才出壳 */
    private static final long RETRACT_CALM_TICKS = 100L;
    /** animation.coconut_slime.recover 长 2 秒 ≈ 40 tick */
    private static final int RECOVER_ANIM_TICKS = 40;
    /** animation.coconut_slime.retract 长 0.5 秒 = 10 tick，蓄力取 12 tick 保证壳先缩完再滚 */
    private static final int WINDUP_TICKS = 12;
    /** 撞停后的硬直：这段时间不滚也不追 */
    private static final int STOP_TICKS = 30;
    /** 一次冲锋最长滚 3 秒，没撞上东西也要停下 */
    private static final int CHARGE_MAX_TICKS = 60;
    /** 滚动近似半径（格）：椰壳约 0.9 宽，取半 */
    private static final double ROLL_RADIUS = 0.42;
    /** 滚动追击 / 逃跑的水平速度 */
    private static final double CHARGE_SPEED = 0.26;
    private static final double FLEE_SPEED = 0.20;
    /** 连续几刻几乎没有位移 = 被方块挡住，冲锋结束 */
    private static final double STUCK_MOVE_THRESHOLD = 0.05;
    private static final int STUCK_TICKS = 3;
    /** 冲锋阶段 */
    private static final int PHASE_NONE = 0;
    private static final int PHASE_WINDUP = 1;
    private static final int PHASE_CHARGE = 2;
    private static final int PHASE_STOP = 3;

    private static final EntityDataAccessor<Boolean> RETRACTED =
            SynchedEntityData.defineId(CoconutSlimeEntity.class, EntityDataSerializers.BOOLEAN);

    private long lastDamagedGameTime = Long.MIN_VALUE / 2;
    /** 客户端：恢复动画剩余 tick，>0 时优先播 RECOVER */
    private int recoveryAnimationTicks;
    /** 客户端：上一客户端 tick 的缩壳标记，用来捕捉出壳瞬间 */
    private boolean wasRetractedClient;
    /** 客户端滚转角（度数），由实际位移换算，渲染帧间插值 */
    private float rollAngle;
    private float previousRollAngle;
    /** 服务端冲锋状态机：见 {@link CoconutRollGoal} */
    private int chargePhase;
    private int chargeTimer;
    private double chargeDirX;
    private double chargeDirZ;
    private double lastChargeX;
    private double lastChargeZ;
    /** 冲锋中连续"几乎没挪动"的刻数，用来判断是不是撞上墙了 */
    private int chargeStuckTicks;
    /** 本次冲锋是否已经结算过伤害（保证一次冲锋只打一次） */
    private boolean chargeDamageDealt;

    public CoconutSlimeEntity(EntityType<? extends CoconutSlimeEntity> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            double damage = switch (level.getDifficulty()) {
                case HARD -> 4.0;
                case NORMAL -> 3.0;
                default -> 2.0;
            };
            AttributeInstance attack = getAttribute(Attributes.ATTACK_DAMAGE);
            if (attack != null) {
                attack.setBaseValue(damage);
            }
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return net.minecraft.world.entity.Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.ARMOR, 15.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 16.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RETRACTED, false);
    }

    public boolean isRetracted() {
        return entityData.get(RETRACTED);
    }

    private void setRetracted(boolean value) {
        entityData.set(RETRACTED, value);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Retracted", isRetracted());
        tag.putLong("LastDamaged", lastDamagedGameTime);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Retracted")) {
            setRetracted(tag.getBoolean("Retracted"));
        }
        if (tag.contains("LastDamaged")) {
            lastDamagedGameTime = tag.getLong("LastDamaged");
        }
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new CoconutRollGoal());
        // 中立：被打后反击
        targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    /** 创造模式玩家不参与仇恨：永远不会被当成反击 / 冲锋目标 */
    @Override
    public void setTarget(net.minecraft.world.entity.LivingEntity target) {
        if (target instanceof net.minecraft.world.entity.player.Player player && player.isCreative()) {
            target = null;
        }
        super.setTarget(target);
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !level().isClientSide) {
            lastDamagedGameTime = level().getGameTime();
            setRetracted(true);
        }
        return hurt;
    }

    /** 缩壳判定：水中、有目标（蓄力 / 冲锋 / 逃跑）、或刚受伤 5 秒内都保持缩壳，否则出壳 */
    @Override
    protected void customServerAiStep() {
        LivingEntity threat = getTarget();
        boolean fleeing = isBelowHalfHealth() && nearestThreat() != null;
        boolean retract = isInWater()
                || threat != null
                || fleeing
                || level().getGameTime() - lastDamagedGameTime < RETRACT_CALM_TICKS;
        if (!retract) {
            chargePhase = PHASE_NONE;
        }
        setRetracted(retract);
        setSleeping(false);
        super.customServerAiStep();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            tickClientAnimations();
            // 缩壳滚动时：滚转角跟着真实位移走，撞墙停住时模型也停转
            if (isRetracted()) {
                double travelledX = getX() - xOld;
                double travelledZ = getZ() - zOld;
                double travelled = Math.sqrt(travelledX * travelledX + travelledZ * travelledZ);
                if (travelled > 1.0E-4) {
                    rollAngle += Mth.RAD_TO_DEG * (float) (travelled / ROLL_RADIUS);
                    if (rollAngle > 36000.0F) {
                        rollAngle -= 36000.0F;
                        previousRollAngle -= 36000.0F;
                    }
                }
            }
        } else if (isRetracted()) {
            // 缩壳时不会淹死，并且像软木塞一样漂上水面
            setAirSupply(300);
            if (wasEyeInWater) {
                setDeltaMovement(getDeltaMovement().x, 0.05, getDeltaMovement().z);
            }
        }
    }

    private void tickClientAnimations() {
        previousRollAngle = rollAngle;
        boolean retracted = isRetracted();
        if (retracted != wasRetractedClient) {
            resetMainAnimation();
            if (wasRetractedClient) {
                recoveryAnimationTicks = RECOVER_ANIM_TICKS;
            }
            wasRetractedClient = retracted;
        }
        if (recoveryAnimationTicks > 0) {
            recoveryAnimationTicks--;
        }
    }

    public boolean isBelowHalfHealth() {
        return getHealth() <= getMaxHealth() * 0.5F;
    }

    private LivingEntity nearestThreat() {
        LivingEntity target = getTarget();
        if (target != null && target.isAlive()) {
            return target;
        }
        return level().getNearestPlayer(this, 12.0);
    }

    /** 供渲染取插值后的滚转角（度数） */
    public float getRollAngle(float partialTick) {
        return Mth.lerp(partialTick, previousRollAngle, rollAngle);
    }

    /**
     * 滚动行为：
     * - 有仇恨目标：缩壳蓄力（站着一动不动，先把壳缩好）→ 锁定方向滚动冲锋
     *   → 撞到任何东西（生物或方块）立刻停下，一次冲锋只结算一次伤害，硬直后再蓄下一发；
     * - 血量低于一半：缩壳反向滚走（逃跑，不打人）；
     * - 创造模式玩家不会成为目标（见 setTarget），所以永远不会被冲撞。
     */
    private final class CoconutRollGoal extends Goal {
        CoconutRollGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return isRetracted() && (attackTarget() != null || isBelowHalfHealth());
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            if (chargePhase == PHASE_NONE) {
                beginWindup();
            }
        }

        @Override
        public void stop() {
            chargePhase = PHASE_NONE;
            chargeTimer = 0;
        }

        @Override
        public void tick() {
            if (isBelowHalfHealth()) {
                // 逃跑：只管滚走，不进入冲锋状态机
                rollAwayFromNearestThreat();
                return;
            }
            LivingEntity threat = attackTarget();
            if (threat == null) {
                chargePhase = PHASE_NONE;
                return;
            }
            switch (chargePhase) {
                default -> beginWindup();
                case PHASE_WINDUP -> {
                    standStill();
                    getLookControl().setLookAt(threat, 30.0F, 30.0F);
                    if (--chargeTimer <= 0) {
                        launchCharge(threat);
                    }
                }
                case PHASE_CHARGE -> stepCharge(threat);
                case PHASE_STOP -> {
                    standStill();
                    if (--chargeTimer <= 0) {
                        beginWindup();
                    }
                }
            }
        }

        /** 冲锋目标：必须是还活着的仇恨目标（创造玩家早在 setTarget 就被排除了） */
        private LivingEntity attackTarget() {
            LivingEntity target = getTarget();
            return target != null && target.isAlive() ? target : null;
        }

        /** 第一步：原地缩壳，等缩壳动画播完（这段时间完全不滚） */
        private void beginWindup() {
            chargePhase = PHASE_WINDUP;
            chargeTimer = WINDUP_TICKS;
            chargeDamageDealt = false;
            standStill();
        }

        private void standStill() {
            setDeltaMovement(0.0, getDeltaMovement().y, 0.0);
            getNavigation().stop();
        }

        /** 第二步：锁定朝目标的方向开始滚动冲锋 */
        private void launchCharge(LivingEntity threat) {
            double dx = threat.getX() - getX();
            double dz = threat.getZ() - getZ();
            double horiz = Math.max(Math.sqrt(dx * dx + dz * dz), 1.0E-3);
            chargeDirX = dx / horiz;
            chargeDirZ = dz / horiz;
            chargePhase = PHASE_CHARGE;
            chargeTimer = CHARGE_MAX_TICKS;
            chargeDamageDealt = false;
            lastChargeX = getX();
            lastChargeZ = getZ();
            faceDirection();
        }

        /** 冲锋中的一刻：推进 + 判定撞到什么 */
        private void stepCharge(LivingEntity threat) {
            // 只做很小的方向修正，主体仍是"锁方向冲"，否则目标一偏就会一直贴着走
            double dx = threat.getX() - getX();
            double dz = threat.getZ() - getZ();
            double horiz = Math.max(Math.sqrt(dx * dx + dz * dz), 1.0E-3);
            chargeDirX = chargeDirX * 0.85 + (dx / horiz) * 0.15;
            chargeDirZ = chargeDirZ * 0.85 + (dz / horiz) * 0.15;
            double len = Math.max(Math.sqrt(chargeDirX * chargeDirX + chargeDirZ * chargeDirZ), 1.0E-3);
            chargeDirX /= len;
            chargeDirZ /= len;

            double speed = isInWater() ? CHARGE_SPEED * 0.7 : CHARGE_SPEED;
            setDeltaMovement(chargeDirX * speed, getDeltaMovement().y, chargeDirZ * speed);
            faceDirection();

            Entity hit = findRamTarget();
            if (hit != null) {
                impact(hit);
                return;
            }
            // 连续几刻几乎没有位移 = 被方块挡住，冲这一发就到头了
            double moved = Math.hypot(getX() - lastChargeX, getZ() - lastChargeZ);
            lastChargeX = getX();
            lastChargeZ = getZ();
            if (moved < STUCK_MOVE_THRESHOLD) {
                chargeStuckTicks++;
            } else {
                chargeStuckTicks = 0;
            }
            if (chargeStuckTicks >= STUCK_TICKS || --chargeTimer <= 0) {
                impact(null);
            }
        }

        /** 撞上来的活物（碰到就算，能不能打另说） */
        private Entity findRamTarget() {
            for (Entity entity : level().getEntities(CoconutSlimeEntity.this,
                    getBoundingBox().inflate(0.15, 0.0, 0.15),
                    candidate -> candidate instanceof LivingEntity
                            && candidate.isAlive()
                            && candidate != CoconutSlimeEntity.this)) {
                return entity;
            }
            return null;
        }

        /** 第三步：撞到东西（或冲到头）立刻停下，硬直一会儿再重新蓄力 */
        private void impact(Entity hit) {
            if (!chargeDamageDealt && hit instanceof LivingEntity living && canRamDamage(living)) {
                chargeDamageDealt = true;
                doHurtTarget(living);
            }
            chargePhase = PHASE_STOP;
            chargeTimer = STOP_TICKS;
            standStill();
        }

        /** 谁能被撞到造成伤害：生存/冒险玩家、仇恨目标、敌对生物；创造玩家一律不打 */
        private boolean canRamDamage(LivingEntity hit) {
            if (hit instanceof net.minecraft.world.entity.player.Player player) {
                return !player.isCreative() && !player.isSpectator();
            }
            return hit == getTarget() || hit instanceof net.minecraft.world.entity.monster.Monster;
        }

        private void faceDirection() {
            float yaw = (float) (Mth.atan2(-chargeDirX, chargeDirZ) * Mth.RAD_TO_DEG);
            setYRot(yaw);
            yRotO = yaw;
        }

        /** 低血量逃跑：朝威胁的反向滚，不造成伤害 */
        private void rollAwayFromNearestThreat() {
            LivingEntity threat = nearestThreat();
            if (threat == null) {
                return;
            }
            double dx = getX() - threat.getX();
            double dz = getZ() - threat.getZ();
            double horiz = Math.sqrt(dx * dx + dz * dz);
            if (horiz < 1.0E-3) {
                return;
            }
            chargeDirX = dx / horiz;
            chargeDirZ = dz / horiz;
            double speed = isInWater() ? FLEE_SPEED * 0.7 : FLEE_SPEED;
            setDeltaMovement(chargeDirX * speed, getDeltaMovement().y, chargeDirZ * speed);
            faceDirection();
        }
    }

    @Override
    protected boolean defaultTamed() {
        return false;
    }

    /** 椰子史莱姆不可繁殖 */
    @Override
    public net.minecraft.world.entity.AgeableMob getBreedOffspring(
            net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.AgeableMob otherParent) {
        return null;
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return ModLoot.COCONUT_SLIME;
    }

    @Override
    protected RawAnimation idleAnimation() {
        return IDLE;
    }

    /** 椰子史莱姆不跳跃，跳跃 / 落地通道一律回退到待机 */
    @Override
    protected RawAnimation jumpAnimation() {
        return IDLE;
    }

    @Override
    protected RawAnimation landAnimation() {
        return IDLE;
    }

    /** 缩壳状态复用基类的"蜷缩"通道：动画停在最后一帧 */
    @Override
    protected RawAnimation sleepAnimation() {
        return RETRACT;
    }

    @Override
    protected boolean isCurledUp() {
        return isRetracted();
    }

    @Override
    protected boolean canMove() {
        return !isRetracted() && !isSleeping();
    }

    /** 出壳时先播 2 秒恢复动画 */
    @Override
    protected RawAnimation specialAnimation() {
        return recoveryAnimationTicks > 0 ? RECOVER : null;
    }
}
