package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModBlocks;
import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import cn.blockforge.generated.neoforgeworneoforgewo.blocks.GelBombLightBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public final class GelBombEntity extends ThrowableProjectile {
    private static final EntityDataAccessor<Boolean> BURNING = SynchedEntityData.defineId(GelBombEntity.class, EntityDataSerializers.BOOLEAN);
    // -1 代表飞行中，其余值是所附着方块的外侧朝向。
    private static final EntityDataAccessor<Integer> FACE = SynchedEntityData.defineId(GelBombEntity.class, EntityDataSerializers.INT);
    private static final double SURFACE_OFFSET = 0.006;
    private BlockPos supportPos;
    private BlockPos lightPos;

    public GelBombEntity(EntityType<? extends GelBombEntity> type, Level level) {
        super(type, level);
    }

    public GelBombEntity(Level level, Player owner, boolean burning) {
        super(ModEntities.GEL_BOMB.get(), owner, level);
        entityData.set(BURNING, burning);
        shootFromRotation(owner, owner.getXRot(), owner.getYRot(), 0, 1.25F, 0);
    }

    public boolean isBurningGel() { return entityData.get(BURNING); }
    public boolean isAttached() { return entityData.get(FACE) >= 0; }
    public Direction attachedFace() { return isAttached() ? Direction.from3DDataValue(entityData.get(FACE)) : Direction.UP; }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BURNING, false);
        builder.define(FACE, -1);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (FACE.equals(accessor)) setBoundingBox(makeBoundingBox());
    }

    @Override
    protected AABB makeBoundingBox() {
        if (entityData == null || !isAttached()) return super.makeBoundingBox();
        // 原模型的胶痕是 12×12 像素。碰撞区域也随贴附面一起转动。
        Direction face = attachedFace();
        double x = face.getAxis() == Direction.Axis.X ? 0.115 : 0.375;
        double y = face.getAxis() == Direction.Axis.Y ? 0.115 : 0.375;
        double z = face.getAxis() == Direction.Axis.Z ? 0.115 : 0.375;
        Vec3 center = position().add(Vec3.atLowerCornerOf(face.getNormal()).scale(0.107));
        return new AABB(center.x - x, center.y - y, center.z - z, center.x + x, center.y + y, center.z + z);
    }

    @Override
    public void tick() {
        if (!isAttached()) {
            super.tick();
            if (!level().isClientSide && tickCount > 20 * 30 && !isAttached()) discard();
        } else {
            super.baseTick();
        }
        if (!(level() instanceof ServerLevel server) || isRemoved()) return;
        if (isAttached()) {
            if (!hasSupport()) {
                breakBomb();
                return;
            }
            applyContactEffects();
        }
        if (isBurningGel()) updateLight(server);
    }

    @Override
    protected double getDefaultGravity() { return 0.035; }

    @Override
    protected boolean canHitEntity(net.minecraft.world.entity.Entity target) {
        return target instanceof LivingEntity && super.canHitEntity(target);
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        if (level().isClientSide || !(hit.getEntity() instanceof LivingEntity living)) return;
        if (isBurningGel()) {
            living.igniteForSeconds(15);
        } else {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30 * 20, 1));
        }
        discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        if (level().isClientSide || isAttached()) return;
        super.onHitBlock(hit);
        supportPos = hit.getBlockPos().immutable();
        Direction face = hit.getDirection();
        Vec3 contact = hit.getLocation().add(Vec3.atLowerCornerOf(face.getNormal()).scale(SURFACE_OFFSET));
        entityData.set(FACE, face.get3DDataValue());
        setPos(contact.x, contact.y, contact.z);
        setDeltaMovement(Vec3.ZERO);
    }

    private boolean hasSupport() {
        if (supportPos == null) return false;
        // 贴附点也能跟单层台阶等非完整方块的实际表面对应。
        Vec3 hit = position().subtract(Vec3.atLowerCornerOf(supportPos));
        AABB probe = new AABB(hit, hit).inflate(0.025);
        return level().getBlockState(supportPos).getCollisionShape(level(), supportPos).toAabbs().stream()
                .anyMatch(probe::intersects);
    }

    private void applyContactEffects() {
        int amplifier = isBurningGel() ? 0 : 1;
        for (LivingEntity living : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.01), LivingEntity::isAlive)) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 4, amplifier, false, false, true));
            if (isBurningGel() && !living.fireImmune() && !living.isInWaterRainOrBubble()) {
                living.igniteForTicks(4);
                if (living.tickCount % 20 == 0) living.hurt(damageSources().inFire(), 1.0F);
            }
        }
    }

    private void updateLight(ServerLevel level) {
        BlockPos pos = blockPosition();
        if (isAttached() && pos.equals(supportPos)) pos = supportPos.relative(attachedFace());
        if (lightPos != null && !lightPos.equals(pos)) {
            BlockPos old = lightPos;
            lightPos = null;
            GelBombLightBlock.removeIfUnused(level, old);
        }
        if (lightPos == null || !level.getBlockState(pos).is(ModBlocks.GEL_BOMB_LIGHT.get())) {
            lightPos = GelBombLightBlock.place(level, pos) ? pos.immutable() : null;
        }
    }

    public boolean lights(BlockPos pos) {
        return isAlive() && isBurningGel() && pos.equals(lightPos);
    }

    @Override
    public boolean isPickable() { return isAttached() && !isRemoved(); }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || !isAttached() || isRemoved()
                || !(source.getDirectEntity() instanceof Player player) || !player.getAbilities().mayBuild) return false;
        breakBomb();
        return true;
    }

    private void breakBomb() {
        if (!isBurningGel()) spawnAtLocation(ModItems.GEL_BOMB.get());
        gameEvent(GameEvent.ENTITY_DIE);
        discard();
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        if (reason.shouldDestroy() && lightPos != null && level() instanceof ServerLevel server) {
            BlockPos old = lightPos;
            lightPos = null;
            GelBombLightBlock.removeIfUnused(server, old);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Burning", isBurningGel());
        tag.putInt("Face", entityData.get(FACE));
        if (supportPos != null) tag.putLong("SupportPos", supportPos.asLong());
        if (lightPos != null) tag.putLong("LightPos", lightPos.asLong());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(BURNING, tag.getBoolean("Burning"));
        entityData.set(FACE, tag.contains("Face") ? tag.getInt("Face") : -1);
        if (supportPos == null && tag.contains("SupportPos")) supportPos = BlockPos.of(tag.getLong("SupportPos"));
        if (tag.contains("LightPos")) lightPos = BlockPos.of(tag.getLong("LightPos"));
    }
}
