package cn.blockforge.generated.neoforgeworneoforgewo.recipe;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class BurningGelBombRecipe extends ShapelessRecipe {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, GeneratedMod.MOD_ID);
    private static final net.neoforged.neoforge.registries.DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<BurningGelBombRecipe>> SERIALIZER =
            SERIALIZERS.register("crafting_burning_gel_bomb", () -> new SimpleCraftingRecipeSerializer<>(BurningGelBombRecipe::new));

    private final Ingredient igniter;

    public BurningGelBombRecipe(CraftingBookCategory category) {
        this(category, Ingredient.of(Items.TORCH, Items.FIRE_CHARGE, Items.FLINT_AND_STEEL, Items.LAVA_BUCKET));
    }

    private BurningGelBombRecipe(CraftingBookCategory category, Ingredient igniter) {
        super("", category, new ItemStack(ModItems.BURNING_GEL_BOMB.get()),
                NonNullList.of(Ingredient.EMPTY, Ingredient.of(ModItems.GEL_BOMB.get()), igniter));
        this.igniter = igniter;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER.get();
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack ingredient = input.getItem(slot);
            if (igniter.test(ingredient)) remaining.set(slot, ingredient.copyWithCount(1));
        }
        return remaining;
    }
}
