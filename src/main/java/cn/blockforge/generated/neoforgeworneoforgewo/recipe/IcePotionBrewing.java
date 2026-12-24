package cn.blockforge.generated.neoforgeworneoforgewo.recipe;

import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;

public final class IcePotionBrewing {
    public static void register(PotionBrewing.Builder builder) {
        builder.addRecipe(
                DataComponentIngredient.of(false, DataComponents.POTION_CONTENTS, new PotionContents(Potions.WATER), Items.POTION),
                Ingredient.of(ModItems.ICE_CRYSTAL_GEL.get()), new ItemStack(ModItems.ICE_POTION_BOMB.get()));
    }

    public static boolean matches(BrewingStandBlockEntity stand) {
        if (!stand.getItem(3).is(ModItems.ICE_CRYSTAL_GEL.get())) return false;
        for (int slot = 0; slot < 3; slot++) {
            ItemStack bottle = stand.getItem(slot);
            if (bottle.is(Items.POTION)
                    && new PotionContents(Potions.WATER).equals(bottle.get(DataComponents.POTION_CONTENTS))) return true;
        }
        return false;
    }

    private IcePotionBrewing() {}
}
