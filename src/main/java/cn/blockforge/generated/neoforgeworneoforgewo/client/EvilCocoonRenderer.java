package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.blockentity.EvilCocoonBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

final class EvilCocoonRenderer extends GeoBlockRenderer<EvilCocoonBlockEntity> {
    // 水平分离方向取自原模型每片外壳的立方体中心。
    private static final int[][] SHELL = {
            {6,-6}, {-1,-7}, {5,-5}, {7,0}, {0,-2}, {6,0}, {4,6}, {6,4}, {4,1}, {-4,-7}, {4,6}, {-2,0},
            {-6,-4}, {-6,0}, {-6,5}, {-7,7}, {-5,0}, {0,0}, {-3,6}, {0,6}, {-6,1}, {-4,6}
    };

    EvilCocoonRenderer() {
        super(new SlimeGeoModel<>(GeneratedMod.loc("geo/evil_cocoon.geo.json"),
                GeneratedMod.loc("textures/block/evil_cocoon.png"), GeneratedMod.loc("animations/evil_cocoon.animation.json")));
    }

    @Override public AABB getRenderBoundingBox(EvilCocoonBlockEntity cocoon) {
        return new AABB(cocoon.getBlockPos()).inflate(cocoon.isHatching() ? 14 : 1.2);
    }

    @Override public void preRender(PoseStack pose, EvilCocoonBlockEntity cocoon, BakedGeoModel model,
            MultiBufferSource buffers, VertexConsumer buffer, boolean reRender, float partial, int light, int overlay, int colour) {
        float p = cocoon.progress(partial);
        float step = p * 6;
        float shake = (float)(Math.sin(step * Math.PI * 2) * (2 + 8 * p));
        float crack = (int)step / 6F;
        for (int i = 0; i < SHELL.length; i++) {
            int[] direction = SHELL[i];
            int piece = i + 1;
            getGeoModel().getBone(Integer.toString(piece)).ifPresent(bone -> {
                float opening = crack * 0.58F;
                bone.setPosX(direction[0] * opening);
                bone.setPosZ(direction[1] * opening);
                bone.setPosY((piece >= 8 && piece <= 12 ? 4 : 0.8F) * crack);
            });
        }
        if (!reRender) {
            float scale = EvilCocoonBlockEntity.hatchScale(p);
            pose.translate(0.5, 2 * p, 0.5);
            pose.mulPose(Axis.ZP.rotationDegrees(shake));
            pose.mulPose(Axis.XP.rotationDegrees(shake * 0.5F));
            pose.scale(scale, scale, scale);
            pose.translate(-0.5, 0.125, -0.5);
        }
        super.preRender(pose, cocoon, model, buffers, buffer, reRender, partial, light, overlay, colour);
    }
}
