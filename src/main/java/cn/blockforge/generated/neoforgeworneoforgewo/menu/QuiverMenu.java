package cn.blockforge.generated.neoforgeworneoforgewo.menu;

import cn.blockforge.generated.neoforgeworneoforgewo.ModMenuTypes;
import cn.blockforge.generated.neoforgeworneoforgewo.items.QuiverItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class QuiverMenu extends AbstractContainerMenu {
    private final Inventory inventory;
    private final ItemStack quiver;
    private final int anchor;
    private final SimpleContainer storage;

    public QuiverMenu(int id, Inventory inventory, RegistryFriendlyByteBuf data) {
        this(id, inventory, ItemStack.EMPTY, data.readVarInt());
    }

    public QuiverMenu(int id, Inventory inventory, ItemStack quiver, int anchor) {
        super(ModMenuTypes.QUIVER.get(), id);
        this.inventory = inventory;
        this.quiver = quiver;
        this.anchor = anchor;
        storage = new SimpleContainer(10);
        var items = QuiverItem.contents(quiver);
        for (int i = 0; i < items.size(); i++) storage.setItem(i, items.get(i));
        // 额外的同步槽只用于读取服务器上的容量和效果，不参与操作。
        addSlot(new Slot(new SimpleContainer(1), 0, -1000, -1000) {
            @Override public boolean isActive() { return false; }
            @Override public boolean mayPickup(Player p) { return false; }
            @Override public boolean mayPlace(ItemStack s) { return false; }
        });
        for (int i = 0; i < 9; i++) {
            addSlot(new Slot(storage, i, 48 + (i % 3) * 18, 18 + (i / 3) * 18) {
                @Override public boolean mayPlace(ItemStack stack) { return stack.getItem().canFitInsideContainerItems(); }
            });
        }
        addSlot(new Slot(storage, 9, 107, 54) {
            @Override public boolean mayPlace(ItemStack stack) { return QuiverItem.sourceEffects(stack).hasEffects(); }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) addPlayerSlot(col + row * 9 + 9, 8 + col * 18, 84 + row * 18);
        }
        for (int col = 0; col < 9; col++) addPlayerSlot(col, 8 + col * 18, 142);
    }

    private void addPlayerSlot(int index, int x, int y) {
        addSlot(new Slot(inventory, index, x, y) {
            @Override public boolean mayPickup(Player player) { return index != anchor; }
            @Override public boolean mayPlace(ItemStack stack) { return index != anchor; }
        });
    }

    @Override public boolean stillValid(Player player) {
        return player.level().isClientSide || (quiver.getItem() instanceof QuiverItem && inventory.getItem(anchor) == quiver);
    }

    @Override public void clicked(int slot, int button, ClickType type, Player player) {
        if (slot == 0 || (slot >= 11 && slot < slots.size() && slots.get(slot).getContainerSlot() == anchor)
                || (type == ClickType.SWAP && button == anchor) || !stillValid(player)) return;
        boolean server = !player.level().isClientSide;
        if (server) refreshStorage();
        super.clicked(slot, button, type, player);
        if (server && stillValid(player)) {
            var items = net.minecraft.core.NonNullList.withSize(QuiverItem.INPUT + 1, ItemStack.EMPTY);
            for (int i = 0; i < items.size(); i++) items.set(i, storage.getItem(i));
            QuiverItem.charge(player, quiver, items);
            QuiverItem.store(quiver, items);
            refreshStorage();
        }
    }

    private void refreshStorage() {
        var items = QuiverItem.contents(quiver);
        for (int i = 0; i < items.size(); i++) {
            if (!ItemStack.matches(items.get(i), storage.getItem(i))) storage.setItem(i, items.get(i));
        }
        ItemStack display = new ItemStack(quiver.getItem());
        display.set(cn.blockforge.generated.neoforgeworneoforgewo.ModDataComponents.QUIVER_POINTS.get(), QuiverItem.points(quiver));
        if (QuiverItem.points(quiver) > 0) display.set(cn.blockforge.generated.neoforgeworneoforgewo.ModDataComponents.ABSORBED_POTION.get(), QuiverItem.effects(quiver));
        if (!ItemStack.matches(display, getSlot(0).getItem())) getSlot(0).set(display);
    }

    @Override public void broadcastChanges() {
        if (!inventory.player.level().isClientSide && stillValid(inventory.player)) refreshStorage();
        super.broadcastChanges();
    }

    @Override public void sendAllDataToRemote() {
        if (!inventory.player.level().isClientSide && stillValid(inventory.player)) refreshStorage();
        super.sendAllDataToRemote();
    }

    public ItemStack displayStack() { return getSlot(0).getItem(); }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index <= 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        if (index <= 10) {
            if (!moveItemStackTo(stack, 11, slots.size(), true)) return ItemStack.EMPTY;
        } else if ((!QuiverItem.sourceEffects(stack).hasEffects() || !moveItemStackTo(stack, 10, 11, false))
                && !moveItemStackTo(stack, 1, 10, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return before;
    }
}
