package cn.blockforge.generated.neoforgeworneoforgewo;

import cn.blockforge.generated.neoforgeworneoforgewo.blockentity.FrozenSlimeBlockEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.blockentity.PumpkinDragonHeadBlockEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.blockentity.SlimeResearchBenchBlockEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.blocks.PumpkinDragonHeadBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, GeneratedMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PumpkinDragonHeadBlockEntity>> PUMPKIN_DRAGON_HEAD =
            BLOCK_ENTITY_TYPES.register("pumpkin_dragon_head", () -> BlockEntityType.Builder
                    .of(PumpkinDragonHeadBlockEntity::new, ModBlocks.PUMPKIN_DRAGON_HEAD.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SlimeResearchBenchBlockEntity>> SLIME_RESEARCH_BENCH =
            BLOCK_ENTITY_TYPES.register("slime_research_bench", () -> BlockEntityType.Builder
                    .of(SlimeResearchBenchBlockEntity::new, ModBlocks.SLIME_RESEARCH_BENCH.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FrozenSlimeBlockEntity>> FROZEN_SLIME =
            BLOCK_ENTITY_TYPES.register("frozen_slime", () -> BlockEntityType.Builder
                    .of(FrozenSlimeBlockEntity::new, ModBlocks.FROZEN_SLIME.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<cn.blockforge.generated.neoforgeworneoforgewo.blockentity.SoulIncenseBlockEntity>> SOUL_INCENSE =
            BLOCK_ENTITY_TYPES.register("soul_incense", () -> BlockEntityType.Builder
                    .of(cn.blockforge.generated.neoforgeworneoforgewo.blockentity.SoulIncenseBlockEntity::new, ModBlocks.SOUL_INCENSE.get(), ModBlocks.GROWTH_INCENSE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<cn.blockforge.generated.neoforgeworneoforgewo.blockentity.EvilCocoonBlockEntity>> EVIL_COCOON =
            BLOCK_ENTITY_TYPES.register("evil_cocoon", () -> BlockEntityType.Builder
                    .of(cn.blockforge.generated.neoforgeworneoforgewo.blockentity.EvilCocoonBlockEntity::new, ModBlocks.EVIL_COCOON.get()).build(null));

    private ModBlockEntities() {}
}
