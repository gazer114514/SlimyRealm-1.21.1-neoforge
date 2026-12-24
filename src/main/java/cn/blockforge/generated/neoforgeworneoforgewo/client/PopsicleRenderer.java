package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.items.PopsicleItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

final class PopsicleRenderer extends GeoItemRenderer<PopsicleItem> {
    private static final float FIRST_PERSON_BASE_PITCH = -50F;
    private static final float FIRST_PERSON_TIP_LIFT = 30F;

    PopsicleRenderer() {
        super(new SlimeGeoModel<>(GeneratedMod.loc("geo/popsicle.geo.json"),
                GeneratedMod.loc("textures/item/model/popsicle.png"), GeneratedMod.loc("animations/popsicle.animation.json")) {
            @Override public ResourceLocation getTextureResource(PopsicleItem item) { return item.texture(); }
        });
    }

    @Override public void preRender(PoseStack pose, PopsicleItem item, BakedGeoModel model,
            MultiBufferSource buffers, VertexConsumer buffer, boolean reRender, float partialTick,
            int light, int overlay, int color) {
        itemRenderTranslations = new Matrix4f(pose.last().pose());
        if (!reRender) {
            pose.translate(0.5, 0.5, 0.5);
            boolean firstPerson = switch (renderPerspective) {
                case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> true;
                default -> false;
            };
            boolean inHand = firstPerson || switch (renderPerspective) {
                case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> true;
                default -> false;
            };
            float scale = inHand ? 0.84F : 0.62F;
            pose.scale(scale, scale, scale);
            double anchor = inHand ? 5.0 : 17.5;
            // 保留原来的握持姿势，只在雪糕自身坐标中增加倾斜。
            if (firstPerson) pose.mulPose(Axis.XP.rotationDegrees(FIRST_PERSON_BASE_PITCH));
            if (inHand) pose.mulPose(Axis.YP.rotationDegrees(-90F));
            // 横握后的局部 Z 轴指向握持坐标的 -X，负角度让尖端上翘而不是朝下。
            if (firstPerson) pose.mulPose(Axis.ZP.rotationDegrees(-FIRST_PERSON_TIP_LIFT));
            // 手柄中心固定在旋转原点，避免雪糕从握持位置滑开。
            pose.translate(0, -anchor / 16, 0);
        }
    }
}
