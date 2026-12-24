package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.PufferSlimeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.cache.object.BakedGeoModel;

import java.util.LinkedHashSet;
import java.util.Set;

public final class PufferSlimeRenderer extends SlimeGeoRenderer<PufferSlimeEntity> {
    private static final double BODY_CENTER = 0.5;

    public PufferSlimeRenderer(EntityRendererProvider.Context context) {
        super(context, new Model());
        shadowRadius = 0.25F;
    }

    @Override
    public void render(PufferSlimeEntity slime, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        ItemStack stack = slime.content();
        if (!slime.isInvisible() && slime.usesLargeModel() && !stack.isEmpty()) {
            if (buffers instanceof MultiBufferSource.BufferSource immediate) {
                // 先提交内部物品，再画半透明外壳，才能从外壳看见里面的物品。
                Set<RenderType> itemLayers = new LinkedHashSet<>();
                renderStoredItem(slime, stack, partialTick, pose, type -> {
                    itemLayers.add(type);
                    return immediate.getBuffer(type);
                }, light);
                itemLayers.forEach(immediate::endBatch);
            } else {
                renderStoredItem(slime, stack, partialTick, pose, buffers, light);
            }
        }
        super.render(slime, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public void preRender(PoseStack pose, PufferSlimeEntity slime, BakedGeoModel model,
                          MultiBufferSource buffers, VertexConsumer vertices, boolean reRender,
                          float partialTick, int light, int overlay, int color) {
        super.preRender(pose, slime, model, buffers, vertices, reRender, partialTick, light, overlay, color);
        if (!reRender && slime.usesLargeModel() && !slime.content().isEmpty()) {
            pose.translate(0, BODY_CENTER, 0);
            pose.scale(1.1F, 1.1F, 1.1F);
            pose.translate(0, -BODY_CENTER, 0);
        }
    }

    private static void renderStoredItem(PufferSlimeEntity slime, ItemStack stack, float partialTick,
                                         PoseStack pose, MultiBufferSource buffers, int light) {
        Minecraft minecraft = Minecraft.getInstance();
        pose.pushPose();
        pose.translate(0, BODY_CENTER, 0);
        BlockState block = stack.getItem() instanceof BlockItem blockItem
                ? stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY)
                        .apply(blockItem.getBlock().defaultBlockState())
                : null;
        if (block != null && Block.isShapeFullBlock(block.getShape(slime.level(), slime.blockPosition()))) {
            // 与外壳使用相同的水平朝向，让方块的边沿与身体对齐。
            float bodyYaw = Mth.rotLerp(partialTick, slime.yBodyRotO, slime.yBodyRot);
            pose.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
            pose.scale(0.9F, 0.9F, 0.9F);
            pose.translate(-0.5, -0.5, -0.5);
            minecraft.getBlockRenderer().renderSingleBlock(block, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        } else {
            pose.mulPose(Axis.YP.rotationDegrees(((slime.tickCount + partialTick) * 4) % 360));
            pose.scale(0.55F, 0.55F, 0.55F);
            minecraft.getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light,
                    OverlayTexture.NO_OVERLAY, pose, buffers, slime.level(), slime.getId());
        }
        pose.popPose();
    }

    private static final class Model extends SlimeGeoModel<PufferSlimeEntity> {
        Model() {
            super(resource("geo", "small", ".geo.json"), resource("textures/entity", "small", ".png"),
                    resource("animations", "small", ".animation.json"));
        }

        @Override
        public ResourceLocation getModelResource(PufferSlimeEntity slime) {
            return resource("geo", variant(slime), ".geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(PufferSlimeEntity slime) {
            return resource("textures/entity", variant(slime), ".png");
        }

        @Override
        public ResourceLocation getAnimationResource(PufferSlimeEntity slime) {
            return resource("animations", variant(slime), ".animation.json");
        }

        private static String variant(PufferSlimeEntity slime) {
            return slime.isJuvenile() ? "baby" : slime.usesLargeModel() ? "large" : "small";
        }

        private static ResourceLocation resource(String folder, String variant, String extension) {
            return GeneratedMod.loc(folder + "/puffer_slime_" + variant + extension);
        }
    }
}
