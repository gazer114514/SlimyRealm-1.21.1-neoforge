package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.items.SlimeResearchBenchItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

/**
 * 史莱姆研究台物品的 GeckoLib 渲染（物品栏图标 / 手上 / 掉落物）。
 * 模型从 y=0 往上长、横向以 0 为中心，直接渲染会跑出图标框，
 * 这里按包围盒中心 (0, 0.61, 0) 格把它搬到图标中心（和南瓜龙头同一做法）。
 */
public class SlimeResearchBenchItemRenderer extends GeoItemRenderer<SlimeResearchBenchItem> {
    /** 模型包围盒竖向中心（单位：格）：器材最高约 19.5px */
    private static final float BOUNDS_CENTER_Y = 0.61F;

    private static SlimeResearchBenchItemRenderer instance;

    public static SlimeResearchBenchItemRenderer shared() {
        if (instance == null) {
            instance = new SlimeResearchBenchItemRenderer();
        }
        return instance;
    }

    public SlimeResearchBenchItemRenderer() {
        super(new SlimeGeoModel<>(
                GeneratedMod.loc("geo/slime_research_bench.geo.json"),
                GeneratedMod.loc("textures/block/slime_research_bench.png"),
                GeneratedMod.loc("animations/slime_research_bench.animation.json")));
    }

    @Override
    public void preRender(PoseStack poseStack, SlimeResearchBenchItem animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int packedLight, int packedOverlay, int colour) {
        this.itemRenderTranslations = new Matrix4f(poseStack.last().pose());
        if (isReRender) {
            return;
        }
        if (this.renderPerspective == ItemDisplayContext.GUI) {
            // 桌面加器材整体偏高，图标里再压小一点
            poseStack.scale(0.85F, 0.85F, 0.85F);
        }
        poseStack.translate(0.5F, 0.5F - BOUNDS_CENTER_Y, 0.5F);
    }
}
