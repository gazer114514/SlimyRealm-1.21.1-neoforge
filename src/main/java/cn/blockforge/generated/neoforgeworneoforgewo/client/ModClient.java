package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.ModBlockEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModBlocks;
import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.AuroraSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.BlossomSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.CandySlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.CoconutSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.DeepSeaSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.DesertSlimeBabyEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.DesertSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ExplosiveArrowEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ForestSlimeBabyEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ForestSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.GhoulSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.GrasslandSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.GhostSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.MummySludgeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.OreBugSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.PumpkinDragonSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.SmallShoggothEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.SoulProjectileEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.StumpSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.SwampSlimeBabyEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.SwampSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.TumbleweedSlimeEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.ModDataComponents;
import cn.blockforge.generated.neoforgeworneoforgewo.items.SlimeBucketItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@Mod(value = GeneratedMod.MOD_ID, dist = Dist.CLIENT)
public final class ModClient {
    public ModClient(IEventBus modBus) {
        modBus.addListener(this::registerRenderers);
        modBus.addListener(this::registerItemExtensions);
        modBus.addListener(this::registerScreens);
        modBus.addListener(this::registerParticleProviders);
        modBus.addListener(this::registerAdditionalModels);
        modBus.addListener(this::applyPumpkinDragonHeadIcon);
        modBus.addListener(PopsicleIcons::apply);
        modBus.addListener(this::registerItemProperties);
        modBus.addListener(this::registerItemColors);
        modBus.addListener(this::registerRenderLayers);
        modBus.addListener(this::registerCurioRenderers);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(ShoggothBossBar::render);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(BrainErosionOverlay::render);
        // 深海潜游者的水下视野：改为在水下授予夜视效果（服务端逻辑见 ModEvents），不再做白色提亮
    }

    private void registerCurioRenderers(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded("curios")) CurioArmorRendering.register();
    }

    /** 灵魂玻璃和玻璃一样是"切割(cutout)"渲染：贴图透明处真正透明 */
    private void registerRenderLayers(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SOUL_GLASS.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SOUL_GLASS_PANE.get(), RenderType.cutout());
            // 火把/灯笼模型有大片透明区域，同样走 cutout
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.MOISTUREPROOF_TORCH.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.MOISTUREPROOF_WALL_TORCH.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.MOISTUREPROOF_LANTERN.get(), RenderType.cutout());
        });
    }

    /**
     * 这些刷怪蛋使用已经画好颜色的完整图标，不允许原版刷怪蛋颜色再次乘到贴图上。
     * -1（白色）表示保持 PNG 原色。
     */
    private void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> -1,
                ModItems.FOREST_SLIME_SPAWN_EGG.get(),
                ModItems.STUMP_SLIME_SPAWN_EGG.get(),
                ModItems.DESERT_SLIME_SPAWN_EGG.get(),
                ModItems.GRASSLAND_SLIME_SPAWN_EGG.get(),
                ModItems.TUMBLEWEED_SLIME_SPAWN_EGG.get(),
                ModItems.GHOUL_SLIME_SPAWN_EGG.get(),
                ModItems.SWAMP_SLIME_SPAWN_EGG.get(),
                ModItems.SMALL_SHOGGOTH_SPAWN_EGG.get(),
                ModItems.SHOGGOTH_MUD_SPAWN_EGG.get(),
                ModItems.SNOW_SLIME_SPAWN_EGG.get(),
                ModItems.POPSICLE_SLIME_SPAWN_EGG.get(), ModItems.APPLE_SLIME_SPAWN_EGG.get(), ModItems.ICE_BALL_SLIME_SPAWN_EGG.get(),
                ModItems.SHOGGOTH_MARROW_SPAWN_EGG.get(),
                ModItems.SHOGGOTH_TENTACLE_SPAWN_EGG.get(),
                ModItems.SHOGGOTH_MINION_SPAWN_EGG.get(),
                ModItems.AURORA_SLIME_SPAWN_EGG.get(),
                ModItems.GHOST_SLIME_SPAWN_EGG.get(),
                ModItems.PUMPKIN_DRAGON_SLIME_SPAWN_EGG.get(),
                ModItems.CANDY_SLIME_SPAWN_EGG.get(),
                ModItems.BLOSSOM_SLIME_SPAWN_EGG.get(),
                ModItems.COCONUT_SLIME_SPAWN_EGG.get(),
                ModItems.ORE_BUG_SLIME_SPAWN_EGG.get(),
                ModItems.DEEP_SEA_SLIME_SPAWN_EGG.get(),
                ModItems.PUFFER_SLIME_SPAWN_EGG.get(),
                ModItems.PUFFER_SLIME_BABY_SPAWN_EGG.get());
        // 渍药凝胶（吸收了药水效果）：图标按药水颜色染色（配合 medicinal_gel_absorbed 白色底贴图）
        event.register((stack, tintIndex) -> {
            if (tintIndex != 0) {
                return -1;
            }
            PotionContents absorbed = stack.get(ModDataComponents.ABSORBED_POTION.get());
            return absorbed != null && absorbed.hasEffects() ? absorbed.getColor() : -1;
        }, ModItems.MEDICINAL_GEL.get());
    }

    /** 史莱姆桶根据装入的史莱姆种类选用对应贴图。 */
    private void registerItemProperties(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(
                    ModItems.SLIME_BUCKET.get(),
                    loc("slime_bucket_desert"),
                    (stack, level, entity, seed) -> SlimeBucketItem.isDesertCaptured(stack) ? 1.0F : 0.0F);
            ItemProperties.register(
                    ModItems.SLIME_BUCKET.get(),
                    loc("slime_bucket_ore_bug"),
                    (stack, level, entity, seed) -> SlimeBucketItem.isOreBugCaptured(stack) ? 1.0F : 0.0F);
            ItemProperties.register(ModItems.SLIME_BUCKET.get(), loc("slime_bucket_snow"),
                    (stack, level, entity, seed) -> SlimeBucketItem.isSnowCaptured(stack) ? 1.0F : 0.0F);
            ItemProperties.register(ModItems.SLIME_BUCKET.get(), loc("slime_bucket_apple"),
                    (stack, level, entity, seed) -> SlimeBucketItem.appleVariant(stack));
            // 渍药凝胶吸收了药水效果时切换到可染色的白色底模型（染色见 registerItemColors）
            ItemProperties.register(
                    ModItems.MEDICINAL_GEL.get(),
                    loc("absorbed"),
                    (stack, level, entity, seed) -> {
                        PotionContents absorbed = stack.get(ModDataComponents.ABSORBED_POTION.get());
                        return absorbed != null && absorbed.hasEffects() ? 1.0F : 0.0F;
                    });
        });
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ICE_TORNADO.get(), IceTornadoRenderer::new);
        event.registerEntityRenderer(ModEntities.ICE_BALL_SLIME.get(), IceBallSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.POPSICLE_SLIME.get(), ctx -> new SlimeGeoRenderer<>(ctx,
                new SlimeGeoModel<>(loc("geo/popsicle_slime.geo.json"), loc("textures/entity/popsicle_slime.png"), loc("animations/popsicle_slime.animation.json"))));
        event.registerEntityRenderer(ModEntities.APPLE_SLIME.get(), ctx -> new SlimeGeoRenderer<>(ctx,
                new SlimeGeoModel<cn.blockforge.generated.neoforgeworneoforgewo.entity.AppleSlimeEntity>(loc("geo/apple_slime.geo.json"), loc("textures/entity/apple_slime_red.png"), loc("animations/apple_slime.animation.json")) {
                    @Override public ResourceLocation getTextureResource(cn.blockforge.generated.neoforgeworneoforgewo.entity.AppleSlimeEntity slime) {
                        return loc("textures/entity/apple_slime_" + switch (slime.color()) { case 1 -> "green"; case 2 -> "gold"; default -> "red"; } + ".png");
                    }
                }));
        event.registerEntityRenderer(ModEntities.FOREST_SLIME.get(), ForestSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.FOREST_SLIME_BABY.get(), ForestSlimeBabyRenderer::new);
        event.registerEntityRenderer(ModEntities.STUMP_SLIME.get(), StumpSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.DESERT_SLIME.get(), DesertSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.DESERT_SLIME_BABY.get(), DesertSlimeBabyRenderer::new);
        event.registerEntityRenderer(ModEntities.GRASSLAND_SLIME.get(), GrasslandSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.TUMBLEWEED_SLIME.get(), TumbleweedSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.GHOUL_SLIME.get(), GhoulSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.SWAMP_SLIME.get(), SwampSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.SWAMP_SLIME_BABY.get(), SwampSlimeBabyRenderer::new);
        event.registerEntityRenderer(ModEntities.SMALL_SHOGGOTH.get(), SmallShoggothRenderer::new);
        event.registerEntityRenderer(ModEntities.SHOGGOTH_MUD.get(), ctx -> new ShoggothRenderer<>(ctx, "shoggoth_mud", 0.8F));
        event.registerEntityRenderer(ModEntities.SNOW_SLIME.get(), ctx -> new SlimeGeoRenderer<>(ctx,
                new SlimeGeoModel<>(loc("geo/snow_slime.geo.json"), loc("textures/entity/snow_slime.png"), loc("animations/snow_slime.animation.json"))));
        event.registerEntityRenderer(ModEntities.SNOW_SLIME_BABY.get(), ctx -> new SlimeGeoRenderer<>(ctx,
                new SlimeGeoModel<>(loc("geo/forest_slime_baby.geo.json"), loc("textures/entity/snow_slime_baby.png"), loc("animations/forest_slime_baby.animation.json"))));
        event.registerEntityRenderer(ModEntities.SHOGGOTH_MARROW.get(), ctx -> new ShoggothRenderer<>(ctx, "shoggoth_marrow", 1.5F));
        event.registerEntityRenderer(ModEntities.SHOGGOTH_TENTACLE.get(), ctx -> new ShoggothRenderer<>(ctx, "shoggoth_tentacle", 0.45F));
        event.registerEntityRenderer(ModEntities.SHOGGOTH_MINION.get(), ctx -> new ShoggothRenderer<>(ctx, "shoggoth_minion", 0.4F));
        event.registerEntityRenderer(ModEntities.SHOGGOTH_BOLT.get(), ctx -> new ShoggothRenderer<>(ctx, "shoggoth_bolt", 0F));
        event.registerEntityRenderer(ModEntities.AURORA_SLIME.get(), AuroraSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.GHOST_SLIME.get(), GhostSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.PUMPKIN_DRAGON_SLIME.get(), PumpkinDragonSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.CANDY_SLIME.get(), CandySlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.MUMMY_SLUDGE.get(), MummySludgeRenderer::new);
        event.registerEntityRenderer(ModEntities.BLOSSOM_SLIME.get(), BlossomSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.COCONUT_SLIME.get(), CoconutSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.ORE_BUG_SLIME.get(), OreBugSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.DEEP_SEA_SLIME.get(), DeepSeaSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.GEL_BOMB.get(), GelBombRenderer::new);
        event.registerEntityRenderer(ModEntities.PUFFER_SLIME.get(), PufferSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.PUFFER_SLIME_BABY.get(), PufferSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.SOUL_PROJECTILE.get(), context -> new ThrownItemRenderer<>(context, 1.0F, true));
        // 手雷 / 雷管：飞行时渲染为物品本身
        event.registerEntityRenderer(ModEntities.GRENADE.get(), context -> new ThrownItemRenderer<>(context, 1.0F, true));
        event.registerEntityRenderer(ModEntities.DETONATOR.get(), context -> new ThrownItemRenderer<>(context, 1.0F, true));
        event.registerEntityRenderer(ModEntities.ICE_POTION_BOMB.get(), context -> new ThrownItemRenderer<>(context, 1.0F, true));
        event.registerEntityRenderer(ModEntities.TUNNEL_BOMB.get(), context -> new ThrownItemRenderer<>(context, 1.0F, true));
        // 手雷箭 / 爆炸箭 / 冰冻箭 / 水中箭：飞行时用玩家提供的 3D 模型
        //（冰冻箭、水中箭与爆炸箭同款模型，只是贴图不同；物品栏仍是各自的 2D 图标）
        event.registerEntityRenderer(ModEntities.GRENADE_ARROW.get(),
                context -> new ExplosiveArrowRenderer<>(context, ModItems.GRENADE_ARROW.get(), "item/grenade_arrow_model"));
        event.registerEntityRenderer(ModEntities.EXPLOSIVE_ARROW.get(),
                context -> new ExplosiveArrowRenderer<>(context, ModItems.EXPLOSIVE_ARROW.get(), "item/explosive_arrow_model"));
        event.registerEntityRenderer(ModEntities.FROZEN_ARROW.get(),
                context -> new ExplosiveArrowRenderer<>(context, ModItems.FROZEN_ARROW.get(), "item/frozen_arrow_model"));
        event.registerEntityRenderer(ModEntities.WATER_ARROW.get(),
                context -> new ExplosiveArrowRenderer<>(context, ModItems.WATER_ARROW.get(), "item/water_arrow_model"));
        // 被点燃的黏性TNT：闪烁的方块实体
        event.registerEntityRenderer(ModEntities.STICKY_TNT.get(), StickyTntRenderer::new);
        event.registerEntityRenderer(ModEntities.UNDERWATER_TNT.get(), net.minecraft.client.renderer.entity.TntRenderer::new);
        event.registerEntityRenderer(ModEntities.WATER_MINE.get(), context -> new ThrownItemRenderer<>(context, 1.0F, true));
        event.registerBlockEntityRenderer(ModBlockEntities.SOUL_INCENSE.get(), context -> new SoulIncenseRendering.BlockRenderer());
        event.registerBlockEntityRenderer(ModBlockEntities.EVIL_COCOON.get(), context -> new EvilCocoonRenderer());
        // 糖浆弹 / 南瓜龙息：飞行时渲染为物品本身（模型沿用灵魂弹、贴图各自替换）
        event.registerEntityRenderer(ModEntities.SYRUP_BALL.get(), context -> new ThrownItemRenderer<>(context, 1.0F, true));
        event.registerEntityRenderer(ModEntities.PUMPKIN_DRAGON_BREATH.get(), context -> new ThrownItemRenderer<>(context, 1.0F, true));
        event.registerEntityRenderer(ModEntities.PUMPKIN_DRAGON_BREATH_CLOUD.get(), NoopRenderer::new);
        // 南瓜龙头（放置状态）用 GeckoLib 方块实体渲染
        event.registerBlockEntityRenderer(cn.blockforge.generated.neoforgeworneoforgewo.ModBlockEntities.PUMPKIN_DRAGON_HEAD.get(),
                dispatcher -> new PumpkinDragonHeadBER());
        // 史莱姆研究台（放置状态）：同一套路，另按 FACING 旋转
        event.registerBlockEntityRenderer(cn.blockforge.generated.neoforgeworneoforgewo.ModBlockEntities.SLIME_RESEARCH_BENCH.get(),
                dispatcher -> new SlimeResearchBenchBER());
        event.registerBlockEntityRenderer(ModBlockEntities.FROZEN_SLIME.get(),
                dispatcher -> new FrozenSlimeRendering.BlockRenderer());
    }

    /** 黄绿色火光粒子：贴图在 assets/&lt;ns&gt;/particles/moistureproof_flame.json 里声明。 */
    private void registerParticleProviders(net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(cn.blockforge.generated.neoforgeworneoforgewo.ModParticles.MOISTUREPROOF_FLAME.get(),
                MoistureproofFlameParticle.Provider::new);
        event.registerSpriteSet(cn.blockforge.generated.neoforgeworneoforgewo.ModParticles.COCOON_BLAST.get(),
                CocoonBlastParticle.Provider::new);
    }

    /** 南瓜龙头的物品栏/手上渲染：交给 GeckoLib 画 geo 模型（戴在头上由原版头盔层走同一条管线）。 */
    private void registerItemExtensions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return PumpkinDragonHeadItemRenderer.shared();
            }
        }, ModItems.PUMPKIN_DRAGON_HEAD.get());
        // 史莱姆研究台物品图标：同样交给 GeckoLib 画 geo 模型
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return SlimeResearchBenchItemRenderer.shared();
            }
        }, ModItems.SLIME_RESEARCH_BENCH.get());
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            private SoulIncenseRendering.ItemRenderer renderer;
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new SoulIncenseRendering.ItemRenderer();
                return renderer;
            }
        }, ModItems.SOUL_INCENSE.get(), ModItems.GROWTH_INCENSE.get());
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return FrozenSlimeRendering.ItemRenderer.shared();
            }
        }, ModItems.FROZEN_SLIME.get());
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            private PopsicleRenderer renderer;
            @Override public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new PopsicleRenderer();
                return renderer;
            }
        }, ModItems.POPSICLE.get(), ModItems.FRUIT_POPSICLE.get(), ModItems.MILK_POPSICLE.get(),
                ModItems.CHOCOLATE_POPSICLE.get(), ModItems.PERFECT_POPSICLE.get());
    }

    /** 史莱姆研究台界面。 */
    private void registerScreens(RegisterMenuScreensEvent event) {
        event.register(cn.blockforge.generated.neoforgeworneoforgewo.ModMenuTypes.QUIVER.get(), QuiverScreen::new);
        event.register(cn.blockforge.generated.neoforgeworneoforgewo.ModMenuTypes.SLIME_RESEARCH_BENCH.get(),
                SlimeResearchBenchScreen::new);
    }

    private static final net.minecraft.client.resources.model.ModelResourceLocation PUMPKIN_HEAD_ICON =
            new net.minecraft.client.resources.model.ModelResourceLocation(loc("item/pumpkin_dragon_head_icon"),
                    net.minecraft.client.resources.model.ModelResourceLocation.STANDALONE_VARIANT);

    private void applyPumpkinDragonHeadIcon(net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult event) {
        var key = new net.minecraft.client.resources.model.ModelResourceLocation(loc("pumpkin_dragon_head"), "inventory");
        var icon = event.getModels().get(PUMPKIN_HEAD_ICON);
        if (icon != null) {
            event.getModels().computeIfPresent(key, (id, model) -> new net.neoforged.neoforge.client.model.BakedModelWrapper<>(model) {
                // 物品栏在切换到平面图标之前，就会向这个外层模型查询光照。
                @Override
                public boolean usesBlockLight() {
                    return icon.usesBlockLight();
                }

                @Override
                public boolean isGui3d() {
                    return icon.isGui3d();
                }

                @Override
                public net.minecraft.client.resources.model.BakedModel applyTransform(
                        net.minecraft.world.item.ItemDisplayContext context, com.mojang.blaze3d.vertex.PoseStack pose,
                        boolean leftHand) {
                    var selected = context == net.minecraft.world.item.ItemDisplayContext.GUI ? icon : originalModel;
                    return selected.applyTransform(context, pose, leftHand);
                }
            });
        }
    }

    /** 独立模型需要额外登记才会被加载进模型管理器。 */
    private void registerAdditionalModels(net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional event) {
        event.register(PUMPKIN_HEAD_ICON);
        PopsicleIcons.register(event);
        GelBombRenderer.registerModels(event);
        event.register(new net.minecraft.client.resources.model.ModelResourceLocation(
                loc("item/grenade_arrow_model"), net.minecraft.client.resources.model.ModelResourceLocation.STANDALONE_VARIANT));
        event.register(new net.minecraft.client.resources.model.ModelResourceLocation(
                loc("item/explosive_arrow_model"), net.minecraft.client.resources.model.ModelResourceLocation.STANDALONE_VARIANT));
        event.register(new net.minecraft.client.resources.model.ModelResourceLocation(
                loc("item/frozen_arrow_model"), net.minecraft.client.resources.model.ModelResourceLocation.STANDALONE_VARIANT));
        event.register(new net.minecraft.client.resources.model.ModelResourceLocation(
                loc("item/water_arrow_model"), net.minecraft.client.resources.model.ModelResourceLocation.STANDALONE_VARIANT));
    }
    private static ResourceLocation loc(String path) { return ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, path); }
    public static final class ForestSlimeRenderer extends SlimeGeoRenderer<ForestSlimeEntity> { public ForestSlimeRenderer(EntityRendererProvider.Context c) { super(c, new SlimeGeoModel<>(loc("geo/forest_slime.geo.json"), loc("textures/entity/forest_slime.png"), loc("animations/forest_slime.animation.json"))); } }
    public static final class ForestSlimeBabyRenderer extends SlimeGeoRenderer<ForestSlimeBabyEntity> { public ForestSlimeBabyRenderer(EntityRendererProvider.Context c) { super(c, new SlimeGeoModel<>(loc("geo/forest_slime_baby.geo.json"), loc("textures/entity/forest_slime_baby.png"), loc("animations/forest_slime_baby.animation.json"))); } }
    public static final class StumpSlimeRenderer extends SlimeGeoRenderer<StumpSlimeEntity> { public StumpSlimeRenderer(EntityRendererProvider.Context c) { super(c, new StumpSlimeModel()); } }
    public static final class DesertSlimeRenderer extends SlimeGeoRenderer<DesertSlimeEntity> { public DesertSlimeRenderer(EntityRendererProvider.Context c) { super(c, new SlimeGeoModel<>(loc("geo/desert_slime.geo.json"), loc("textures/entity/desert_slime.png"), loc("animations/desert_slime.animation.json"))); } }
    public static final class DesertSlimeBabyRenderer extends SlimeGeoRenderer<DesertSlimeBabyEntity> { public DesertSlimeBabyRenderer(EntityRendererProvider.Context c) { super(c, new SlimeGeoModel<>(loc("geo/desert_slime_baby.geo.json"), loc("textures/entity/desert_slime_baby.png"), loc("animations/desert_slime_baby.animation.json"))); } }
    public static final class GrasslandSlimeRenderer extends SlimeGeoRenderer<GrasslandSlimeEntity> { public GrasslandSlimeRenderer(EntityRendererProvider.Context c) { super(c, new SlimeGeoModel<>(loc("geo/grassland_slime.geo.json"), loc("textures/entity/grassland_slime.png"), loc("animations/grassland_slime.animation.json"))); } }
    public static final class TumbleweedSlimeRenderer extends SlimeGeoRenderer<TumbleweedSlimeEntity> { public TumbleweedSlimeRenderer(EntityRendererProvider.Context c) { super(c, new TumbleweedSlimeModel(loc("geo/tumbleweed_slime.geo.json"), loc("textures/entity/tumbleweed_slime.png"), loc("animations/tumbleweed_slime.animation.json"))); } }
    public static final class GhoulSlimeRenderer extends SlimeGeoRenderer<GhoulSlimeEntity> { public GhoulSlimeRenderer(EntityRendererProvider.Context c) { super(c, new SlimeGeoModel<>(loc("geo/ghoul_slime.geo.json"), loc("textures/entity/ghoul_slime.png"), loc("animations/ghoul_slime.animation.json"))); } }
    public static final class SwampSlimeRenderer extends SlimeGeoRenderer<SwampSlimeEntity> { public SwampSlimeRenderer(EntityRendererProvider.Context c) { super(c, new SlimeGeoModel<>(loc("geo/swamp_slime.geo.json"), loc("textures/entity/swamp_slime.png"), loc("animations/swamp_slime.animation.json"))); } }
    public static final class SwampSlimeBabyRenderer extends SlimeGeoRenderer<SwampSlimeBabyEntity> { public SwampSlimeBabyRenderer(EntityRendererProvider.Context c) { super(c, new SlimeGeoModel<>(loc("geo/swamp_slime_baby.geo.json"), loc("textures/entity/swamp_slime_baby.png"), loc("animations/swamp_slime_baby.animation.json"))); } }
    public static final class SmallShoggothRenderer extends SlimeGeoRenderer<SmallShoggothEntity> { public SmallShoggothRenderer(EntityRendererProvider.Context c) { super(c, new SlimeGeoModel<>(loc("geo/small_shoggoth.geo.json"), loc("textures/entity/small_shoggoth.png"), loc("animations/small_shoggoth.animation.json"))); } }
    public static final class AuroraSlimeRenderer extends SlimeGeoRenderer<AuroraSlimeEntity> { public AuroraSlimeRenderer(EntityRendererProvider.Context c) { super(c, new SlimeGeoModel<>(loc("geo/aurora_slime.geo.json"), loc("textures/entity/aurora_slime.png"), loc("animations/aurora_slime.animation.json"))); } }
    public static final class GhostSlimeRenderer extends SlimeGeoRenderer<GhostSlimeEntity> { public GhostSlimeRenderer(EntityRendererProvider.Context c) { super(c, new SlimeGeoModel<>(loc("geo/ghost_slime.geo.json"), loc("textures/entity/ghost_slime.png"), loc("animations/ghost_slime.animation.json"))); } }
    public static final class PumpkinDragonSlimeRenderer extends SlimeGeoRenderer<PumpkinDragonSlimeEntity> { public PumpkinDragonSlimeRenderer(EntityRendererProvider.Context c) { super(c, new SlimeGeoModel<>(loc("geo/pumpkin_dragon_slime.geo.json"), loc("textures/entity/pumpkin_dragon_slime.png"), loc("animations/pumpkin_dragon_slime.animation.json"))); } }
    public static final class CandySlimeRenderer extends SlimeGeoRenderer<CandySlimeEntity> { public CandySlimeRenderer(EntityRendererProvider.Context c) { super(c, new SlimeGeoModel<>(loc("geo/candy_slime.geo.json"), loc("textures/entity/candy_slime.png"), loc("animations/candy_slime.animation.json"))); } }
    public static final class MummySludgeRenderer extends SlimeGeoRenderer<MummySludgeEntity> { public MummySludgeRenderer(EntityRendererProvider.Context c) { super(c, new SlimeGeoModel<>(loc("geo/mummy_sludge.geo.json"), loc("textures/entity/mummy_sludge.png"), loc("animations/mummy_sludge.animation.json"))); } }
    public static final class BlossomSlimeRenderer extends SlimeGeoRenderer<BlossomSlimeEntity> { public BlossomSlimeRenderer(EntityRendererProvider.Context c) { super(c, new SlimeGeoModel<>(loc("geo/blossom_slime.geo.json"), loc("textures/entity/blossom_slime.png"), loc("animations/blossom_slime.animation.json"))); } }
    public static final class CoconutSlimeRenderer extends SlimeGeoRenderer<CoconutSlimeEntity> { public CoconutSlimeRenderer(EntityRendererProvider.Context c) { super(c, new CoconutSlimeModel(loc("geo/coconut_slime.geo.json"), loc("textures/entity/coconut_slime.png"), loc("animations/coconut_slime.animation.json"))); } }
    public static final class OreBugSlimeRenderer extends SlimeGeoRenderer<OreBugSlimeEntity> { public OreBugSlimeRenderer(EntityRendererProvider.Context c) { super(c, new OreBugSlimeModel(loc("geo/ore_bug_slime.geo.json"), loc("textures/entity/ore_bug_slime.png"), loc("animations/ore_bug_slime.animation.json"))); } }
    public static final class DeepSeaSlimeRenderer extends SlimeGeoRenderer<DeepSeaSlimeEntity> { public DeepSeaSlimeRenderer(EntityRendererProvider.Context c) { super(c, new SlimeGeoModel<>(loc("geo/deep_sea_slime.geo.json"), loc("textures/entity/deep_sea_slime.png"), loc("animations/deep_sea_slime.animation.json"))); } }
}
