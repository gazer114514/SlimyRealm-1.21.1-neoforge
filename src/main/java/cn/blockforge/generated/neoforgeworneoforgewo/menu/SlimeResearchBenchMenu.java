package cn.blockforge.generated.neoforgeworneoforgewo.menu;

import cn.blockforge.generated.neoforgeworneoforgewo.ModMenuTypes;
import cn.blockforge.generated.neoforgeworneoforgewo.blockentity.SlimeResearchBenchBlockEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 史莱姆研究台菜单。槽位坐标与界面贴图（textures/gui/slime_research_bench.png）一一对应：
 *   0..3 合成格 2x2（培养皿里 → 63,6 / 81,6 / 63,24 / 81,24）
 *   4   糖槽（试管底座下方 → 63,52）
 *   5   成品槽（烧瓶正中 → 137,24）
 *   玩家背包三行 84/102/120、快捷栏 142（贴图面板格子就画在这些行上，差 1 行就会错位）
 * 糖值通过 ContainerData 同步给客户端画糖值条。
 */
public class SlimeResearchBenchMenu extends AbstractContainerMenu {
    private static final int GRID_COUNT = 4;
    private static final int BENCH_SLOTS = 6;

    /** 服务端为方块实体；客户端为 null（成品显示靠同步过来的槽内容） */
    @Nullable
    private final SlimeResearchBenchBlockEntity bench;
    private final Container container;
    private final ContainerData sugarData;

    /** 客户端构造：菜单类型注册时用的入口，buf 里没有额外数据。 */
    public SlimeResearchBenchMenu(int windowId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(windowId, inventory, new SimpleContainerData(1));
    }

    /** 客户端用：无方块实体，容器是同步镜像。 */
    public SlimeResearchBenchMenu(int windowId, Inventory inventory, ContainerData sugarData) {
        this(windowId, inventory, sugarData, null, new SimpleContainer(BENCH_SLOTS));
    }

    /** 服务端用：直接操作方块实体的容器。 */
    public SlimeResearchBenchMenu(int windowId, Inventory inventory, ContainerData sugarData,
                                  SlimeResearchBenchBlockEntity bench) {
        this(windowId, inventory, sugarData, bench, bench.getContainer());
    }

    private SlimeResearchBenchMenu(int windowId, Inventory inventory, ContainerData sugarData,
                                   @Nullable SlimeResearchBenchBlockEntity bench, Container container) {
        super(ModMenuTypes.SLIME_RESEARCH_BENCH.get(), windowId);
        this.bench = bench;
        this.container = container;
        this.sugarData = sugarData;

        // ===== 研究台槽位 =====
        addSlot(new GelGridSlot(container, 0, 63, 6));
        addSlot(new GelGridSlot(container, 1, 81, 6));
        addSlot(new GelGridSlot(container, 2, 63, 24));
        addSlot(new GelGridSlot(container, 3, 81, 24));
        addSlot(new SugarSlot(container, 4, 63, 52));
        addSlot(new GelResultSlot(container, 5, 137, 24));

        // ===== 玩家背包（坐标对准贴图下半面板画好的格子行） =====
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }

        addDataSlots(sugarData);
    }

    public int getSugar() {
        return sugarData.get(0);
    }

    /** 离研究台太远（超过 8 格）就自动关闭界面，和原版工作台一致。 */
    @Override
    public boolean stillValid(Player player) {
        if (bench == null) {
            return true;
        }
        return player.distanceToSqr(bench.getBlockPos().getX() + 0.5, bench.getBlockPos().getY() + 0.5,
                bench.getBlockPos().getZ() + 0.5) <= 64.0;
    }

    @Override
    public void broadcastChanges() {
        if (bench != null) {
            updateResult();
        }
        super.broadcastChanges();
    }

    @Override
    public void slotsChanged(Container changed) {
        if (bench != null) {
            updateResult();
        }
        super.slotsChanged(changed);
    }

    /** 重算虚拟成品：合成格摆出了某条研究台配方、且糖值够它的消耗 → 显示成品。 */
    private void updateResult() {
        ItemStack result = computeResult();
        ItemStack current = container.getItem(SlimeResearchBenchBlockEntity.SLOT_RESULT);
        if (!ItemStack.matches(current, result)) {
            container.setItem(SlimeResearchBenchBlockEntity.SLOT_RESULT, result);
        }
    }

    private ItemStack computeResult() {
        BenchRecipe.Match match = BenchRecipe.match(container, GRID_COUNT);
        if (match == null || getSugar() < match.recipe().sugarCost()) {
            return ItemStack.EMPTY;
        }
        ItemStack result = match.recipe().result().build(container, match.take());
        return result == null ? ItemStack.EMPTY : result;
    }

    /**
     * 当前命中的研究台配方（只看摆了什么，不看糖值够不够）。
     * 服务端读方块实体容器、客户端读同步镜像都行，界面用它画糖值条的黄/红提示。
     */
    @Nullable
    private BenchRecipe.Match currentMatch() {
        return BenchRecipe.match(container, GRID_COUNT);
    }

    /** 合成格已摆出有效配方（糖值够不够另说）。界面糖值条据此画"将消耗/还缺"提示。 */
    public boolean hasValidRecipe() {
        return currentMatch() != null;
    }

    /** 当前配方要消耗的糖值（没摆出配方返回 0）。 */
    public int getRecipeSugarCost() {
        BenchRecipe.Match match = currentMatch();
        return match == null ? 0 : match.recipe().sugarCost();
    }

    /** 取出成品时真正扣料：每个用上的槽位各扣 1 个，糖值 -= 配方消耗，返还物品（如灵魂玻璃瓶）进玩家背包。 */
    private void consumeCraft(Player player) {
        if (bench == null) {
            return;
        }
        BenchRecipe.Match match = BenchRecipe.match(container, GRID_COUNT);
        if (match == null || getSugar() < match.recipe().sugarCost()) {
            return;
        }
        match.recipe().consume(container, GRID_COUNT, player);
        bench.setSugar(bench.getSugar() - match.recipe().sugarCost());
        updateResult();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index == SlimeResearchBenchBlockEntity.SLOT_RESULT) {
                // 成品槽不支持 shift 连取，手动点击取出
                return ItemStack.EMPTY;
            }
            if (index < BENCH_SLOTS) {
                // 研究台 → 背包
                if (!moveItemStackTo(stack, BENCH_SLOTS, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stack, result);
            } else {
                // 背包 → 研究台：研究材料进合成格，糖进糖槽，其余不动
                if (BenchRecipe.isIngredient(stack)) {
                    if (!moveItemStackTo(stack, 0, GRID_COUNT, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (SlimeResearchBenchBlockEntity.sugarValue(stack) > 0) {
                    if (!moveItemStackTo(stack, 4, 5, false)) {
                        return ItemStack.EMPTY;
                    }
                } else {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stack, result);
            }
            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    /** 合成格：只收研究台配方的材料；一次合成每个槽位只消耗一个，所以每格最多放 1 个。 */
    static class GelGridSlot extends Slot {
        GelGridSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return BenchRecipe.isIngredient(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    /** 糖槽：只收能换算糖值的物品。 */
    static class SugarSlot extends Slot {
        SugarSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return SlimeResearchBenchBlockEntity.sugarValue(stack) > 0;
        }
    }

    /** 成品槽：不能往里放东西，取出时扣原料和糖值。 */
    class GelResultSlot extends Slot {
        GelResultSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
            consumeCraft(player);
        }
    }
}
