package cn.blockforge.generated.neoforgeworneoforgewo;

import cn.blockforge.generated.neoforgeworneoforgewo.items.ContractData;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 自定义数据组件：契约石板里的"契约"；研究台物品上存的糖值。 */
public final class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(GeneratedMod.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ContractData>> CONTRACT =
            DATA_COMPONENTS.registerComponentType("contract",
                    builder -> builder.persistent(ContractData.CODEC));

    /** 史莱姆研究台拆下来时带走的糖值（0..100），放回去自动恢复。 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> BENCH_SUGAR =
            DATA_COMPONENTS.registerComponentType("bench_sugar",
                    builder -> builder.persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.VAR_INT));

    /** 渍药凝胶在研究台里"吸收"的药水内容（效果、颜色、药水 ID 原样保存）。 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.world.item.alchemy.PotionContents>> ABSORBED_POTION =
            DATA_COMPONENTS.<net.minecraft.world.item.alchemy.PotionContents>registerComponentType("absorbed_potion",
                    builder -> builder.persistent(net.minecraft.world.item.alchemy.PotionContents.CODEC)
                            .networkSynchronized(net.minecraft.world.item.alchemy.PotionContents.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> QUIVER_POINTS =
            DATA_COMPONENTS.registerComponentType("quiver_points", builder -> builder.persistent(Codec.intRange(0, 64)));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> QUIVER_CURSOR =
            DATA_COMPONENTS.registerComponentType("quiver_cursor", builder -> builder.persistent(Codec.intRange(0, 8)));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.world.item.alchemy.PotionContents>> QUIVER_SHOT =
            DATA_COMPONENTS.<net.minecraft.world.item.alchemy.PotionContents>registerComponentType("quiver_shot",
                    builder -> builder.persistent(net.minecraft.world.item.alchemy.PotionContents.CODEC)
                            .networkSynchronized(net.minecraft.world.item.alchemy.PotionContents.STREAM_CODEC));

    private ModDataComponents() {}
}
