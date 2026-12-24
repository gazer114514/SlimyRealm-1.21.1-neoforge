package cn.blockforge.generated.neoforgeworneoforgewo;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 创造模式物品栏：全部集中在模组这“一块”（用户明确要求“模组的那一块”），
 * 内部按同类分组、顺序排列：
 *   凝胶材料 → 食物 → 道具武器 → 方块 → 刷怪蛋。
 * 注：灵魂投射物、糖浆弹、南瓜龙息只是弹射物的飞行贴图载体，不放进创造栏。
 */
public final class ModItemGroups {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GeneratedMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SLIMY_REALM =
            TABS.register("slimy_realm", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + GeneratedMod.MOD_ID + ".slimy_realm"))
                    .icon(() -> ModItems.GEL.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        // ===== 一、凝胶与掉落材料 =====
                        output.accept(ModItems.GEL.get());                       // 凝胶
                        output.accept(ModItems.ICE_CRYSTAL_GEL.get());           // 冰晶凝胶
                        output.accept(ModItems.WEATHERED_GEL.get());             // 风化凝胶
                        output.accept(ModItems.TOXIC_GEL.get());                 // 毒素凝胶
                        output.accept(ModItems.ORE_GEL.get());                   // 矿石凝胶
                        output.accept(ModItems.SOUL_GEL.get());                  // 灵魂凝胶
                        output.accept(ModItems.ENDER_GEL.get());                 // 末影凝胶
                        output.accept(ModItems.AERO_GEL.get());                  // 气凝胶
                        output.accept(ModItems.AURORA_GEL.get());                // 极光凝胶
                        output.accept(ModItems.MEDICINAL_GEL.get());             // 渍药凝胶
                        output.accept(ModItems.HYDROGEL.get());                  // 水凝胶
                        output.accept(ModItems.EVIL_SLUDGE.get());               // 邪恶淤泥
                        output.accept(ModItems.EVIL_NEURON.get());               // 邪恶神经元
                        output.accept(ModItems.SOUL_BOTTLE.get());               // 灵魂玻璃瓶
                        output.accept(ModItems.SOUL_WATER_BOTTLE.get());         // 灵魂水瓶

                        // ===== 二、食物 =====
                        output.accept(ModItems.FREEZE_DRIED_BEEF.get());         // 冻干牛肉
                        output.accept(ModItems.FREEZE_DRIED_PORK.get());         // 冻干猪肉
                        output.accept(ModItems.FREEZE_DRIED_CHICKEN.get());      // 冻干鸡肉
                        output.accept(ModItems.FREEZE_DRIED_MUTTON.get());       // 冻干羊肉
                        output.accept(ModItems.FREEZE_DRIED_RABBIT.get());       // 冻干兔肉
                        output.accept(ModItems.FREEZE_DRIED_FISH.get());         // 冻干鱼
                        output.accept(ModItems.FREEZE_DRIED_HUMAN_FLESH.get());  // 冻干人肉
                        output.accept(ModItems.COCONUT.get());                   // 椰子
                        output.accept(ModItems.AURORA_SUGAR.get());
                        output.accept(ModItems.AURORA_APPLE.get());
                        output.accept(ModItems.GEL_GUMMY.get());
                        output.accept(ModItems.DRAGON_BEARD_CANDY.get());
                        output.accept(ModItems.REVIVAL_RECIPE.get());
                        output.accept(ModItems.REVIVAL_STEW.get());
                        output.accept(ModItems.STRONG_REVIVAL_STEW.get());
                        output.accept(ModItems.COCONUT_PUDDING.get());           // 椰果布丁

                        // ===== 三、道具与武器 =====
                        output.accept(ModItems.SLIME_BUCKET.get());              // 史莱姆桶
                        output.accept(ModItems.HAND_GRENADE.get());              // 手雷
                        output.accept(ModItems.GEL_BOMB.get());
                        output.accept(ModItems.BURNING_GEL_BOMB.get());
                        output.accept(ModItems.DETONATOR.get());                 // 雷管
                        output.accept(ModItems.ICE_POTION_BOMB.get());            // 药水形状的冰块
                        output.accept(ModItems.WATER_MINE.get());
                        output.accept(ModItems.TUNNEL_BOMB.get());                // 隧道炸弹
                        output.accept(ModItems.GRENADE_ARROW.get());             // 手雷箭
                        output.accept(ModItems.EXPLOSIVE_ARROW.get());           // 爆炸箭
                        output.accept(ModItems.FROZEN_ARROW.get());              // 冰冻箭
                        output.accept(ModItems.WATER_ARROW.get());               // 水中箭
                        output.accept(ModItems.POPSICLE.get());
                        output.accept(ModItems.FRUIT_POPSICLE.get());
                        output.accept(ModItems.MILK_POPSICLE.get());
                        output.accept(ModItems.CHOCOLATE_POPSICLE.get());
                        output.accept(ModItems.PERFECT_POPSICLE.get());
                        // 契约三件套：石板 + 恶魔契约 + 天使契约，挨着放（用户要求）
                        output.accept(ModItems.CONTRACT_SLATE.get());            // 契约石板
                        output.accept(ModItems.DEMON_CONTRACT.get());            // 恶魔契约
                        output.accept(ModItems.ANGEL_CONTRACT.get());            // 天使契约

                        // ===== 三点五、装备 =====
                        output.accept(ModItems.SEMI_PERMEABLE_HELMET.get());     // 半透膜头盔
                        output.accept(ModItems.COPPER_DIVING_HELMET.get());      // 铜潜水头盔
                        output.accept(ModItems.GOLDEN_DIVING_HELMET.get());      // 金潜水头盔
                        output.accept(ModItems.IRON_DIVING_HELMET.get());        // 铁潜水头盔
                        output.accept(ModItems.DEEP_SEA_DIVER.get());            // 深海潜游者
                        output.accept(ModItems.SEA_GOD_HELMET.get());
                        output.accept(ModItems.SANDSTRIDER_BOOTS.get());
                        output.accept(ModItems.POTION_QUIVER.get());
                        output.accept(ModItems.CHAOS_QUIVER.get());
                        output.accept(ModItems.ORDER_QUIVER.get());

                        // 模组酿造线的药水由原版「食物与饮料」栏自动收录。

                        // ===== 四、方块 =====
                        output.accept(ModItems.SOUL_GLASS.get());                // 灵魂玻璃
                        output.accept(ModItems.SOUL_GLASS_PANE.get());           // 灵魂玻璃板
                        output.accept(ModItems.FROZEN_SLIME.get());             // 冰封史莱姆
                        output.accept(ModItems.STICKY_TNT.get());                // 黏性TNT
                        output.accept(ModItems.UNDERWATER_TNT.get());
                        output.accept(ModItems.SOUL_INCENSE.get());
                        output.accept(ModItems.GROWTH_INCENSE.get());
                        output.accept(ModItems.POND_LILY.get());
                        output.accept(ModItems.EVIL_COCOON.get());
                        output.accept(ModItems.MOISTUREPROOF_TORCH.get());       // 防潮火把
                        output.accept(ModItems.MOISTUREPROOF_LANTERN.get());     // 防潮灯笼
                        output.accept(ModItems.PUMPKIN_DRAGON_HEAD.get());       // 南瓜龙头
                        output.accept(ModItems.SLIME_RESEARCH_BENCH.get());      // 史莱姆研究台（工作方块）

                        // ===== 五、刷怪蛋（按生物登场顺序，同系相邻）=====
                        // 森林系
                        output.accept(ModItems.FOREST_SLIME_SPAWN_EGG.get());
                        output.accept(ModItems.STUMP_SLIME_SPAWN_EGG.get());
                        output.accept(ModItems.BLOSSOM_SLIME_SPAWN_EGG.get());
                        output.accept(ModItems.APPLE_SLIME_SPAWN_EGG.get());
                        // 草原 / 沙漠系
                        output.accept(ModItems.GRASSLAND_SLIME_SPAWN_EGG.get());
                        output.accept(ModItems.DESERT_SLIME_SPAWN_EGG.get());
                        output.accept(ModItems.TUMBLEWEED_SLIME_SPAWN_EGG.get());
                        // 沼泽 / 亡灵系
                        output.accept(ModItems.SWAMP_SLIME_SPAWN_EGG.get());
                        output.accept(ModItems.SMALL_SHOGGOTH_SPAWN_EGG.get());
                        output.accept(ModItems.SHOGGOTH_MUD_SPAWN_EGG.get());
                        output.accept(ModItems.SHOGGOTH_MARROW_SPAWN_EGG.get());
                        output.accept(ModItems.SHOGGOTH_TENTACLE_SPAWN_EGG.get());
                        output.accept(ModItems.SHOGGOTH_MINION_SPAWN_EGG.get());
                        output.accept(ModItems.GHOUL_SLIME_SPAWN_EGG.get());
                        output.accept(ModItems.MUMMY_SLUDGE_SPAWN_EGG.get());
                        // 极地 / 灵体系
                        output.accept(ModItems.SNOW_SLIME_SPAWN_EGG.get());
                        output.accept(ModItems.POPSICLE_SLIME_SPAWN_EGG.get());
                        output.accept(ModItems.ICE_BALL_SLIME_SPAWN_EGG.get());
                        output.accept(ModItems.AURORA_SLIME_SPAWN_EGG.get());
                        output.accept(ModItems.GHOST_SLIME_SPAWN_EGG.get());
                        // 万圣节系
                        output.accept(ModItems.PUMPKIN_DRAGON_SLIME_SPAWN_EGG.get());
                        output.accept(ModItems.CANDY_SLIME_SPAWN_EGG.get());
                        // 海洋 / 洞穴系
                        output.accept(ModItems.COCONUT_SLIME_SPAWN_EGG.get());
                        output.accept(ModItems.DEEP_SEA_SLIME_SPAWN_EGG.get());
                        output.accept(ModItems.PUFFER_SLIME_SPAWN_EGG.get());
                        output.accept(ModItems.ORE_BUG_SLIME_SPAWN_EGG.get());
                    })
                    .build());

    public static void register(IEventBus modBus) {
        GeneratedMod.registerWithLegacyAliases(TABS, modBus);
        modBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, ModItemGroups::removeLegacyPotionVariants);
    }

    private static void removeLegacyPotionVariants(net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent event) {
        if (!event.getTabKey().equals(net.minecraft.world.item.CreativeModeTabs.FOOD_AND_DRINKS)) return;
        for (var potion : java.util.List.of(ModPotions.LINGERING_VULNERABILITY, ModPotions.LINGERING_SOUL_CORROSION,
                ModPotions.LINGERING_RADIATION_SICKNESS, ModPotions.LINGERING_INSTABILITY)) {
            // 旧瓶仍能存档和使用，但创造栏只显示正常酿造线，不再重复展示同效果的旧滞留瓶。
            for (var item : java.util.List.of(net.minecraft.world.item.Items.POTION,
                    net.minecraft.world.item.Items.SPLASH_POTION, net.minecraft.world.item.Items.LINGERING_POTION)) {
                var legacyStack = net.minecraft.world.item.alchemy.PotionContents.createItemStack(item, potion);
                // 两个列表都是只读的；分别检查，兼容其他模组已隐藏其中一项的情况。
                if (event.getParentEntries().contains(legacyStack)) {
                    event.remove(legacyStack, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
                }
                if (event.getSearchEntries().contains(legacyStack)) {
                    event.remove(legacyStack, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
                }
            }
        }
    }

    private ModItemGroups() {}
}
