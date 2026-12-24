package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class UnderwaterTntEntity extends PrimedTnt {
    private LivingEntity igniter;

    public UnderwaterTntEntity(EntityType<? extends UnderwaterTntEntity> type, Level level) {
        super(type, level);
    }

    public void setIgniter(LivingEntity igniter) {
        this.igniter = igniter;
    }

    @Override
    public LivingEntity getOwner() {
        return igniter;
    }

    private boolean isSuspended() {
        var fluid = level().getFluidState(blockPosition());
        return fluid.isSource() && fluid.getFlow(level(), blockPosition()).lengthSqr() < 1.0E-8;
    }

    @Override
    public void tick() {
        if (isSuspended()) setDeltaMovement(Vec3.ZERO);
        super.tick();
    }

    @Override
    protected double getDefaultGravity() {
        return isSuspended() ? 0.0 : super.getDefaultGravity();
    }

    @Override
    protected void explode() {
        Vec3 center = position().add(0, getBbHeight() * 0.0625, 0);
        boolean water = level().getFluidState(BlockPos.containing(center)).is(FluidTags.WATER);
        level().explode(this, null, water ? WaterBlast.INSTANCE : null, center,
                water ? 4.0F : 2.0F, false, Level.ExplosionInteraction.TNT);
    }
}
