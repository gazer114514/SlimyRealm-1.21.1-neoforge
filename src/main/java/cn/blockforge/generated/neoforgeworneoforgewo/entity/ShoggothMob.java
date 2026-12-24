package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

abstract class ShoggothMob extends Monster implements GeoEntity {
    private static final EntityDataAccessor<Integer> MOTION = SynchedEntityData.defineId(ShoggothMob.class, EntityDataSerializers.INT);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    protected int motionTicks;

    protected ShoggothMob(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override protected void registerGoals() {
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 5, true, false, null));
    }

    protected void trackTarget() {
        if (getTarget() == null) return;
        double dx = getTarget().getX() - getX(), dz = getTarget().getZ() - getZ();
        float yaw = (float)(Math.atan2(dz, dx) * 180 / Math.PI) - 90;
        setYRot(yaw);
        setYHeadRot(yaw);
        yBodyRot = yaw;
    }

    protected abstract String modelId();
    protected abstract RawAnimation animation(int motion);
    protected int difficultyAttack() { return 4; }
    protected static RawAnimation loop(String name) { return RawAnimation.begin().thenLoop(name); }
    protected static RawAnimation hold(String name) { return RawAnimation.begin().thenPlayAndHold(name); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MOTION, 0);
    }
    protected final int motion() { return entityData.get(MOTION); }
    protected final void motion(int id, int ticks) { entityData.set(MOTION, id); motionTicks = ticks; }

    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (MOTION.equals(key)) onMotionChanged();
    }

    protected void onMotionChanged() {}

    private static final ResourceKey<net.minecraft.world.damagesource.DamageType> ATTACK_TYPE =
            ResourceKey.create(Registries.DAMAGE_TYPE, GeneratedMod.loc("shoggoth_attack"));

    protected final int attackDamage() {
        return difficultyAttack() + switch (level().getDifficulty()) {
            case HARD -> 2;
            case NORMAL -> 1;
            default -> 0;
        };
    }

    static net.minecraft.world.damagesource.DamageSource damageSource(Entity hitSource, Entity attacker) {
        return hitSource.damageSources().source(ATTACK_TYPE, hitSource, attacker);
    }

    @Override public boolean doHurtTarget(Entity target) {
        return !SmallShoggothEntity.isShoggoth(target) && target.hurt(damageSource(this, this), attackDamage());
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 2, state -> state.setAndContinue(animation(motion()))));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override protected ResourceKey<LootTable> getDefaultLootTable() {
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "entities/" + modelId()));
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Motion", motion());
        tag.putInt("MotionTicks", motionTicks);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Motion")) motion(tag.getInt("Motion"), tag.getInt("MotionTicks"));
    }
}
