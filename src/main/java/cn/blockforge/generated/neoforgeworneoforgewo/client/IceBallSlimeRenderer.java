package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.IceBallSlimeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

final class IceBallSlimeRenderer extends SlimeGeoRenderer<IceBallSlimeEntity> {
    IceBallSlimeRenderer(EntityRendererProvider.Context context) {
        super(context, new SlimeGeoModel<>(GeneratedMod.loc("geo/ice_ball_slime.geo.json"),
                GeneratedMod.loc("textures/entity/ice_ball_slime.png"), GeneratedMod.loc("animations/ice_ball_slime.animation.json")));
    }
    @Override public void render(IceBallSlimeEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        if (entity.phase() == 2) {
            pose.translate(0, .68, 0);
            pose.mulPose(Axis.YP.rotationDegrees(-yaw));
            pose.mulPose(Axis.XP.rotationDegrees((entity.tickCount + partialTick) * 64));
            pose.mulPose(Axis.YP.rotationDegrees(yaw));
            pose.translate(0, -.68, 0);
        }
        super.render(entity, yaw, partialTick, pose, buffers, light);
        pose.popPose();
    }
}
