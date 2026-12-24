package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ShoggothMarrowEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;

final class ShoggothBossBar {
    private static final ResourceLocation FRAME = GeneratedMod.loc("textures/gui/shoggoth_bar.png");
    private static final ResourceLocation FILL = GeneratedMod.loc("textures/gui/shoggoth_bar_fill.png");
    private static final ResourceLocation SHIELD = GeneratedMod.loc("textures/gui/shoggoth_bar_shield.png");

    static void render(CustomizeGuiOverlayEvent.BossEventProgress event) {
        var boss = event.getBossEvent();
        if (!(boss.getName().getContents() instanceof TranslatableContents name)
                || !name.getKey().equals(ShoggothMarrowEntity.BAR_KEY)) return;
        event.setCanceled(true);
        event.setIncrement(49);
        var gui = event.getGuiGraphics();
        int center = gui.guiWidth() / 2, y = event.getY();
        var pose = gui.pose();
        pose.pushPose();
        pose.translate(center, y - 5, 0);
        pose.scale(0.8F, 0.8F, 1);
        gui.drawCenteredString(Minecraft.getInstance().font, boss.getName(), 0, 0, 0xFFFFFF);
        pose.popPose();

        pose.pushPose();
        pose.translate(center, y, 0);
        pose.scale(1.25F, 1.25F, 1);
        RenderSystem.enableBlend();
        gui.blit(FRAME, -64, 0, 0f, 0f, 128, 32, 128, 32);
        int width = Math.round(99 * Mth.clamp(boss.getProgress(), 0, 1));
        if (width > 0) gui.blit(FILL, -50, 18, 14f, 18f, width, 4, 128, 32);
        Object[] args = name.getArgs();
        if (args.length >= 3 && args[1] instanceof String remaining && args[2] instanceof String total) {
            try {
                int live = Integer.parseInt(remaining), max = Integer.parseInt(total);
                if (live > 0 && max >= live && max <= 6) {
                    for (int i = 0; i < live; i++) {
                        int start = i * 99 / max;
                        int end = (i + 1) * 99 / max - (i + 1 < max ? 1 : 0);
                        gui.blit(SHIELD, -50 + start, 18, 14f + start, 18f, end - start, 4, 128, 32);
                    }
                }
            } catch (NumberFormatException ignored) { }
        }
        RenderSystem.disableBlend();
        pose.popPose();
    }
}
