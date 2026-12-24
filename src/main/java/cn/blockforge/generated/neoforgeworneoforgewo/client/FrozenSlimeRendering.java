package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.blockentity.FrozenSlimeBlockEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.items.FrozenSlimeItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

final class FrozenSlimeRendering {
    private static final ResourceLocation MODEL = GeneratedMod.loc("geo/frozen_slime.geo.json");
    private static final ResourceLocation TEXTURE = GeneratedMod.loc("textures/block/frozen_slime_geo.png");
    private static final ResourceLocation ANIMATION = GeneratedMod.loc("animations/frozen_slime.animation.json");

    private static <T extends GeoAnimatable> SlimeGeoModel<T> model() {
        return new SlimeGeoModel<>(MODEL, TEXTURE, ANIMATION);
    }

    private static <T extends GeoAnimatable> SlimeShellLayer<T> shell(GeoRenderer<T> renderer) {
        SlimeShellLayer<T> layer = new SlimeShellLayer<>(renderer);
        layer.setSurfaces(MODEL, TEXTURE);
        return layer;
    }

    static final class BlockRenderer extends GeoBlockRenderer<FrozenSlimeBlockEntity> {
        private final SlimeShellLayer<FrozenSlimeBlockEntity> shell = shell(this);

        BlockRenderer() {
            super(FrozenSlimeRendering.model());
            addRenderLayer(shell);
        }

        @Override
        public RenderType getRenderType(FrozenSlimeBlockEntity block, ResourceLocation texture,
                                        MultiBufferSource buffers, float partialTick) {
            return RenderType.entityCutoutNoCull(texture);
        }

        @Override
        public void renderCubesOfBone(PoseStack pose, GeoBone bone, VertexConsumer vertices,
                                      int light, int overlay, int color) {
            shell.renderCubesOfBone(pose, bone, vertices, light, overlay, color);
        }
    }

    static final class ItemRenderer extends GeoItemRenderer<FrozenSlimeItem> {
        private static ItemRenderer instance;
        private final SlimeShellLayer<FrozenSlimeItem> shell = shell(this);

        static ItemRenderer shared() {
            if (instance == null) instance = new ItemRenderer();
            return instance;
        }

        private ItemRenderer() {
            super(FrozenSlimeRendering.model());
            addRenderLayer(shell);
        }

        @Override
        public RenderType getRenderType(FrozenSlimeItem item, ResourceLocation texture,
                                        MultiBufferSource buffers, float partialTick) {
            return RenderType.entityCutoutNoCull(texture);
        }

        @Override
        public void renderCubesOfBone(PoseStack pose, GeoBone bone, VertexConsumer vertices,
                                      int light, int overlay, int color) {
            shell.renderCubesOfBone(pose, bone, vertices, light, overlay, color);
        }

        @Override
        public void preRender(PoseStack pose, FrozenSlimeItem item, BakedGeoModel model,
                              MultiBufferSource buffers, VertexConsumer vertices, boolean isReRender,
                              float partialTick, int light, int overlay, int color) {
            this.itemRenderTranslations = new Matrix4f(pose.last().pose());
            // 模型高 15 像素，底面在 y=0；物品显示时按包围盒居中。
            if (!isReRender) pose.translate(0.5F, 0.5F - 7.5F / 16F, 0.5F);
        }
    }
}
