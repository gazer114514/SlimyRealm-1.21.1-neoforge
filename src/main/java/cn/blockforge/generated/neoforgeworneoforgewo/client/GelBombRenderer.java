package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.GelBombEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

final class GelBombRenderer extends EntityRenderer<GelBombEntity> {
    private static final ModelResourceLocation FLYING = model("gel_bomb_flying");
    private static final ModelResourceLocation ATTACHED = model("gel_bomb_attached");
    private static final ModelResourceLocation BURNING_FLYING = model("burning_gel_bomb_flying");
    private static final ModelResourceLocation BURNING_ATTACHED = model("burning_gel_bomb_attached");

    GelBombRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    static void registerModels(net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional event) {
        event.register(FLYING);
        event.register(ATTACHED);
        event.register(BURNING_FLYING);
        event.register(BURNING_ATTACHED);
    }

    private static ModelResourceLocation model(String name) {
        return ModelResourceLocation.standalone(GeneratedMod.loc("entity/" + name));
    }

    @Override
    public void render(GelBombEntity bomb, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        ModelResourceLocation model;
        if (bomb.isAttached()) {
            model = bomb.isBurningGel() ? BURNING_ATTACHED : ATTACHED;
            // 模型的局部 +Y 指向方块表面外侧。地面放置保持原方向。
            switch (bomb.attachedFace()) {
                case DOWN -> pose.mulPose(Axis.XP.rotationDegrees(180));
                case NORTH -> pose.mulPose(Axis.XP.rotationDegrees(-90));
                case SOUTH -> pose.mulPose(Axis.XP.rotationDegrees(90));
                case WEST -> pose.mulPose(Axis.ZP.rotationDegrees(90));
                case EAST -> pose.mulPose(Axis.ZP.rotationDegrees(-90));
                case UP -> { }
            }
        } else {
            model = bomb.isBurningGel() ? BURNING_FLYING : FLYING;
            pose.translate(0, 0.08, 0);
            var velocity = bomb.getDeltaMovement().normalize();
            if (velocity.lengthSqr() > 0) {
                pose.mulPose(new Quaternionf().rotationTo(0, 0, -1, (float) velocity.x, (float) velocity.y, (float) velocity.z));
            }
        }
        pose.translate(-0.5, -0.5, -0.5);
        var minecraft = Minecraft.getInstance();
        var baked = minecraft.getModelManager().getModel(model);
        minecraft.getItemRenderer().renderModelLists(baked, ItemStack.EMPTY, light, OverlayTexture.NO_OVERLAY,
                pose, buffers.getBuffer(RenderType.cutout()));
        pose.popPose();
        super.render(bomb, yaw, partialTick, pose, buffers, light);
    }

    private static BlockPos lightSample(GelBombEntity bomb, BlockPos defaultPos) {
        if (!bomb.isAttached()) return defaultPos;
        // 从贴附面的外侧取光，避免倒挂时从天花板内部取光。
        Vec3 outward = Vec3.atLowerCornerOf(bomb.attachedFace().getNormal());
        return BlockPos.containing(bomb.position().add(outward.scale(0.125)));
    }

    @Override
    protected int getSkyLightLevel(GelBombEntity bomb, BlockPos pos) {
        return super.getSkyLightLevel(bomb, lightSample(bomb, pos));
    }

    @Override
    protected int getBlockLightLevel(GelBombEntity bomb, BlockPos pos) {
        int light = super.getBlockLightLevel(bomb, lightSample(bomb, pos));
        return bomb.isBurningGel() ? Math.max(14, light) : light;
    }

    @Override
    public ResourceLocation getTextureLocation(GelBombEntity bomb) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
