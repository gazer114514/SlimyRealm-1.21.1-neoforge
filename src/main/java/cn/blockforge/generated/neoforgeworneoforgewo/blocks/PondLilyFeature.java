package cn.blockforge.generated.neoforgeworneoforgewo.blocks;

import cn.blockforge.generated.neoforgeworneoforgewo.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class PondLilyFeature extends Feature<NoneFeatureConfiguration> {
    public PondLilyFeature() { super(NoneFeatureConfiguration.CODEC); }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var origin = context.origin();
        var random = context.random();
        var plant = ModBlocks.POND_LILY.get().defaultBlockState();
        boolean placed = false;
        // 只在当前区块内找水面，且水面两格以内必须有露出的陆地。
        for (int i = 0; i < 30; i++) {
            int x = (origin.getX() & ~15) + 2 + random.nextInt(12);
            int z = (origin.getZ() & ~15) + 2 + random.nextInt(12);
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            var pos = new BlockPos(x, y, z);
            if (!level.isEmptyBlock(pos) || !level.getFluidState(pos.below()).is(FluidTags.WATER) || !plant.canSurvive(level, pos)) continue;
            boolean bank = false;
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                for (int distance = 1; distance <= 2; distance++) {
                    var shore = pos.relative(direction, distance).below();
                    for (int dy = 0; dy <= 1; dy++) {
                        var ground = shore.above(dy);
                        if (level.getFluidState(ground).isEmpty() && level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP)
                                && level.getBlockState(ground.above()).canBeReplaced()
                                && level.getFluidState(ground.above()).isEmpty()) bank = true;
                    }
                }
            }
            if (bank && level.setBlock(pos, plant, 2)) placed = true;
        }
        return placed;
    }
}
