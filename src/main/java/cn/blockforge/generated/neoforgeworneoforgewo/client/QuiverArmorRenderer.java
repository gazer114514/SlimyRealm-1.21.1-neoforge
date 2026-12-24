package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.items.QuiverItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public final class QuiverArmorRenderer extends GeoArmorRenderer<QuiverItem> {
    public QuiverArmorRenderer() {
        super(new SlimeGeoModel<>(GeneratedMod.loc("geo/potion_quiver.geo.json"),
                GeneratedMod.loc("textures/item/model/potion_quiver.png"),
                GeneratedMod.loc("animations/popsicle.animation.json")) {
            @Override public ResourceLocation getTextureResource(QuiverItem quiver) {
                return GeneratedMod.loc("textures/item/model/" + switch (quiver.mode) {
                    case FIRST -> "potion_quiver.png";
                    case RANDOM -> "chaos_quiver.png";
                    case CYCLE -> "order_quiver.png";
                });
            }
        });
    }
}
