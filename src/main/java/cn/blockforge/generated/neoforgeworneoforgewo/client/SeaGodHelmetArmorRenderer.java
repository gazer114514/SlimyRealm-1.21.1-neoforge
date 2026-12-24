package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.items.SeaGodHelmetItem;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public final class SeaGodHelmetArmorRenderer extends GeoArmorRenderer<SeaGodHelmetItem> {
    public SeaGodHelmetArmorRenderer() {
        super(new SlimeGeoModel<>(
                GeneratedMod.loc("geo/sea_god_helmet.geo.json"),
                GeneratedMod.loc("textures/models/armor/sea_god_helmet.png"),
                GeneratedMod.loc("animations/sea_god_helmet.animation.json")));
        // 穿戴时整体缩放，避免单独加厚外壳挤占其他零件的空间。
        withScale(1.15F);
    }
}
