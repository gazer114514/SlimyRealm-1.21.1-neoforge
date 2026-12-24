package cn.blockforge.generated.neoforgeworneoforgewo.client;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;

/**
 * 通用 GeckoLib 模型定位器：geo / 贴图 / 动画三个路径由构造参数给出。
 */
public class SlimeGeoModel<T extends GeoAnimatable> extends GeoModel<T> {
    private final ResourceLocation model;
    private final ResourceLocation texture;
    private final ResourceLocation animation;

    public SlimeGeoModel(ResourceLocation model, ResourceLocation texture, ResourceLocation animation) {
        this.model = model;
        this.texture = texture;
        this.animation = animation;
    }

    @Override
    public ResourceLocation getModelResource(T object) {
        return this.model;
    }

    @Override
    public ResourceLocation getTextureResource(T object) {
        return this.texture;
    }

    @Override
    public ResourceLocation getAnimationResource(T object) {
        return this.animation;
    }
}
