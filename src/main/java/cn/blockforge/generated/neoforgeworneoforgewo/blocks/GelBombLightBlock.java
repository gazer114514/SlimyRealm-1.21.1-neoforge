package cn.blockforge.generated.neoforgeworneoforgewo.blocks;

import cn.blockforge.generated.neoforgeworneoforgewo.ModBlocks;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.GelBombEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** 使用世界光照引擎，光源由附近的燃烧弹共同维持。 */
public final class GelBombLightBlock extends LightBlock {
    private static final int CHECK_INTERVAL = 20;

    public GelBombLightBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LEVEL, 14));
    }

    public static boolean place(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos) || !level.isInWorldBounds(pos)) return false;
        BlockState old = level.getBlockState(pos);
        if (old.is(ModBlocks.GEL_BOMB_LIGHT.get())) return true;
        if (!old.isAir() && !old.is(Blocks.WATER)) return false;
        boolean water = old.is(Blocks.WATER);
        if (water && !old.getFluidState().isSource()) return false;
        return level.setBlock(pos, ModBlocks.GEL_BOMB_LIGHT.get().defaultBlockState().setValue(WATERLOGGED, water), Block.UPDATE_ALL);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean movedByPiston) {
        if (!level.isClientSide && !previous.is(this)) level.scheduleTick(pos, this, CHECK_INTERVAL);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!removeIfUnused(level, pos)) level.scheduleTick(pos, this, CHECK_INTERVAL);
    }

    public static boolean removeIfUnused(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos) || !level.getBlockState(pos).is(ModBlocks.GEL_BOMB_LIGHT.get())) return true;
        if (!level.getEntitiesOfClass(GelBombEntity.class, new AABB(pos).inflate(1.0), bomb -> bomb.lights(pos)).isEmpty()) return false;
        level.removeBlock(pos, false);
        return true;
    }
}
