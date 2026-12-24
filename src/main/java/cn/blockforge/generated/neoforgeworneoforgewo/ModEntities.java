package cn.blockforge.generated.neoforgeworneoforgewo;

import cn.blockforge.generated.neoforgeworneoforgewo.entity.AuroraSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.BlossomSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.CandySlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.CoconutSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.DeepSeaSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.DesertSlimeBabyEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.DesertSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ExplosiveArrowEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ExplosiveProjectileEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ForestSlimeBabyEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ForestSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.FrozenArrowEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.GhoulSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.GhostSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.GrasslandSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.MummySludgeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.OreBugSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.PufferSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.PumpkinDragonBreathCloudEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.PumpkinDragonSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.PumpkinDragonBreathEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.SmallShoggothEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ShoggothMarrowEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ShoggothSummonEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ShoggothBoltEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.SoulProjectileEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.StickyPrimedTntEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.StumpSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.SwampSlimeBabyEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.SwampSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.SyrupBallEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.TumbleweedSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.WaterArrowEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.MudShoggothEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.SnowSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.SnowSlimeBabyEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, GeneratedMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<cn.blockforge.generated.neoforgeworneoforgewo.entity.IceTornadoEntity>> ICE_TORNADO =
            ENTITY_TYPES.register("ice_tornado", () -> EntityType.Builder.<cn.blockforge.generated.neoforgeworneoforgewo.entity.IceTornadoEntity>of(cn.blockforge.generated.neoforgeworneoforgewo.entity.IceTornadoEntity::new, MobCategory.MISC)
                    .sized(0.65F, 1.4F).clientTrackingRange(8).updateInterval(1).build("ice_tornado"));

    public static final DeferredHolder<EntityType<?>, EntityType<ForestSlimeEntity>> FOREST_SLIME = ENTITY_TYPES.register("forest_slime", () -> EntityType.Builder.<ForestSlimeEntity>of(ForestSlimeEntity::new, MobCategory.CREATURE).sized(1.0F, 1.0F).clientTrackingRange(10).build("forest_slime"));
    public static final DeferredHolder<EntityType<?>, EntityType<ForestSlimeBabyEntity>> FOREST_SLIME_BABY = ENTITY_TYPES.register("forest_slime_baby", () -> EntityType.Builder.<ForestSlimeBabyEntity>of(ForestSlimeBabyEntity::new, MobCategory.CREATURE).sized(0.5F, 0.5F).clientTrackingRange(10).build("forest_slime_baby"));
    public static final DeferredHolder<EntityType<?>, EntityType<StumpSlimeEntity>> STUMP_SLIME = ENTITY_TYPES.register("stump_slime", () -> EntityType.Builder.<StumpSlimeEntity>of(StumpSlimeEntity::new, MobCategory.CREATURE).sized(1.0F, 1.15F).clientTrackingRange(10).build("stump_slime"));
    public static final DeferredHolder<EntityType<?>, EntityType<DesertSlimeEntity>> DESERT_SLIME = ENTITY_TYPES.register("desert_slime", () -> EntityType.Builder.<DesertSlimeEntity>of(DesertSlimeEntity::new, MobCategory.CREATURE).sized(1.0F, 1.0F).clientTrackingRange(10).build("desert_slime"));
    public static final DeferredHolder<EntityType<?>, EntityType<DesertSlimeBabyEntity>> DESERT_SLIME_BABY = ENTITY_TYPES.register("desert_slime_baby", () -> EntityType.Builder.<DesertSlimeBabyEntity>of(DesertSlimeBabyEntity::new, MobCategory.CREATURE).sized(0.5F, 0.5F).clientTrackingRange(10).build("desert_slime_baby"));
    public static final DeferredHolder<EntityType<?>, EntityType<GrasslandSlimeEntity>> GRASSLAND_SLIME = ENTITY_TYPES.register("grassland_slime", () -> EntityType.Builder.<GrasslandSlimeEntity>of(GrasslandSlimeEntity::new, MobCategory.MONSTER).sized(0.8F, 0.8F).clientTrackingRange(10).build("grassland_slime"));
    public static final DeferredHolder<EntityType<?>, EntityType<TumbleweedSlimeEntity>> TUMBLEWEED_SLIME = ENTITY_TYPES.register("tumbleweed_slime", () -> EntityType.Builder.<TumbleweedSlimeEntity>of(TumbleweedSlimeEntity::new, MobCategory.CREATURE).sized(1.0F, 1.0F).clientTrackingRange(10).build("tumbleweed_slime"));
    public static final DeferredHolder<EntityType<?>, EntityType<GhoulSlimeEntity>> GHOUL_SLIME = ENTITY_TYPES.register("ghoul_slime", () -> EntityType.Builder.<GhoulSlimeEntity>of(GhoulSlimeEntity::new, MobCategory.MONSTER).sized(1.0F, 1.2F).clientTrackingRange(10).build("ghoul_slime"));
    public static final DeferredHolder<EntityType<?>, EntityType<SwampSlimeEntity>> SWAMP_SLIME = ENTITY_TYPES.register("swamp_slime", () -> EntityType.Builder.<SwampSlimeEntity>of(SwampSlimeEntity::new, MobCategory.CREATURE).sized(1.0F, 1.0F).clientTrackingRange(10).build("swamp_slime"));
    public static final DeferredHolder<EntityType<?>, EntityType<SwampSlimeBabyEntity>> SWAMP_SLIME_BABY = ENTITY_TYPES.register("swamp_slime_baby", () -> EntityType.Builder.<SwampSlimeBabyEntity>of(SwampSlimeBabyEntity::new, MobCategory.CREATURE).sized(0.5F, 0.5F).clientTrackingRange(10).build("swamp_slime_baby"));
    public static final DeferredHolder<EntityType<?>, EntityType<SmallShoggothEntity>> SMALL_SHOGGOTH = ENTITY_TYPES.register("small_shoggoth", () -> EntityType.Builder.<SmallShoggothEntity>of(SmallShoggothEntity::new, MobCategory.MONSTER).sized(0.9F, 0.75F).clientTrackingRange(10).build("small_shoggoth"));
    public static final DeferredHolder<EntityType<?>, EntityType<MudShoggothEntity>> SHOGGOTH_MUD = ENTITY_TYPES.register("shoggoth_mud",
            () -> EntityType.Builder.of(MudShoggothEntity::new, MobCategory.MONSTER).sized(1.8F, 1.25F).clientTrackingRange(10).build("shoggoth_mud"));
    public static final DeferredHolder<EntityType<?>, EntityType<cn.blockforge.generated.neoforgeworneoforgewo.entity.PopsicleSlimeEntity>> POPSICLE_SLIME = ENTITY_TYPES.register("popsicle_slime",
            () -> EntityType.Builder.<cn.blockforge.generated.neoforgeworneoforgewo.entity.PopsicleSlimeEntity>of(cn.blockforge.generated.neoforgeworneoforgewo.entity.PopsicleSlimeEntity::new, MobCategory.CREATURE).sized(1F, 1F).clientTrackingRange(10).build("popsicle_slime"));
    public static final DeferredHolder<EntityType<?>, EntityType<cn.blockforge.generated.neoforgeworneoforgewo.entity.AppleSlimeEntity>> APPLE_SLIME = ENTITY_TYPES.register("apple_slime",
            () -> EntityType.Builder.of(cn.blockforge.generated.neoforgeworneoforgewo.entity.AppleSlimeEntity::new, MobCategory.CREATURE).sized(.72F, .66F).clientTrackingRange(10).build("apple_slime"));
    public static final DeferredHolder<EntityType<?>, EntityType<cn.blockforge.generated.neoforgeworneoforgewo.entity.IceBallSlimeEntity>> ICE_BALL_SLIME = ENTITY_TYPES.register("ice_ball_slime",
            () -> EntityType.Builder.of(cn.blockforge.generated.neoforgeworneoforgewo.entity.IceBallSlimeEntity::new, MobCategory.MONSTER).sized(1.3F, 1.35F).clientTrackingRange(10).updateInterval(1).build("ice_ball_slime"));
    public static final DeferredHolder<EntityType<?>, EntityType<SnowSlimeEntity>> SNOW_SLIME = ENTITY_TYPES.register("snow_slime",
            () -> EntityType.Builder.of(SnowSlimeEntity::new, MobCategory.CREATURE).sized(1F, 1F).clientTrackingRange(10).build("snow_slime"));
    public static final DeferredHolder<EntityType<?>, EntityType<SnowSlimeBabyEntity>> SNOW_SLIME_BABY = ENTITY_TYPES.register("snow_slime_baby",
            () -> EntityType.Builder.of(SnowSlimeBabyEntity::new, MobCategory.CREATURE).sized(0.5F, 0.5F).clientTrackingRange(10).build("snow_slime_baby"));
    public static final DeferredHolder<EntityType<?>, EntityType<ShoggothMarrowEntity>> SHOGGOTH_MARROW =
            ENTITY_TYPES.register("shoggoth_marrow", () -> EntityType.Builder.of(ShoggothMarrowEntity::new, MobCategory.MONSTER)
                    .sized(4.0F, 7.3F).clientTrackingRange(12).build("shoggoth_marrow"));
    public static final DeferredHolder<EntityType<?>, EntityType<ShoggothSummonEntity>> SHOGGOTH_TENTACLE =
            ENTITY_TYPES.register("shoggoth_tentacle", () -> EntityType.Builder.of(ShoggothSummonEntity::new, MobCategory.MONSTER)
                    .sized(0.85F, 4.2F).clientTrackingRange(10).build("shoggoth_tentacle"));
    public static final DeferredHolder<EntityType<?>, EntityType<ShoggothSummonEntity>> SHOGGOTH_MINION =
            ENTITY_TYPES.register("shoggoth_minion", () -> EntityType.Builder.of(ShoggothSummonEntity::new, MobCategory.MONSTER)
                    .sized(0.95F, 1.55F).clientTrackingRange(10).build("shoggoth_minion"));
    public static final DeferredHolder<EntityType<?>, EntityType<ShoggothBoltEntity>> SHOGGOTH_BOLT =
            ENTITY_TYPES.register("shoggoth_bolt", () -> EntityType.Builder.of(ShoggothBoltEntity::new, MobCategory.MISC)
                    .sized(0.45F, 0.45F).clientTrackingRange(10).updateInterval(2).build("shoggoth_bolt"));
    // 极光史莱姆：敌对、半空漂浮的触手史莱姆
    public static final DeferredHolder<EntityType<?>, EntityType<AuroraSlimeEntity>> AURORA_SLIME = ENTITY_TYPES.register("aurora_slime", () -> EntityType.Builder.<AuroraSlimeEntity>of(AuroraSlimeEntity::new, MobCategory.MONSTER).sized(1.4F, 1.4F).clientTrackingRange(10).build("aurora_slime"));
    // 幽灵史莱姆：中立、半空漂浮（用 MONSTER 分类才能在下界灵魂沙峡谷稳定生成，同食尸鬼史莱姆）
    public static final DeferredHolder<EntityType<?>, EntityType<GhostSlimeEntity>> GHOST_SLIME = ENTITY_TYPES.register("ghost_slime", () -> EntityType.Builder.<GhostSlimeEntity>of(GhostSlimeEntity::new, MobCategory.MONSTER).sized(0.7F, 0.9F).clientTrackingRange(10).build("ghost_slime"));
    // 南瓜龙史莱姆：夜晚跳跃怪
    public static final DeferredHolder<EntityType<?>, EntityType<PumpkinDragonSlimeEntity>> PUMPKIN_DRAGON_SLIME = ENTITY_TYPES.register("pumpkin_dragon_slime", () -> EntityType.Builder.<PumpkinDragonSlimeEntity>of(PumpkinDragonSlimeEntity::new, MobCategory.MONSTER).sized(1.1F, 1.3F).clientTrackingRange(10).build("pumpkin_dragon_slime"));
    // 诡糖史莱姆：夜晚跳跃罐子怪
    public static final DeferredHolder<EntityType<?>, EntityType<CandySlimeEntity>> CANDY_SLIME = ENTITY_TYPES.register("candy_slime", () -> EntityType.Builder.<CandySlimeEntity>of(CandySlimeEntity::new, MobCategory.MONSTER).sized(0.9F, 1.1F).clientTrackingRange(10).build("candy_slime"));
    // 木乃伊烂泥怪：夜晚蠕行怪
    public static final DeferredHolder<EntityType<?>, EntityType<MummySludgeEntity>> MUMMY_SLUDGE = ENTITY_TYPES.register("mummy_sludge", () -> EntityType.Builder.<MummySludgeEntity>of(MummySludgeEntity::new, MobCategory.MONSTER).sized(1.3F, 1.0F).clientTrackingRange(10).build("mummy_sludge"));
    // 繁花史莱姆：繁花森林的中立跳跃史莱姆（剪刀可转化为森林史莱姆）
    public static final DeferredHolder<EntityType<?>, EntityType<BlossomSlimeEntity>> BLOSSOM_SLIME = ENTITY_TYPES.register("blossom_slime", () -> EntityType.Builder.<BlossomSlimeEntity>of(BlossomSlimeEntity::new, MobCategory.CREATURE).sized(1.0F, 1.0F).clientTrackingRange(10).build("blossom_slime"));
    // 椰子史莱姆：沙滩 / 海边中立贝类史莱姆，缩壳后滚动追击或逃跑
    public static final DeferredHolder<EntityType<?>, EntityType<CoconutSlimeEntity>> COCONUT_SLIME = ENTITY_TYPES.register("coconut_slime", () -> EntityType.Builder.<CoconutSlimeEntity>of(CoconutSlimeEntity::new, MobCategory.CREATURE).sized(0.8F, 0.8F).clientTrackingRange(10).build("coconut_slime"));
    // 矿石虫史莱姆：y<10 洞穴的友好啃矿虫，两种形态（有 / 无水晶）
    public static final DeferredHolder<EntityType<?>, EntityType<OreBugSlimeEntity>> ORE_BUG_SLIME = ENTITY_TYPES.register("ore_bug_slime", () -> EntityType.Builder.<OreBugSlimeEntity>of(OreBugSlimeEntity::new, MobCategory.CREATURE).sized(1.1F, 1.3F).clientTrackingRange(10).build("ore_bug_slime"));
    // 深海史莱姆：y<32 海洋的敌对水生史莱姆
    public static final DeferredHolder<EntityType<?>, EntityType<DeepSeaSlimeEntity>> DEEP_SEA_SLIME = ENTITY_TYPES.register("deep_sea_slime", () -> EntityType.Builder.<DeepSeaSlimeEntity>of(DeepSeaSlimeEntity::new, MobCategory.WATER_CREATURE).sized(1.2F, 2.2F).clientTrackingRange(10).build("deep_sea_slime"));
    public static final DeferredHolder<EntityType<?>, EntityType<PufferSlimeEntity>> PUFFER_SLIME = ENTITY_TYPES.register("puffer_slime",
            () -> EntityType.Builder.of(PufferSlimeEntity::new, MobCategory.WATER_AMBIENT)
                    .sized(0.56F, 0.5F).clientTrackingRange(10).build("puffer_slime"));
    public static final DeferredHolder<EntityType<?>, EntityType<PufferSlimeEntity>> PUFFER_SLIME_BABY = ENTITY_TYPES.register("puffer_slime_baby",
            () -> EntityType.Builder.of(PufferSlimeEntity::new, MobCategory.WATER_AMBIENT)
                    .sized(0.22F, 0.18F).clientTrackingRange(10).build("puffer_slime_baby"));
    public static final DeferredHolder<EntityType<?>, EntityType<SoulProjectileEntity>> SOUL_PROJECTILE = ENTITY_TYPES.register("soul_projectile", () -> EntityType.Builder.<SoulProjectileEntity>of(SoulProjectileEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(8).updateInterval(10).build("soul_projectile"));
    // 手雷 / 雷管：投掷后落地即炸
    public static final DeferredHolder<EntityType<?>, EntityType<ExplosiveProjectileEntity>> GRENADE = ENTITY_TYPES.register("grenade", () -> EntityType.Builder.<ExplosiveProjectileEntity>of(ExplosiveProjectileEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("grenade"));
    public static final DeferredHolder<EntityType<?>, EntityType<ExplosiveProjectileEntity>> DETONATOR = ENTITY_TYPES.register("detonator", () -> EntityType.Builder.<ExplosiveProjectileEntity>of(ExplosiveProjectileEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("detonator"));
    public static final DeferredHolder<EntityType<?>, EntityType<ExplosiveProjectileEntity>> ICE_POTION_BOMB =
            registerThrownBomb("ice_potion_bomb");
    public static final DeferredHolder<EntityType<?>, EntityType<ExplosiveProjectileEntity>> TUNNEL_BOMB =
            registerThrownBomb("tunnel_bomb");

    public static final DeferredHolder<EntityType<?>, EntityType<ExplosiveProjectileEntity>> WATER_MINE = registerThrownBomb("water_mine");
    public static final DeferredHolder<EntityType<?>, EntityType<cn.blockforge.generated.neoforgeworneoforgewo.entity.UnderwaterTntEntity>> UNDERWATER_TNT =
            ENTITY_TYPES.register("underwater_tnt", () -> EntityType.Builder.<cn.blockforge.generated.neoforgeworneoforgewo.entity.UnderwaterTntEntity>of(
                    cn.blockforge.generated.neoforgeworneoforgewo.entity.UnderwaterTntEntity::new, MobCategory.MISC)
                    .sized(0.98F, 0.98F).clientTrackingRange(10).updateInterval(10).build("underwater_tnt"));

    private static DeferredHolder<EntityType<?>, EntityType<ExplosiveProjectileEntity>> registerThrownBomb(String id) {
        return ENTITY_TYPES.register(id, () -> EntityType.Builder.<ExplosiveProjectileEntity>of(
                ExplosiveProjectileEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(2).build(id));
    }

    // 手雷箭 / 爆炸箭：命中实体或方块后爆炸
    public static final DeferredHolder<EntityType<?>, EntityType<ExplosiveArrowEntity>> GRENADE_ARROW = ENTITY_TYPES.register("grenade_arrow", () -> EntityType.Builder.<ExplosiveArrowEntity>of(ExplosiveArrowEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("grenade_arrow"));
    public static final DeferredHolder<EntityType<?>, EntityType<ExplosiveArrowEntity>> EXPLOSIVE_ARROW = ENTITY_TYPES.register("explosive_arrow", () -> EntityType.Builder.<ExplosiveArrowEntity>of(ExplosiveArrowEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("explosive_arrow"));
    // 被点燃的黏性TNT（吸附周围完整物块）
    public static final DeferredHolder<EntityType<?>, EntityType<StickyPrimedTntEntity>> STICKY_TNT = ENTITY_TYPES.register("sticky_tnt", () -> EntityType.Builder.<StickyPrimedTntEntity>of(StickyPrimedTntEntity::new, MobCategory.MISC).sized(0.98F, 0.98F).clientTrackingRange(10).updateInterval(10).build("sticky_tnt"));
    // 冰冻箭 / 水中箭：飞行特性见各自实体类
    public static final DeferredHolder<EntityType<?>, EntityType<FrozenArrowEntity>> FROZEN_ARROW = ENTITY_TYPES.register("frozen_arrow", () -> EntityType.Builder.<FrozenArrowEntity>of(FrozenArrowEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("frozen_arrow"));
    public static final DeferredHolder<EntityType<?>, EntityType<WaterArrowEntity>> WATER_ARROW = ENTITY_TYPES.register("water_arrow", () -> EntityType.Builder.<WaterArrowEntity>of(WaterArrowEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("water_arrow"));
    // 糖浆弹（诡糖史莱姆远程）/ 南瓜龙息（南瓜龙史莱姆远程）
    public static final DeferredHolder<EntityType<?>, EntityType<SyrupBallEntity>> SYRUP_BALL = ENTITY_TYPES.register("syrup_ball", () -> EntityType.Builder.<SyrupBallEntity>of(SyrupBallEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("syrup_ball"));
    public static final DeferredHolder<EntityType<?>, EntityType<PumpkinDragonBreathEntity>> PUMPKIN_DRAGON_BREATH = ENTITY_TYPES.register("pumpkin_dragon_breath", () -> EntityType.Builder.<PumpkinDragonBreathEntity>of(PumpkinDragonBreathEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("pumpkin_dragon_breath"));

    public static final DeferredHolder<EntityType<?>, EntityType<PumpkinDragonBreathCloudEntity>> PUMPKIN_DRAGON_BREATH_CLOUD =
            ENTITY_TYPES.register("pumpkin_dragon_breath_cloud", () -> EntityType.Builder.of(
                    PumpkinDragonBreathCloudEntity::new, MobCategory.MISC)
                    .sized(2.0F, 0.5F).noSave().clientTrackingRange(4).updateInterval(10)
                    .build("pumpkin_dragon_breath_cloud"));

    public static final DeferredHolder<EntityType<?>, EntityType<cn.blockforge.generated.neoforgeworneoforgewo.entity.GelBombEntity>> GEL_BOMB =
            ENTITY_TYPES.register("gel_bomb", () -> EntityType.Builder.<cn.blockforge.generated.neoforgeworneoforgewo.entity.GelBombEntity>of(
                    cn.blockforge.generated.neoforgeworneoforgewo.entity.GelBombEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(1).build("gel_bomb"));

    private ModEntities() {}
}
