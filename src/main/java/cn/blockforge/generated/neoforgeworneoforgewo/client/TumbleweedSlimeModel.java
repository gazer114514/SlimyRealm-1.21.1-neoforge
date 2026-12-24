package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.entity.TumbleweedSlimeEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

/** 风滚草专用模型：滚转角来自实体实际移动距离，而不是预录制动画。 */
public final class TumbleweedSlimeModel extends SlimeGeoModel<TumbleweedSlimeEntity> {
    public TumbleweedSlimeModel(ResourceLocation model, ResourceLocation texture, ResourceLocation animation) {
        super(model, texture, animation);
    }

    @Override
    public void setCustomAnimations(TumbleweedSlimeEntity animatable, long instanceId,
                                    AnimationState<TumbleweedSlimeEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        getBone("roll_root").ifPresent(root -> {
            GeoBone bone = root;
            // 实体累计的是度数，而 GeoBone 的旋转接口接收弧度；不转换会把转速放大约 57 倍。
            float angleRadians = animatable.getRollAngle(animationState.getPartialTick()) * Mth.DEG_TO_RAD;
            bone.setRotX(angleRadians);
        });
    }
}
