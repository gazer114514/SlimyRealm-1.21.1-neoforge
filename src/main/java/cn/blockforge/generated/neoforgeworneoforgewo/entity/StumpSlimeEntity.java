package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import software.bernie.geckolib.animation.RawAnimation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;

public class StumpSlimeEntity extends ForestSlimeBaseEntity {
    private static final EntityDataAccessor<Boolean> BIRCH = SynchedEntityData.defineId(StumpSlimeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> RETRACTED = SynchedEntityData.defineId(StumpSlimeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.stump_slime.idle");
    private static final RawAnimation CRAWL = RawAnimation.begin().thenLoop("animation.stump_slime.crawl");
    private static final RawAnimation JUMP = CRAWL;
    private static final RawAnimation LAND = CRAWL;
    private static final RawAnimation RETRACT = RawAnimation.begin().thenPlayAndHold("animation.stump_slime.retract");
    private static final RawAnimation RECOVER = RawAnimation.begin().thenPlay("animation.stump_slime.recover");
    /** 受击后需保持 30 秒（600 tick）不受伤、且是白天，才从壳里出来 */
    private static final long RETRACT_RELEASE_TICKS = 600L;
    /** animation.stump_slime.recover 长 1.6 秒 ≈ 32 tick，动画只在客户端播，所以计时也放在客户端 */
    private static final int RECOVER_ANIM_TICKS = 32;
    private long lastDamagedGameTime = Long.MIN_VALUE / 2;
    /** 客户端：恢复动画剩余 tick，>0 时优先播 RECOVER */
    private int recoveryAnimationTicks;
    /** 客户端：上一客户端 tick 的缩壳标记，用来捕捉"进壳/出壳"两个瞬间 */
    private boolean wasRetractedClient;

    public StumpSlimeEntity(EntityType<? extends StumpSlimeEntity> type, Level level) {
        super(type, level);
        if (!level.isClientSide) setBirch(level.getRandom().nextBoolean());
    }
    public static AttributeSupplier.Builder createAttributes() {
        return net.minecraft.world.entity.Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.ARMOR, 10.0).add(Attributes.MOVEMENT_SPEED, 0.12)
                .add(Attributes.ATTACK_DAMAGE, 0.0).add(Attributes.FOLLOW_RANGE, 12.0);
    }
    public boolean isBirch() { return entityData.get(BIRCH); }
    public void setBirch(boolean value) { entityData.set(BIRCH, value); }
    public boolean isRetracted() { return entityData.get(RETRACTED); }
    private void setRetracted(boolean value) { entityData.set(RETRACTED, value); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder); builder.define(BIRCH, false); builder.define(RETRACTED, false);
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag); tag.putBoolean("Birch", isBirch()); tag.putBoolean("Retracted", isRetracted()); tag.putLong("LastDamaged", lastDamagedGameTime);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag); if (tag.contains("Birch")) setBirch(tag.getBoolean("Birch")); if (tag.contains("Retracted")) setRetracted(tag.getBoolean("Retracted")); if (tag.contains("LastDamaged")) lastDamagedGameTime = tag.getLong("LastDamaged");
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new BreedGoal(this, 1.0, StumpSlimeEntity.class));
        goalSelector.addGoal(2, new RandomStrollGoal(this, 0.65));
        targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }
    @Override public void tick() {
        super.tick();
        if (!level().isClientSide) {
            boolean shouldRetract = level().isNight()
                    || level().getGameTime() - lastDamagedGameTime < RETRACT_RELEASE_TICKS;
            if (shouldRetract && !isRetracted()) { setRetracted(true); }
            if (isRetracted() && level().isDay()
                    && level().getGameTime() - lastDamagedGameTime >= RETRACT_RELEASE_TICKS) {
                setRetracted(false);
            }
            if (isRetracted()) {
                // 缩在壳里：不走路、不被推开，也不会继续滑动
                setDeltaMovement(0, getDeltaMovement().y, 0);
                getNavigation().stop();
                setXRot(0F);
            }
        } else {
            tickClientAnimations();
        }
    }

    /**
     * 缩壳／恢复都是客户端播的一次性动作，计时必须放在客户端：
     * 服务端只同步 RETRACTED 这个标记，恢复动画的 32 tick 倒计时在本地按状态翻转起算。
     */
    private void tickClientAnimations() {
        boolean retracted = isRetracted();
        if (retracted != this.wasRetractedClient) {
            // 状态一翻转就从第 0 帧重新播，避免沿用上一个动作的时间轴
            resetMainAnimation();
            if (this.wasRetractedClient) {
                this.recoveryAnimationTicks = RECOVER_ANIM_TICKS;
            }
            this.wasRetractedClient = retracted;
        }
        if (this.recoveryAnimationTicks > 0) {
            this.recoveryAnimationTicks--;
        }
    }
    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !level().isClientSide) {
            lastDamagedGameTime = level().getGameTime();
            setRetracted(true);
        }
        return hurt;
    }
    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() instanceof AxeItem) {
            if (!level().isClientSide) {
                ForestSlimeEntity forest = ModEntities.FOREST_SLIME.get().create(level());
                if (forest != null) {
                    // 用斧头劈开树桩：一边掉落 3 个木棍，一边变回森林史莱姆（驯服状态一并带走）
                    spawnAtLocation(new ItemStack(Items.STICK, 3));
                    level().playSound(null, getX(), getY(), getZ(),
                            SoundEvents.AXE_STRIP, SoundSource.NEUTRAL, 1.0F,
                            1.0F / (getRandom().nextFloat() * 0.4F + 0.8F));
                    forest.moveTo(getX(), getY(), getZ(), getYRot(), getXRot());
                    forest.setTamed(isTamed());
                    level().addFreshEntity(forest);
                    discard();
                    if (!player.getAbilities().instabuild) {
                        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                        stack.hurtAndBreak(1, player, slot);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }
    @Override protected boolean defaultTamed() { return false; }
    /** 繁殖后代是森林史莱姆幼崽（幼崽默认就是驯服状态，见 ForestSlimeBabyEntity#defaultTamed） */
    @Override public AgeableMob getBreedOffspring(net.minecraft.server.level.ServerLevel level, AgeableMob otherParent) {
        return ModEntities.FOREST_SLIME_BABY.get().create(level);
    }
    @Override protected ResourceKey<LootTable> getDefaultLootTable() { return ModLoot.STUMP_SLIME; }
    @Override protected RawAnimation idleAnimation() { return IDLE; }
    @Override protected RawAnimation moveAnimation() { return CRAWL; }
    @Override protected RawAnimation jumpAnimation() { return JUMP; }
    @Override protected RawAnimation landAnimation() { return LAND; }
    /** 缩壳状态：受击或夜晚时缩壳，动画停在最后一帧（由 sleepAnimation 通道播放） */
    @Override protected RawAnimation sleepAnimation() { return RETRACT; }
    /** 树桩史莱姆看自己的缩壳标记，不看森林系的睡觉标记 */
    @Override protected boolean isCurledUp() { return isRetracted(); }
    @Override protected boolean canMove() { return !isRetracted() && !isSleeping(); }
    /** 出壳时先播 1.6 秒恢复动画，从缩壳最后一帧平滑回到正常姿态 */
    @Override protected RawAnimation specialAnimation() { return recoveryAnimationTicks > 0 ? RECOVER : null; }
    public RawAnimation recoveryAnimation() { return RECOVER; }
}
