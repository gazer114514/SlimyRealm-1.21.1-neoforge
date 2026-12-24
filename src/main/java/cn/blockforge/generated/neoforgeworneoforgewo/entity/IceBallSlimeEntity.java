package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.*;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.*;

public final class IceBallSlimeEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(IceBallSlimeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SPIKED = SynchedEntityData.defineId(IceBallSlimeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int REST = 0, GROW = 1, ROLL = 2, JUMP = 3;
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.forest_slime_reset_idle");
    private static final RawAnimation SPIKES = RawAnimation.begin().thenPlayAndHold("animation.ice_ball_slime.grow_spikes");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Set<UUID> hit = new HashSet<>();
    private final Map<BlockPos,Integer> cracks = new HashMap<>();
    private int phaseTicks, cooldown, clearCracksAt;
    private Vec3 direction = Vec3.ZERO;
    private double speed;

    public IceBallSlimeEntity(EntityType<? extends IceBallSlimeEntity> type, Level level) { super(type, level); }
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.ARMOR, 12)
                .add(Attributes.ATTACK_DAMAGE, 7).add(Attributes.FOLLOW_RANGE, 24).add(Attributes.KNOCKBACK_RESISTANCE, .65);
    }
    public static boolean canSpawn(EntityType<IceBallSlimeEntity> type, ServerLevelAccessor level,
            MobSpawnType reason, BlockPos pos, net.minecraft.util.RandomSource random) {
        return level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL && level.getFluidState(pos).is(FluidTags.WATER)
                && level.getFluidState(pos.above()).is(FluidTags.WATER);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { super.defineSynchedData(builder); builder.define(PHASE, REST).define(SPIKED, false); }
    @Override protected void registerGoals() { targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false, null)); }
    public int phase() { return entityData.get(PHASE); }
    @Override protected int decreaseAirSupply(int air) { return air; }
    @Override public boolean checkSpawnObstruction(LevelReader level) { return level.isUnobstructed(this); }
    @Override public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return level.getFluidState(pos).is(FluidTags.WATER) ? 1F : super.getWalkTargetValue(pos, level);
    }
    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        if (!cracks.isEmpty() && tickCount >= clearCracksAt) clearCracks();
        if (cooldown > 0) cooldown--;
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            entityData.set(SPIKED, false);
            if (phase() != REST) finishRoll();
            return;
        }
        switch (phase()) {
            case REST -> {
                if (cooldown == 0 && (onGround() || isInWater()
                        || level().getFluidState(blockPosition().below()).is(FluidTags.WATER))
                        && distanceToSqr(target) <= 20 * 20) {
                    phaseTicks = entityData.get(SPIKED) ? 1 : 13;
                    entityData.set(SPIKED, true);
                    entityData.set(PHASE, GROW);
                }
            }
            case GROW -> {
                if (--phaseTicks <= 0) {
                    phaseTicks = 7;
                    setDeltaMovement(0, .60, 0);
                    entityData.set(PHASE, JUMP);
                }
            }
            case JUMP -> {
                if (--phaseTicks > 0) return;
                Vec3 offset = target.position().subtract(position());
                direction = new Vec3(offset.x, 0, offset.z).normalize();
                if (direction.lengthSqr() < .001) direction = Vec3.directionFromRotation(0, getYRot());
                setYRot((float) Math.toDegrees(Math.atan2(-direction.x, direction.z)));
                setYBodyRot(getYRot());
                phaseTicks = 32;
                speed = 1.47;
                hit.clear();
                entityData.set(PHASE, ROLL);
            }
            case ROLL -> {
                if (--phaseTicks <= 0 || speed < .34) { finishRoll(); return; }
                if (EventHooks.canEntityGrief(level(), this)) hitBlocks();
                if (speed < .34) { finishRoll(); return; }
                for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class,
                        getBoundingBox().expandTowards(direction.scale(speed)).inflate(.12),
                        v -> v != this && v.isAlive() && !isAlliedTo(v) && !hit.contains(v.getUUID()) && hasLineOfSight(v))) {
                    Vec3 center = victim.getBoundingBox().getCenter();
                    Vec3 body = getBoundingBox().getCenter();
                    Vec3 sweep = direction.scale(speed);
                    double t = Math.clamp(center.subtract(body).dot(sweep) / sweep.lengthSqr(), 0, 1);
                    if (!getBoundingBox().move(sweep.scale(t)).inflate(.15).intersects(victim.getBoundingBox())) continue;
                    hit.add(victim.getUUID());
                    float damage = switch (level().getDifficulty()) { case HARD -> 8; case NORMAL -> 7; default -> 6; };
                    if (victim.hurt(damageSources().mobAttack(this), damage)) victim.knockback(1.15, -direction.x, -direction.z);
                }
            }
            default -> finishRoll();
        }
    }

    private void hitBlocks() {
        AABB body = getBoundingBox().deflate(.03);
        boolean impact = false;
        double budget = speed * 1.8;
        Set<BlockPos> processed = new HashSet<>();
        for (double step = .34; step <= speed + .34 && budget > 0; step += .34) {
            AABB probe = body.move(direction.scale(step));
            var min = BlockPos.containing(probe.minX, probe.minY, probe.minZ);
            var max = BlockPos.containing(probe.maxX, probe.maxY, probe.maxZ);
            double hardest = 0;
            boolean solid = false;
            for (BlockPos cursor : BlockPos.betweenClosed(min, max)) {
                BlockPos pos = cursor.immutable();
                if (!level().hasChunkAt(pos) || !processed.add(pos)) continue;
                var state = level().getBlockState(pos);
                if (state.isAir() || state.getCollisionShape(level(), pos).toAabbs().stream().noneMatch(box -> box.move(pos).intersects(probe))) {
                    processed.remove(pos); continue;
                }
                impact = true;
                float hardness = state.getDestroySpeed(level(), pos);
                boolean ice = state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE) || state.is(Blocks.FROSTED_ICE);
                double cost = ice ? .80 : Math.max(.55, hardness * 1.35);
                hardest = Math.max(hardest, cost);
                if (hardness >= 0 && budget >= cost && speed >= .70 && !state.hasBlockEntity()
                        && level().destroyBlock(pos, true, this)) continue;
                solid = true;
                if (hardness >= 0) markCrack(pos, (int) Math.clamp(speed * 5 / Math.max(1, hardness), 1, 8));
            }
            if (solid) { budget = 0; break; }
            budget -= hardest;
        }
        if (impact) speed *= .55;
    }
    private void markCrack(BlockPos pos, int stage) {
        if (cracks.size() >= 24 && !cracks.containsKey(pos)) return;
        int id = cracks.computeIfAbsent(pos, p -> -(getId() * 31 + cracks.size() + 1));
        level().destroyBlockProgress(id, pos, stage);
        clearCracksAt = tickCount + 25;
    }
    private void clearCracks() {
        cracks.forEach((pos, id) -> level().destroyBlockProgress(id, pos, -1));
        cracks.clear();
    }
    private void finishRoll() { entityData.set(PHASE, REST); cooldown = 45; setDeltaMovement(getDeltaMovement().scale(.15)); }

    @Override public void travel(Vec3 input) {
        if (level().isClientSide) return;
        if (phase() == JUMP) {
            double y = Math.max(-.4, getDeltaMovement().y - .07);
            setDeltaMovement(0, y, 0);
            move(MoverType.SELF, getDeltaMovement());
            if (verticalCollision) setDeltaMovement(Vec3.ZERO);
        } else if (phase() == ROLL) {
            double vertical = onGround() ? -.045 : Math.max(isInWater() ? -.16 : -.9, getDeltaMovement().y - .08);
            setDeltaMovement(direction.x * speed, vertical, direction.z * speed);
            move(MoverType.SELF, getDeltaMovement());
            speed = horizontalCollision ? speed * .36 : Math.min(1.72, speed + .018);
        } else if (isInWater() || level().getFluidState(blockPosition().below()).is(FluidTags.WATER)) {
            double surface = Double.NaN;
            for (int y = -1; y <= 12; y++) {
                BlockPos pos = blockPosition().above(y);
                var water = level().getFluidState(pos);
                if (!water.is(FluidTags.WATER)) continue;
                if (!level().getFluidState(pos.above()).is(FluidTags.WATER)) { surface = pos.getY() + water.getHeight(level(), pos); break; }
            }
            double desired = surface - getBbHeight() + 1.0 / 16;
            double velocity = Double.isNaN(surface) ? .075 : Math.clamp((desired - getY()) * .22, -.12, .15);
            setDeltaMovement(getDeltaMovement().x * .45, velocity, getDeltaMovement().z * .45);
            move(MoverType.SELF, getDeltaMovement());
        } else super.travel(input);
    }
    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
    @Override public void remove(RemovalReason reason) { if (!level().isClientSide) clearCracks(); super.remove(reason); }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "spikes", 0, state -> state.setAndContinue(entityData.get(SPIKED) ? SPIKES : IDLE)));
    }
}
