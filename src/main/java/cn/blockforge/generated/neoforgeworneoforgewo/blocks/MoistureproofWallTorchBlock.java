package cn.blockforge.generated.neoforgeworneoforgewo.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/** 防潮墙上火把：与防潮火把同规则，水流过来只会浸水，不会冲掉。 */
public class MoistureproofWallTorchBlock extends WallTorchBlock implements SimpleWaterloggedBlock {
    public MoistureproofWallTorchBlock(SimpleParticleType flameParticle, BlockBehaviour.Properties properties) {
        super(flameParticle, properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH).setValue(BlockStateProperties.WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState base = super.getStateForPlacement(context);
        if (base == null) {
            return null;
        }
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        return base.setValue(BlockStateProperties.WATERLOGGED, fluid.getType() == Fluids.WATER);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED)
                ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public boolean canPlaceLiquid(net.minecraft.world.entity.player.Player player, BlockGetter level,
                                  BlockPos pos, BlockState state, Fluid fluid) {
        return fluid == Fluids.WATER;
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
        if (!state.getValue(BlockStateProperties.WATERLOGGED) && fluidState.getType() == Fluids.WATER) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(BlockStateProperties.WATERLOGGED, true), Block.UPDATE_ALL);
                level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
            }
            return true;
        }
        return false;
    }

    @Override
    public ItemStack pickupBlock(net.minecraft.world.entity.player.Player player,
                                 LevelAccessor level, BlockPos pos, BlockState state) {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            level.setBlock(pos, state.setValue(BlockStateProperties.WATERLOGGED, false), Block.UPDATE_ALL);
            return new ItemStack(net.minecraft.world.item.Items.WATER_BUCKET);
        }
        return ItemStack.EMPTY;
    }

    /**
     * 火光粒子：位置与原版墙上火把一致（贴着墙面一侧、中心偏上 0.92），
     * 只是把橙色 flame 换成模组自己的黄绿色 flame（运行期才取，原因同立式火把）。
     */
    @Override
    public void animateTick(BlockState state, net.minecraft.world.level.Level level, BlockPos pos,
                            net.minecraft.util.RandomSource random) {
        Direction direction = state.getValue(FACING);
        double d0 = (double) pos.getX() + 0.5;
        double d1 = (double) pos.getY() + 0.7;
        double d2 = (double) pos.getZ() + 0.5;
        Direction opposite = direction.getOpposite();
        double px = d0 + 0.27 * (double) opposite.getStepX();
        double pz = d2 + 0.27 * (double) opposite.getStepZ();
        level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE, px, d1 + 0.22, pz, 0.0, 0.0, 0.0);
        level.addParticle(cn.blockforge.generated.neoforgeworneoforgewo.ModParticles.MOISTUREPROOF_FLAME.get(),
                px, d1 + 0.22, pz, 0.0, 0.0, 0.0);
    }
}
