package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class ShoggothBoltEntity extends ThrowableProjectile implements GeoEntity {
    static final int NORMAL = 0, HEAVY = 1, TENTACLE = 2, MINION = 3;
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(ShoggothBoltEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> LANDED = SynchedEntityData.defineId(ShoggothBoltEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HEAVY_FRAGMENT = SynchedEntityData.defineId(ShoggothBoltEntity.class, EntityDataSerializers.BOOLEAN);
    private static final DustParticleOptions INK = new DustParticleOptions(new Vector3f(0.055F, 0.048F, 0.067F), 1.4F);
    private static final DustParticleOptions HAZE = new DustParticleOptions(new Vector3f(0.14F, 0.12F, 0.16F), 2.1F);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final int LANDED_LIFETIME = 30 * 20;
    private static final int HEAVY_FRAGMENT_COUNT = 25;
    private static final double FRAGMENT_RADIUS = 8.0;
    private java.util.UUID scatterTarget;

    void setScatterTarget(LivingEntity target) { scatterTarget = target.getUUID(); }
    private int lifetime;
    private int erosionAmplifier;
    private Vec3 landing;

    public ShoggothBoltEntity(EntityType<ShoggothBoltEntity> type, Level level) { super(type, level); }
    ShoggothBoltEntity(ShoggothMarrowEntity owner, int kind) {
        this(ModEntities.SHOGGOTH_BOLT.get(), owner.level());
        setOwner(owner);
        entityData.set(KIND, kind);
        erosionAmplifier = kind == HEAVY ? 1 : owner.boltErosionAmplifier();
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(KIND, NORMAL);
        builder.define(LANDED, false);
        builder.define(HEAVY_FRAGMENT, false);
    }
    public boolean isLanded() { return entityData.get(LANDED); }
    private static boolean isTarget(LivingEntity entity) {
        return entity.isAlive() && !(entity instanceof ShoggothMob || entity instanceof SmallShoggothEntity);
    }
    private void corrode(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(ModEffects.BRAIN_EROSION, 300, erosionAmplifier), this);
    }
    private int kind() { return entityData.get(KIND); }
    public float modelScale() { return kind() == HEAVY ? 2.25F : kind() >= TENTACLE ? 0.8F : 1F; }
    @Override protected double getDefaultGravity() { return kind() >= TENTACLE ? 0.04 : 0.005; }
    @Override protected boolean canHitEntity(Entity entity) {
        return kind() < TENTACLE && !(entity instanceof ShoggothMob || entity instanceof SmallShoggothEntity)
                && super.canHitEntity(entity);
    }
    @Override public void tick() {
        if (isLanded()) {
            if (level() instanceof ServerLevel) {
                if (++lifetime >= LANDED_LIFETIME) { discard(); return; }
                if (lifetime % 5 == 1)
                    for (LivingEntity entity : level().getEntitiesOfClass(LivingEntity.class,
                            new AABB(getX() - 0.85, getY() - 0.04, getZ() - 0.85,
                                    getX() + 0.85, getY() + 0.45, getZ() + 0.85), ShoggothBoltEntity::isTarget)) corrode(entity);
            }
            return;
        }
        Vec3 before = getDeltaMovement();
        super.tick();
        if (isRemoved()) return;
        if (isLanded()) {
            setPos(landing);
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        if (level() instanceof ServerLevel server && kind() == HEAVY && (lifetime >= 14 || before.y <= 0)) {
            scatter(server, position());
            return;
        }
        if (level().isClientSide) {
            level().addParticle(INK, getX(), getY(), getZ(), 0, 0, 0);
        } else if (++lifetime >= 120) {
            if (getOwner() instanceof ShoggothMarrowEntity boss) boss.settleSummon(getUUID(), null);
            discard();
        }
    }
    @Override protected void onHit(HitResult result) {
        if (!(level() instanceof ServerLevel server) || isRemoved()) return;
        if (kind() >= TENTACLE && result instanceof BlockHitResult block) {
            // 撞到上方障碍物时掉下来，不把触手召到天花板上。
            if (getDeltaMovement().y > 0 && block.getDirection() != Direction.UP) {
                setDeltaMovement(0, -0.22, 0);
                setPos(block.getLocation().add(Vec3.atLowerCornerOf(block.getDirection().getNormal()).scale(0.35)));
                return;
            }
            spawnSummon(server, block);
        } else {
            if (result instanceof EntityHitResult hit) {
                LivingEntity owner = getOwner() instanceof LivingEntity living ? living : null;
                hit.getEntity().hurt(ShoggothMob.damageSource(this, owner), kind() == HEAVY ? 16 : 9);
                if (hit.getEntity() instanceof LivingEntity living && isTarget(living)) corrode(living);
            }
            if (kind() == HEAVY) {
                scatter(server, result.getLocation().subtract(getDeltaMovement().normalize().scale(0.45)));
                return;
            }
            if (result instanceof BlockHitResult block && block.getDirection() == Direction.UP) {
                landing = block.getLocation().add(0, 0.02, 0);
                lifetime = 0;
                entityData.set(LANDED, true);
                burst(server, landing, false, false);
                return;
            }
            if (result instanceof BlockHitResult block) {
                // 墙面或天花板不是落地点；改成下坠，直到接触地面。
                Vec3 normal = Vec3.atLowerCornerOf(block.getDirection().getNormal());
                setPos(block.getLocation().add(normal.scale(0.23)));
                setDeltaMovement(normal.x * 0.01, -0.20, normal.z * 0.01);
                return;
            }
        }
        burst(server, result.getLocation(), false, false);
        discard();
    }
    private void scatter(ServerLevel server, Vec3 center) {
        burst(server, center, true, false);
        if (getOwner() instanceof ShoggothMarrowEntity boss) {
            Entity target = scatterTarget == null ? null : server.getEntity(scatterTarget);
            Vec3 focus = target != null && target.isAlive() ? target.position() : center;
            for (int i = 0; i < HEAVY_FRAGMENT_COUNT; i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                double radius = FRAGMENT_RADIUS * Math.sqrt(random.nextDouble());
                double x = focus.x + Math.cos(angle) * radius;
                double z = focus.z + Math.sin(angle) * radius;
                // 用目标附近的垂直弹道确定落点，避免低顶和爆炸高度改变散布半径。
                Vec3 base = new Vec3(x, focus.y + 0.25, z);
                Vec3 top = base.add(0, 7 + random.nextDouble() * 3, 0);
                var ceiling = server.clip(new net.minecraft.world.level.ClipContext(base, top,
                        net.minecraft.world.level.ClipContext.Block.COLLIDER,
                        net.minecraft.world.level.ClipContext.Fluid.NONE, this));
                if (ceiling.getType() == HitResult.Type.BLOCK) top = ceiling.getLocation().add(0, -0.25, 0);
                var bolt = new ShoggothBoltEntity(boss, NORMAL);
                bolt.entityData.set(HEAVY_FRAGMENT, true);
                bolt.erosionAmplifier = erosionAmplifier;
                bolt.setPos(top);
                bolt.shoot(0, -1, 0, 0.65F, 0);
                server.addFreshEntity(bolt);
            }
        }
        discard();
    }
    private void spawnSummon(ServerLevel server, BlockHitResult hit) {
        if (!(getOwner() instanceof ShoggothMarrowEntity boss) || !boss.acceptsSummon(getUUID())) return;
        BlockPos impact = hit.getBlockPos().relative(hit.getDirection());
        ShoggothSummonEntity mob = (kind() == TENTACLE ? ModEntities.SHOGGOTH_TENTACLE : ModEntities.SHOGGOTH_MINION).get().create(server);
        if (mob != null) {
            for (BlockPos test : BlockPos.withinManhattan(impact, 3, 6, 3)) {
                if (!server.getBlockState(test.below()).isFaceSturdy(server, test.below(), Direction.UP)) continue;
                mob.moveTo(test.getX() + 0.5, test.getY() + (kind() == MINION ? 1.65 : 0), test.getZ() + 0.5, boss.getYRot(), 0);
                if (server.noCollision(mob) && !mob.getBoundingBox().intersects(boss.getBoundingBox())) {
                    mob.bindTo(boss);
                    if (server.addFreshEntity(mob)) {
                        boss.settleSummon(getUUID(), mob.getUUID());
                        return;
                    }
                }
            }
        }
        boss.settleSummon(getUUID(), null);
    }
    static void gather(ServerLevel level, Vec3 mouth) {
        for (int i = 0; i < 6; i++) {
            Vec3 offset = new Vec3(level.random.nextGaussian(), level.random.nextGaussian(), level.random.nextGaussian())
                    .normalize().scale(0.35 + level.random.nextDouble() * 1.7);
            Vec3 p = mouth.add(offset);
            level.sendParticles(ParticleTypes.SQUID_INK, p.x, p.y, p.z, 0,
                    -offset.x, -offset.y, -offset.z, 0.13);
        }
    }
    static void burst(ServerLevel level, Vec3 pos, boolean large, boolean death) {
        double radius = death ? 2.2 : large ? 0.9 : 0.42;
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y, pos.z, death ? 100 : large ? 32 : 12, radius, radius * 0.65, radius, 0.09);
        level.sendParticles(INK, pos.x, pos.y, pos.z, death ? 190 : large ? 60 : 24, radius, radius * 0.72, radius, 0.14);
        level.sendParticles(HAZE, pos.x, pos.y, pos.z, death ? 80 : large ? 32 : 10, radius * 0.7, radius * 0.55, radius * 0.7, 0.05);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, death ? 2F : 0.85F, large ? 0.72F : 1.10F);
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("BoltKind", kind());
        tag.putInt("Lifetime", lifetime);
        tag.putBoolean("Landed", isLanded());
        tag.putBoolean("HeavyFragment", entityData.get(HEAVY_FRAGMENT));
        tag.putInt("ErosionAmplifier", erosionAmplifier);
        if (scatterTarget != null) tag.putUUID("ScatterTarget", scatterTarget);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(KIND, tag.getInt("BoltKind"));
        lifetime = tag.getInt("Lifetime");
        entityData.set(LANDED, tag.getBoolean("Landed"));
        entityData.set(HEAVY_FRAGMENT, tag.getBoolean("HeavyFragment"));
        erosionAmplifier = kind() == HEAVY ? 1 : tag.getInt("ErosionAmplifier");
        if (tag.hasUUID("ScatterTarget")) scatterTarget = tag.getUUID("ScatterTarget");
    }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) { }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
