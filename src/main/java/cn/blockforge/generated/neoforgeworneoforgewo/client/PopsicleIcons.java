package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.items.PopsicleItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

final class PopsicleIcons {
    static void register(ModelEvent.RegisterAdditional event) {
        for (var flavor : PopsicleItem.Flavor.values()) event.register(iconKey(flavor));
    }
    static void apply(ModelEvent.ModifyBakingResult event) {
        for (var flavor : PopsicleItem.Flavor.values()) {
            BakedModel icon = event.getModels().get(iconKey(flavor));
            if (icon == null) continue;
            var key = new ModelResourceLocation(GeneratedMod.loc(flavor.id), "inventory");
            event.getModels().computeIfPresent(key, (id, model) -> new BakedModelWrapper<>(model) {
                @Override public boolean usesBlockLight() { return icon.usesBlockLight(); }
                @Override public boolean isGui3d() { return false; }
                @Override public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean left) {
                    return (context == ItemDisplayContext.GUI ? icon : originalModel).applyTransform(context, pose, left);
                }
            });
        }
    }
    private static ModelResourceLocation iconKey(PopsicleItem.Flavor flavor) {
        return new ModelResourceLocation(GeneratedMod.loc("item/" + flavor.id + "_icon"), ModelResourceLocation.STANDALONE_VARIANT);
    }
}
