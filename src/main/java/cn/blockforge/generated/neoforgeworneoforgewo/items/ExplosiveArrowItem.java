package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.entity.ExplosiveArrowEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/**
 * 手雷箭 / 爆炸箭的物品：
 * 继承 ArrowItem 并加入原版 #minecraft:arrows 标签，
 * 弓、弩会把它当箭射出并走 createArrow 生成我们的爆炸箭实体；
 * 发射器走 asProjectile（原版 ArrowItem 的默认实现会硬编码生成普通箭，这里一并覆盖）。
 */
public class ExplosiveArrowItem extends ArrowItem {
    private final Supplier<EntityType<ExplosiveArrowEntity>> arrowType;

    public ExplosiveArrowItem(Properties properties, Supplier<EntityType<ExplosiveArrowEntity>> arrowType) {
        super(properties);
        this.arrowType = arrowType;
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, ItemStack weapon) {
        return new ExplosiveArrowEntity(arrowType.get(), level, shooter, ammo, weapon);
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new ExplosiveArrowEntity(arrowType.get(), level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1), ItemStack.EMPTY);
    }
}
