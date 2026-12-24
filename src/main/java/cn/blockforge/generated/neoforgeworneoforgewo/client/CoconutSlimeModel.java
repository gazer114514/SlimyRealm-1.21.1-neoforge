package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.entity.CoconutSlimeEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

/**
 * 椰子史莱姆模型：滚动没有专门动画，缩壳滚动时把整个模型绕椰壳中心
 * 按实际位移滚动，方向由实体朝向决定（模型局部 X 轴）。
 */
public final class CoconutSlimeModel extends SlimeGeoModel<CoconutSlimeEntity> {
    /** 椰壳中心高度（模型单位，16=1格）：壳高约 14，取中间 */
    private static final float ROLL_PIVOT_Y = 7.0F;

    public CoconutSlimeModel(ResourceLocation model, ResourceLocation texture, ResourceLocation animation) {
        super(model, texture, animation);
    }

    @Override
    public void setCustomAnimations(CoconutSlimeEntity animatable, long instanceId,
                                    AnimationState<CoconutSlimeEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        getBone("bone").ifPresent(root -> {
            if (animatable.isRetracted()) {
                // 绕壳中心翻滚：先把旋转轴心抬到壳的中间高度。
                // 模型正面朝 -Z，向前滚动等价于"顶点转向 -Z"，即绕 X 轴负方向转，
                // 所以要取负号；写正号球会往回转（身子朝前走、壳往后滚）。
                root.updatePivot(0.0F, ROLL_PIVOT_Y, 0.0F);
                float angleRadians = animatable.getRollAngle(animationState.getPartialTick()) * Mth.DEG_TO_RAD;
                root.setRotX(-angleRadians);
            } else {
                root.updatePivot(0.0F, 0.0F, 0.0F);
                root.setRotX(0.0F);
            }
        });
    }
}
