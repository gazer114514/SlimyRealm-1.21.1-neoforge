package cn.blockforge.generated.neoforgeworneoforgewo.blockentity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModBlockEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModDataComponents;
import cn.blockforge.generated.neoforgeworneoforgewo.items.GelItem;
import cn.blockforge.generated.neoforgeworneoforgewo.menu.SlimeResearchBenchMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 史莱姆研究台方块实体：
 * - 6 格容器：0..3 = 2x2 合成格（每格最多放 1 个材料，一次合成每格只消耗 1 个）、4 = 糖槽、5 = 成品槽（虚拟结果）；
 * - 糖值 0..64 存在本方块上：往糖槽放糖会自动逐颗烧掉换成糖值（一个糖 +2 点），
 *   糖值满时糖留在槽里不消耗；
 * - 合成规则：见 BenchRecipe（凝胶增产/复制、各种凝胶转化、药水吸收与复制，糖值消耗 2/10/16；
 *   二级凝胶复制要额外一个邪恶淤泥；水凝胶会把灵魂水瓶换成灵魂玻璃瓶退回背包）。
 * - 被挖掉时糖值写进掉落的研究台物品（bench_sugar 组件），放回去自动恢复；
 *   糖值不再换算成糖掉地上。
 */
public class SlimeResearchBenchBlockEntity extends BlockEntity implements GeoBlockEntity, MenuProvider {
    public static final int MAX_SUGAR = 64;
    public static final int SUGAR_PER_ITEM = 2;
    /** 容器槽位编号 */
    public static final int SLOT_GRID_COUNT = 4, SLOT_SUGAR = 4, SLOT_RESULT = 5;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    /** 槽位变化要标脏，保证糖值/材料在关界面、存盘时不丢 */
    private final SimpleContainer container = new SimpleContainer(6) {
        @Override
        public void setChanged() {
            SlimeResearchBenchBlockEntity.this.setChanged();
        }
    };

    private int sugar = 0;

    public SlimeResearchBenchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SLIME_RESEARCH_BENCH.get(), pos, state);
    }

    /** 一个物品能提供的糖值（0 = 不能提供）。以后想加蜂蜜之类只改这里。 */
    public static int sugarValue(ItemStack stack) {
        return stack.is(Items.SUGAR) ? SUGAR_PER_ITEM : 0;
    }

    /** 凝胶判定：所有 GelItem 子类（末影凝胶等）都算。 */
    public static boolean isGel(ItemStack stack) {
        return stack.getItem() instanceof GelItem;
    }

    /** 服务端 tick：糖槽里的糖逐颗转化为糖值，糖值满时停。 */
    public static void serverTick(Level level, BlockPos pos, BlockState state, SlimeResearchBenchBlockEntity be) {
        ItemStack stack = be.container.getItem(SLOT_SUGAR);
        if (!stack.isEmpty() && be.sugar < MAX_SUGAR) {
            int value = sugarValue(stack);
            if (value > 0) {
                be.sugar = Math.min(MAX_SUGAR, be.sugar + value);
                stack.shrink(1);
                if (stack.isEmpty()) {
                    be.container.setItem(SLOT_SUGAR, ItemStack.EMPTY);
                }
                be.setChanged();
            }
        }
    }

    public SimpleContainer getContainer() {
        return container;
    }

    public int getSugar() {
        return sugar;
    }

    public void setSugar(int value) {
        this.sugar = Math.max(0, Math.min(MAX_SUGAR, value));
        setChanged();
    }

    /** 给菜单用的同步数据：只有一个值——当前糖值。 */
    public ContainerData createSugarData() {
        return new ContainerData() {
            @Override
            public int get(int index) {
                return sugar;
            }

            @Override
            public void set(int index, int value) {
                sugar = value;
            }

            @Override
            public int getCount() {
                return 1;
            }
        };
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Nullable
    @Override
    public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
        return new SlimeResearchBenchMenu(windowId, inventory, createSugarData(), this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Sugar", sugar);
        net.minecraft.core.NonNullList<ItemStack> items =
                net.minecraft.core.NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < items.size(); i++) {
            items.set(i, container.getItem(i));
        }
        net.minecraft.world.ContainerHelper.saveAllItems(tag, items, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        sugar = Math.max(0, Math.min(MAX_SUGAR, tag.getInt("Sugar")));
        net.minecraft.core.NonNullList<ItemStack> items =
                net.minecraft.core.NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        net.minecraft.world.ContainerHelper.loadAllItems(tag, items, registries);
        for (int i = 0; i < items.size(); i++) {
            container.setItem(i, items.get(i));
        }
    }

    /** 掉落 / 选中方块时把糖值写进研究台物品（bench_sugar 组件，含槽里还能吸收的糖）。 */
    @Override
    protected void collectImplicitComponents(net.minecraft.core.component.DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        int total = sugarWithSlotAbsorbed();
        if (total > 0) {
            builder.set(ModDataComponents.BENCH_SUGAR.get(), total);
        }
    }

    /** 放置带糖值的研究台物品时恢复糖值。 */
    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput input) {
        super.applyImplicitComponents(input);
        sugar = Math.max(0, Math.min(MAX_SUGAR,
                input.getOrDefault(ModDataComponents.BENCH_SUGAR.get(), 0)));
    }

    /** 拆掉时最终记进物品的糖值 = 当前糖值 + 糖槽里还能吸收的糖（封顶 MAX_SUGAR）。 */
    private int sugarWithSlotAbsorbed() {
        ItemStack stack = container.getItem(SLOT_SUGAR);
        int extra = stack.isEmpty() ? 0 : stack.getCount() * sugarValue(stack);
        return Math.min(MAX_SUGAR, sugar + extra);
    }

    /**
     * 拆掉时：糖槽里的糖先吸收进糖值（随研究台物品带走，不再掉成一堆糖；
     * 糖值满了吸收不下的那几颗才掉地上，免得凭空丢东西）；
     * 合成格里的凝胶照常掉出；虚拟成品槽是预览结果，直接清空防复制。
     * 糖值本身由掉落表 copy_components 写进掉落的研究台物品，放回去自动恢复。
     */
    public void dropMaterialsOnBreak(net.minecraft.server.level.ServerLevel level) {
        container.setItem(SLOT_RESULT, ItemStack.EMPTY);
        ItemStack sugarStack = container.getItem(SLOT_SUGAR);
        if (!sugarStack.isEmpty()) {
            int room = MAX_SUGAR - sugar;
            int fit = Math.min(room / SUGAR_PER_ITEM, sugarStack.getCount());
            if (fit > 0) {
                sugar += fit * SUGAR_PER_ITEM;
                sugarStack.shrink(fit);
            }
            if (!sugarStack.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(level,
                        worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, sugarStack);
            }
            container.setItem(SLOT_SUGAR, ItemStack.EMPTY);
        }
        for (int i = 0; i < SLOT_GRID_COUNT; i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(level,
                        worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, stack);
                container.setItem(i, ItemStack.EMPTY);
            }
        }
        setChanged();
    }

    // ===== GeckoLib：静态模型，无动画 =====
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
