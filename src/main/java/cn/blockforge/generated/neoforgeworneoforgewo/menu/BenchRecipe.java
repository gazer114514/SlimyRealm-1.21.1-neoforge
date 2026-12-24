package cn.blockforge.generated.neoforgeworneoforgewo.menu;

import cn.blockforge.generated.neoforgeworneoforgewo.ModDataComponents;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import cn.blockforge.generated.neoforgeworneoforgewo.items.GelItem;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import org.jetbrains.annotations.Nullable;

/**
 * 史莱姆研究台的配方表（全部写在代码里，糖值消耗各不相同）。
 *
 * 匹配规则（严格）：合成格共 4 个槽位，一次合成中每个槽位只消耗一个物品——
 * 每一步需要的数量，必须由"各自恰好放着一个该材料"的不同槽位来凑；
 * 格子里凡是摆了配方没用到的小堆物品（哪怕数量只差 1），整条配方都不成立。
 * 这样放 3 个凝胶不会再误按 2 个的配方合成，避免不同配方互相串。
 * 取出成品时才真正扣料、扣糖值；配了"返还物品"的配方会把返还件直接塞回玩家背包。
 *
 * 1. 凝胶x2 @2糖  = 凝胶x3
 * 2. 凝胶x2 + 沙子x1 @10糖 = 风化凝胶x1
 * 3. 凝胶x2 + 雪块x1 @10糖 = 冰晶凝胶x1
 * 4. 凝胶x2 + 蜘蛛眼x1 @10糖 = 剧毒凝胶x1
 * 5. 凝胶x2 + 紫水晶x1 @10糖 = 矿石凝胶x1
 * 6. 凝胶x2 + 紫颂果x1 @10糖 = 末影凝胶x1
 * 7. 凝胶x2 + 灵魂水瓶x1 @10糖 = 水凝胶x1（消耗灵魂水瓶，返还一个灵魂玻璃瓶到背包）
 * 8. 渍药凝胶x1 + 任意药水x1 @16糖 = 渍药凝胶（吸收了药水效果）x1
 * 9. 渍药凝胶（吸收了效果）x1 + 灵魂水瓶x1 @16糖 = 药水（复制该效果）x1（消耗灵魂水瓶，不返还瓶子）
 * 10. 凝胶x2 + 一级凝胶x1 @2糖 = 该凝胶x2（复制/增产，邪恶淤泥不参与）
 * 11. 凝胶x2 + 二级凝胶x1 + 邪恶淤泥x1 @2糖 = 该二级凝胶x2
 *     （二级凝胶 = 蓝名：渍药凝胶/邪恶淤泥/极光凝胶/灵魂凝胶；邪恶淤泥本身无法被复制）
 */
public record BenchRecipe(List<Step> steps, int sugarCost, Result result,
                          List<List<ItemStack>> displaySlots, List<ItemStack> displayOutputs,
                          @Nullable String displayNoteKey, @Nullable ItemStack returnToPlayer) {

    /** 一个材料步骤：test 判定物品、count 需要几个（每个必须由单独一个槽位各提供 1 个）。 */
    public record Step(Predicate<ItemStack> test, int count) {
        static Step of(Predicate<ItemStack> test, int count) {
            return new Step(test, count);
        }
    }

    /** 成品计算：拿不到合适结果就返回 null（配方视为不成立）。 */
    public interface Result {
        @Nullable ItemStack build(Container grid, int[] take);
    }

    /** 匹配结果：命中的配方 + 每格分配到的数量。 */
    public record Match(BenchRecipe recipe, int[] take) {}

    // ===== 材料判定 =====
    public static final Predicate<ItemStack> GEL = s -> s.is(ModItems.GEL.get());
    private static final Predicate<ItemStack> ANY_GEL = s -> s.getItem() instanceof GelItem;
    /** 二级凝胶（蓝名）：渍药凝胶、极光凝胶、灵魂凝胶。邪恶淤泥是二级材料但不算凝胶，单独判定。 */
    public static final Predicate<ItemStack> TIER2_GEL = s ->
            s.is(ModItems.MEDICINAL_GEL.get()) || s.is(ModItems.AURORA_GEL.get()) || s.is(ModItems.SOUL_GEL.get());
    private static final Predicate<ItemStack> EVIL_SLUDGE = s -> s.is(ModItems.EVIL_SLUDGE.get());
    private static final Predicate<ItemStack> OTHER_GEL =
            ANY_GEL.and(s -> !s.is(ModItems.GEL.get()) && !TIER2_GEL.test(s));
    private static final Predicate<ItemStack> MEDICINAL = s -> s.is(ModItems.MEDICINAL_GEL.get());
    private static final Predicate<ItemStack> ABSORBED_MEDICINAL =
            MEDICINAL.and(s -> s.has(ModDataComponents.ABSORBED_POTION.get()));
    private static final Predicate<ItemStack> SOUL_WATER_BOTTLE = s -> s.is(ModItems.SOUL_WATER_BOTTLE.get());
    private static final Predicate<ItemStack> ANY_POTION =
            s -> s.is(Items.POTION) || s.is(Items.SPLASH_POTION) || s.is(Items.LINGERING_POTION);

    /** JEI 展示用的示例药水：吸收/复制两条配方里药水槽会把这些来回切换，表示"任意药水都行"。 */
    private static final List<Holder<Potion>> SAMPLE_POTIONS = List.of(
            Potions.WATER_BREATHING, Potions.NIGHT_VISION, Potions.SWIFTNESS,
            Potions.FIRE_RESISTANCE, Potions.LEAPING, Potions.HEALING, Potions.SLOWNESS);

    // ===== 配方表（越具体越靠前；通用复制放最后）=====
    public static final List<BenchRecipe> RECIPES = List.of(
            new BenchRecipe(List.of(Step.of(GEL, 2)), 2,
                    (grid, take) -> new ItemStack(ModItems.GEL.get(), 3),
                    List.of(slot(ModItems.GEL.get()), slot(ModItems.GEL.get())),
                    List.of(new ItemStack(ModItems.GEL.get(), 3)), null, null),
            new BenchRecipe(List.of(Step.of(GEL, 2), Step.of(s -> s.is(Items.SAND), 1)), 10,
                    (grid, take) -> new ItemStack(ModItems.WEATHERED_GEL.get(), 1),
                    List.of(slot(ModItems.GEL.get()), slot(ModItems.GEL.get()), slot(Items.SAND)),
                    List.of(new ItemStack(ModItems.WEATHERED_GEL.get())), null, null),
            new BenchRecipe(List.of(Step.of(GEL, 2), Step.of(s -> s.is(Items.SNOW_BLOCK), 1)), 10,
                    (grid, take) -> new ItemStack(ModItems.ICE_CRYSTAL_GEL.get(), 1),
                    List.of(slot(ModItems.GEL.get()), slot(ModItems.GEL.get()), slot(Items.SNOW_BLOCK)),
                    List.of(new ItemStack(ModItems.ICE_CRYSTAL_GEL.get())), null, null),
            new BenchRecipe(List.of(Step.of(GEL, 2), Step.of(s -> s.is(Items.SPIDER_EYE), 1)), 10,
                    (grid, take) -> new ItemStack(ModItems.TOXIC_GEL.get(), 1),
                    List.of(slot(ModItems.GEL.get()), slot(ModItems.GEL.get()), slot(Items.SPIDER_EYE)),
                    List.of(new ItemStack(ModItems.TOXIC_GEL.get())), null, null),
            new BenchRecipe(List.of(Step.of(GEL, 2), Step.of(s -> s.is(Items.AMETHYST_SHARD), 1)), 10,
                    (grid, take) -> new ItemStack(ModItems.ORE_GEL.get(), 1),
                    List.of(slot(ModItems.GEL.get()), slot(ModItems.GEL.get()), slot(Items.AMETHYST_SHARD)),
                    List.of(new ItemStack(ModItems.ORE_GEL.get())), null, null),
            new BenchRecipe(List.of(Step.of(GEL, 2), Step.of(s -> s.is(Items.CHORUS_FRUIT), 1)), 10,
                    (grid, take) -> new ItemStack(ModItems.ENDER_GEL.get(), 1),
                    List.of(slot(ModItems.GEL.get()), slot(ModItems.GEL.get()), slot(Items.CHORUS_FRUIT)),
                    List.of(new ItemStack(ModItems.ENDER_GEL.get())), null, null),
            // 水凝胶：消耗灵魂水瓶，往玩家背包返还一个灵魂玻璃瓶
            new BenchRecipe(List.of(Step.of(GEL, 2), Step.of(SOUL_WATER_BOTTLE, 1)), 10,
                    (grid, take) -> new ItemStack(ModItems.HYDROGEL.get(), 1),
                    List.of(slot(ModItems.GEL.get()), slot(ModItems.GEL.get()), slot(ModItems.SOUL_WATER_BOTTLE.get())),
                    List.of(new ItemStack(ModItems.HYDROGEL.get())),
                    "jei_note_soul_bottle", new ItemStack(ModItems.SOUL_BOTTLE.get())),
            // 渍药凝胶吸收药水：成品带上那瓶药水的全部效果数据（药水槽在 JEI 里循环展示多种示例）
            new BenchRecipe(List.of(Step.of(MEDICINAL, 1), Step.of(ANY_POTION, 1)), 16,
                    (grid, take) -> absorbPotion(grid, take),
                    List.of(slot(ModItems.MEDICINAL_GEL.get()), potionSlots()),
                    absorbedSamples(), "jei_note_absorb", null),
            // 吸收过的渍药凝胶 + 灵魂水瓶 → 复制出一瓶同样效果的药水（消耗灵魂水瓶，不返还瓶子）
            new BenchRecipe(List.of(Step.of(ABSORBED_MEDICINAL, 1), Step.of(SOUL_WATER_BOTTLE, 1)), 16,
                    (grid, take) -> releasePotion(grid, take),
                    List.of(absorbedSlots(), slot(ModItems.SOUL_WATER_BOTTLE.get())),
                    potionStacks(), "jei_note_release", null),
            // 一级凝胶复制增产：2 个普通凝胶 + 1 个一级凝胶 → 2 个那个凝胶（展示用冰晶凝胶举例）
            new BenchRecipe(List.of(Step.of(GEL, 2), Step.of(OTHER_GEL, 1)), 2,
                    (grid, take) -> duplicateGel(grid, take, OTHER_GEL),
                    List.of(slot(ModItems.GEL.get()), slot(ModItems.GEL.get()), slot(ModItems.ICE_CRYSTAL_GEL.get())),
                    List.of(new ItemStack(ModItems.ICE_CRYSTAL_GEL.get(), 2)), "jei_note_duplicate", null),
            // 二级凝胶复制增产：2 个普通凝胶 + 1 个二级凝胶 + 1 个邪恶淤泥 → 2 个那个二级凝胶
            new BenchRecipe(List.of(Step.of(GEL, 2), Step.of(TIER2_GEL, 1), Step.of(EVIL_SLUDGE, 1)), 2,
                    (grid, take) -> duplicateGel(grid, take, TIER2_GEL),
                    List.of(slot(ModItems.GEL.get()), slot(ModItems.GEL.get()),
                            tier2Slots(), slot(ModItems.EVIL_SLUDGE.get())),
                    List.of(new ItemStack(ModItems.AURORA_GEL.get(), 2)), "jei_note_duplicate_tier2", null));

    // ===== JEI 展示辅助 =====
    private static List<ItemStack> slot(net.minecraft.world.level.ItemLike item) {
        return List.of(new ItemStack(item));
    }

    private static List<ItemStack> potionStacks() {
        return SAMPLE_POTIONS.stream()
                .map(p -> PotionContents.createItemStack(Items.POTION, p))
                .toList();
    }

    private static List<ItemStack> potionSlots() {
        return potionStacks();
    }

    /** 吸收了示例药水的渍药凝胶样例（缓速等，用于展示与循环）。 */
    public static ItemStack sampleAbsorbedGel(Holder<Potion> potion) {
        ItemStack stack = new ItemStack(ModItems.MEDICINAL_GEL.get());
        stack.set(ModDataComponents.ABSORBED_POTION.get(), new PotionContents(potion));
        return stack;
    }

    /** JEI 展示用的"吸收了药水效果"渍药凝胶样例（默认缓速 I，兼容旧调用）。 */
    public static ItemStack sampleAbsorbedGel() {
        return sampleAbsorbedGel(Potions.SLOWNESS);
    }

    private static List<ItemStack> absorbedSamples() {
        return SAMPLE_POTIONS.stream().map(BenchRecipe::sampleAbsorbedGel).toList();
    }

    private static List<ItemStack> absorbedSlots() {
        return absorbedSamples();
    }

    private static List<ItemStack> tier2Slots() {
        return List.of(new ItemStack(ModItems.MEDICINAL_GEL.get()),
                new ItemStack(ModItems.AURORA_GEL.get()),
                new ItemStack(ModItems.SOUL_GEL.get()));
    }

    @Nullable
    private static ItemStack absorbPotion(Container grid, int[] take) {
        for (int i = 0; i < take.length; i++) {
            if (take[i] <= 0 || !ANY_POTION.test(grid.getItem(i))) {
                continue;
            }
            PotionContents contents = grid.getItem(i).get(DataComponents.POTION_CONTENTS);
            if (contents == null) {
                return null;
            }
            ItemStack result = new ItemStack(ModItems.MEDICINAL_GEL.get(), 1);
            result.set(ModDataComponents.ABSORBED_POTION.get(), contents);
            return result;
        }
        return null;
    }

    @Nullable
    private static ItemStack releasePotion(Container grid, int[] take) {
        for (int i = 0; i < take.length; i++) {
            if (take[i] <= 0 || !ABSORBED_MEDICINAL.test(grid.getItem(i))) {
                continue;
            }
            PotionContents absorbed = grid.getItem(i).get(ModDataComponents.ABSORBED_POTION.get());
            if (absorbed == null || !absorbed.hasEffects()) {
                return null;
            }
            ItemStack result = new ItemStack(Items.POTION, 1);
            result.set(DataComponents.POTION_CONTENTS, absorbed);
            return result;
        }
        return null;
    }

    @Nullable
    private static ItemStack duplicateGel(Container grid, int[] take, Predicate<ItemStack> which) {
        for (int i = 0; i < take.length; i++) {
            if (take[i] > 0 && which.test(grid.getItem(i))) {
                // 保留组件（比如吸收过的药水效果），数量固定 2
                return grid.getItem(i).copyWithCount(2);
            }
        }
        return null;
    }

    /** 在合成格里找可成立的配方（只看摆了什么，不看糖值够不够）。 */
    @Nullable
    public static Match match(Container grid, int gridCount) {
        for (BenchRecipe recipe : RECIPES) {
            int[] take = assign(recipe, grid, gridCount);
            if (take != null && recipe.result().build(grid, take) != null) {
                return new Match(recipe, take);
            }
        }
        return null;
    }

    /**
     * 按步骤顺序给格子做分配：每个槽位最多为一个步骤提供 1 个物品，
     * 且槽位里的物品数量必须恰好是 1（堆多了不算）。
     * 有步骤凑不够、或还有没被用上的物品，都返回 null——宁可不做，也不串配方。
     */
    @Nullable
    private static int[] assign(BenchRecipe recipe, Container grid, int gridCount) {
        int[] take = new int[gridCount];
        for (Step step : recipe.steps()) {
            int need = step.count();
            for (int i = 0; i < gridCount && need > 0; i++) {
                ItemStack stack = grid.getItem(i);
                if (take[i] == 0 && stack.getCount() == 1 && step.test().test(stack)) {
                    take[i] = 1;
                    need--;
                }
            }
            if (need > 0) {
                return null;
            }
        }
        for (int i = 0; i < gridCount; i++) {
            if (!grid.getItem(i).isEmpty() && take[i] == 0) {
                return null;
            }
        }
        return take;
    }

    /** 这个物品是不是本配方的（某种程度的）材料。 */
    public boolean accepts(ItemStack stack) {
        for (Step step : steps) {
            if (step.test().test(stack)) {
                return true;
            }
        }
        return false;
    }

    /** 是不是任何研究台配方的材料（合成格准入 / shift 快捷放置用）。 */
    public static boolean isIngredient(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        for (BenchRecipe recipe : RECIPES) {
            if (recipe.accepts(stack)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 取出成品时真正扣料：每个用上的槽位各扣 1 个，分配顺序与 match 完全一致；
     * 配了"返还物品"的配方（如水凝胶）把返还件塞回玩家背包。
     */
    public void consume(Container grid, int gridCount, @Nullable Player player) {
        int[] take = assign(this, grid, gridCount);
        if (take != null) {
            for (int i = 0; i < gridCount; i++) {
                if (take[i] > 0) {
                    ItemStack stack = grid.getItem(i);
                    stack.shrink(take[i]);
                    if (stack.isEmpty()) {
                        grid.setItem(i, ItemStack.EMPTY);
                    }
                }
            }
        }
        if (returnToPlayer != null && player != null) {
            player.getInventory().placeItemBackInInventory(returnToPlayer.copy());
        }
    }
}
