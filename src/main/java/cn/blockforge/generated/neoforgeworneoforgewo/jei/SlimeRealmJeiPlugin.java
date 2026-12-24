package cn.blockforge.generated.neoforgeworneoforgewo.jei;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import cn.blockforge.generated.neoforgeworneoforgewo.menu.BenchRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * JEI 联动：把史莱姆研究台的配方（写在 BenchRecipe 代码表里、不走原版合成）
 * 注册成 JEI 分类，可在 JEI 里按材料/成品查询；研究台方块注册为催化剂。
 * 只在装了 JEI 时才会被加载（通过 META-INF/services 发现），没装 JEI 不受影响。
 */
@JeiPlugin
public class SlimeRealmJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID =
            GeneratedMod.loc("jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new BenchRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(BenchRecipeCategory.TYPE, BenchRecipe.RECIPES);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModItems.SLIME_RESEARCH_BENCH.get()), BenchRecipeCategory.TYPE);
    }
}
