package cn.blockforge.generated.neoforgeworneoforgewo.blocks;

import cn.blockforge.generated.neoforgeworneoforgewo.entity.StickyPrimedTntEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 黏性TNT：点燃方式与原版 TNT 完全一致（红石信号、打火石/火焰弹、火焰、爆炸波及、着火弹射物），
 * 但点燃后生成的是会"粘"在周围完整物块上的 {@link StickyPrimedTntEntity}，
 * 只有六面都没有接触到完整物块时才会下落。
 */
public class StickyTntBlock extends net.minecraft.world.level.block.Block {
    public static final MapCodec<StickyTntBlock> CODEC = simpleCodec(StickyTntBlock::new);

    public StickyTntBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends StickyTntBlock> codec() {
        return CODEC;
    }

    /** 点燃：移除方块并在原位置生成被点燃的黏性TNT实体。 */
    public static void prime(Level level, BlockPos pos, LivingEntity igniter) {
        if (!level.isClientSide) {
            StickyPrimedTntEntity tnt = new StickyPrimedTntEntity(level,
                    pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, igniter);
            level.addFreshEntity(tnt);
            level.playSound(null, tnt.getX(), tnt.getY(), tnt.getZ(),
                    SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(igniter, GameEvent.PRIME_FUSE, pos);
        }
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (level.hasNeighborSignal(pos)) {
            prime(level, pos, null);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block trigger,
                                   BlockPos neighborPos, boolean movedByPiston) {
        if (level.hasNeighborSignal(pos)) {
            prime(level, pos, null);
        }
    }

    @Override
    public void onCaughtFire(BlockState state, Level level, BlockPos pos, net.minecraft.core.Direction face,
                             LivingEntity igniter) {
        prime(level, pos, igniter);
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, net.minecraft.world.level.Explosion explosion) {
        prime(level, pos, null);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE)) {
            prime(level, pos, player);
            Item item = stack.getItem();
            if (!player.isCreative()) {
                if (stack.is(Items.FLINT_AND_STEEL)) {
                    stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                } else {
                    stack.consume(1, player);
                }
            }
            player.awardStat(Stats.ITEM_USED.get(item));
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hitResult, Projectile projectile) {
        if (!level.isClientSide && projectile.isOnFire()) {
            prime(level, hitResult.getBlockPos(),
                    projectile.getOwner() instanceof LivingEntity living ? living : null);
        }
    }

    @Override
    public boolean dropFromExplosion(net.minecraft.world.level.Explosion explosion) {
        return false;
    }
}
