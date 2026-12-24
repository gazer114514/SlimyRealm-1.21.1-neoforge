package cn.blockforge.generated.neoforgeworneoforgewo.blocks;

import cn.blockforge.generated.neoforgeworneoforgewo.blockentity.SoulIncenseBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class SoulIncenseBlock extends Block implements EntityBlock {
    private static final MapCodec<SoulIncenseBlock> CODEC = simpleCodec(SoulIncenseBlock::new);
    private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 6.75, 12);
    private static final int RADIUS = 16;

    public SoulIncenseBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.LIT, false));
    }

    @Override protected MapCodec<SoulIncenseBlock> codec() { return CODEC; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new SoulIncenseBlockEntity(pos, state); }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return SHAPE; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(BlockStateProperties.LIT); }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(BlockStateProperties.LIT) || !(stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE))) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.LIT, true));
            level.scheduleTick(pos, this, 1);
            boolean flint = stack.is(Items.FLINT_AND_STEEL);
            level.playSound(null, pos, flint ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1, 1);
            if (flint) stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            else stack.consume(1, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        if (!level.isClientSide && state.getValue(BlockStateProperties.LIT)) level.scheduleTick(pos, this, 1);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(BlockStateProperties.LIT)) return;
        level.scheduleTick(pos, this, 20);
        Vec3 center = Vec3.atCenterOf(pos);
        if (state.is(cn.blockforge.generated.neoforgeworneoforgewo.ModBlocks.GROWTH_INCENSE.get())) {
            long now = level.getGameTime();
            for (var baby : level.getEntitiesOfClass(net.minecraft.world.entity.AgeableMob.class, new AABB(pos).inflate(RADIUS),
                    mob -> mob.isAlive() && mob.getAge() < 0 && !mob.isNoAi() && mob.distanceToSqr(center) <= RADIUS * RADIUS)) {
                var data = baby.getPersistentData();
                if (now < data.getLong("GrowthIncenseNextBoost")) continue;
                data.putLong("GrowthIncenseNextBoost", now + 20);
                baby.setAge(Math.min(0, baby.getAge() + 10));
            }
            return;
        }
        for (PathfinderMob mob : level.getEntitiesOfClass(PathfinderMob.class, new AABB(pos).inflate(RADIUS),
                mob -> mob.isAlive() && !mob.isNoAi() && mob.getTarget() == null
                        && mob.getType().is(EntityTypeTags.UNDEAD) && mob.distanceToSqr(center) <= RADIUS * RADIUS)) {
            Vec3 away = DefaultRandomPos.getPosAway(mob, 12, 7, center);
            if (away != null && away.distanceToSqr(center) > mob.distanceToSqr(center)) {
                mob.getNavigation().moveTo(away.x, away.y, away.z, 1.15);
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(BlockStateProperties.LIT) && random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.44, pos.getZ() + 0.5, 0, 0.018, 0);
        }
    }
}
