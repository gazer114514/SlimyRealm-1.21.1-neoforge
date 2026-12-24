package cn.blockforge.generated.neoforgeworneoforgewo.blocks;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.UnderwaterTntEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.Vec3;

public final class UnderwaterTntBlock extends TntBlock implements SimpleWaterloggedBlock {
    public UnderwaterTntBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,
                context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    private UnderwaterTntEntity createPrimed(Level level, BlockPos pos, LivingEntity igniter) {
        var entity = new UnderwaterTntEntity(ModEntities.UNDERWATER_TNT.get(), level);
        entity.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        entity.setBlockState(defaultBlockState());
        entity.setIgniter(igniter);
        double angle = level.random.nextDouble() * Math.TAU;
        entity.setDeltaMovement(new Vec3(-Math.sin(angle) * 0.02, 0.2, -Math.cos(angle) * 0.02));
        return entity;
    }

    @Override
    public void onCaughtFire(BlockState state, Level level, BlockPos pos, Direction face, LivingEntity igniter) {
        if (level.isClientSide) return;
        var entity = createPrimed(level, pos, igniter);
        level.addFreshEntity(entity);
        level.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1, 1);
        level.gameEvent(igniter, GameEvent.PRIME_FUSE, pos);
        // 原版打火工具会再设一次空气；下一刻由原位置周围的水重新填满。
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            for (Direction side : Direction.values()) {
                BlockPos adjacent = pos.relative(side);
                if (level.getFluidState(adjacent).getType() == Fluids.WATER) {
                    level.scheduleTick(adjacent, Fluids.WATER, 1);
                }
            }
        }
    }

    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state,
            Level level, BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand,
            net.minecraft.world.phys.BlockHitResult hit) {
        var result = super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (result.consumesAction() && state.getValue(BlockStateProperties.WATERLOGGED) && level.getBlockState(pos).isAir()) {
            level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
        }
        return result;
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        if (level.isClientSide) return;
        var entity = createPrimed(level, pos, explosion.getIndirectSourceEntity());
        entity.setFuse(10 + level.random.nextInt(20));
        level.addFreshEntity(entity);
    }
}
