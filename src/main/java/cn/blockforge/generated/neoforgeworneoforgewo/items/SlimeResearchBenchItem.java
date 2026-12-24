package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.ModDataComponents;
import cn.blockforge.generated.neoforgeworneoforgewo.blockentity.SlimeResearchBenchBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

/**
 * 史莱姆研究台物品：物品栏 / 手上用 GeckoLib 渲染 geo 模型（渲染器在 ModClient 注册），
 * 和南瓜龙头同一套路。拆下来时糖值存在 bench_sugar 组件里，放回去自动恢复。
 */
public class SlimeResearchBenchItem extends BlockItem implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public SlimeResearchBenchItem(Block block, Properties properties) {
        super(block, properties);
    }

    /** 悬停提示：显示带走的糖值，放回去就还是这个数。 */
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        Integer sugar = stack.get(ModDataComponents.BENCH_SUGAR.get());
        if (sugar != null && sugar > 0) {
            tooltip.add(Component.translatable("tooltip." + cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod.MOD_ID + ".slime_research_bench.sugar",
                    sugar, SlimeResearchBenchBlockEntity.MAX_SUGAR).withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // 静态模型：无动画
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
