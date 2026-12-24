package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.StumpSlimeEntity;
import net.minecraft.resources.ResourceLocation;

public final class StumpSlimeModel extends SlimeGeoModel<StumpSlimeEntity> {
    private static final ResourceLocation OAK_MODEL = GeneratedMod.loc("geo/stump_slime_oak.geo.json");
    private static final ResourceLocation BIRCH_MODEL = GeneratedMod.loc("geo/stump_slime.geo.json");
    private static final ResourceLocation OAK_TEXTURE = GeneratedMod.loc("textures/entity/stump_slime.png");
    private static final ResourceLocation BIRCH_TEXTURE = GeneratedMod.loc("textures/entity/stump_slime_birch.png");
    private static final ResourceLocation ANIMATION = GeneratedMod.loc("animations/stump_slime.animation.json");

    public StumpSlimeModel() {
        super(OAK_MODEL, OAK_TEXTURE, ANIMATION);
    }

    @Override
    public ResourceLocation getModelResource(StumpSlimeEntity object) {
        return object.isBirch() ? BIRCH_MODEL : OAK_MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(StumpSlimeEntity object) {
        return object.isBirch() ? BIRCH_TEXTURE : OAK_TEXTURE;
    }
}
