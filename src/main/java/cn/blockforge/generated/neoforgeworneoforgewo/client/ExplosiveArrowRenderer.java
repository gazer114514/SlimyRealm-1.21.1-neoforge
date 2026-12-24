package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import net.minecraft.world.entity.projectile.AbstractArrow;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.mojang.blaze3d.vertex.PoseStack;

/**
 * 四种子弹箭（手雷箭 / 爆炸箭 / 冰冻箭 / 水中箭）飞行时的渲染：
 * 直接复用物品栏同款 3D 模型（用户提供的 Blockbench 模型，
 * 见 models/item/*_arrow_model.json，通过 ModelEvent.RegisterAdditional 侧加载）。
 * 模型里箭头在 z=0 端（指向 -Z），这里按实体 yaw/pitch 旋转，让 -Z 轴对准飞行方向。
 */
public final class ExplosiveArrowRenderer<T extends AbstractArrow> extends EntityRenderer<T> {
    /** 模型长 16 格（1 方块），原版箭视觉长度约 10 格，缩到 0.625 保持一致。 */
    private static final float MODEL_SCALE = 0.625F;
    /** 箭杆在模型里占 y 0..5，居中需要上移半个箭杆高度。 */
    private static final float SHAFT_CENTER_Y = 2.5F / 16.0F;

    private final Item arrowItem;
    private final ModelResourceLocation modelLocation;

    public ExplosiveArrowRenderer(EntityRendererProvider.Context context, Item arrowItem, String modelPath) {
        super(context);
        this.arrowItem = arrowItem;
        this.modelLocation = new ModelResourceLocation(GeneratedMod.loc(modelPath), ModelResourceLocation.STANDALONE_VARIANT);
    }

    @Override
    public void render(T arrow, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        float yaw = Mth.rotLerp(partialTicks, arrow.yRotO, arrow.getYRot());
        float pitch = Mth.lerp(partialTicks, arrow.xRotO, arrow.getXRot());
        // 让模型的 -Z（箭头方向）对准 yaw/pitch 指向的速度方向
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F + yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
        poseStack.scale(MODEL_SCALE, MODEL_SCALE, MODEL_SCALE);
        poseStack.translate(-0.5F, -SHAFT_CENTER_Y, -0.5F);
        BakedModel model = Minecraft.getInstance().getItemRenderer()
                .getItemModelShaper().getModelManager().getModel(this.modelLocation);
        Minecraft.getInstance().getItemRenderer().renderModelLists(
                model, new ItemStack(this.arrowItem),
                this.getPackedLightCoords(arrow, partialTicks), OverlayTexture.NO_OVERLAY,
                poseStack, bufferSource.getBuffer(RenderType.cutout()));
        poseStack.popPose();
        super.render(arrow, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(T arrow) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
