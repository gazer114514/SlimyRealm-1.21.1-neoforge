package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.blockentity.PumpkinDragonHeadBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

/**
 * 南瓜龙头（放置状态）的渲染：GeckoLib 方块实体渲染器，
 * 额外按方块的 ROTATION_16 状态旋转（与原版头颅一致的 16 档朝向）。
 */
public class PumpkinDragonHeadBER extends GeoBlockRenderer<PumpkinDragonHeadBlockEntity> {
    public PumpkinDragonHeadBER() {
        super(new SlimeGeoModel<>(
                GeneratedMod.loc("geo/pumpkin_dragon_head.geo.json"),
                GeneratedMod.loc("textures/entity/pumpkin_dragon_slime.png"),
                GeneratedMod.loc("animations/pumpkin_dragon_head.animation.json")));
    }

    @Override
    public void render(PumpkinDragonHeadBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        int rotation = blockEntity.getBlockState().getValue(BlockStateProperties.ROTATION_16);
        // geo 模型的正面朝 +Z（和实体模型同向）；原版 yaw 0 朝南，
        // 所以要在 16 档旋转的基础上再补 180°，头才和放置者面朝的方向一致。
        poseStack.translate(0.5, 0.0, 0.5);
        poseStack.mulPose(Axis.YN.rotationDegrees(rotation * 22.5F + 180.0F));
        poseStack.translate(-0.5, 0.0, -0.5);
        super.render(blockEntity, partialTick, poseStack, bufferSource, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
