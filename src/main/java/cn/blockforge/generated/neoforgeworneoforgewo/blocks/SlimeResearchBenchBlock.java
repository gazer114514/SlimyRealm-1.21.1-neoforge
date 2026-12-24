package cn.blockforge.generated.neoforgeworneoforgewo.blocks;

import cn.blockforge.generated.neoforgeworneoforgewo.ModBlockEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.blockentity.SlimeResearchBenchBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * 史莱姆研究台工作方块（用户提供的 geo 模型 + 贴图，GeckoLib 渲染，见 SlimeResearchBenchBER）。
 * - 右键打开研究界面（2x2 凝胶格 + 糖槽 + 成品槽 + 糖值条）；
 * - 正面朝向放置者（和熔炉一样）；
 * - 拆掉时糖值记录进掉落的研究台物品里（放回去自动恢复），不会掉成一堆糖；
 *   合成格里的凝胶照常掉出。
 */
public class SlimeResearchBenchBlock extends BaseEntityBlock {
    public static final MapCodec<SlimeResearchBenchBlock> CODEC = simpleCodec(SlimeResearchBenchBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public SlimeResearchBenchBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, net.minecraft.core.Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        // 正面朝回玩家（玩家朝北放，研究台就朝南）
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE; // 模型由方块实体渲染器画
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SlimeResearchBenchBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                   BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.SLIME_RESEARCH_BENCH.get(),
                        SlimeResearchBenchBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hitResult) {
        if (level instanceof ServerLevel serverLevel
                && serverLevel.getBlockEntity(pos) instanceof SlimeResearchBenchBlockEntity bench) {
            player.openMenu(bench);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel serverLevel
                && serverLevel.getBlockEntity(pos) instanceof SlimeResearchBenchBlockEntity bench) {
            bench.dropMaterialsOnBreak(serverLevel);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
