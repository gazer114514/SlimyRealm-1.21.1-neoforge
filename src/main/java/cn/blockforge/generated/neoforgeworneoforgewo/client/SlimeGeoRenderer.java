package cn.blockforge.generated.neoforgeworneoforgewo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** 参考独立外壳层的写法：内部先绘制，透明外壳再单独重绘。 */
public class SlimeGeoRenderer<T extends Entity & GeoAnimatable> extends GeoEntityRenderer<T> {
    private final SlimeGeoModel<T> slimeModel;
    private final SlimeShellLayer<T> shellLayer;

    public SlimeGeoRenderer(EntityRendererProvider.Context context, SlimeGeoModel<T> model) {
        super(context, model);
        this.slimeModel = model;
        this.shadowRadius = 0.45F;
        this.shellLayer = new SlimeShellLayer<>(this);
        addRenderLayer(this.shellLayer);
    }

    @Override
    public RenderType getRenderType(T animatable, ResourceLocation texture,
                                    MultiBufferSource bufferSource, float partialTick) {
        // 把当前模型与贴图告诉外壳层，外壳层据此分析贴图的半透明区域。
        this.shellLayer.setSurfaces(this.slimeModel.getModelResource(animatable), texture);
        // 主体使用不透明裁剪层，保证内部和五官先写入深度缓冲。
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public void renderCubesOfBone(PoseStack pose, GeoBone bone, VertexConsumer vertices,
                                  int light, int overlay, int color) {
        // 主渲染遍历阶段只绘制非外壳部件；外壳由 SlimeShellLayer 第二遍绘制。
        this.shellLayer.renderCubesOfBone(pose, bone, vertices, light, overlay, color);
    }
}
