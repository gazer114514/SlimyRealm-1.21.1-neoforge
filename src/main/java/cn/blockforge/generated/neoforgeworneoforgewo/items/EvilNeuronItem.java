package cn.blockforge.generated.neoforgeworneoforgewo.items;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public final class EvilNeuronItem extends Item {
    public EvilNeuronItem(Properties properties) { super(properties); }

    @Override public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.DARK_PURPLE);
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip." + cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod.MOD_ID + ".evil_neuron").withStyle(ChatFormatting.GRAY));
    }
}
