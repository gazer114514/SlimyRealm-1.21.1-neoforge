package cn.blockforge.generated.neoforgeworneoforgewo.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * 二级凝胶基类：渍药凝胶、极光凝胶、灵魂凝胶。
 * 和普通凝胶的唯一区别是名字显示为蓝色（不额外写说明）；
 * 在史莱姆研究台里复制二级凝胶时，需要比普通凝胶多提供一个邪恶淤泥。
 */
public class Tier2GelItem extends GelItem {
    public Tier2GelItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.BLUE);
    }
}
