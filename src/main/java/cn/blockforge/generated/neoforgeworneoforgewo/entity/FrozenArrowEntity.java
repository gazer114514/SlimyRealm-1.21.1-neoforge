package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;

/**
 * 冰冻箭：
 * - 飞行速度 +10%（shoot 时把初速乘 1.1）；
 * - 命中生物后，对命中点周围 3 格内的生物追加"原本伤害 20%"的溅射伤害（箭本身伤害不变）；
 * - 命中实体后碎裂：播放冰碎裂声（玻璃碎裂音效提调）并爆出和破坏冰块一样的方块碎屑粒子。
 */
public class FrozenArrowEntity extends AbstractArrow {
    /** 溅射半径（格） */
    private static final double SPLASH_RADIUS = 3.0;
    /** 溅射伤害 = 箭本体伤害的比例 */
    private static final double SPLASH_RATIO = 0.2;

    public FrozenArrowEntity(EntityType<? extends FrozenArrowEntity> type, Level level) {
        super(type, level);
    }

    public FrozenArrowEntity(EntityType<? extends FrozenArrowEntity> type, Level level,
                             LivingEntity shooter, ItemStack ammo, ItemStack weapon) {
        super(type, shooter, level, ammo, weapon);
    }

    public FrozenArrowEntity(EntityType<? extends FrozenArrowEntity> type, Level level,
                             double x, double y, double z, ItemStack ammo, ItemStack weapon) {
        super(type, x, y, z, level, ammo, weapon);
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        super.shoot(x, y, z, velocity * 1.1F, inaccuracy);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (level().isClientSide) {
            return;
        }
        // 碎裂效果：原版箭命中实体（无穿透）后会自行消失，这里补上声音和冰渣粒子
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK,
                SoundSource.BLOCKS, 0.7F, 1.3F);
        if (level() instanceof ServerLevel serverLevel) {
            // 和玩家敲碎冰块时一样的方块碎屑粒子（BLOCK dust，取 ICE 方块状态）
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState()),
                    getX(), getY(), getZ(), 24, 0.18, 0.18, 0.18, 0.02);
        }
        float splash = (float) (getBaseDamage() * SPLASH_RATIO);
        if (splash <= 0.0F) {
            return;
        }
        Entity direct = result.getEntity();
        AABB box = getBoundingBox().inflate(SPLASH_RADIUS);
        DamageSource source = damageSources().arrow(this, getOwner());
        for (LivingEntity other : level().getEntitiesOfClass(LivingEntity.class, box,
                entity -> entity != direct && entity != getOwner()
                        && entity.isAlive() && entity.canBeHitByProjectile())) {
            other.hurt(source, splash);
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.FROZEN_ARROW.get());
    }
}
