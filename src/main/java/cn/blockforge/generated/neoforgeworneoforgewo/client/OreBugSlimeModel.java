package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.entity.OreBugSlimeEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;

/**
 * 矿石虫史莱姆模型：两种形态只差"水晶"骨骼是否显示。
 * 用把水晶骨骼缩到 0 的方式隐藏（子骨骼跟着父骨骼一起消失），
 * 缩放每帧都会从动画快照恢复，不会污染其他个体。
 */
public final class OreBugSlimeModel extends SlimeGeoModel<OreBugSlimeEntity> {
    public OreBugSlimeModel(ResourceLocation model, ResourceLocation texture, ResourceLocation animation) {
        super(model, texture, animation);
    }

    @Override
    public void setCustomAnimations(OreBugSlimeEntity animatable, long instanceId,
                                    AnimationState<OreBugSlimeEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        float scale = animatable.hasCrystal() ? 1.0F : 0.0F;
        getBone("水晶").ifPresent(crystal -> crystal.updateScale(scale, scale, scale));
    }
}
