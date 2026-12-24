package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * 灵魂水瓶：特性对齐原版水瓶。
 * - 可以喝（喝水动画，无效果），喝完退回灵魂玻璃瓶；
 * - 对准空炼药锅右键倒入，退回灵魂玻璃瓶；
 * - 堆叠 64（原版水瓶只能叠 1，这里按需求放宽）。
 */
public class SoulWaterBottleItem extends PotionItem {
    public SoulWaterBottleItem(Properties properties) {
        super(properties);
    }

    /** 名字始终显示"灵魂水瓶"，不跟随药水内容物（原版 PotionItem 会显示成"水瓶"）。 */
    @Override
    public String getDescriptionId(ItemStack stack) {
        return this.getDescriptionId();
    }

    /** 喝完后把瓶子退回成灵魂玻璃瓶（照抄原版 PotionItem 流程，只换瓶子）。 */
    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        Player player = entity instanceof Player p ? p : null;
        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
        }
        if (player != null) {
            player.awardStat(Stats.ITEM_USED.get(this));
            stack.consume(1, player);
        }
        if (player == null || !player.hasInfiniteMaterials()) {
            ItemStack empty = new ItemStack(ModItems.SOUL_BOTTLE.get());
            if (stack.isEmpty()) {
                return empty;
            }
            if (player != null) {
                player.getInventory().add(empty);
            }
        }
        entity.gameEvent(GameEvent.DRINK);
        return stack;
    }

    /** 空炼药锅右键倒入（同原版水瓶倒锅），锅变成 1 层水，瓶子退回灵魂玻璃瓶。 */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        net.minecraft.core.BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (state.is(Blocks.CAULDRON) && player != null) {
            if (!level.isClientSide) {
                player.setItemInHand(context.getHand(), ItemUtils.createFilledResult(
                        stack, player, new ItemStack(ModItems.SOUL_BOTTLE.get())));
                player.awardStat(Stats.USE_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(this));
                level.setBlockAndUpdate(pos, Blocks.WATER_CAULDRON.defaultBlockState());
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }
}
