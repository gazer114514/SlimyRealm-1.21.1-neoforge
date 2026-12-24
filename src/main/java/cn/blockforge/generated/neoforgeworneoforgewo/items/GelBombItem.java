package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.GelBombEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public final class GelBombItem extends Item {
    private final boolean burning;

    public GelBombItem(Properties properties, boolean burning) {
        super(properties);
        this.burning = burning;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            ItemStack offhand = player.getOffhandItem();
            boolean ignited = burning || hand == InteractionHand.MAIN_HAND
                    && (offhand.is(Items.TORCH) || offhand.is(Items.LAVA_BUCKET));
            if (!level.addFreshEntity(new GelBombEntity(level, player, ignited))) return InteractionResultHolder.fail(stack);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW,
                    SoundSource.PLAYERS, 0.5F, 1.0F);
            player.awardStat(Stats.ITEM_USED.get(this));
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String id = burning ? "burning_gel_bomb" : "gel_bomb";
        tooltip.add(Component.translatable("tooltip." + GeneratedMod.MOD_ID + "." + id).withStyle(ChatFormatting.GRAY));
    }
}
