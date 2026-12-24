package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** 食尸鬼发射的灵魂弹：命中造成 3 点投掷物伤害和 1 点魔法伤害。 */
public class SoulProjectileEntity extends ThrowableItemProjectile {
    public SoulProjectileEntity(EntityType<? extends SoulProjectileEntity> type, Level level) { super(type, level); }
    public SoulProjectileEntity(Level level, LivingEntity owner) { super(ModEntities.SOUL_PROJECTILE.get(), owner, level); }
    public SoulProjectileEntity(Level level, double x, double y, double z) { super(ModEntities.SOUL_PROJECTILE.get(), x, y, z, level); }

    @Override
    protected Item getDefaultItem() { return ModItems.SOUL_PROJECTILE.get(); }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(), 0.0, 0.01, 0.0);
            level().addParticle(ParticleTypes.SOUL, getX(), getY(), getZ(), 0.0, 0.0, 0.0);
            if (tickCount % 2 == 0) {
                level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, xo, yo, zo, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!level().isClientSide && result.getEntity() instanceof LivingEntity target) {
            Entity owner = getOwner();
            LivingEntity livingOwner = owner instanceof LivingEntity living ? living : null;
            target.hurt(level().damageSources().mobProjectile(this, livingOwner), 3.0F);
            target.hurt(level().damageSources().indirectMagic(this, livingOwner), 1.0F);
            discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide && result.getType() == HitResult.Type.BLOCK) discard();
    }
}
