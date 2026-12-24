package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 水中箭：
 * - 下坠更慢（重力 0.05 → 0.02）；
 * - 在水中不减速（水的阻力系数 0.6 → 0.99，接近无阻力）。
 */
public class WaterArrowEntity extends AbstractArrow {
    public WaterArrowEntity(EntityType<? extends WaterArrowEntity> type, Level level) {
        super(type, level);
    }

    public WaterArrowEntity(EntityType<? extends WaterArrowEntity> type, Level level,
                            LivingEntity shooter, ItemStack ammo, ItemStack weapon) {
        super(type, shooter, level, ammo, weapon);
    }

    public WaterArrowEntity(EntityType<? extends WaterArrowEntity> type, Level level,
                             double x, double y, double z, ItemStack ammo, ItemStack weapon) {
        super(type, x, y, z, level, ammo, weapon);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.02D;
    }

    @Override
    protected float getWaterInertia() {
        return 0.99F;
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.WATER_ARROW.get());
    }
}
