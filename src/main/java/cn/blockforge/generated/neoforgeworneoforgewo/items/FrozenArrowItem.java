package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.FrozenArrowEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 冰冻箭的物品：弓、弩、发射器都能正常击发（createArrow / asProjectile 各自接管）。
 * 物品栏用用户提供的 2D 贴图，飞行时沿用原版箭的模型与贴图。
 */
public class FrozenArrowItem extends ArrowItem {
    public FrozenArrowItem(Properties properties) {
        super(properties);
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, ItemStack weapon) {
        return new FrozenArrowEntity(ModEntities.FROZEN_ARROW.get(), level, shooter, ammo, weapon);
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new FrozenArrowEntity(ModEntities.FROZEN_ARROW.get(), level,
                pos.x(), pos.y(), pos.z(), stack.copyWithCount(1), ItemStack.EMPTY);
    }
}
