package cn.blockforge.generated.neoforgeworneoforgewo;

import cn.blockforge.generated.neoforgeworneoforgewo.entity.AuroraSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.BlossomSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.CandySlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.CoconutSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.DeepSeaSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.DesertSlimeBabyEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.DesertSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ForestSlimeBabyEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ForestSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.GhoulSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.GrasslandSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.GhostSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.MummySludgeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.OreBugSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.PufferSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.PumpkinDragonSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.SmallShoggothEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ShoggothMarrowEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ShoggothSummonEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.StumpSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.SwampSlimeBabyEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.SwampSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.TumbleweedSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.MudShoggothEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

@Mod(GeneratedMod.MOD_ID)
public final class GeneratedMod {
    public static final String MOD_ID = "slimyrealm";
    private static final String LEGACY_MOD_ID = "neoforge_wor_neoforge_wo";

    private static final net.neoforged.neoforge.registries.DeferredRegister<net.minecraft.world.level.levelgen.feature.Feature<?>> FEATURES =
            net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.FEATURE, MOD_ID);
    static { FEATURES.register("shore_pond_lily", cn.blockforge.generated.neoforgeworneoforgewo.blocks.PondLilyFeature::new); }

    public GeneratedMod(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.STARTUP, PotionStacking.SPEC);
        modBus.addListener(EventPriority.LOWEST, PotionStacking::applyDefaults);
        modBus.addListener(QuiverInventoryClick::register);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, QuiverInventoryClick::onClick);
        registerWithLegacyAliases(ModBlocks.BLOCKS, modBus);
        registerWithLegacyAliases(FEATURES, modBus);
        registerWithLegacyAliases(ModItems.ITEMS, modBus);
        registerWithLegacyAliases(ModEntities.ENTITY_TYPES, modBus);
        registerWithLegacyAliases(ModBlockEntities.BLOCK_ENTITY_TYPES, modBus);
        registerWithLegacyAliases(ModEffects.EFFECTS, modBus);
        registerWithLegacyAliases(ModPotions.POTIONS, modBus);
        registerWithLegacyAliases(ModParticles.PARTICLES, modBus);
        registerWithLegacyAliases(ModArmorMaterials.ARMOR_MATERIALS, modBus);
        registerWithLegacyAliases(ModDataComponents.DATA_COMPONENTS, modBus);
        ModItemGroups.register(modBus);
        ModMenuTypes.MENU_TYPES.register(modBus);
        cn.blockforge.generated.neoforgeworneoforgewo.recipe.BurningGelBombRecipe.SERIALIZERS.register(modBus);
        modBus.addListener(this::registerAttributes);
        modBus.addListener(this::registerSpawnPlacements);
        modBus.addListener(this::commonSetup);
        modBus.addListener(PerfectPopsicleSwing::register);
        // 不稳定效果：在受伤事件里乘算伤害加成
        NeoForge.EVENT_BUS.register(ModEvents.class);
        NeoForge.EVENT_BUS.addListener(QuiverAmmo::select);
        NeoForge.EVENT_BUS.addListener(QuiverAmmo::hit);
        CurioEquipment.register();
    }

    /** 手雷 / 雷管 / 手雷箭 / 爆炸箭 / 冰冻箭 / 水中箭：注册发射器行为，让发射器可以发射它们。 */
    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            DispenserBlock.registerProjectileBehavior(ModItems.HAND_GRENADE.get());
            DispenserBlock.registerProjectileBehavior(ModItems.DETONATOR.get());
            DispenserBlock.registerProjectileBehavior(ModItems.GRENADE_ARROW.get());
            DispenserBlock.registerProjectileBehavior(ModItems.EXPLOSIVE_ARROW.get());
            DispenserBlock.registerProjectileBehavior(ModItems.FROZEN_ARROW.get());
            DispenserBlock.registerProjectileBehavior(ModItems.WATER_ARROW.get());
        });
    }

    // 为旧存档中直接保存的注册名保留重定向；不注册第二份物品或方块。
    static void registerWithLegacyAliases(net.neoforged.neoforge.registries.DeferredRegister<?> register, IEventBus bus) {
        for (var entry : register.getEntries()) {
            var id = entry.getId();
            register.addAlias(ResourceLocation.fromNamespaceAndPath(LEGACY_MOD_ID, id.getPath()), id);
        }
        register.register(bus);
    }

    /** 自定义物品数据中的字符串不会经过注册表的旧编号重定向。 */
    public static ResourceLocation resolveLegacyId(ResourceLocation id) {
        return LEGACY_MOD_ID.equals(id.getNamespace()) ? loc(id.getPath()) : id;
    }

    public static ResourceLocation loc(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.FOREST_SLIME.get(), ForestSlimeEntity.createAttributes().build());
        event.put(ModEntities.FOREST_SLIME_BABY.get(), ForestSlimeBabyEntity.createAttributes().build());
        event.put(ModEntities.STUMP_SLIME.get(), StumpSlimeEntity.createAttributes().build());
        event.put(ModEntities.DESERT_SLIME.get(), DesertSlimeEntity.createAttributes().build());
        event.put(ModEntities.DESERT_SLIME_BABY.get(), DesertSlimeBabyEntity.createAttributes().build());
        event.put(ModEntities.GRASSLAND_SLIME.get(), GrasslandSlimeEntity.createAttributes().build());
        event.put(ModEntities.TUMBLEWEED_SLIME.get(), TumbleweedSlimeEntity.createAttributes().build());
        event.put(ModEntities.GHOUL_SLIME.get(), GhoulSlimeEntity.createAttributes().build());
        event.put(ModEntities.SWAMP_SLIME.get(), SwampSlimeEntity.createAttributes().build());
        event.put(ModEntities.SWAMP_SLIME_BABY.get(), SwampSlimeBabyEntity.createAttributes().build());
        event.put(ModEntities.SMALL_SHOGGOTH.get(), SmallShoggothEntity.createAttributes().build());
        event.put(ModEntities.SHOGGOTH_MUD.get(), MudShoggothEntity.createAttributes().build());
        event.put(ModEntities.POPSICLE_SLIME.get(), ForestSlimeEntity.createAttributes().build());
        event.put(ModEntities.APPLE_SLIME.get(), cn.blockforge.generated.neoforgeworneoforgewo.entity.AppleSlimeEntity.createAttributes().build());
        event.put(ModEntities.ICE_BALL_SLIME.get(), cn.blockforge.generated.neoforgeworneoforgewo.entity.IceBallSlimeEntity.createAttributes().build());
        event.put(ModEntities.SNOW_SLIME.get(), ForestSlimeEntity.createAttributes().build());
        event.put(ModEntities.SNOW_SLIME_BABY.get(), ForestSlimeBabyEntity.createAttributes().build());
        event.put(ModEntities.SHOGGOTH_MARROW.get(), ShoggothMarrowEntity.createAttributes().build());
        event.put(ModEntities.SHOGGOTH_TENTACLE.get(), ShoggothSummonEntity.tentacleAttributes().build());
        event.put(ModEntities.SHOGGOTH_MINION.get(), ShoggothSummonEntity.minionAttributes().build());
        event.put(ModEntities.AURORA_SLIME.get(), AuroraSlimeEntity.createAttributes().build());
        event.put(ModEntities.GHOST_SLIME.get(), GhostSlimeEntity.createAttributes().build());
        event.put(ModEntities.PUMPKIN_DRAGON_SLIME.get(), PumpkinDragonSlimeEntity.createAttributes().build());
        event.put(ModEntities.CANDY_SLIME.get(), CandySlimeEntity.createAttributes().build());
        event.put(ModEntities.MUMMY_SLUDGE.get(), MummySludgeEntity.createAttributes().build());
        event.put(ModEntities.BLOSSOM_SLIME.get(), BlossomSlimeEntity.createAttributes().build());
        event.put(ModEntities.COCONUT_SLIME.get(), CoconutSlimeEntity.createAttributes().build());
        event.put(ModEntities.ORE_BUG_SLIME.get(), OreBugSlimeEntity.createAttributes().build());
        event.put(ModEntities.DEEP_SEA_SLIME.get(), DeepSeaSlimeEntity.createAttributes().build());
        event.put(ModEntities.PUFFER_SLIME.get(), PufferSlimeEntity.createAttributes().build());
        event.put(ModEntities.PUFFER_SLIME_BABY.get(), PufferSlimeEntity.createAttributes().build());
    }

    private void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        registerGround(event, ModEntities.FOREST_SLIME.get());
        event.register(ModEntities.SNOW_SLIME.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getRawBrightness(pos, 0) > 8
                        && level.getFluidState(pos).isEmpty()
                        && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.POPSICLE_SLIME.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getRawBrightness(pos, 0) > 8
                        && level.getFluidState(pos).isEmpty()
                        && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.APPLE_SLIME.get(), SpawnPlacementTypes.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                cn.blockforge.generated.neoforgeworneoforgewo.entity.AppleSlimeEntity::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.ICE_BALL_SLIME.get(), SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                cn.blockforge.generated.neoforgeworneoforgewo.entity.IceBallSlimeEntity::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        registerGround(event, ModEntities.FOREST_SLIME_BABY.get());
        registerGround(event, ModEntities.STUMP_SLIME.get());
        registerGround(event, ModEntities.DESERT_SLIME.get());
        registerGround(event, ModEntities.DESERT_SLIME_BABY.get());
        registerGround(event, ModEntities.GRASSLAND_SLIME.get());
        registerGround(event, ModEntities.TUMBLEWEED_SLIME.get());
        registerGround(event, ModEntities.GHOUL_SLIME.get());
        registerGround(event, ModEntities.SWAMP_SLIME.get());
        registerGround(event, ModEntities.SWAMP_SLIME_BABY.get());
        registerGround(event, ModEntities.SMALL_SHOGGOTH.get());
        // 极光史莱姆也贴地生成（生成后自己浮起来）；幽灵史莱姆贴地生成后悬停
        registerGround(event, ModEntities.AURORA_SLIME.get());
        registerGround(event, ModEntities.GHOST_SLIME.get());
        // 南瓜龙 / 诡糖 / 木乃伊烂泥怪：只在夜晚生成
        registerGroundNightOnly(event, ModEntities.PUMPKIN_DRAGON_SLIME.get());
        registerGroundNightOnly(event, ModEntities.CANDY_SLIME.get());
        registerGroundNightOnly(event, ModEntities.MUMMY_SLUDGE.get());
        // 繁花 / 椰子：贴地生成（与森林史莱姆同规则）
        registerGround(event, ModEntities.BLOSSOM_SLIME.get());
        registerGround(event, ModEntities.COCONUT_SLIME.get());
        // 矿石虫：只生成在 y<10 的洞穴里，且不能在水里
        event.register(ModEntities.ORE_BUG_SLIME.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (EntityType<OreBugSlimeEntity> t, ServerLevelAccessor level, MobSpawnType spawnType,
                 BlockPos pos, RandomSource random) -> pos.getY() < 10
                         && level.getFluidState(pos).isEmpty()
                         && Mob.checkMobSpawnRules(t, level, spawnType, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PUFFER_SLIME.get(), SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, PufferSlimeEntity::checkWaterSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // 深海史莱姆：水中生成，深度不超过 y32
        event.register(ModEntities.DEEP_SEA_SLIME.get(), SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (EntityType<DeepSeaSlimeEntity> t, ServerLevelAccessor level, MobSpawnType spawnType,
                 BlockPos pos, RandomSource random) -> pos.getY() < 32
                         && level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER)
                         && net.minecraft.world.entity.animal.WaterAnimal
                                 .checkSurfaceWaterAnimalSpawnRules(t, level, spawnType, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static <T extends Mob> void registerGround(RegisterSpawnPlacementsEvent event, EntityType<T> type) {
        event.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    /** 夜晚限定：白天不自然生成（夜晚时段与原版 Level#isNight 一致）。 */
    private static <T extends Mob> void registerGroundNightOnly(RegisterSpawnPlacementsEvent event, EntityType<T> type) {
        event.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (EntityType<T> t, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) ->
                        isNightTime(level) && Mob.checkMobSpawnRules(t, level, spawnType, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static boolean isNightTime(ServerLevelAccessor level) {
        long timeOfDay = level.getLevelData().getDayTime() % 24000L;
        return timeOfDay > 12960L && timeOfDay < 23040L;
    }
}
