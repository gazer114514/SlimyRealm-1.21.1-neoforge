package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.items.SlimeBucketItem;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class AppleSlimeEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(AppleSlimeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FLYING = SynchedEntityData.defineId(AppleSlimeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.grassland_slime.idle");
    private static final RawAnimation FLY = RawAnimation.begin().thenLoop("animation.apple_slime.fly");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private BlockPos anchor;
    private BlockPos destination;
    private BlockPos previousAnchor;
    private int flightTicks, startledTicks, idleTicks;
    private int fruitTicks = 12000;

    public AppleSlimeEntity(EntityType<? extends AppleSlimeEntity> type, Level level) { super(type, level); }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.ARMOR, 2);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(COLOR, 0).define(FLYING, false);
    }
    public int color() { return entityData.get(COLOR); }
    public static boolean hasTree(BlockGetter level, BlockPos pos) {
        var block = level.getBlockState(pos);
        return block.is(BlockTags.LOGS) || block.is(BlockTags.LEAVES);
    }
    private static BlockPos findAbove(BlockGetter level, BlockPos start, int height) {
        if (!level.getBlockState(start).isAir() || !level.getFluidState(start).isEmpty()) return null;
        for (int y = 1; y <= height; y++) {
            BlockPos pos = start.above(y);
            if (hasTree(level, pos)) return pos;
            if (!level.getBlockState(pos).isAir() || !level.getFluidState(pos).isEmpty()) return null;
        }
        return null;
    }
    public static boolean canSpawn(EntityType<AppleSlimeEntity> type, ServerLevelAccessor level,
            MobSpawnType reason, BlockPos pos, net.minecraft.util.RandomSource random) {
        return findAbove(level, pos, 11) != null;
    }
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, SpawnGroupData group) {
        entityData.set(COLOR, random.nextInt(1000) == 0 ? 2 : random.nextInt(2));
        fruitTicks += random.nextInt(6001);
        anchor = findAbove(level, blockPosition(), 11);
        if (anchor != null) setPos(anchorPoint(anchor));
        return super.finalizeSpawn(level, difficulty, reason, group);
    }
    private Vec3 anchorPoint(BlockPos pos) { return new Vec3(pos.getX() + .5, pos.getY() - getBbHeight() - .01, pos.getZ() + .5); }
    private boolean validAnchor(BlockPos pos) {
        return pos != null && hasTree(level(), pos) && level().isEmptyBlock(pos.below())
                && !level().getBlockCollisions(this, getBoundingBox().move(anchorPoint(pos).subtract(position()))).iterator().hasNext();
    }
    public void onBucketRelease() {
        anchor = destination = previousAnchor = null;
        startledTicks = flightTicks = 0;
        idleTicks = 40;
        setNoGravity(false);
    }
    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (color() != 2 && stack.is(Items.GOLDEN_APPLE)) {
            if (!level().isClientSide) {
                stack.consume(1, player);
                entityData.set(COLOR, 2);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        InteractionResult result = SlimeBucketItem.tryCapture(stack, player, this, hand);
        return result == InteractionResult.PASS ? super.mobInteract(player, hand) : result;
    }
    @Override public boolean hurt(DamageSource source, float damage) {
        boolean hurt = super.hurt(source, damage);
        if (hurt && !level().isClientSide) startFlight(true);
        return hurt;
    }
    private void startFlight(boolean panic) {
        if (anchor != null) previousAnchor = anchor;
        anchor = destination = null;
        flightTicks = 140;
        startledTicks = panic ? 35 : 0;
        entityData.set(FLYING, true);
        setNoGravity(true);
    }
    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        if (--fruitTicks <= 0) {
            int roll = random.nextInt(100);
            int enchantedChance = color() == 2 ? 10 : 1;
            int goldenChance = color() == 2 ? 50 : 10;
            spawnAtLocation(roll < enchantedChance ? Items.ENCHANTED_GOLDEN_APPLE
                    : roll < enchantedChance + goldenChance ? Items.GOLDEN_APPLE : Items.APPLE);
            fruitTicks = 12000 + random.nextInt(6001);
        }
        if (validAnchor(anchor)) {
            setNoGravity(true);
            setDeltaMovement(Vec3.ZERO);
            setPos(anchorPoint(anchor));
            entityData.set(FLYING, false);
            return;
        }
        if (anchor != null) startFlight(true);
        if (flightTicks <= 0) {
            if (!onGround()) {
                // Flutter down at a fixed, gentle speed until the next ground contact.
                setNoGravity(true);
                setDeltaMovement(0, -0.08, 0);
                entityData.set(FLYING, true);
                idleTicks = 0;
            } else {
                setNoGravity(false);
                entityData.set(FLYING, false);
                if (++idleTicks >= 180) { idleTicks = 0; previousAnchor = null; startFlight(false); }
            }
            return;
        }
        flightTicks--;
        entityData.set(FLYING, true);
        setNoGravity(true);
        if (startledTicks > 0) startledTicks--;
        if (startledTicks == 0 && (!validAnchor(destination) || tickCount % 30 == 0)) {
            if (!validAnchor(destination)) destination = seekTree();
        }
        if (validAnchor(destination)) {
            Vec3 offset = anchorPoint(destination).subtract(position());
            if (offset.lengthSqr() < 0.08) {
                anchor = destination;
                destination = previousAnchor = null;
                setPos(anchorPoint(anchor));
                setDeltaMovement(Vec3.ZERO);
                entityData.set(FLYING, false);
            } else drift(offset.normalize().scale(0.20));
        } else if (horizontalCollision || tickCount % 10 == 0) {
            int clear = 0;
            while (clear < 5 && level().isEmptyBlock(blockPosition().below(clear + 1))) clear++;
            double y = clear == 5 ? -0.16 : clear < 2 ? 0.13 : (random.nextDouble() - .5) * .18;
            double angle = random.nextDouble() * Math.PI * 2;
            drift(new Vec3(Math.cos(angle) * .22, y, Math.sin(angle) * .22));
        } else drift(getDeltaMovement().add(0, 0.005, 0).scale(1.03));
    }
    private void drift(Vec3 v) {
        setDeltaMovement(v);
        if (v.horizontalDistanceSqr() > .0001) {
            setYRot((float) Math.toDegrees(Math.atan2(-v.x, v.z)));
            setYBodyRot(getYRot());
            setYHeadRot(getYRot());
        }
    }
    private BlockPos seekTree() {
        BlockPos at = blockPosition();
        BlockPos nearest = null;
        double distance = 64;
        for (BlockPos sample : BlockPos.betweenClosed(at.offset(-5, -3, -5), at.offset(5, 5, 5))) {
            double d = sample.distSqr(at);
            if (d < distance && !sample.equals(previousAnchor) && validAnchor(sample)) { nearest = sample.immutable(); distance = d; }
        }
        return nearest;
    }
    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
    @Override protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (color() == 2 || random.nextInt(100) == 0) spawnAtLocation(Items.ENCHANTED_GOLDEN_APPLE);
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("AppleColor", color());
        tag.putInt("FruitTicks", fruitTicks);
        if (anchor != null) tag.putLong("TreeAnchor", anchor.asLong());
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(COLOR, Math.clamp(tag.getInt("AppleColor"), 0, 2));
        if (tag.contains("FruitTicks")) fruitTicks = tag.getInt("FruitTicks");
        anchor = tag.contains("TreeAnchor") ? BlockPos.of(tag.getLong("TreeAnchor")) : null;
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "motion", 4, state -> state.setAndContinue(entityData.get(FLYING) ? FLY : IDLE)));
    }
}
