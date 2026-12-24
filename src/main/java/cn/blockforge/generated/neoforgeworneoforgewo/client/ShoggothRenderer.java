package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ShoggothBoltEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

final class ShoggothRenderer<T extends Entity & GeoAnimatable> extends GeoEntityRenderer<T> {
    private final String id;
    ShoggothRenderer(EntityRendererProvider.Context context, String id, float shadow) {
        super(context, new SlimeGeoModel<>(GeneratedMod.loc("geo/" + id + ".geo.json"),
                GeneratedMod.loc("textures/entity/" + id + ".png"),
                GeneratedMod.loc("animations/" + id + ".animation.json")) {
            @Override public ResourceLocation getTextureResource(T entity) {
                if (entity instanceof ShoggothBoltEntity bolt)
                    return GeneratedMod.loc(bolt.isLanded() ? "textures/entity/shoggoth_bolt_ground.png" : "textures/entity/shoggoth_bolt_flight.png");
                return super.getTextureResource(entity);
            }
        });
        this.id = id;
        shadowRadius = shadow;
    }

    @Override public RenderType getRenderType(T entity, ResourceLocation texture, MultiBufferSource buffers, float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override protected void applyRotations(T entity, PoseStack pose, float age, float yaw, float partialTick, float scale) {
        if (entity instanceof ShoggothBoltEntity bolt) {
            if (!bolt.isLanded()) {
                pose.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot()) + 180));
                pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot())));
            }
        } else super.applyRotations(entity, pose, age, yaw, partialTick, scale);
    }

    @Override protected float getDeathMaxRotation(T entity) { return 0; }

    @Override public void render(T entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        if (entity instanceof ShoggothBoltEntity bolt) {
            float scale = bolt.modelScale();
            pose.scale(scale, scale, scale);
        } else if (id.equals("shoggoth_minion")) {
            pose.translate(0, 0.75, 0);
        }
        super.render(entity, yaw, partialTick, pose, buffers, light);
        pose.popPose();
    }
}
