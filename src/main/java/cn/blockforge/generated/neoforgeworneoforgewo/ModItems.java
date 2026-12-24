package cn.blockforge.generated.neoforgeworneoforgewo;

import cn.blockforge.generated.neoforgeworneoforgewo.items.ContractSlateItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.DemonContractItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.AngelContractItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.DeepSeaDiverItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.SeaGodHelmetItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.DivingHelmetItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.EvilSludgeItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.ExplosiveArrowItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.ExplosiveThrowItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.FrozenArrowItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.FrozenSlimeItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.GelItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.PopsicleItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.MedicinalGelItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.PufferSlimeBucketItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.PumpkinDragonHeadItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.SemiPermeableHelmetItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.SlimeBucketItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.SlimeResearchBenchItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.SoulGlassBottleItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.SoulWaterBottleItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.Tier2GelItem;
import cn.blockforge.generated.neoforgeworneoforgewo.items.WaterArrowItem;
import net.minecraft.core.Holder;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(GeneratedMod.MOD_ID);
    // 这几种凝胶的悬浮提示里固定补一行"能诱发史莱姆幼崽的变异"
    private static final String MUTATION_TOOLTIP = "tooltip." + GeneratedMod.MOD_ID + ".gel.mutation";
    public static final DeferredItem<Item> GEL_BOMB = ITEMS.registerItem("gel_bomb",
            props -> new cn.blockforge.generated.neoforgeworneoforgewo.items.GelBombItem(props, false));
    public static final DeferredItem<Item> BURNING_GEL_BOMB = ITEMS.registerItem("burning_gel_bomb",
            props -> new cn.blockforge.generated.neoforgeworneoforgewo.items.GelBombItem(props, true));
    public static final DeferredItem<Item> GEL = ITEMS.registerItem("gel", props -> new GelItem(props.food(gelFood(null)), MUTATION_TOOLTIP));
    public static final DeferredItem<Item> ICE_CRYSTAL_GEL = ITEMS.registerItem("ice_crystal_gel", props -> new GelItem(props.food(gelFood(MobEffects.MOVEMENT_SLOWDOWN)), MUTATION_TOOLTIP));
    public static final DeferredItem<Item> WEATHERED_GEL = ITEMS.registerItem("weathered_gel", props -> new GelItem(props.food(gelFood(ModEffects.VULNERABILITY)), MUTATION_TOOLTIP));
    public static final DeferredItem<Item> TOXIC_GEL = ITEMS.registerItem("toxic_gel", props -> new GelItem(props.food(gelFood(MobEffects.POISON)), MUTATION_TOOLTIP));
    public static final DeferredItem<Item> ORE_GEL = ITEMS.registerItem("ore_gel", props -> new GelItem(props.food(gelFood(MobEffects.DIG_SLOWDOWN))));
    public static final DeferredItem<Item> SOUL_GEL = ITEMS.registerItem("soul_gel", props -> new Tier2GelItem(props.food(gelFood(ModEffects.SOUL_CORROSION))));
    public static final DeferredItem<Item> ENDER_GEL = ITEMS.registerItem("ender_gel", props -> new GelItem(props.food(gelFood(ModEffects.INSTABILITY))));
    public static final DeferredItem<Item> SOUL_BOTTLE = ITEMS.registerItem("soul_bottle", props -> new SoulGlassBottleItem(props.stacksTo(16)));
    // 灵魂水瓶：灵魂玻璃瓶右键水源装瓶获得，可喝（退回玻璃瓶）、可倒空炼药锅，堆叠 64
    public static final DeferredItem<Item> SOUL_WATER_BOTTLE = ITEMS.registerItem("soul_water_bottle", props -> new SoulWaterBottleItem(props.stacksTo(64)));
    public static final DeferredItem<Item> SOUL_PROJECTILE = ITEMS.registerItem("soul_projectile", props -> new Item(props.stacksTo(1)));
    // 史莱姆桶：不可堆叠，右键已驯服的史莱姆可将其装入桶中
    public static final DeferredItem<Item> SLIME_BUCKET = ITEMS.registerItem("slime_bucket", props -> new SlimeBucketItem(props.stacksTo(1)));

    public static final DeferredItem<Item> SANDSTRIDER_BOOTS = ITEMS.registerItem("sandstrider_boots",
            props -> new cn.blockforge.generated.neoforgeworneoforgewo.items.SandstriderBootsItem(ModArmorMaterials.SANDSTRIDER, props.durability(128)));
    public static final DeferredItem<Item> POTION_QUIVER = quiver("potion_quiver", cn.blockforge.generated.neoforgeworneoforgewo.items.QuiverItem.Mode.FIRST);
    public static final DeferredItem<Item> CHAOS_QUIVER = quiver("chaos_quiver", cn.blockforge.generated.neoforgeworneoforgewo.items.QuiverItem.Mode.RANDOM);
    public static final DeferredItem<Item> ORDER_QUIVER = quiver("order_quiver", cn.blockforge.generated.neoforgeworneoforgewo.items.QuiverItem.Mode.CYCLE);

    private static DeferredItem<Item> quiver(String name, cn.blockforge.generated.neoforgeworneoforgewo.items.QuiverItem.Mode mode) {
        return ITEMS.registerItem(name, props -> new cn.blockforge.generated.neoforgeworneoforgewo.items.QuiverItem(props, mode));
    }

    public static final DeferredItem<Item> POPSICLE = popsicle(PopsicleItem.Flavor.PLAIN);
    public static final DeferredItem<Item> FRUIT_POPSICLE = popsicle(PopsicleItem.Flavor.FRUIT);
    public static final DeferredItem<Item> MILK_POPSICLE = popsicle(PopsicleItem.Flavor.MILK);
    public static final DeferredItem<Item> CHOCOLATE_POPSICLE = popsicle(PopsicleItem.Flavor.CHOCOLATE);
    public static final DeferredItem<Item> PERFECT_POPSICLE = popsicle(PopsicleItem.Flavor.PERFECT);

    private static DeferredItem<Item> popsicle(PopsicleItem.Flavor flavor) {
        return ITEMS.registerItem(flavor.id, props -> new PopsicleItem(props, flavor));
    }

    public static final DeferredItem<Item> AURORA_SUGAR = ITEMS.registerItem("aurora_sugar", props -> new GelItem(props.food(
            candyFood(8).effect(() -> new MobEffectInstance(ModEffects.AURORA_VEIL, 1000), 1.0F).build())));
    public static final DeferredItem<Item> GEL_GUMMY = ITEMS.registerItem("gel_gummy", props -> new Item(props.food(candyFood(11).build())));
    public static final DeferredItem<Item> DRAGON_BEARD_CANDY = ITEMS.registerItem("dragon_beard_candy", props -> new Item(props.food(candyFood(14).build())));
    public static final DeferredItem<Item> AURORA_APPLE = ITEMS.registerItem("aurora_apple", props -> {
        FoodProperties apple = net.minecraft.world.food.Foods.GOLDEN_APPLE;
        var effects = new java.util.ArrayList<>(apple.effects());
        effects.add(new FoodProperties.PossibleEffect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 3600), 1.0F));
        effects.add(new FoodProperties.PossibleEffect(() -> new MobEffectInstance(ModEffects.AURORA_VEIL, 2400, 1), 1.0F));
        return new GelItem(props.rarity(net.minecraft.world.item.Rarity.RARE).food(new FoodProperties(apple.nutrition(),
                apple.saturation(), apple.canAlwaysEat(), apple.eatSeconds(), apple.usingConvertsTo(), effects)));
    });
    public static final DeferredItem<Item> REVIVAL_RECIPE = ITEMS.registerItem("revival_recipe", props ->
            new cn.blockforge.generated.neoforgeworneoforgewo.items.TooltipItem(props, "revival_recipe"));
    public static final DeferredItem<Item> REVIVAL_STEW = revivalStew("revival_stew", 40, false);
    public static final DeferredItem<Item> STRONG_REVIVAL_STEW = revivalStew("strong_revival_stew", 100, true);

    private static FoodProperties.Builder candyFood(float saturation) {
        return new FoodProperties.Builder().nutrition(1).saturationModifier(saturation / 2.0F).alwaysEdible().fast();
    }

    private static DeferredItem<Item> revivalStew(String id, int regenerationTicks, boolean strong) {
        return ITEMS.registerItem(id, props -> {
            var food = new FoodProperties.Builder().alwaysEdible().usingConvertsTo(Items.BOWL)
                    .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, regenerationTicks, 2), 1.0F);
            if (strong) food.effect(() -> new MobEffectInstance(MobEffects.HARM, 1), 1.0F);
            return new cn.blockforge.generated.neoforgeworneoforgewo.items.TooltipItem(props.stacksTo(1).food(food.build()), id);
        });
    }

    // 冻干肉系列：堆叠 64，食用时间 1.6 秒（32 tick，即原版默认值）
    public static final DeferredItem<Item> FREEZE_DRIED_CHICKEN = ITEMS.registerItem("freeze_dried_chicken", props -> new Item(props.stacksTo(64).food(freezeDriedFood(4, 6.0F))));
    public static final DeferredItem<Item> FREEZE_DRIED_FISH = ITEMS.registerItem("freeze_dried_fish", props -> new Item(props.stacksTo(64).food(freezeDriedFood(4, 5.0F))));
    public static final DeferredItem<Item> FREEZE_DRIED_MUTTON = ITEMS.registerItem("freeze_dried_mutton", props -> new Item(props.stacksTo(64).food(freezeDriedFood(5, 8.2F))));
    public static final DeferredItem<Item> FREEZE_DRIED_PORK = ITEMS.registerItem("freeze_dried_pork", props -> new Item(props.stacksTo(64).food(freezeDriedFood(6, 9.6F))));
    public static final DeferredItem<Item> FREEZE_DRIED_RABBIT = ITEMS.registerItem("freeze_dried_rabbit", props -> new Item(props.stacksTo(64).food(freezeDriedFood(4, 4.0F))));
    public static final DeferredItem<Item> FREEZE_DRIED_HUMAN_FLESH = ITEMS.registerItem("freeze_dried_human_flesh", props -> new Item(props.stacksTo(64).food(freezeDriedFood(4, 2.0F))));
    public static final DeferredItem<Item> FREEZE_DRIED_BEEF = ITEMS.registerItem("freeze_dried_beef", props -> new Item(props.stacksTo(64).food(freezeDriedFood(6, 9.6F))));

    public static final DeferredItem<Item> FOREST_SLIME_SPAWN_EGG = ITEMS.register("forest_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.FOREST_SLIME, 0x567C35, 0x2E4A1C, new Item.Properties()));
    public static final DeferredItem<Item> STUMP_SLIME_SPAWN_EGG = ITEMS.register("stump_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.STUMP_SLIME, 0x70452B, 0xB58A4F, new Item.Properties()));
    public static final DeferredItem<Item> DESERT_SLIME_SPAWN_EGG = ITEMS.register("desert_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.DESERT_SLIME, 0xD6B36A, 0x5A9B45, new Item.Properties()));
    public static final DeferredItem<Item> GRASSLAND_SLIME_SPAWN_EGG = ITEMS.register("grassland_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.GRASSLAND_SLIME, 0x5F9B3A, 0x315A20, new Item.Properties()));
    public static final DeferredItem<Item> TUMBLEWEED_SLIME_SPAWN_EGG = ITEMS.register("tumbleweed_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.TUMBLEWEED_SLIME, 0xB58A48, 0x6D4528, new Item.Properties()));
    public static final DeferredItem<Item> GHOUL_SLIME_SPAWN_EGG = ITEMS.register("ghoul_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.GHOUL_SLIME, 0x2E2929, 0xE2E2D8, new Item.Properties()));
    // 邪恶淤泥：小型修格斯的掉落物，黑色淤泥团（二级材料，蓝名；本身不能被研究台复制）
    public static final DeferredItem<Item> EVIL_SLUDGE = ITEMS.registerItem("evil_sludge", props -> new EvilSludgeItem(props.stacksTo(64)));
    public static final DeferredItem<Item> EVIL_NEURON = ITEMS.registerItem("evil_neuron", cn.blockforge.generated.neoforgeworneoforgewo.items.EvilNeuronItem::new);
    public static final DeferredItem<Item> SHOGGOTH_MARROW_SPAWN_EGG = ITEMS.register("shoggoth_marrow_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.SHOGGOTH_MARROW, 0x17141D, 0x815E98, new Item.Properties()));
    public static final DeferredItem<Item> SHOGGOTH_TENTACLE_SPAWN_EGG = ITEMS.register("shoggoth_tentacle_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.SHOGGOTH_TENTACLE, 0x24212D, 0x535764, new Item.Properties()));
    public static final DeferredItem<Item> SHOGGOTH_MINION_SPAWN_EGG = ITEMS.register("shoggoth_minion_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.SHOGGOTH_MINION, 0x24212D, 0x9A355F, new Item.Properties()));
    public static final DeferredItem<Item> SWAMP_SLIME_SPAWN_EGG = ITEMS.register("swamp_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.SWAMP_SLIME, 0x3E5C2A, 0x8B2E2E, new Item.Properties()));
    public static final DeferredItem<Item> SMALL_SHOGGOTH_SPAWN_EGG = ITEMS.register("small_shoggoth_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.SMALL_SHOGGOTH, 0x1A1A1D, 0x4A4A52, new Item.Properties()));
    public static final DeferredItem<Item> SHOGGOTH_MUD_SPAWN_EGG = ITEMS.register("shoggoth_mud_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SHOGGOTH_MUD, 0x1A1A1D, 0x675C79, new Item.Properties()));
    public static final DeferredItem<Item> SNOW_SLIME_SPAWN_EGG = ITEMS.register("snow_slime_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SNOW_SLIME, 0xCAEFFF, 0x6E9CCD, new Item.Properties()));
    public static final DeferredItem<Item> POPSICLE_SLIME_SPAWN_EGG = ITEMS.register("popsicle_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.POPSICLE_SLIME, 0xCAEFFF, 0x6E9CCD, new Item.Properties()));
    public static final DeferredItem<Item> APPLE_SLIME_SPAWN_EGG = ITEMS.register("apple_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.APPLE_SLIME, 0x568335, 0xD93B2E, new Item.Properties()));
    public static final DeferredItem<Item> ICE_BALL_SLIME_SPAWN_EGG = ITEMS.register("ice_ball_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.ICE_BALL_SLIME, 0x62CEEC, 0x1756B5, new Item.Properties()));
    public static final DeferredItem<FrozenSlimeItem> FROZEN_SLIME = ITEMS.registerItem("frozen_slime",
            props -> new FrozenSlimeItem(ModBlocks.FROZEN_SLIME.get(), props));
    // 灵魂玻璃方块物品（方块本体见 ModBlocks）
    public static final DeferredItem<BlockItem> SOUL_GLASS = ITEMS.registerItem("soul_glass", props -> new BlockItem(ModBlocks.SOUL_GLASS.get(), props));
    // 灵魂玻璃板：数据全部参考原版玻璃板（6 块 → 16 板）
    public static final DeferredItem<BlockItem> SOUL_GLASS_PANE = ITEMS.registerItem("soul_glass_pane",
            props -> new BlockItem(ModBlocks.SOUL_GLASS_PANE.get(), props));
    // 气凝胶 / 极光凝胶：可食用（饱食度同其它凝胶），分别给 10 秒缓降 / 10 秒辐射病
    public static final DeferredItem<Item> AERO_GEL = ITEMS.registerItem("aerogel", props -> new GelItem(props.food(gelFood(MobEffects.SLOW_FALLING))));
    public static final DeferredItem<Item> AURORA_GEL = ITEMS.registerItem("aurora_gel", props -> new Tier2GelItem(props.food(gelFood(ModEffects.RADIATION_SICKNESS))));
    public static final DeferredItem<Item> WATER_MINE = ITEMS.registerItem("water_mine", props ->
            new ExplosiveThrowItem(props, ModEntities.WATER_MINE, "tooltip." + GeneratedMod.MOD_ID + ".water_mine", false));
    public static final DeferredItem<BlockItem> UNDERWATER_TNT = ITEMS.registerItem("underwater_tnt",
            props -> new BlockItem(ModBlocks.UNDERWATER_TNT.get(), props));
    public static final DeferredItem<BlockItem> SOUL_INCENSE = ITEMS.registerItem("soul_incense",
            props -> new cn.blockforge.generated.neoforgeworneoforgewo.items.SoulIncenseItem(ModBlocks.SOUL_INCENSE.get(), props));
    public static final DeferredItem<BlockItem> GROWTH_INCENSE = ITEMS.registerItem("growth_incense",
            props -> new cn.blockforge.generated.neoforgeworneoforgewo.items.SoulIncenseItem(ModBlocks.GROWTH_INCENSE.get(), props));
    public static final DeferredItem<BlockItem> POND_LILY = ITEMS.registerItem("pond_lily",
            props -> new net.minecraft.world.item.PlaceOnWaterBlockItem(ModBlocks.POND_LILY.get(), props));
    public static final DeferredItem<BlockItem> EVIL_COCOON = ITEMS.registerItem("evil_cocoon",
            props -> new BlockItem(ModBlocks.EVIL_COCOON.get(), props));
    // 手雷：不破坏方块的小型爆炸；雷管：会破坏方块（同 TNT）
    public static final DeferredItem<Item> HAND_GRENADE = ITEMS.registerItem("hand_grenade", props -> new ExplosiveThrowItem(props.stacksTo(64), () -> ModEntities.GRENADE.get(), "tooltip." + GeneratedMod.MOD_ID + ".hand_grenade"));
    public static final DeferredItem<Item> DETONATOR = ITEMS.registerItem("detonator", props -> new ExplosiveThrowItem(props.stacksTo(64), () -> ModEntities.DETONATOR.get(), "tooltip." + GeneratedMod.MOD_ID + ".detonator"));
    public static final DeferredItem<Item> ICE_POTION_BOMB = ITEMS.registerItem("ice_potion_bomb",
            props -> new ExplosiveThrowItem(props, ModEntities.ICE_POTION_BOMB,
                    "tooltip." + GeneratedMod.MOD_ID + ".ice_potion_bomb", false));
    public static final DeferredItem<Item> TUNNEL_BOMB = ITEMS.registerItem("tunnel_bomb",
            props -> new ExplosiveThrowItem(props, ModEntities.TUNNEL_BOMB,
                    "tooltip." + GeneratedMod.MOD_ID + ".tunnel_bomb", false));
    // 手雷箭 / 爆炸箭：可被弓、弩、发射器击发，命中后爆炸
    public static final DeferredItem<Item> GRENADE_ARROW = ITEMS.registerItem("grenade_arrow", props -> new ExplosiveArrowItem(props.stacksTo(64), () -> ModEntities.GRENADE_ARROW.get()));
    public static final DeferredItem<Item> EXPLOSIVE_ARROW = ITEMS.registerItem("explosive_arrow", props -> new ExplosiveArrowItem(props.stacksTo(64), () -> ModEntities.EXPLOSIVE_ARROW.get()));
    // 渍药凝胶：诡糖史莱姆掉落，可食用（饱食度同其它凝胶）；可在研究台里吸收药水效果
    public static final DeferredItem<Item> MEDICINAL_GEL = ITEMS.registerItem("medicinal_gel", props -> new MedicinalGelItem(props.food(gelFood(null))));
    // 新史莱姆刷怪蛋
    public static final DeferredItem<Item> AURORA_SLIME_SPAWN_EGG = ITEMS.register("aurora_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.AURORA_SLIME, 0x375056, 0x6FB3C4, new Item.Properties()));
    public static final DeferredItem<Item> GHOST_SLIME_SPAWN_EGG = ITEMS.register("ghost_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.GHOST_SLIME, 0x2D3032, 0xB8BEC4, new Item.Properties()));
    public static final DeferredItem<Item> PUMPKIN_DRAGON_SLIME_SPAWN_EGG = ITEMS.register("pumpkin_dragon_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.PUMPKIN_DRAGON_SLIME, 0x88530E, 0xC98A2E, new Item.Properties()));
    public static final DeferredItem<Item> CANDY_SLIME_SPAWN_EGG = ITEMS.register("candy_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.CANDY_SLIME, 0x4B5240, 0xE0D8C0, new Item.Properties()));
    public static final DeferredItem<Item> MUMMY_SLUDGE_SPAWN_EGG = ITEMS.register("mummy_sludge_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.MUMMY_SLUDGE, 0x847F76, 0xC9C2A8, new Item.Properties()));

    // ===== 第 19 条新增方块 =====
    // 黏性TNT：点燃后吸附周围完整物块
    public static final DeferredItem<BlockItem> STICKY_TNT = ITEMS.registerItem("sticky_tnt",
            props -> new BlockItem(ModBlocks.STICKY_TNT.get(), props));
    // 防潮火把：立式 + 墙上两个方块，物品用原版的"立/墙二合一"放置逻辑
    public static final DeferredItem<StandingAndWallBlockItem> MOISTUREPROOF_TORCH = ITEMS.registerItem("moistureproof_torch",
            props -> new StandingAndWallBlockItem(ModBlocks.MOISTUREPROOF_TORCH.get(),
                    ModBlocks.MOISTUREPROOF_WALL_TORCH.get(), props, net.minecraft.core.Direction.DOWN));
    // 防潮灯笼
    public static final DeferredItem<BlockItem> MOISTUREPROOF_LANTERN = ITEMS.registerItem("moistureproof_lantern",
            props -> new BlockItem(ModBlocks.MOISTUREPROOF_LANTERN.get(), props));
    // 南瓜龙头：可放置、可戴头上
    public static final DeferredItem<PumpkinDragonHeadItem> PUMPKIN_DRAGON_HEAD = ITEMS.registerItem("pumpkin_dragon_head",
            props -> new PumpkinDragonHeadItem(ModBlocks.PUMPKIN_DRAGON_HEAD.get(), props));
    // 糖浆弹 / 南瓜龙息：仅作为远程弹射物的飞行贴图载体，不进创造栏
    public static final DeferredItem<Item> SYRUP_BALL = ITEMS.registerItem("syrup_ball", props -> new Item(props.stacksTo(1)));
    public static final DeferredItem<Item> PUMPKIN_DRAGON_BREATH = ITEMS.registerItem("pumpkin_dragon_breath", props -> new Item(props.stacksTo(1)));

    // ===== 第 17-20 条新增 =====
    // 水凝胶：深海史莱姆掉落，吃下给 10 秒水下呼吸（饱食度与其它凝胶一致）
    public static final DeferredItem<Item> HYDROGEL = ITEMS.registerItem("hydrogel", props -> new GelItem(props.food(gelFood(MobEffects.WATER_BREATHING)), MUTATION_TOOLTIP));
    // 椰果布丁：椰子史莱姆掉落，饱和度 7 点，吃下给 10 秒水下呼吸
    public static final DeferredItem<Item> COCONUT_PUDDING = ITEMS.registerItem("coconut_pudding",
            props -> new Item(props.stacksTo(64).food(puddingFood(MobEffects.WATER_BREATHING))));
    // 椰子：饱食度 3、饱和度 6 点，吃完留下一个碗
    public static final DeferredItem<Item> COCONUT = ITEMS.registerItem("coconut",
            props -> new Item(props.stacksTo(16).food(coconutFood())));
    public static final DeferredItem<Item> BLOSSOM_SLIME_SPAWN_EGG = ITEMS.register("blossom_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.BLOSSOM_SLIME, 0x4E8C3A, 0xE86FA0, new Item.Properties()));
    public static final DeferredItem<Item> COCONUT_SLIME_SPAWN_EGG = ITEMS.register("coconut_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.COCONUT_SLIME, 0x6B4A2F, 0xD9C7A0, new Item.Properties()));
    public static final DeferredItem<Item> ORE_BUG_SLIME_SPAWN_EGG = ITEMS.register("ore_bug_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.ORE_BUG_SLIME, 0x4A4A4A, 0xE8B33A, new Item.Properties()));
    public static final DeferredItem<Item> DEEP_SEA_SLIME_SPAWN_EGG = ITEMS.register("deep_sea_slime_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.DEEP_SEA_SLIME, 0x1B2A4A, 0x4A6FA5, new Item.Properties()));

    public static final DeferredItem<Item> PUFFER_SLIME_BUCKET = ITEMS.registerItem("puffer_slime_bucket",
            props -> new PufferSlimeBucketItem(props.stacksTo(1)));
    public static final DeferredItem<Item> PUFFER_SLIME_SPAWN_EGG = ITEMS.register("puffer_slime_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.PUFFER_SLIME, 0x236654, 0x67C0A4, new Item.Properties()));
    public static final DeferredItem<Item> PUFFER_SLIME_BABY_SPAWN_EGG = ITEMS.register("puffer_slime_baby_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.PUFFER_SLIME_BABY, 0x236654, 0x67C0A4, new Item.Properties()));

    // ===== 第 21 条新增 =====
    // 契约石板：右键绑定被驯服的生物，可收回/放出/远程收回（详见 ContractSlateItem）
    public static final DeferredItem<Item> CONTRACT_SLATE = ITEMS.registerItem("contract_slate",
            props -> new ContractSlateItem(props.stacksTo(64)));
    // 半透膜头盔：耐久 82、护甲 1，戴着时水下耗氧减半（穿戴渲染用用户上传的模型，物品栏是 2D 图标）
    public static final DeferredItem<Item> SEMI_PERMEABLE_HELMET = ITEMS.registerItem("semi_permeable_helmet",
            props -> new SemiPermeableHelmetItem(ModArmorMaterials.SEMI_PERMEABLE, props.durability(82)));
    // 铜 / 金 / 铁潜水头盔：耗氧 1/3、水下挖掘与地面一致、游泳 +30%（属性见 DivingHelmetItem）
    // 三者共用同一份穿戴模型，只是贴图不同（贴图路径见第三个参数）
    public static final DeferredItem<Item> COPPER_DIVING_HELMET = ITEMS.registerItem("copper_diving_helmet",
            props -> new DivingHelmetItem(ModArmorMaterials.COPPER_DIVING, props.durability(156),
                    GeneratedMod.loc("textures/models/armor/diving_helmet_copper.png")));
    public static final DeferredItem<Item> GOLDEN_DIVING_HELMET = ITEMS.registerItem("golden_diving_helmet",
            props -> new DivingHelmetItem(ModArmorMaterials.GOLDEN_DIVING, props.durability(124),
                    GeneratedMod.loc("textures/models/armor/diving_helmet_golden.png")));
    public static final DeferredItem<Item> IRON_DIVING_HELMET = ITEMS.registerItem("iron_diving_helmet",
            props -> new DivingHelmetItem(ModArmorMaterials.IRON_DIVING, props.durability(156),
                    GeneratedMod.loc("textures/models/armor/diving_helmet_iron.png")));
    // 深海潜游者：无限水下呼吸 + 海豚的恩惠 + 水下挖掘 1.2 + 水下视野增强（见 ModEvents / ModClient）
    public static final DeferredItem<Item> DEEP_SEA_DIVER = ITEMS.registerItem("deep_sea_diver",
            props -> new DeepSeaDiverItem(ModArmorMaterials.DEEP_SEA, props.durability(255)));
    public static final DeferredItem<Item> SEA_GOD_HELMET = ITEMS.registerItem("sea_god_helmet",
            props -> new SeaGodHelmetItem(ModArmorMaterials.SEA_GOD, props.durability(1145)));
    // 冰冻箭 / 水中箭：可被弓、弩、发射器击发（特性见各自实体类）
    public static final DeferredItem<Item> FROZEN_ARROW = ITEMS.registerItem("frozen_arrow",
            props -> new FrozenArrowItem(props.stacksTo(64)));
    public static final DeferredItem<Item> WATER_ARROW = ITEMS.registerItem("water_arrow",
            props -> new WaterArrowItem(props.stacksTo(64)));
    // 恶魔契约：主手右键 + 副手契约石板，花经验复活已死亡的契约生物（见 DemonContractItem）
    public static final DeferredItem<Item> DEMON_CONTRACT = ITEMS.registerItem("demon_contract",
            props -> new DemonContractItem(props.stacksTo(16)));
    // 天使契约：主手右键 + 副手契约石板，成功解绑后消耗一份并给予瞬间治疗（见 AngelContractItem）
    public static final DeferredItem<Item> ANGEL_CONTRACT = ITEMS.registerItem("angel_contract",
            props -> new AngelContractItem(props.stacksTo(16)));

    // ===== 第 19 条新增 =====
    // 史莱姆研究台：工作方块（物品图标由 GeckoLib 渲染用户提供的 geo 模型）
    public static final DeferredItem<SlimeResearchBenchItem> SLIME_RESEARCH_BENCH = ITEMS.registerItem("slime_research_bench",
            props -> new SlimeResearchBenchItem(ModBlocks.SLIME_RESEARCH_BENCH.get(), props));

    private static final int EFFECT_DURATION_TICKS = 200;
    private static FoodProperties gelFood(Holder<MobEffect> extraEffect) {
        FoodProperties.Builder builder = new FoodProperties.Builder().nutrition(4).saturationModifier(6.0F);
        if (extraEffect != null) {
            // 灵魂腐蚀为瞬间效果，其余凝胶保持原来的 10 秒时长。
            int duration = extraEffect == ModEffects.SOUL_CORROSION ? 1 : EFFECT_DURATION_TICKS;
            builder.effect(() -> new MobEffectInstance(extraEffect, duration), 1.0F);
        }
        return builder.build();
    }

    /**
     * 冻干肉食物配置。
     * 表里给的"饱和度"是绝对饱和点数，而 1.21.1 的 saturationModifier 是倍率
     * （实际回满 = 饱食度 × 倍率 × 2），所以这里换算：倍率 = 饱和点数 ÷ (饱食度 × 2)。
     * 例如冻干牛肉：6 饱食度、9.6 饱和点 → 倍率 0.8，与原版熟牛排同档。
     * 食用时间 1.6 秒 = 32 tick，正好是原版进食默认值，无需额外设置。
     */
    private static FoodProperties freezeDriedFood(int nutrition, float saturationPoints) {
        return new FoodProperties.Builder()
                .nutrition(nutrition)
                .saturationModifier(saturationPoints / (2.0F * nutrition))
                .build();
    }

    /**
     * 椰果布丁：用户只给了"饱和度 7"，饱食度按凝胶档的 4 处理；
     * 7 点饱和 → 倍率 7 / (2×4) = 0.875。
     */
    private static FoodProperties puddingFood(Holder<MobEffect> extraEffect) {
        FoodProperties.Builder builder = new FoodProperties.Builder()
                .nutrition(4)
                .saturationModifier(7.0F / (2.0F * 4));
        if (extraEffect != null) builder.effect(() -> new MobEffectInstance(extraEffect, EFFECT_DURATION_TICKS), 1.0F);
        return builder.build();
    }

    /** 椰子：饱食度 3、饱和 6 点（倍率 1.0），吃完留下一个碗（同蘑菇煲逻辑） */
    private static FoodProperties coconutFood() {
        return new FoodProperties.Builder()
                .nutrition(3)
                .saturationModifier(6.0F / (2.0F * 3))
                .usingConvertsTo(Items.BOWL)
                .build();
    }

    private ModItems() {}
}
