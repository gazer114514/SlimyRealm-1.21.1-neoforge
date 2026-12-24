package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.items.GelItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.QuiverItem;
import cn.blockforge.generated.neoforgeworneoforgewo.menu.QuiverMenu;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class QuiverScreen extends AbstractContainerScreen<QuiverMenu> {
    public QuiverScreen(QuiverMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
    }

    @Override protected void renderLabels(GuiGraphics graphics, int x, int y) {
        graphics.drawString(font, title, 8, 6, 0x404040, false);
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int x, int y) {
        graphics.blit(GeneratedMod.loc("textures/gui/quiver.png"), leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);
        var stack = menu.displayStack();
        int pixels = (QuiverItem.points(stack) + 1) / 2;
        if (pixels > 0) graphics.fill(leftPos + 113, topPos + 50 - pixels, leftPos + 118, topPos + 50,
                0xff000000 | QuiverItem.effects(stack).getColor());
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(111, 17, 9, 34, mouseX, mouseY)) {
            var stack = menu.displayStack();
            var lines = new ArrayList<Component>();
            lines.add(Component.translatable("tooltip." + GeneratedMod.MOD_ID + ".quiver.capacity", QuiverItem.points(stack), 64));
            QuiverItem.effects(stack).forEachEffect(e -> lines.add(GelItem.effectLine(e)));
            graphics.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY);
        }
    }
}
