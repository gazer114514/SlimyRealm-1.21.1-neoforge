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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 南瓜龙息：南瓜龙史莱姆的远程攻击。
 * 伤害与其接触伤害一致（按难度 1/2/3）；飞行时拖橙色火焰尾迹；
 * 命中后在落点留下一团小型橙色粒子云（类似原版龙息），持续 3 秒，
 * 接触的玩家获得 3 秒饱和效果；模型沿用灵魂弹，贴图换成南瓜龙息。
 */
public class PumpkinDragonBreathEntity extends ThrowableItemProjectile {
    private float damage = 1.0F;

    public PumpkinDragonBreathEntity(EntityType<? extends PumpkinDragonBreathEntity> type, Level level) {
        super(type, level);
    }

    public PumpkinDragonBreathEntity(Level level, LivingEntity owner, float damage) {
        super(ModEntities.PUMPKIN_DRAGON_BREATH.get(), owner, level);
        this.damage = damage;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.PUMPKIN_DRAGON_BREATH.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0.0, 0.01, 0.0);
            if (tickCount % 2 == 0) {
                level().addParticle(ParticleTypes.FLAME, xo, yo, zo, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (level().isClientSide) {
            return;
        }
        Entity owner = getOwner();
        LivingEntity livingOwner = owner instanceof LivingEntity living ? living : null;
        result.getEntity().hurt(level().damageSources().mobProjectile(this, livingOwner), damage);
        spawnBreathCloud(result);
        discard();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide && result.getType() != HitResult.Type.ENTITY) {
            spawnBreathCloud(result);
            discard();
        }
    }

    private void spawnBreathCloud(HitResult result) {
        Vec3 position = result.getLocation();
        if (result instanceof BlockHitResult blockHit) {
            var face = blockHit.getDirection();
            position = position.add(face.getStepX() * 0.01, face.getStepY() * 0.01, face.getStepZ() * 0.01);
        }
        PumpkinDragonBreathCloudEntity cloud = new PumpkinDragonBreathCloudEntity(
                ModEntities.PUMPKIN_DRAGON_BREATH_CLOUD.get(), level());
        cloud.setPos(position.x, position.y, position.z);
        if (getOwner() instanceof LivingEntity livingOwner) {
            cloud.setOwner(livingOwner);
        }
        level().addFreshEntity(cloud);
    }
}
