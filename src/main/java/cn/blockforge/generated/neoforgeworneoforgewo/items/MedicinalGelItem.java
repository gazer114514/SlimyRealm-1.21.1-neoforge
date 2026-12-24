package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.ModDataComponents;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionContents;

/**
 * 渍药凝胶（二级凝胶，蓝名）：普通形态就是普通凝胶；在史莱姆研究台里吸收药水后（absorbed_potion 组件）：
 * - 图标按药水颜色染色（客户端：medicinal_gel_absorbed 白色底模型 + ItemColor，见 ModClient）；
 * - 带附魔闪光（isFoil）；
 * - 悬浮提示直接列出吸收的效果（效果名 + 00:00 式时长，文字按效果类型着色，不再写"已吸收"）；
 * 再配一个灵魂水瓶研究一次即可复制出一瓶同样的药水（复制时消耗灵魂水瓶）。
 */
public class MedicinalGelItem extends Tier2GelItem {
    public MedicinalGelItem(Properties properties) {
        super(properties);
    }

    /** 吸收了药水效果就闪附魔光（1.21.1 的 ItemStack.hasFoil 会走到这里）。 */
    @Override
    public boolean isFoil(ItemStack stack) {
        PotionContents absorbed = stack.get(ModDataComponents.ABSORBED_POTION.get());
        return absorbed != null && absorbed.hasEffects();
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        PotionContents absorbed = stack.get(ModDataComponents.ABSORBED_POTION.get());
        if (absorbed == null || !absorbed.hasEffects()) {
            return;
        }
        absorbed.forEachEffect(effect -> tooltip.add(effectLine(effect)));
    }
}
