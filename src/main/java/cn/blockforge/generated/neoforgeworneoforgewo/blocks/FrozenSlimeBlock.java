package cn.blockforge.generated.neoforgeworneoforgewo.blocks;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import cn.blockforge.generated.neoforgeworneoforgewo.blockentity.FrozenSlimeBlockEntity;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class FrozenSlimeBlock extends IceBlock implements EntityBlock {
    public FrozenSlimeBlock(Properties properties) { super(properties); }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FrozenSlimeBlockEntity(pos, state);
    }

    @Override public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                                        BlockEntity entity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, entity, tool);
        release(level, pos, true);
    }

    @Override public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (player.getAbilities().instabuild) release(level, pos, true);
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override protected void melt(BlockState state, Level level, BlockPos pos) {
        super.melt(state, level, pos);
        release(level, pos, false);
    }

    private static void release(Level level, BlockPos pos, boolean tamed) {
        if (!(level instanceof ServerLevel server)) return;
        var baby = ModEntities.SNOW_SLIME_BABY.get().create(server);
        if (baby != null) {
            baby.setTamed(tamed);
            baby.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
            server.addFreshEntity(baby);
        }
    }
}
