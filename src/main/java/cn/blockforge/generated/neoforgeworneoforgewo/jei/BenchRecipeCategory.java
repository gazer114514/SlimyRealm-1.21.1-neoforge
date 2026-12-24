package cn.blockforge.generated.neoforgeworneoforgewo.jei;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import cn.blockforge.generated.neoforgeworneoforgewo.blockentity.SlimeResearchBenchBlockEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.menu.BenchRecipe;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 史莱姆研究台在 JEI 里的配方分类：
 * 左边竖条 = 这条配方要消耗的糖（悬停直接说"需要 N 个糖"，不写糖值）；
 * 中间固定 4 个合成槽（和研究台一样：一槽一个材料，没用到的槽也画出来保持 4 个）；
 * 槽里给了多种示例物品时（比如任意药水、任意二级凝胶）JEI 会自动来回切换；
 * 箭头用静态的；右边出成品。
 */
public class BenchRecipeCategory implements IRecipeCategory<BenchRecipe> {
    public static final RecipeType<BenchRecipe> TYPE =
            RecipeType.create(GeneratedMod.MOD_ID, "slime_research_bench", BenchRecipe.class);

    private static final int WIDTH = 122;
    private static final int HEIGHT = 50;
    /** 糖值竖条（贴左侧，和研究台界面里的试管同色同向） */
    private static final int BAR_X = 2, BAR_Y = 8, BAR_W = 3, BAR_H = 30;
    /** 2x2 合成格：固定 4 个槽位 */
    private static final int GRID_X = 14, GRID_Y = 6, SLOT_STEP = 18;
    private static final int ARROW_X = 56, ARROW_Y = 15;
    private static final int OUTPUT_X = 88, OUTPUT_Y = 15;

    private static final int BAR_BG_COLOR = 0xFF3A3A3A;   // 试管底色
    private static final int BAR_FILL_COLOR = 0xFFFFE24A; // 糖值黄（和研究台界面一致）

    private final IGuiHelper guiHelper;
    private final IDrawable icon;
    private final IDrawableStatic arrow;

    public BenchRecipeCategory(IGuiHelper guiHelper) {
        this.guiHelper = guiHelper;
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.SLIME_RESEARCH_BENCH.get()));
        // 静态箭头（不是熔炉那种会动的）
        this.arrow = guiHelper.getRecipeArrow();
    }

    @Override
    public RecipeType<BenchRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei." + GeneratedMod.MOD_ID + ".bench");
    }

    @Override
    public @Nullable IDrawable getBackground() {
        return guiHelper.createBlankDrawable(WIDTH, HEIGHT);
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, BenchRecipe recipe, IFocusGroup focuses) {
        // 固定 4 个合成槽（空槽也画出来）；一个步骤要几个材料就占几个槽，每槽 1 个
        List<List<ItemStack>> slots = recipe.displaySlots();
        for (int i = 0; i < 4; i++) {
            var slot = builder.addSlot(RecipeIngredientRole.INPUT, GRID_X + (i % 2) * SLOT_STEP,
                            GRID_Y + (i / 2) * SLOT_STEP)
                    .setStandardSlotBackground();
            if (i < slots.size()) {
                slot.addItemStacks(slots.get(i));
            }
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X, OUTPUT_Y)
                .setOutputSlotBackground()
                .addItemStacks(recipe.displayOutputs());
    }

    @Override
    public void draw(BenchRecipe recipe, IRecipeSlotsView recipeSlotsView,
                     GuiGraphics guiGraphics, double mouseX, double mouseY) {
        arrow.draw(guiGraphics, ARROW_X, ARROW_Y);
        // 糖值竖条：底色 + 按"这条配方要消耗的糖值"占满管的比例填充（不写文字）
        guiGraphics.fill(BAR_X - 1, BAR_Y - 1, BAR_X + BAR_W + 1, BAR_Y + BAR_H + 1, BAR_BG_COLOR);
        int need = recipe.sugarCost();
        int filled = Math.max(1, Math.round(need * (float) BAR_H / SlimeResearchBenchBlockEntity.MAX_SUGAR));
        guiGraphics.fill(BAR_X, BAR_Y + BAR_H - filled, BAR_X + BAR_W, BAR_Y + BAR_H, BAR_FILL_COLOR);
    }

    @Override
    public List<Component> getTooltipStrings(BenchRecipe recipe, IRecipeSlotsView recipeSlotsView,
                                             double mouseX, double mouseY) {
        List<Component> lines = new ArrayList<>();
        if (mouseX >= BAR_X - 3 && mouseX <= BAR_X + BAR_W + 3
                && mouseY >= BAR_Y - 3 && mouseY <= BAR_Y + BAR_H + 3) {
            // 直接说要多少糖（1 个糖 = 2 点糖值），不说糖值
            int sugarItems = (recipe.sugarCost() + SlimeResearchBenchBlockEntity.SUGAR_PER_ITEM - 1)
                    / SlimeResearchBenchBlockEntity.SUGAR_PER_ITEM;
            lines.add(Component.translatable("jei." + GeneratedMod.MOD_ID + ".sugar_need", sugarItems));
        }
        if (recipe.displayNoteKey() != null
                && mouseX >= GRID_X - 2 && mouseX <= GRID_X + 2 * SLOT_STEP + 2
                && mouseY >= GRID_Y - 2 && mouseY <= GRID_Y + 2 * SLOT_STEP + 2) {
            lines.add(Component.translatable("jei." + GeneratedMod.MOD_ID + "." + recipe.displayNoteKey()));
        }
        return lines;
    }
}
