package cn.blockforge.generated.neoforgeworneoforgewo;

import cn.blockforge.generated.neoforgeworneoforgewo.items.QuiverItem;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;

public final class CurioEquipment {
    private static final String CURIO = "curios";
    private CurioEquipment() {}

    public static void register() {
        if (ModList.get().isLoaded(CURIO)) Compat.register();
    }

    public static List<ItemStack> quivers(Player player) {
        return ModList.get().isLoaded(CURIO) ? Compat.quivers(player) : List.of();
    }

    public static boolean wearing(Player player, Predicate<ItemStack> predicate) {
        return ModList.get().isLoaded(CURIO) && Compat.wearing(player, predicate);
    }

    // 没有安装 Curios 时，不加载直接引用其接口的类。
    private static final class Compat {
        private static void register() {
            NeoForge.EVENT_BUS.addListener(Compat::attributes);
        }

        private static void attributes(CurioAttributeModifierEvent event) {
            if (event.getItemStack().getItem() instanceof QuiverItem
                    && event.getSlotContext().identifier().equals("back") && !event.getSlotContext().cosmetic()) {
                event.addModifier(Attributes.ARMOR,
                        new AttributeModifier(event.getId(), 1, AttributeModifier.Operation.ADD_VALUE));
            }
        }

        private static List<ItemStack> quivers(Player player) {
            List<ItemStack> result = new ArrayList<>();
            CuriosApi.getCuriosInventory(player).ifPresent(handler -> handler.getStacksHandler("back").ifPresent(back -> {
                var stacks = back.getStacks();
                for (int i = 0; i < stacks.getSlots(); i++) {
                    ItemStack stack = stacks.getStackInSlot(i);
                    if (stack.getItem() instanceof QuiverItem && handler.isSlotActive("back", i)) result.add(stack);
                }
            }));
            return result;
        }

        private static boolean wearing(Player player, Predicate<ItemStack> predicate) {
            return CuriosApi.getCuriosInventory(player)
                    .map(handler -> !handler.findCurios(predicate).isEmpty()).orElse(false);
        }
    }
}
