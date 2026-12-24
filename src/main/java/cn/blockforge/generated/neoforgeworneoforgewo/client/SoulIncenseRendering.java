package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.blockentity.SoulIncenseBlockEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.items.SoulIncenseItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.GeoItemRenderer;

final class SoulIncenseRendering {
    private static <T extends GeoAnimatable> SlimeGeoModel<T> model(java.util.function.Predicate<T> growth) {
        return new SlimeGeoModel<>(GeneratedMod.loc("geo/soul_incense.geo.json"),
                GeneratedMod.loc("textures/block/soul_incense.png"), GeneratedMod.loc("animations/soul_incense.animation.json")) {
            @Override public net.minecraft.resources.ResourceLocation getTextureResource(T incense) {
                return growth.test(incense) ? GeneratedMod.loc("textures/block/growth_incense.png") : super.getTextureResource(incense);
            }
        };
    }

    static final class BlockRenderer extends GeoBlockRenderer<SoulIncenseBlockEntity> {
        BlockRenderer() { super(model(be -> be.getBlockState().is(cn.blockforge.generated.neoforgeworneoforgewo.ModBlocks.GROWTH_INCENSE.get()))); }
    }

    static final class ItemRenderer extends GeoItemRenderer<SoulIncenseItem> {
        ItemRenderer() { super(model(item -> item.getBlock() == cn.blockforge.generated.neoforgeworneoforgewo.ModBlocks.GROWTH_INCENSE.get())); }
        @Override
        public void preRender(PoseStack pose, SoulIncenseItem item, BakedGeoModel model, MultiBufferSource buffers,
                              VertexConsumer buffer, boolean reRender, float partialTick, int light, int overlay, int colour) {
            this.itemRenderTranslations = new Matrix4f(pose.last().pose());
            if (!reRender) pose.translate(0.5F, 0.2890625F, 0.5F);
        }
    }
}
