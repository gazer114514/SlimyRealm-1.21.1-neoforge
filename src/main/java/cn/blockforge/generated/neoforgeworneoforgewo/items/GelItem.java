package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 凝胶类食物基类。堆叠上限 64（默认），饱食度/效果由注册的 FoodProperties 决定。
 * 吃了会带药水效果的凝胶，悬浮提示里会写明"食用后获得"的具体效果与时长：
 * 引导语"食用后获得"不变色，效果文字按类型着色——沿用原版药水的效果颜色。
 * 注册时传 extraTooltipKey 可额外固定一行灰字说明（如"能诱发史莱姆幼崽的变异"）。
 */
public class GelItem extends Item {
    private final String extraTooltipKey;

    public GelItem(Properties properties) {
        this(properties, null);
    }

    public GelItem(Properties properties, String extraTooltipKey) {
        super(properties);
        this.extraTooltipKey = extraTooltipKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        appendFoodEffects(stack, tooltip);
        if (extraTooltipKey != null) {
            tooltip.add(Component.translatable(extraTooltipKey).withStyle(ChatFormatting.GRAY));
        }
    }

    static void appendFoodEffects(ItemStack stack, List<Component> tooltip) {
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food != null && !food.effects().isEmpty()) {
            tooltip.add(Component.translatable("tooltip." + GeneratedMod.MOD_ID + ".gel.after_eat"));
            for (FoodProperties.PossibleEffect possible : food.effects()) {
                MutableComponent line = effectLine(possible.effect());
                if (possible.probability() < 1.0F) {
                    line.append(Component.translatable("tooltip." + GeneratedMod.MOD_ID + ".gel.chance",
                            Math.round(possible.probability() * 100)));
                }
                tooltip.add(line);
            }
        }
    }

    /** 效果名、等级（II 以上）和时长，颜色沿用原版药水提示。 */
    public static MutableComponent effectLine(MobEffectInstance instance) {
        MutableComponent line = instance.getEffect().value().getDisplayName().copy();
        if (instance.getAmplifier() > 0) {
            line.append(" ").append(Component.translatable("enchantment.level." + (instance.getAmplifier() + 1)));
        }
        if (instance.getEffect().value().isInstantenous()) {
            line.append(" (").append(Component.translatable("tooltip." + GeneratedMod.MOD_ID + ".gel.instant")).append(")");
        } else {
            line.append(" (" + secondsText(instance.getDuration()) + ")");
        }
        return line.withStyle(instance.getEffect().value().getCategory().getTooltipFormatting());
    }

    /** 时长显示：mm:ss（超过一小时为 h:mm:ss），如 20 秒 → "00:20"、90 秒 → "01:30"。 */
    public static String secondsText(int ticks) {
        if (ticks <= 0) {
            return "00:00";
        }
        int seconds = ticks / 20;
        int minutes = seconds / 60;
        int secs = seconds % 60;
        if (minutes >= 60) {
            return String.format("%d:%02d:%02d", minutes / 60, minutes % 60, secs);
        }
        return String.format("%02d:%02d", minutes, secs);
    }
}
