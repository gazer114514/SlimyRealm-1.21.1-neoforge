package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.blockentity.SlimeResearchBenchBlockEntity;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

/**
 * 史莱姆研究台的方块实体渲染：GeckoLib 画用户提供的 geo 模型。
 * 父类 GeoBlockRenderer 会自动读取方块的 FACING 状态、绕方块中心旋转，
 * 方块朝向已经跟着放置的玩家走，这里不再叠加任何预转。
 * 本轮按用户要求把模型整体再转 180°：做法是删掉原先叠加的那层绕中心 180° 预转
 * （删掉 = 相对上一版正好翻 180°；不再手动转也就不会再出现绕角点转导致的错位）。
 */
public class SlimeResearchBenchBER extends GeoBlockRenderer<SlimeResearchBenchBlockEntity> {
    public SlimeResearchBenchBER() {
        super(new SlimeGeoModel<>(
                GeneratedMod.loc("geo/slime_research_bench.geo.json"),
                GeneratedMod.loc("textures/block/slime_research_bench.png"),
                GeneratedMod.loc("animations/slime_research_bench.animation.json")));
    }
}
