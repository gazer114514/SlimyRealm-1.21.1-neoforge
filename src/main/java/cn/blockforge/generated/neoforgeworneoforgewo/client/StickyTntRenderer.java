package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.ModBlocks;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.StickyPrimedTntEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 被点燃的黏性TNT的渲染：与原版 TntRenderer 同款表现——
 * 引信最后 5 tick 闪烁（全亮与放大脉冲交替），其余时间显示普通方块模型。
 */
public class StickyTntRenderer extends EntityRenderer<StickyPrimedTntEntity> {
    public StickyTntRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(StickyPrimedTntEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        float fuse = entity.getFuse();
        float scale = 0.98F;
        int light = packedLight;
        if (fuse < 5.0F) {
            float pulse = Mth.sin((fuse + partialTick) * Mth.PI);
            scale = 0.98F + 0.0625F * pulse;
            if (((int) fuse + (int) partialTick) % 2 == 0) {
                light = 0xF000F0; // 全亮 = 闪白
            }
        }
        // 与原版 TntRenderer 一致：实体位置在方块底面，先把方块抬起来半格（点燃瞬间模型
        // 才会和原方块严丝合缝，而不是整体下沉半格）
        poseStack.translate(0.0F, 0.5F, 0.0F);
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        dispatcher.renderSingleBlock(ModBlocks.STICKY_TNT.get().defaultBlockState(), poseStack, bufferSource,
                light, OverlayTexture.NO_OVERLAY, net.neoforged.neoforge.client.model.data.ModelData.EMPTY,
                RenderType.cutoutMipped());
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(StickyPrimedTntEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
