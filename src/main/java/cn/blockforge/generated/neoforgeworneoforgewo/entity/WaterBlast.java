package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

final class WaterBlast extends ExplosionDamageCalculator {
    static final WaterBlast INSTANCE = new WaterBlast();

    @Override
    public Optional<Float> getBlockExplosionResistance(Explosion explosion, BlockGetter level, BlockPos pos,
                                                        BlockState block, FluidState fluid) {
        if (fluid.is(FluidTags.WATER)) {
            return block.getBlock() instanceof LiquidBlock ? Optional.empty() : Optional.of(block.getBlock().getExplosionResistance());
        }
        return super.getBlockExplosionResistance(explosion, level, pos, block, fluid);
    }

    @Override
    public boolean shouldBlockExplode(Explosion explosion, BlockGetter level, BlockPos pos, BlockState block, float power) {
        return !(block.getBlock() instanceof LiquidBlock && block.getFluidState().is(FluidTags.WATER));
    }
}
