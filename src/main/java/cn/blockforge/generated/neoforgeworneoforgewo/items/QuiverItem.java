package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.ModArmorMaterials;
import cn.blockforge.generated.neoforgeworneoforgewo.ModDataComponents;
import cn.blockforge.generated.neoforgeworneoforgewo.client.QuiverArmorRenderer;
import cn.blockforge.generated.neoforgeworneoforgewo.menu.QuiverMenu;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class QuiverItem extends ArmorItem implements GeoItem {
    public enum Mode { FIRST, RANDOM, CYCLE }
    public static final int CAPACITY = 64;
    public static final int INPUT = 9;
    public final Mode mode;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public QuiverItem(Properties properties, Mode mode) {
        super(ModArmorMaterials.QUIVER, Type.CHESTPLATE,
                properties.stacksTo(1).rarity(mode == Mode.FIRST ? Rarity.COMMON : Rarity.EPIC));
        this.mode = mode;
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    @OnlyIn(Dist.CLIENT)
    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private QuiverArmorRenderer renderer;

            @Override public HumanoidModel<?> getHumanoidArmorModel(LivingEntity wearer, ItemStack stack,
                    EquipmentSlot slot, HumanoidModel<?> original) {
                if (renderer == null) renderer = new QuiverArmorRenderer();
                renderer.prepForRender(wearer, stack, slot, original);
                return renderer;
            }
        });
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer server) {
            int slot = hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : 40;
            open(server, stack, slot);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static void open(ServerPlayer player, ItemStack stack, int slot) {
        if (player.getInventory().getItem(slot) != stack || !(stack.getItem() instanceof QuiverItem)) return;
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new QuiverMenu(id, inventory, stack, slot),
                stack.getHoverName()), buffer -> buffer.writeVarInt(slot));
    }

    public static ItemStack insert(ItemStack quiver, ItemStack carried) {
        if (carried.isEmpty() || !carried.getItem().canFitInsideContainerItems()) return carried;
        var items = contents(quiver);
        ItemStack remaining = carried.copy();
        for (int i = 0; i < INPUT && !remaining.isEmpty(); i++) {
            ItemStack stored = items.get(i);
            if (!ItemStack.isSameItemSameComponents(stored, remaining)) continue;
            int moved = Math.min(remaining.getCount(), stored.getMaxStackSize() - stored.getCount());
            if (moved > 0) {
                stored.grow(moved);
                remaining.shrink(moved);
            }
        }
        for (int i = 0; i < INPUT && !remaining.isEmpty(); i++) {
            if (items.get(i).isEmpty()) items.set(i, remaining.split(remaining.getMaxStackSize()));
        }
        if (remaining.getCount() == carried.getCount()) return carried;
        store(quiver, items);
        return remaining.isEmpty() ? ItemStack.EMPTY : remaining;
    }

    @Override
    public boolean canFitInsideContainerItems() { return false; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip." + GeneratedMod.MOD_ID + ".quiver." + mode.name().toLowerCase(java.util.Locale.ROOT)));
    }

    public static NonNullList<ItemStack> contents(ItemStack stack) {
        var items = NonNullList.withSize(10, ItemStack.EMPTY);
        stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
        return items;
    }

    public static void store(ItemStack stack, NonNullList<ItemStack> items) {
        stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items.stream().map(ItemStack::copy).toList()));
    }

    public static PotionContents sourceEffects(ItemStack stack) {
        PotionContents contents;
        if (stack.getItem() instanceof PotionItem) {
            contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        } else if (stack.getItem() instanceof GelItem) {
            contents = stack.getOrDefault(ModDataComponents.ABSORBED_POTION.get(), PotionContents.EMPTY);
            var food = stack.get(DataComponents.FOOD);
            if (!contents.hasEffects() && food != null) {
                contents = new PotionContents(Optional.empty(), Optional.empty(),
                        food.effects().stream().map(e -> e.effect()).toList());
            }
        } else return PotionContents.EMPTY;
        var effects = new java.util.ArrayList<net.minecraft.world.effect.MobEffectInstance>();
        contents.forEachEffect(e -> effects.add(new net.minecraft.world.effect.MobEffectInstance(e)));
        return new PotionContents(Optional.empty(), Optional.empty(), List.copyOf(effects));
    }

    public static int points(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.QUIVER_POINTS.get(), 0);
    }

    public static PotionContents effects(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.ABSORBED_POTION.get(), PotionContents.EMPTY);
    }

    public static boolean charge(Player player, ItemStack quiver, NonNullList<ItemStack> slots) {
        ItemStack input = slots.get(INPUT);
        PotionContents effects = sourceEffects(input);
        int points = points(quiver);
        boolean potion = input.getItem() instanceof PotionItem;
        int amount = potion ? CAPACITY : 16;
        if (input.isEmpty() || !effects.hasEffects() || points + amount > CAPACITY
                || (points > 0 && !effects.equals(effects(quiver)))) return false;
        int count = Math.min(input.getCount(), (CAPACITY - points) / amount);
        input.shrink(count);
        if (potion) {
            ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
            if (input.isEmpty()) {
                slots.set(INPUT, bottle);
            } else {
                // 剩余药水离开输入槽，空瓶留在原位。
                slots.set(INPUT, bottle);
                player.getInventory().placeItemBackInInventory(input);
            }
        }
        quiver.set(ModDataComponents.ABSORBED_POTION.get(), effects);
        quiver.set(ModDataComponents.QUIVER_POINTS.get(), points + count * amount);
        return true;
    }
}
