package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.client.DivingHelmetArmorRenderer;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 潜水头盔（铜 / 金 / 铁）：
 * - 氧气消耗速度变为原来的三分之一（判定在 ModEvents 的呼吸事件里）；
 * - 水下挖掘速度与地面一致（水下挖掘系数 0.2 → 1.0，靠 +0.8 的属性加成）；
 * - 游泳速度 +30%（水中行动效率 +0.3）。
 * 护甲值 / 韧性 / 耐久在 ModArmorMaterials 与 ModItems 注册处设定。
 *
 * 穿戴外观：三种潜水头盔共用用户上传的同一份模型（geo/diving_helmet.geo.json），
 * 只有贴图不同——贴图路径由构造参数给出；物品栏图标仍是各自的 2D 贴图。
 */
public class DivingHelmetItem extends ArmorItem implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ResourceLocation armorTexture;

    public DivingHelmetItem(Holder<ArmorMaterial> material, Properties properties, ResourceLocation armorTexture) {
        super(material, ArmorItem.Type.HELMET, properties);
        this.armorTexture = armorTexture;
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        return super.getDefaultAttributeModifiers()
                // 原版水下挖掘系数默认 0.2，+0.8 后与地面一致
                .withModifierAdded(Attributes.SUBMERGED_MINING_SPEED,
                        new AttributeModifier(GeneratedMod.loc("diving_underwater_mining"),
                                0.8, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.HEAD)
                // 水中行动效率 +0.3 ≈ 游泳速度 +30%
                .withModifierAdded(Attributes.WATER_MOVEMENT_EFFICIENCY,
                        new AttributeModifier(GeneratedMod.loc("diving_swimming"),
                                0.3, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.HEAD);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip." + GeneratedMod.MOD_ID + ".diving_helmet")
                .withStyle(ChatFormatting.BLUE));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // 静态模型：无动画
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private DivingHelmetArmorRenderer renderer;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack,
                                                          EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                if (this.renderer == null) {
                    this.renderer = new DivingHelmetArmorRenderer(armorTexture);
                }
                this.renderer.prepForRender(livingEntity, itemStack, equipmentSlot, original);
                return this.renderer;
            }
        });
    }
}
