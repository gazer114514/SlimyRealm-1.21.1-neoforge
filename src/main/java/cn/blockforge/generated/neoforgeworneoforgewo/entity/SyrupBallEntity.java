package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;

/**
 * 糖浆弹：诡糖史莱姆的远程攻击。
 * 伤害与诡糖史莱姆的接触伤害一致（按难度 1/2/3），命中生物附加 2 秒中毒；
 * 飞行时拖浅蓝色粒子尾迹；模型沿用灵魂弹，贴图换成糖浆弹（见 models/item/syrup_ball.json）。
 */
public class SyrupBallEntity extends ThrowableItemProjectile {
    private static final DustParticleOptions TRAIL =
            new DustParticleOptions(new Vector3f(0.45F, 0.75F, 1.0F), 0.9F);

    private float damage = 1.0F;

    public SyrupBallEntity(EntityType<? extends SyrupBallEntity> type, Level level) {
        super(type, level);
    }

    public SyrupBallEntity(Level level, LivingEntity owner, float damage) {
        super(ModEntities.SYRUP_BALL.get(), owner, level);
        this.damage = damage;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.SYRUP_BALL.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            level().addParticle(TRAIL, getX(), getY(), getZ(), 0.0, 0.01, 0.0);
            if (tickCount % 2 == 0) {
                level().addParticle(TRAIL, xo, yo, zo, 0.0, 0.0, 0.0);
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
        if (result.getEntity() instanceof LivingEntity target) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 40)); // 2 秒中毒
        }
        discard();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide && result.getType() != HitResult.Type.ENTITY) {
            discard();
        }
    }
}
