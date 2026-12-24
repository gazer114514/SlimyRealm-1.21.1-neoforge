package cn.blockforge.generated.neoforgeworneoforgewo;

import cn.blockforge.generated.neoforgeworneoforgewo.items.QuiverItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.event.ItemStackedOnOtherEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class QuiverInventoryClick {
    private QuiverInventoryClick() {}

    static void onClick(ItemStackedOnOtherEvent event) {
        var player = event.getPlayer();
        var slot = event.getSlot();
        var quiver = event.getStackedOnItem();
        if (event.getClickAction() != ClickAction.SECONDARY || !(quiver.getItem() instanceof QuiverItem)
                || !isPersonalSlot(player, slot) || player.isSpectator() || !slot.allowModification(player)
                || quiver != slot.getItem()) return;
        var menu = player.inventoryMenu;
        boolean creativePicker = player.level().isClientSide && player.isCreative() && player.containerMenu != menu;
        if (player.containerMenu != menu && !creativePicker) return;

        event.setCanceled(true);
        var carried = event.getCarriedItem();
        if (!carried.isEmpty()) {
            var remainder = QuiverItem.insert(quiver, carried);
            if (remainder != carried) {
                event.getCarriedSlotAccess().set(remainder);
                slot.setChanged();
            }
        } else if (player instanceof ServerPlayer serverPlayer) {
            // 等当前背包点击完成并同步之后，再切换界面。
            var server = serverPlayer.server;
            server.tell(new TickTask(server.getTickCount(), () -> {
                if (serverPlayer.isAlive() && !serverPlayer.hasDisconnected() && !serverPlayer.isSpectator()
                        && serverPlayer.containerMenu == menu && menu.getCarried().isEmpty()) {
                    QuiverItem.open(serverPlayer, quiver, slot.getContainerSlot());
                }
            }));
        } else if (creativePicker) {
            // 创造模式的个人背包不发送原版槽位点击包，空手打开需要单独通知服务器。
            PacketDistributor.sendToServer(new CreativeOpen(slot.index));
        }
    }

    private static boolean isPersonalSlot(net.minecraft.world.entity.player.Player player, Slot slot) {
        var slots = player.inventoryMenu.slots;
        return slot.container == player.getInventory() && slot.index >= 0 && slot.index < slots.size()
                && slots.get(slot.index) == slot;
    }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(CreativeOpen.TYPE, CreativeOpen.CODEC, (request, context) -> {
            if (!(context.player() instanceof ServerPlayer player) || !player.isCreative() || !player.isAlive()
                    || player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty()
                    || request.slotIndex() < 0 || request.slotIndex() >= player.inventoryMenu.slots.size()) return;
            var slot = player.inventoryMenu.getSlot(request.slotIndex());
            if (isPersonalSlot(player, slot) && slot.allowModification(player)) {
                QuiverItem.open(player, slot.getItem(), slot.getContainerSlot());
            }
        });
    }

    private record CreativeOpen(int slotIndex) implements CustomPacketPayload {
        private static final Type<CreativeOpen> TYPE = new Type<>(GeneratedMod.loc("creative_open_quiver"));
        private static final StreamCodec<RegistryFriendlyByteBuf, CreativeOpen> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, CreativeOpen::slotIndex, CreativeOpen::new);

        @Override public Type<CreativeOpen> type() { return TYPE; }
    }
}
