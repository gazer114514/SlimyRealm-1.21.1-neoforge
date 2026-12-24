package cn.blockforge.generated.neoforgeworneoforgewo;

import cn.blockforge.generated.neoforgeworneoforgewo.menu.SlimeResearchBenchMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(BuiltInRegistries.MENU, GeneratedMod.MOD_ID);

    /** 史莱姆研究台菜单（客户端入口：windowId + 玩家背包 + 网络缓冲）。 */
    public static final DeferredHolder<MenuType<?>, MenuType<SlimeResearchBenchMenu>> SLIME_RESEARCH_BENCH =
            MENU_TYPES.register("slime_research_bench",
                    () -> IMenuTypeExtension.create(SlimeResearchBenchMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<cn.blockforge.generated.neoforgeworneoforgewo.menu.QuiverMenu>> QUIVER =
            MENU_TYPES.register("quiver", () -> IMenuTypeExtension.create(cn.blockforge.generated.neoforgeworneoforgewo.menu.QuiverMenu::new));

    private ModMenuTypes() {}
}
