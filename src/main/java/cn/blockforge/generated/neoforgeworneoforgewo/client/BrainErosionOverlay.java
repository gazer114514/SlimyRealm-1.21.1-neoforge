package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.ModEffects;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

final class BrainErosionOverlay {
    private static final ResourceLocation[] TENTACLES = {
            GeneratedMod.loc("textures/gui/brain_tentacle_small.png"),
            GeneratedMod.loc("textures/gui/brain_tentacle_medium.png"),
            GeneratedMod.loc("textures/gui/brain_tentacle_large.png")
    };
    private static final float[] TENTACLE_OPACITIES = {0.35F, 0.50F, 0.65F};
    private static final ResourceLocation VEINS = GeneratedMod.loc("textures/gui/brain_veins.png");
    private static final int VEINS_WIDTH = 160;
    private static final int VEINS_HEIGHT = 90;
    private static final int VEINS_PERIOD = 40;

    static void render(RenderGuiEvent.Pre event) {
        var client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) return;
        var effect = client.player.getEffect(ModEffects.BRAIN_EROSION);
        if (effect == null) return;
        float time = client.player.tickCount + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float fade = effect.isInfiniteDuration() ? 1 : Mth.clamp(effect.getDuration() / 20F, 0, 1);
        GuiGraphics gui = event.getGuiGraphics();
        int w = gui.guiWidth(), h = gui.guiHeight();
        var pose = gui.pose();

        // 从底到顶：品红滤镜、血管、黑边、触手。
        gui.fill(0, 0, w, h, 0x1AFF00FF);
        gui.flush();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // 以同一比例放大到盖满屏幕，从正中取景；多出的部分在画面外。
        float cover = Math.max((float) w / VEINS_WIDTH, (float) h / VEINS_HEIGHT);
        float opacity = 0.29F - 0.11F * Mth.cos((time % VEINS_PERIOD) * Mth.TWO_PI / VEINS_PERIOD);
        gui.setColor(1, 1, 1, opacity);
        pose.pushPose();
        pose.translate((w - VEINS_WIDTH * cover) * 0.5F, (h - VEINS_HEIGHT * cover) * 0.5F, 0);
        pose.scale(cover, cover, 1);
        gui.blit(VEINS, 0, 0, 0F, 0F, VEINS_WIDTH, VEINS_HEIGHT, VEINS_WIDTH, VEINS_HEIGHT);
        pose.popPose();
        gui.setColor(1, 1, 1, 1);

        int shortSide = Math.max(1, Math.min(w, h));
        int band = Math.max(1, Math.round(shortSide * 0.34F));
        int shade = ((int)(fade * Math.min(248, 207 + effect.getAmplifier() * 15))) << 24;
        gui.fillGradient(0, 0, w, band, shade, 0);
        gui.fillGradient(0, h - band, w, h, 0, shade);
        pose.pushPose();
        pose.translate(band, 0, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(90));
        gui.fillGradient(0, 0, h, band, 0, shade);
        pose.popPose();
        pose.pushPose();
        pose.translate(w, 0, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(90));
        gui.fillGradient(0, 0, h, band, shade, 0);
        pose.popPose();

        gui.flush();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        int tentaclesPerShortEdge = effect.getAmplifier() >= 1 ? 16 : 10;
        float size = shortSide * 0.37F;
        float retraction = size * (0.09F + 0.35F * (1 - fade));
        for (int edge = 0; edge < 4; edge++) {
            boolean horizontal = edge % 2 == 0;
            int length = horizontal ? w : h;
            int count = Mth.clamp(Math.round((float) tentaclesPerShortEdge * length / shortSide),
                    tentaclesPerShortEdge, tentaclesPerShortEdge * 4);
            for (int i = 0; i < count; i++) {
                int variant = (i + edge) % TENTACLES.length;
                float phase = time * (0.08F + (i % 4) * 0.017F) + i * 1.7F + edge * 2.3F;
                float stretch = 1F + 0.22F * Mth.sin(phase);
                float along = length * (i + 0.5F) / count + size * 0.06F * Mth.sin(phase * 1.6F);
                float x = horizontal ? along : edge == 1 ? -retraction : w + retraction;
                float y = !horizontal ? along : edge == 0 ? h + retraction : -retraction;
                float tilt = i % 2 == 0 ? -15F : 15F;
                float sway = 10F * Mth.sin(phase * 2.4F);
                float cornerWeight = 1 - Mth.clamp(Math.min(along, length - along) / (shortSide * 0.33F), 0, 1);
                cornerWeight = cornerWeight * cornerWeight * (3 - 2 * cornerWeight);
                float baseAngle = edge * 90F;
                // 触手尖端默认朝上，靠近角落时斜向屏幕中心，仍保留摇晃。
                float towardCenter = (float) Math.toDegrees(Math.atan2(w * 0.5F - x, y - h * 0.5F));
                float angle = baseAngle + Mth.lerp(cornerWeight, tilt, Mth.wrapDegrees(towardCenter - baseAngle)) + sway;
                gui.setColor(1, 1, 1, TENTACLE_OPACITIES[variant] * fade);
                pose.pushPose();
                pose.translate(x, y, 0);
                pose.mulPose(Axis.ZP.rotationDegrees(angle));
                // 从根部沿触手自身方向伸缩，宽度不随伸缩变化。
                pose.scale((i % 2 == 0 ? -1 : 1) * size / 64, size * stretch / 64, 1);
                gui.blit(TENTACLES[variant], -32, -64, 0F, 0F, 64, 64, 64, 64);
                pose.popPose();
            }
        }
        gui.flush();
        gui.setColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
    }
}
