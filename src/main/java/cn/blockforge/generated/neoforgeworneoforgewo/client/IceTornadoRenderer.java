package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.IceTornadoEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

final class IceTornadoRenderer extends GeoEntityRenderer<IceTornadoEntity> {
    IceTornadoRenderer(EntityRendererProvider.Context context) {
        super(context, new SlimeGeoModel<>(GeneratedMod.loc("geo/ice_tornado.geo.json"),
                GeneratedMod.loc("textures/entity/ice_tornado.png"), GeneratedMod.loc("animations/popsicle.animation.json")));
    }
    @Override public void render(IceTornadoEntity entity, float yaw, float partialTick, PoseStack pose,
                                 MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees((entity.tickCount + partialTick) * 38));
        super.render(entity, 0, partialTick, pose, buffers, light);
        pose.popPose();
    }
}
