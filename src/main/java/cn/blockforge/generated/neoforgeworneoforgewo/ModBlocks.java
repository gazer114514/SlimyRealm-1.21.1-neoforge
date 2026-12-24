package cn.blockforge.generated.neoforgeworneoforgewo;

import cn.blockforge.generated.neoforgeworneoforgewo.blocks.MoistureproofTorchBlock;
import cn.blockforge.generated.neoforgeworneoforgewo.blocks.MoistureproofWallTorchBlock;
import cn.blockforge.generated.neoforgeworneoforgewo.blocks.PumpkinDragonHeadBlock;
import cn.blockforge.generated.neoforgeworneoforgewo.blocks.SlimeResearchBenchBlock;
import cn.blockforge.generated.neoforgeworneoforgewo.blocks.StickyTntBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(GeneratedMod.MOD_ID);

    /**
     * 灵魂玻璃：硬度、音效、挖掘手感完全复制原版玻璃。
     * "只能精准采集获得"由战利品表限制（见 data/.../loot_table/blocks/soul_glass.json），
     * 不用精准采集挖掉时什么都不掉，但灵魂沙烧炼和合成仍然可以得到它。
     */
    public static final DeferredBlock<Block> SOUL_GLASS = BLOCKS.register("soul_glass",
            () -> new TransparentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)));

    /** 灵魂玻璃板：方块属性、模型结构、配方、战利品全部参考原版玻璃板；
     *  正面（pane）用灵魂玻璃贴图，边条（edge）用玩家给的"灵魂玻璃板顶"贴图。
     *  （1.21.1 原版玻璃板用的就是 IronBarsBlock，没有单独的 GlassPaneBlock 类） */
    public static final DeferredBlock<IronBarsBlock> SOUL_GLASS_PANE = BLOCKS.register("soul_glass_pane",
            () -> new IronBarsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS_PANE)) {
                @Override
                protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
                    return state.getFluidState().isEmpty();
                }
            });

    /** 黏性TNT：点燃后吸附周围完整物块（见 StickyTntBlock / StickyPrimedTntEntity）。 */
    public static final DeferredBlock<StickyTntBlock> STICKY_TNT = BLOCKS.register("sticky_tnt",
            () -> new StickyTntBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TNT)));

    /** 防潮火把：不会被水冲掉，有含水状态；火光粒子在 animateTick 里换成模组的黄绿色 flame
     *  （构造时不能直接取自定义粒子——方块注册早于粒子注册，取会拿到未绑定值）。 */
    public static final DeferredBlock<MoistureproofTorchBlock> MOISTUREPROOF_TORCH = BLOCKS.register("moistureproof_torch",
            () -> new MoistureproofTorchBlock(ParticleTypes.FLAME, BlockBehaviour.Properties.ofFullCopy(Blocks.TORCH)));

    /** 防潮墙上火把。 */
    public static final DeferredBlock<MoistureproofWallTorchBlock> MOISTUREPROOF_WALL_TORCH =
            BLOCKS.register("moistureproof_wall_torch",
                    () -> new MoistureproofWallTorchBlock(ParticleTypes.FLAME,
                            BlockBehaviour.Properties.ofFullCopy(Blocks.WALL_TORCH)));

    /** 防潮灯笼：套用原版灯笼模型（贴图为玩家提供），不会被水冲掉，有含水状态。 */
    public static final DeferredBlock<LanternBlock> MOISTUREPROOF_LANTERN = BLOCKS.register("moistureproof_lantern",
            () -> new LanternBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN)));

    /** 南瓜龙头：可放置、可戴头上的装饰头颅（GeckoLib 渲染 geo 模型）。
     *  破坏/放置音效与原版南瓜一致（原版南瓜方块用的就是 SoundType.WOOD）。 */
    public static final DeferredBlock<PumpkinDragonHeadBlock> PUMPKIN_DRAGON_HEAD = BLOCKS.register("pumpkin_dragon_head",
            () -> new PumpkinDragonHeadBlock(BlockBehaviour.Properties.of()
                    .strength(1.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    /** 史莱姆研究台：工作方块（模型/贴图/界面图都是用户提供的），右键打开研究界面。 */
    public static final DeferredBlock<SlimeResearchBenchBlock> SLIME_RESEARCH_BENCH = BLOCKS.register("slime_research_bench",
            () -> new SlimeResearchBenchBlock(BlockBehaviour.Properties.of()
                    .strength(2.5F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    public static final DeferredBlock<cn.blockforge.generated.neoforgeworneoforgewo.blocks.GelBombLightBlock> GEL_BOMB_LIGHT =
            BLOCKS.register("gel_bomb_light", () -> new cn.blockforge.generated.neoforgeworneoforgewo.blocks.GelBombLightBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.LIGHT).lightLevel(state -> 14)));

    public static final DeferredBlock<cn.blockforge.generated.neoforgeworneoforgewo.blocks.FrozenSlimeBlock> FROZEN_SLIME =
            BLOCKS.register("frozen_slime", () -> new cn.blockforge.generated.neoforgeworneoforgewo.blocks.FrozenSlimeBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.ICE).noLootTable()));

    public static final DeferredBlock<cn.blockforge.generated.neoforgeworneoforgewo.blocks.UnderwaterTntBlock> UNDERWATER_TNT =
            BLOCKS.register("underwater_tnt", () -> new cn.blockforge.generated.neoforgeworneoforgewo.blocks.UnderwaterTntBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.TNT)));
    public static final DeferredBlock<cn.blockforge.generated.neoforgeworneoforgewo.blocks.SoulIncenseBlock> SOUL_INCENSE =
            BLOCKS.register("soul_incense", () -> new cn.blockforge.generated.neoforgeworneoforgewo.blocks.SoulIncenseBlock(
                    incenseProperties()));
   public static final DeferredBlock<cn.blockforge.generated.neoforgeworneoforgewo.blocks.SoulIncenseBlock> GROWTH_INCENSE =
           BLOCKS.register("growth_incense", () -> new cn.blockforge.generated.neoforgeworneoforgewo.blocks.SoulIncenseBlock(incenseProperties()));
   public static final DeferredBlock<net.minecraft.world.level.block.WaterlilyBlock> POND_LILY =
           BLOCKS.register("pond_lily", () -> new net.minecraft.world.level.block.WaterlilyBlock(
                   BlockBehaviour.Properties.ofFullCopy(Blocks.LILY_PAD).noCollission()));
   public static final DeferredBlock<cn.blockforge.generated.neoforgeworneoforgewo.blocks.EvilCocoonBlock> EVIL_COCOON =
           BLOCKS.register("evil_cocoon", () -> new cn.blockforge.generated.neoforgeworneoforgewo.blocks.EvilCocoonBlock(
                   BlockBehaviour.Properties.of().strength(0).sound(SoundType.SLIME_BLOCK).noOcclusion()));

   private static BlockBehaviour.Properties incenseProperties() {
       return BlockBehaviour.Properties.of().strength(1.5F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()
               .lightLevel(state -> state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT) ? 1 : 0);
   }

    private ModBlocks() {}
}
