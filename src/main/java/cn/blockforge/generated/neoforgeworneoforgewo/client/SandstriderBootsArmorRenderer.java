package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.items.SandstriderBootsItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public final class SandstriderBootsArmorRenderer extends GeoArmorRenderer<SandstriderBootsItem> {
    public SandstriderBootsArmorRenderer() {
        super(new SlimeGeoModel<>(GeneratedMod.loc("geo/sandstrider_boots.geo.json"),
                GeneratedMod.loc("textures/models/armor/sandstrider_boots.png"),
                GeneratedMod.loc("animations/popsicle.animation.json")));
    }

    private HumanoidModel<?> wearerPose;

    public void bindWearerPose(HumanoidModel<?> wearerPose) {
        this.wearerPose = wearerPose;
    }

    @Override public void preRender(PoseStack pose, SandstriderBootsItem item, BakedGeoModel model,
            MultiBufferSource buffers, VertexConsumer buffer, boolean reRender, float partialTick,
            int light, int overlay, int color) {
        super.preRender(pose, item, model, buffers, buffer, reRender, partialTick, light, overlay, color);
        if (wearerPose != null) {
            bindBoot("armorLeftBoot", wearerPose.leftLeg, 2F);
            bindBoot("armorRightBoot", wearerPose.rightLeg, -2F);
        }
    }

    private void bindBoot(String name, ModelPart leg, float neutralX) {
        getGeoModel().getBone(name).ifPresent(bone -> {
            bone.setPosX(leg.x - neutralX);
            bone.setPosY(12F - leg.y);
            bone.setPosZ(leg.z);
            bone.setRotX(-leg.xRot);
            bone.setRotY(-leg.yRot);
            bone.setRotZ(leg.zRot);
        });
    }
}
