package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class IceTornadoEntity extends Projectile implements GeoEntity {
    private final Set<UUID> pierced = new HashSet<>();
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public IceTornadoEntity(EntityType<? extends IceTornadoEntity> type, Level level) { super(type, level); }
    public IceTornadoEntity(Level level, LivingEntity owner) {
        this(ModEntities.ICE_TORNADO.get(), level);
        setOwner(owner);
    }

    @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) { }

    @Override protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && entity instanceof LivingEntity && entity != getOwner()
                && (getOwner() == null || !getOwner().isAlliedTo(entity)) && !pierced.contains(entity.getUUID());
    }

    @Override public void tick() {
        super.tick();
        Vec3 start = position(), motion = getDeltaMovement(), end = start.add(motion);
        if (!level().isClientSide) {
            if (tickCount >= 36) { discard(); return; }
            BlockHitResult block = level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            Vec3 limit = block.getType() == HitResult.Type.BLOCK ? block.getLocation() : end;
            while (pierced.size() < 3) {
                var hit = ProjectileUtil.getEntityHitResult(level(), this, start, limit,
                        getBoundingBox().expandTowards(motion).inflate(0.8), this::canHitEntity, 0.42F);
                if (hit == null) break;
                LivingEntity target = (LivingEntity) hit.getEntity();
                pierced.add(target.getUUID());
                if (target.hurt(level().damageSources().thrown(this, getOwner()), 7))
                    target.knockback(0.95, -motion.x, -motion.z);
            }
            if (pierced.size() >= 3 || block.getType() == HitResult.Type.BLOCK) { discard(); return; }
        } else {
            for (int i = 0; i < 3; i++) {
                double angle = -tickCount * 0.66 + i * (Math.PI * 2 / 3);
                double radius = 0.45 + 0.13 * i;
                level().addParticle(ParticleTypes.SNOWFLAKE, getX() + Math.cos(angle) * radius,
                        getY() + 0.25 + 0.38 * i, getZ() + Math.sin(angle) * radius,
                        -Math.sin(angle) * 0.07, 0.035, Math.cos(angle) * 0.07);
            }
        }
        setPos(end.x, end.y, end.z);
    }

    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("FlightAge", tickCount);
        ListTag ids = new ListTag();
        for (UUID id : pierced) ids.add(NbtUtils.createUUID(id));
        tag.put("Pierced", ids);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        tickCount = tag.getInt("FlightAge");
        pierced.clear();
        for (Tag id : tag.getList("Pierced", Tag.TAG_INT_ARRAY)) pierced.add(NbtUtils.loadUUID(id));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) { }
}
