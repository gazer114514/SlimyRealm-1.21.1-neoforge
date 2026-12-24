package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import cn.blockforge.generated.neoforgeworneoforgewo.items.QuiverItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

// 只在客户端安装了 Curios 时加载，复用各件物品在原装备栏的护甲模型。
final class CurioArmorRendering {
    private CurioArmorRendering() {}

    static void register() {
        registerSlot(EquipmentSlot.CHEST, ModItems.POTION_QUIVER.get(), ModItems.CHAOS_QUIVER.get(), ModItems.ORDER_QUIVER.get());
        registerSlot(EquipmentSlot.HEAD, ModItems.SEMI_PERMEABLE_HELMET.get(), ModItems.COPPER_DIVING_HELMET.get(),
                ModItems.GOLDEN_DIVING_HELMET.get(), ModItems.IRON_DIVING_HELMET.get(), ModItems.DEEP_SEA_DIVER.get(),
                ModItems.SEA_GOD_HELMET.get());
        registerSlot(EquipmentSlot.FEET, ModItems.SANDSTRIDER_BOOTS.get());
    }

    private static void registerSlot(EquipmentSlot slot, Item... items) {
        for (Item item : items) CuriosRendererRegistry.register(item, () -> new ArmorAsCurio(slot));
    }

    private record ArmorAsCurio(EquipmentSlot armorSlot) implements ICurioRenderer {
        @Override
        public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext context,
                PoseStack pose, RenderLayerParent<T, M> parent, MultiBufferSource buffers, int light,
                float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float headYaw, float headPitch) {
            if (!(parent.getModel() instanceof HumanoidModel<?> humanoid)) return;
            var wearer = context.entity();
            var equipped = wearer.getItemBySlot(armorSlot);
            // 两个箭袋会占据同一处；同一装备也不重复画一层。
            if (equipped.is(stack.getItem()) || (stack.getItem() instanceof QuiverItem && equipped.getItem() instanceof QuiverItem)) return;
            var extensions = IClientItemExtensions.of(stack);
            if (extensions.getHumanoidArmorModel(wearer, stack, armorSlot, humanoid) instanceof GeoArmorRenderer<?> model) {
                renderGeoArmor(model, stack, pose, buffers, light, partialTick);
            }
        }
    }

    private static <A extends Item & GeoItem> void renderGeoArmor(GeoArmorRenderer<A> model, ItemStack stack,
            PoseStack pose, MultiBufferSource buffers, int light, float partialTick) {
        // 用饰品层传入的缓冲区，背包人物预览里也能正确绘制。
        var item = model.getAnimatable();
        var type = model.getRenderType(item, model.getTextureLocation(item), buffers, partialTick);
        var vertices = ItemRenderer.getArmorFoilBuffer(buffers, type, stack.hasFoil());
        model.defaultRender(pose, item, buffers, null, vertices, 0, partialTick, light);
    }
}
