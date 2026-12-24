package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BottleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemUtils;

/**
 * 灵魂玻璃瓶：完全套用原版玻璃瓶的行为——对准水源（河流、湖泊、沼泽的水方块）
 * 右键即可装水，变成灵魂水瓶。装龙息等特殊转换沿用原版逻辑。
 */
public class SoulGlassBottleItem extends BottleItem {
    public SoulGlassBottleItem(Properties properties) {
        super(properties);
    }

    /** 原版装水产物是水瓶（POTION + WATER），这里换成灵魂水瓶；龙息等其它转换保持原样。 */
    @Override
    protected ItemStack turnBottleIntoItem(ItemStack bottle, Player player, ItemStack filled) {
        ItemStack result = filled.is(Items.POTION) ? new ItemStack(ModItems.SOUL_WATER_BOTTLE.get()) : filled;
        return ItemUtils.createFilledResult(bottle, player, result);
    }
}
