package cn.blockforge.generated.neoforgeworneoforgewo;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;

public final class ModLoot {
    public static final ResourceKey<LootTable> FOREST_SLIME = key("entities/forest_slime");
    public static final ResourceKey<LootTable> FOREST_SLIME_BABY = key("entities/forest_slime_baby");
    public static final ResourceKey<LootTable> STUMP_SLIME = key("entities/stump_slime");
    public static final ResourceKey<LootTable> DESERT_SLIME = key("entities/desert_slime");
    public static final ResourceKey<LootTable> DESERT_SLIME_BABY = key("entities/desert_slime_baby");
    public static final ResourceKey<LootTable> GRASSLAND_SLIME = key("entities/grassland_slime");
    public static final ResourceKey<LootTable> TUMBLEWEED_SLIME = key("entities/tumbleweed_slime");
    public static final ResourceKey<LootTable> GHOUL_SLIME = key("entities/ghoul_slime");
    public static final ResourceKey<LootTable> SWAMP_SLIME = key("entities/swamp_slime");
    public static final ResourceKey<LootTable> SWAMP_SLIME_BABY = key("entities/swamp_slime_baby");
    public static final ResourceKey<LootTable> SMALL_SHOGGOTH = key("entities/small_shoggoth");
    public static final ResourceKey<LootTable> AURORA_SLIME = key("entities/aurora_slime");
    public static final ResourceKey<LootTable> GHOST_SLIME = key("entities/ghost_slime");
    public static final ResourceKey<LootTable> PUMPKIN_DRAGON_SLIME = key("entities/pumpkin_dragon_slime");
    public static final ResourceKey<LootTable> CANDY_SLIME = key("entities/candy_slime");
    public static final ResourceKey<LootTable> MUMMY_SLUDGE = key("entities/mummy_sludge");
    public static final ResourceKey<LootTable> BLOSSOM_SLIME = key("entities/blossom_slime");
    public static final ResourceKey<LootTable> COCONUT_SLIME = key("entities/coconut_slime");
    public static final ResourceKey<LootTable> ORE_BUG_SLIME = key("entities/ore_bug_slime");
    public static final ResourceKey<LootTable> DEEP_SEA_SLIME = key("entities/deep_sea_slime");

    private static ResourceKey<LootTable> key(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, path));
    }
    private ModLoot() {}
}
