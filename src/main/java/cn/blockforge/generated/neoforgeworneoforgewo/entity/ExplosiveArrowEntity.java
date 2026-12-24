package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * 手雷箭 / 爆炸箭：命中实体或方块后在命中点爆炸。
 * - 手雷箭：小型爆炸，不破坏方块；
 * - 爆炸箭：破坏方块（同 TNT 的方块掉落规则）。
 * 继承 AbstractArrow，弓、弩、发射器都会正常击发，伤害 = 箭本体 + 爆炸。
 */
public class ExplosiveArrowEntity extends AbstractArrow {
    public ExplosiveArrowEntity(EntityType<? extends ExplosiveArrowEntity> type, Level level) {
        super(type, level);
        this.setBaseDamage(1.0D);
    }

    public ExplosiveArrowEntity(EntityType<? extends ExplosiveArrowEntity> type, Level level,
                                LivingEntity shooter, ItemStack ammo, ItemStack weapon) {
        super(type, shooter, level, ammo, weapon);
        this.setBaseDamage(1.0D);
    }

    public ExplosiveArrowEntity(EntityType<? extends ExplosiveArrowEntity> type, Level level,
                                double x, double y, double z, ItemStack ammo, ItemStack weapon) {
        super(type, x, y, z, level, ammo, weapon);
        this.setBaseDamage(1.0D);
    }

    private boolean isExplosiveArrow() {
        return this.getType() == ModEntities.EXPLOSIVE_ARROW.get();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(isExplosiveArrow() ? ModItems.EXPLOSIVE_ARROW.get() : ModItems.GRENADE_ARROW.get());
    }

    /** 命中实体：箭本体伤害结算完之后追加爆炸，然后消失（避免插在目标身上再炸一次）。 */
    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        explodeAtSelf();
        discard();
    }

    @Override
    protected void onHit(HitResult result) {
        if (level().isClientSide) {
            super.onHit(result);
            return;
        }
        if (result.getType() == HitResult.Type.BLOCK) {
            // 命中方块直接爆炸，不插在地上
            explodeAtSelf();
            discard();
        } else {
            super.onHit(result);
        }
    }

    private void explodeAtSelf() {
        if (!level().isClientSide) {
            if (isExplosiveArrow()) {
                level().explode(getOwner(), getX(), getY(), getZ(), 4.0F, false, Level.ExplosionInteraction.TNT);
            } else {
                level().explode(getOwner(), getX(), getY(), getZ(), 1.5F, false, Level.ExplosionInteraction.NONE);
            }
        }
    }
}
