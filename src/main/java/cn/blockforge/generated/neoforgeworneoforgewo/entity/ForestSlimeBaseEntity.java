package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.items.SlimeBucketItem;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * 森林史莱姆系共用的行为骨架：
 * - GeckoLib 动画控制器：待机 / 跳跃 / 落地 / 睡觉
 * - 驯服状态（驯服后为友好生物，不反击）
 * - 夜晚睡觉、受击打断、30 秒无伤害后重新入睡
 */
public abstract class ForestSlimeBaseEntity extends Animal implements GeoEntity {
    private static final EntityDataAccessor<Boolean> DATA_TAMED =
            SynchedEntityData.defineId(ForestSlimeBaseEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SLEEPING =
            SynchedEntityData.defineId(ForestSlimeBaseEntity.class, EntityDataSerializers.BOOLEAN);
    /**
     * 服务端发起跳跃时立即同步，确保客户端从蓄力首帧开始播放，
     * 而不是等 onGround 在下一 tick 变为 false 后才发现实体已经离地。
     */
    private static final EntityDataAccessor<Boolean> DATA_JUMP_ANIMATING =
            SynchedEntityData.defineId(ForestSlimeBaseEntity.class, EntityDataSerializers.BOOLEAN);

    /** 受击后需保持 30 秒（600 tick）不受伤才重新睡觉 */
    private static final long SLEEP_REARM_TICKS = 600L;
    /** 落地动画时长 0.64s ≈ 13 tick */
    private static final int LAND_ANIM_TICKS = 13;
    /**
     * 物理状态会先于画面插值到达地面；延后一整个实体 tick 再播落地，
     * 保证渲染中的碰撞箱已经真正接触地面。
     */
    private static final int LAND_CONFIRM_TICKS = 1;
    /**
     * 画面位置追赶地面的时间上限；超时就不再干等，
     * 免得特殊地形（贴墙、站在别的实体上）把落地动画整个吞掉。
     */
    private static final int LAND_SETTLE_TIMEOUT_TICKS = 6;
    /** 判断"碰撞箱已压在方块上"时向下试探的距离（格）。 */
    private static final double GROUND_TOUCH_PROBE = 1.0E-2;
    /** 试探盒水平内缩，避免贴着墙面下落时被误判成已落地。 */
    private static final double GROUND_TOUCH_INSET = 1.0E-3;

    /** 可繁殖食物：苹果、胡萝卜、马铃薯、西瓜、饼干 */
    private static final Ingredient BREEDING_FOOD = Ingredient.of(
            Items.APPLE, Items.CARROT, Items.POTATO, Items.MELON, Items.MELON_SLICE, Items.COOKIE);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private AnimationController<ForestSlimeBaseEntity> mainController;

    private long lastHurtGameTime = Long.MIN_VALUE / 2;
    /** 动画状态机中的空中标记，不能只依赖一帧的 onGround。 */
    private boolean airborne;
    /** 首次物理接地后等待画面位置追上的 tick 数。 */
    private int landingConfirmTicks;
    /** 从物理接地开始累计的 tick 数，用于画面追地的超时兜底。 */
    private int groundedTicks;
    /** 按实体 tick 计数，避免渲染帧率影响落地动画时长。 */
    private int landTicks;

    protected ForestSlimeBaseEntity(EntityType<? extends ForestSlimeBaseEntity> type, Level level) {
        super(type, level);
    }

    /** 驯服状态默认值：成体为 false（野生中立），幼崽为 true */
    protected abstract boolean defaultTamed();

    protected abstract RawAnimation idleAnimation();

    protected abstract RawAnimation jumpAnimation();

    protected abstract RawAnimation landAnimation();

    protected abstract RawAnimation sleepAnimation();

    /** 跳跃动作里从蓄力首帧到真正离地之间要等待的实体 tick 数。 */
    protected int jumpAnticipationTicks() {
        return 0;
    }

    /**
     * 是否要等"画面里的碰撞箱真正压在方块上"才算落地。
     * 客户端的模型位置靠插值追赶物理，跳跃弧度大的生物应该打开，
     * 这样落地动画不会在模型还悬空时就开始压扁。
     */
    protected boolean waitForRenderedLanding() {
        return false;
    }

    /** 动画之间的过渡时长；需要逐帧对齐物理动作的生物可以覆盖为 0。 */
    protected int animationTransitionTicks() {
        return 6;
    }

    /** 地面移动时使用的动画；没有专门移动动画的生物沿用待机动画。 */
    protected RawAnimation moveAnimation() {
        return idleAnimation();
    }

    /** 落地动画持续的实体 tick 数；子类按自己动画实际时长覆盖。 */
    protected int landAnimationTicks() {
        return LAND_ANIM_TICKS;
    }

    /** 子类可在收缩、恢复等特殊状态下阻止移动。 */
    protected boolean canMove() {
        return !isSleeping();
    }

    /**
     * 是否处于"收进外壳／睡下"这类收纳姿态：处于该状态时播放 sleepAnimation 并保持最后一帧。
     * 森林史莱姆用睡觉标记；树桩史莱姆用自己的缩壳标记（受击或夜晚都会缩壳）。
     */
    protected boolean isCurledUp() {
        return isSleeping();
    }

    /** 子类可用这个钩子播放一次性特殊动作，例如树桩史莱姆恢复。 */
    protected RawAnimation specialAnimation() {
        return null;
    }

    protected final void resetMainAnimation() {
        if (this.mainController != null) {
            this.mainController.forceAnimationReset();
        }
    }

    // ---------- 驯服 ----------

    public boolean isTamed() {
        return this.entityData.get(DATA_TAMED);
    }

    public void setTamed(boolean tamed) {
        this.entityData.set(DATA_TAMED, tamed);
    }

    // ---------- 睡眠 ----------

    public boolean isSleeping() {
        return this.entityData.get(DATA_SLEEPING);
    }

    public void setSleeping(boolean sleeping) {
        this.entityData.set(DATA_SLEEPING, sleeping);
    }

    /** 由跳跃 Goal 在蓄力首帧调用，客户端会同步进入跳跃动画。 */
    public void beginJumpAnimation() {
        this.entityData.set(DATA_JUMP_ANIMATING, true);
        this.landTicks = 0;
        resetMainAnimation();
    }

    /** 跳跃在离地前被打断时清理动画状态。 */
    public void cancelJumpAnimation() {
        this.entityData.set(DATA_JUMP_ANIMATING, false);
        resetMainAnimation();
    }

    public int getJumpAnticipationTicks() {
        return jumpAnticipationTicks();
    }

    private boolean isJumpAnimating() {
        return this.entityData.get(DATA_JUMP_ANIMATING);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TAMED, defaultTamed());
        builder.define(DATA_SLEEPING, false);
        builder.define(DATA_JUMP_ANIMATING, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Tamed", isTamed());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Tamed")) {
            setTamed(tag.getBoolean("Tamed"));
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide) {
            this.lastHurtGameTime = this.level().getGameTime();
            setSleeping(false);
        }
        return hurt;
    }

    @Override
    public void tick() {
        super.tick();

        // 只在实体 tick 中推进动画状态，避免渲染帧率让落地动画提前结束。
        if (this.landTicks > 0) {
            this.landTicks--;
        }

        if (!this.onGround()) {
            this.airborne = true;
            this.groundedTicks = 0;
            this.landingConfirmTicks = LAND_CONFIRM_TICKS;
        } else if (this.airborne) {
            this.groundedTicks++;
            if (!hasReachedGround()) {
                // 物理已接地但画面模型还悬空：继续保留跳跃姿态，确认窗口重新计满。
                this.landingConfirmTicks = LAND_CONFIRM_TICKS;
            } else if (this.landingConfirmTicks > 0) {
                // 真正落地后的第一个 tick 仍不动画，让模型在地面上停稳。
                this.landingConfirmTicks--;
            } else {
                this.airborne = false;
                this.landTicks = landAnimationTicks();
                if (!this.level().isClientSide) {
                    this.entityData.set(DATA_JUMP_ANIMATING, false);
                }
                // 缩壳／睡觉时不要重置时间轴，否则落地会把"保持最后一帧"的动作从头重播
                if (this.mainController != null && !isCurledUp() && specialAnimation() == null) {
                    this.mainController.forceAnimationReset();
                }
            }
        }
    }

    /**
     * "真正落地"的判定：物理接地位为 true，并且（对需要的生物）渲染坐标下的
     * 碰撞箱确实已经压在方块／实体上，而不是只信任可能早到一截的网络标志。
     */
    private boolean hasReachedGround() {
        if (!this.onGround()) {
            return false;
        }
        if (!waitForRenderedLanding()) {
            return true;
        }
        return this.groundedTicks >= LAND_SETTLE_TIMEOUT_TICKS || isCollisionBoxOnFloor();
    }

    /** 只探碰撞箱底面下方薄薄一层，避免贴墙下落时被侧面的方块误判为已落地。 */
    private boolean isCollisionBoxOnFloor() {
        AABB box = this.getBoundingBox().deflate(GROUND_TOUCH_INSET, 0.0, GROUND_TOUCH_INSET);
        AABB probe = new AABB(box.minX, box.minY - GROUND_TOUCH_PROBE, box.minZ, box.maxX, box.minY, box.maxZ);
        return !this.level().noCollision(this, probe);
    }

    @Override
    protected void customServerAiStep() {
        boolean canSleep = this.level().isNight()
                && this.onGround()
                && !this.airborne
                && this.level().getGameTime() - this.lastHurtGameTime >= SLEEP_REARM_TICKS;
        setSleeping(canSleep);
        super.customServerAiStep();
    }

    /** 由跳跃 Goal 在设置起跳速度后调用；普通史莱姆无需额外操作。 */
    protected void onHopLaunched(LivingEntity target) {
    }

    /** 供跳跃 Goal 调用的近战攻击 */
    public void attemptAttack() {
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            this.doHurtTarget(target);
        }
    }

    // ---------- 桶交互 ----------

    /**
     * 原版空桶必须由实体这一侧处理，因为玩家手里此时不是自定义物品。
     * 子类的特殊转化交互在不匹配时都会回到这里。
     */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult bucketResult = SlimeBucketItem.tryCapture(player.getItemInHand(hand), player, this, hand);
        if (bucketResult.consumesAction()) {
            return bucketResult;
        }
        return super.mobInteract(player, hand);
    }

    // ---------- 繁殖 ----------

    @Override
    public boolean isFood(ItemStack stack) {
        return breedingFood().test(stack);
    }

    /** 可繁殖食物清单；子类可覆盖（沼泽史莱姆的食性更杂）。 */
    protected Ingredient breedingFood() {
        return BREEDING_FOOD;
    }

    // ---------- 动画 ----------

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        this.mainController = new AnimationController<>(this, "main", animationTransitionTicks(), this::poseMain);
        controllers.add(this.mainController);
    }

    private PlayState poseMain(AnimationState<ForestSlimeBaseEntity> state) {
        RawAnimation special = specialAnimation();
        if (special != null) {
            state.setAnimation(special);
            return PlayState.CONTINUE;
        }
        if (isCurledUp()) {
            state.setAnimation(sleepAnimation());
            return PlayState.CONTINUE;
        }
        if (isJumpAnimating() || this.airborne) {
            state.setAnimation(jumpAnimation());
            return PlayState.CONTINUE;
        }
        if (this.landTicks > 0) {
            state.setAnimation(landAnimation());
            return PlayState.CONTINUE;
        }
        if ((state.isMoving() || getDeltaMovement().horizontalDistanceSqr() > 1.0E-5) && canMove()) {
            state.setAnimation(moveAnimation());
            return PlayState.CONTINUE;
        }
        state.setAnimation(idleAnimation());
        return PlayState.CONTINUE;
    }
}
