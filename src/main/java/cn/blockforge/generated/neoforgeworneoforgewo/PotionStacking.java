package cn.blockforge.generated.neoforgeworneoforgewo;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

final class PotionStacking {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("Set to false if another mod manages potion stack sizes. Match this setting on client and server.")
            .define("enablePotionStacking", true);
    static final ModConfigSpec SPEC = BUILDER.build();

    private PotionStacking() {}

    static void applyDefaults(ModifyDefaultComponentsEvent event) {
        if (!ENABLED.get()) return;
        setFallback(event, Items.POTION);
        setFallback(event, Items.SPLASH_POTION);
        setFallback(event, Items.LINGERING_POTION);
    }

    private static void setFallback(ModifyDefaultComponentsEvent event, Item potion) {
        var defaults = potion.components();
        // 只补原版默认值；保留其他模组先设置的上限，也不拦截后续修改。
        if (Integer.valueOf(1).equals(defaults.get(DataComponents.MAX_STACK_SIZE))
                && !defaults.has(DataComponents.MAX_DAMAGE)) {
            event.modify(potion, patch -> patch.set(DataComponents.MAX_STACK_SIZE, 64));
        }
    }
}
