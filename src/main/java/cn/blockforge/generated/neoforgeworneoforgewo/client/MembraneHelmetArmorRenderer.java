package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.items.SemiPermeableHelmetItem;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/**
 * 半透膜头盔的穿戴渲染：直接用 GeckoLib 的盔甲渲染器画用户上传的模型
 * （模型由上传的 Blockbench java_block 文件换算而来，几何和 UV 一模一样）。
 */
public class MembraneHelmetArmorRenderer extends GeoArmorRenderer<SemiPermeableHelmetItem> {
    public MembraneHelmetArmorRenderer() {
        super(new SlimeGeoModel<>(
                GeneratedMod.loc("geo/semi_permeable_helmet.geo.json"),
                GeneratedMod.loc("textures/item/semi_permeable_helmet.png"),
                GeneratedMod.loc("animations/semi_permeable_helmet.animation.json")));
    }
}
