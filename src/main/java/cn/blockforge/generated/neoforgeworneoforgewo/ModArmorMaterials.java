package cn.blockforge.generated.neoforgeworneoforgewo;

import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 模组头盔的盔甲材料（护甲值、韧性、修理材料等）。
 *
 * 穿戴外观：半透膜头盔用 GeckoLib 画用户模型；其余潜水头盔复用原版金属盔甲贴图
 * （铜/铁→铁层、金→金层、深海潜游者→钻石层），物品栏图标一律用用户给的 2D 贴图。
 */
public final class ModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, GeneratedMod.MOD_ID);

    /** 半透膜头盔：护甲 1，氧气消耗减半（见 ModEvents 呼吸事件）。 */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SEMI_PERMEABLE =
            ARMOR_MATERIALS.register("semi_permeable", () -> new ArmorMaterial(
                    Map.of(ArmorItem.Type.HELMET, 1),
                    9,
                    // 1.21.1 的 SoundEvents 字段本身就是 Holder<SoundEvent>
                    SoundEvents.ARMOR_EQUIP_LEATHER,
                    () -> Ingredient.of(ModItems.HYDROGEL.get()),
                    // 材质层只是登记用：实际穿戴渲染走 GeckoLib，原版盔甲贴图不会被采样
                    List.of(new ArmorMaterial.Layer(
                            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "semi_permeable"))),
                    0.0F,
                    0.0F));

    /** 铜潜水头盔：护甲 1、韧性 1。 */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> COPPER_DIVING =
            ARMOR_MATERIALS.register("copper_diving", () -> new ArmorMaterial(
                    Map.of(ArmorItem.Type.HELMET, 1),
                    9,
                    SoundEvents.ARMOR_EQUIP_CHAIN,
                    () -> Ingredient.of(net.minecraft.world.item.Items.COPPER_INGOT),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.withDefaultNamespace("iron"))),
                    1.0F,
                    0.0F));

    /** 金潜水头盔：护甲 0（用户要求不提供护甲值）、韧性 2。 */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> GOLDEN_DIVING =
            ARMOR_MATERIALS.register("golden_diving", () -> new ArmorMaterial(
                    Map.of(ArmorItem.Type.HELMET, 0),
                    25,
                    SoundEvents.ARMOR_EQUIP_GOLD,
                    () -> Ingredient.of(net.minecraft.world.item.Items.GOLD_INGOT),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.withDefaultNamespace("gold"))),
                    2.0F,
                    0.0F));

    /** 铁潜水头盔：护甲 2、韧性 1。 */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> IRON_DIVING =
            ARMOR_MATERIALS.register("iron_diving", () -> new ArmorMaterial(
                    Map.of(ArmorItem.Type.HELMET, 2),
                    9,
                    SoundEvents.ARMOR_EQUIP_IRON,
                    () -> Ingredient.of(net.minecraft.world.item.Items.IRON_INGOT),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.withDefaultNamespace("iron"))),
                    1.0F,
                    0.0F));

    /** 深海潜游者：护甲 2、韧性 2。 */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DEEP_SEA =
            ARMOR_MATERIALS.register("deep_sea", () -> new ArmorMaterial(
                    Map.of(ArmorItem.Type.HELMET, 2),
                    10,
                    SoundEvents.ARMOR_EQUIP_DIAMOND,
                    () -> Ingredient.of(ModItems.HYDROGEL.get()),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.withDefaultNamespace("diamond"))),
                    2.0F,
                    0.0F));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SEA_GOD =
            ARMOR_MATERIALS.register("sea_god", () -> new ArmorMaterial(
                    Map.of(ArmorItem.Type.HELMET, 4),
                    10,
                    SoundEvents.ARMOR_EQUIP_DIAMOND,
                    () -> Ingredient.of(ModItems.HYDROGEL.get()),
                    List.of(new ArmorMaterial.Layer(GeneratedMod.loc("sea_god"))),
                    4.0F,
                    0.0F));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SANDSTRIDER =
            ARMOR_MATERIALS.register("sandstrider", () -> new ArmorMaterial(Map.of(ArmorItem.Type.BOOTS, 1),
                    15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(net.minecraft.world.item.Items.LEATHER),
                    List.of(new ArmorMaterial.Layer(GeneratedMod.loc("sandstrider_boots"))), 1F, 0F));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> QUIVER =
            ARMOR_MATERIALS.register("quiver", () -> new ArmorMaterial(
                    Map.of(ArmorItem.Type.CHESTPLATE, 1), 0, SoundEvents.ARMOR_EQUIP_LEATHER,
                    () -> Ingredient.EMPTY, List.of(new ArmorMaterial.Layer(GeneratedMod.loc("quiver"))),
                    0F, 0F));

    private ModArmorMaterials() {}
}
