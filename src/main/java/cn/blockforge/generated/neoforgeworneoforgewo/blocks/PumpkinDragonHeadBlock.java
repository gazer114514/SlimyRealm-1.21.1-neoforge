package cn.blockforge.generated.neoforgeworneoforgewo.blocks;

import cn.blockforge.generated.neoforgeworneoforgewo.blockentity.PumpkinDragonHeadBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 南瓜龙头：类似原版头颅的装饰方块。
 * - 放置时朝向跟随玩家视线（16 档旋转，和原版头颅一致）；
 * - 模型是用户提供的 geo.json（南瓜龙史莱姆的头），由方块实体渲染；
 * - 可以放进头盔槽戴在头上（渲染见 ModClient 的头盔层）。
 */
public class PumpkinDragonHeadBlock extends Block implements EntityBlock {
    public static final MapCodec<PumpkinDragonHeadBlock> CODEC = simpleCodec(PumpkinDragonHeadBlock::new);
    private static final VoxelShape SHAPE = Shapes.box(0.0, 0.0, 0.0, 1.0, 0.75, 1.0);

    public PumpkinDragonHeadBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(BlockStateProperties.ROTATION_16, 0));
    }

    @Override
    protected MapCodec<? extends PumpkinDragonHeadBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.ROTATION_16);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Player player = context.getPlayer();
        float yaw = player != null ? player.getYRot() : context.getNearestLookingDirection().getOpposite().toYRot();
        int rotation = Mth.floor((yaw + 180.0F) * 16.0F / 360.0F) & 15;
        return this.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, rotation);
    }

    @Override
    protected boolean canSurvive(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos) {
        return true;
    }

    @Override
    protected VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos,
                                  CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PumpkinDragonHeadBlockEntity(pos, state);
    }
}
