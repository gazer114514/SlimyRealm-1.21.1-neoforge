package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.items.DeepSeaDiverItem;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/**
 * 深海潜游者的穿戴渲染：直接用 GeckoLib 盔甲渲染器画用户上传的模型
 * （geo/deep_sea_diver.geo.json，由上传的基岩版 geometry 1:1 换算，
 * 贴图 assets/&lt;modid&gt;/textures/models/armor/deep_sea_diver.png）。
 */
public class DeepSeaDiverArmorRenderer extends GeoArmorRenderer<DeepSeaDiverItem> {
    public DeepSeaDiverArmorRenderer() {
        super(new SlimeGeoModel<>(
                GeneratedMod.loc("geo/deep_sea_diver.geo.json"),
                GeneratedMod.loc("textures/models/armor/deep_sea_diver.png"),
                GeneratedMod.loc("animations/deep_sea_diver.animation.json")));
        // 用户上传的 geo 换算接入后整体放大 1.15 倍
        // （再加大一点：玩家皮肤的第二层——帽子/外套——会盖住贴着皮肤的模型部分）
        withScale(1.15F);
    }
}
