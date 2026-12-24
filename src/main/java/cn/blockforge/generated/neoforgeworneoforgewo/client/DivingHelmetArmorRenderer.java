package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.items.DivingHelmetItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/**
 * 潜水头盔（铜 / 金 / 铁）的穿戴渲染：三个头盔共用同一份 GeckoLib 模型
 * （用户上传的 Blockbench 模型换算而来，几何完全一致），只是贴图不同——
 * 贴图路径由物品构造时传进来。
 */
public class DivingHelmetArmorRenderer extends GeoArmorRenderer<DivingHelmetItem> {
    public DivingHelmetArmorRenderer(ResourceLocation texture) {
        super(new SlimeGeoModel<>(
                GeneratedMod.loc("geo/diving_helmet.geo.json"),
                texture,
                GeneratedMod.loc("animations/diving_helmet.animation.json")));
        // 整体放大 1.15 倍：玩家皮肤的第二层（帽子层）会盖住贴着脑袋的头盔部分
        withScale(1.15F);
    }
}
