package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.blockentity.SlimeResearchBenchBlockEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.menu.SlimeResearchBenchMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * 史莱姆研究台界面：贴图是用户给的 176x166 桌面图（textures/gui/slime_research_bench.png）。
 * 代码只负责动态部分：糖值条的填充（不显示数字、也不画界面标题文字），以及摆了有效配方时的提示色——
 *   糖值够：从糖面顶部往下，把"这次将要消耗"的那一截画成黄色；
 *   糖值不够：在当前填充顶端往上补一段红色的"还缺多少"。
 */
public class SlimeResearchBenchScreen extends AbstractContainerScreen<SlimeResearchBenchMenu> {
    private static final ResourceLocation TEXTURE = GeneratedMod.loc("textures/gui/slime_research_bench.png");

    /** 糖值条填充区：严格贴着贴图里试管的内腔（x 35..37，y 21..53，共 3x33 像素），
     *  试管本身不动，只让代码画的"糖"填在里面 */
    private static final int BAR_X = 35, BAR_Y = 21, BAR_W = 3, BAR_H = 33;
    private static final int SUGAR_COLOR = 0xFFF9F0DC;   // 糖：淡奶白（比之前再减淡一档）
    private static final int CONSUME_COLOR = 0xFFFFE24A; // 黄色：这次合成将要消耗的糖值
    private static final int DEFICIT_COLOR = 0xFFFF5540; // 红色：还缺的糖值

    public SlimeResearchBenchScreen(SlimeResearchBenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        // 必须显式传贴图真实尺寸 176x166：7 参数版 blit 默认按 256x256 采样，会只显示左上角一小块
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0.0F, 0.0F,
                this.imageWidth, this.imageHeight, 176, 166);

        int max = SlimeResearchBenchBlockEntity.MAX_SUGAR;
        int sugar = this.menu.getSugar();
        int filled = Math.round(sugar * (float) BAR_H / max);
        int fillTop = BAR_Y + BAR_H - filled; // 当前糖面（白色条的顶边）
        if (filled > 0) {
            graphics.fill(this.leftPos + BAR_X, this.topPos + fillTop,
                    this.leftPos + BAR_X + BAR_W, this.topPos + BAR_Y + BAR_H, SUGAR_COLOR);
        }

        int need = this.menu.getRecipeSugarCost();
        if (need > 0) {
            if (sugar >= need) {
                // 糖值够：从糖面顶部往下，把将要消耗的 need 点画成黄色（合成时糖就是从上面减掉的）
                int h = Math.max(1, Math.round(need * (float) BAR_H / max));
                int yellowTop = filled > 0 ? fillTop : BAR_Y + BAR_H - h;
                int yellowBottom = Math.min(yellowTop + h, BAR_Y + BAR_H);
                graphics.fill(this.leftPos + BAR_X, this.topPos + yellowTop,
                        this.leftPos + BAR_X + BAR_W, this.topPos + yellowBottom, CONSUME_COLOR);
            } else {
                // 糖值不够：在当前填充顶端往上补一段红色的"还缺 need - sugar 点"
                int deficit = Math.max(1, Math.round((need - sugar) * (float) BAR_H / max));
                graphics.fill(this.leftPos + BAR_X, this.topPos + Math.max(BAR_Y, fillTop - deficit),
                        this.leftPos + BAR_X + BAR_W, this.topPos + fillTop, DEFICIT_COLOR);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // 按要求不画"史莱姆研究台"标题文字（空实现顺便屏蔽父类默认画的标题/物品栏文字）
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        // 1.21.1 起，容器界面的物品悬浮提示不再由父类自动画，
        // 必须像原版工作台那样在 render 末尾自己调用一次（否则悬停任何物品都不显示名字）。
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
