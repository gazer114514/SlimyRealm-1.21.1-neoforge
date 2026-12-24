package cn.blockforge.generated.neoforgeworneoforgewo;

import cn.blockforge.generated.neoforgeworneoforgewo.items.QuiverItem;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingGetProjectileEvent;

public final class QuiverAmmo {
    private static final String PAYLOAD = GeneratedMod.MOD_ID + ":quiver_effect";
    // ItemStack 使用对象身份。预览栈被丢弃后，对应的来源也会自动释放。
    private static final Map<ItemStack, Selection> PREVIEWS = Collections.synchronizedMap(new WeakHashMap<>());

    private record Selection(Player player, ItemStack quiver, int slot, ItemStack original) {}

    private QuiverAmmo() {}

    public static void select(LivingGetProjectileEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ItemStack weaponStack = event.getProjectileWeaponItemStack();
        if (!(weaponStack.getItem() instanceof ProjectileWeaponItem weapon)) return;
        Predicate<ItemStack> inventoryAmmo = weapon.getAllSupportedProjectiles(weaponStack);
        Predicate<ItemStack> heldAmmo = weapon.getSupportedHeldProjectiles(weaponStack);
        Predicate<ItemStack> quiverAmmo = inventoryAmmo.or(heldAmmo);
        for (ItemStack stack : CurioEquipment.quivers(player)) {
            if (offer(event, player, stack, quiverAmmo)) return;
        }
        if (offer(event, player, player.getItemBySlot(EquipmentSlot.CHEST), quiverAmmo)) return;
        // 没有可用的穿戴箭袋时，保留原版手持弹药优先级。
        if (event.getProjectileItemStack() == ProjectileWeaponItem.getHeldProjectile(player, heldAmmo)
                && !event.getProjectileItemStack().isEmpty()) return;
        for (ItemStack stack : player.getInventory().items) {
            if (offer(event, player, stack, quiverAmmo)) return;
            if (!stack.isEmpty() && inventoryAmmo.test(stack)) return;
        }
    }

    private static boolean offer(LivingGetProjectileEvent event, Player player, ItemStack stack, Predicate<ItemStack> predicate) {
        if (!(stack.getItem() instanceof QuiverItem quiver)) return false;
        var items = QuiverItem.contents(stack);
        int size = QuiverItem.INPUT;
        int start = quiver.mode == QuiverItem.Mode.CYCLE
                ? Math.floorMod(stack.getOrDefault(ModDataComponents.QUIVER_CURSOR.get(), 0), size) : 0;
        int[] candidates = new int[size];
        int count = 0;
        for (int i = 0; i < size; i++) {
            int slot = (start + i) % size;
            if (!items.get(slot).isEmpty() && predicate.test(items.get(slot))) {
                candidates[count++] = slot;
                if (quiver.mode != QuiverItem.Mode.RANDOM) break;
            }
        }
        if (count == 0) return false;
        int chosen = candidates[!player.level().isClientSide && count > 1 ? player.getRandom().nextInt(count) : 0];
        ItemStack original = items.get(chosen);
        ItemStack preview = original.copy();
        if (!player.level().isClientSide) PREVIEWS.put(preview, new Selection(player, stack, chosen, original));
        event.setProjectileItemStack(preview);
        return true;
    }

    public static boolean canDraw(LivingEntity shooter, ItemStack preview) {
        Selection selected = PREVIEWS.get(preview);
        if (selected == null) return true;
        if (selected.player != shooter) return false;
        boolean accessible = selected.player.getItemBySlot(EquipmentSlot.CHEST) == selected.quiver
                || selected.player.getInventory().items.stream().anyMatch(s -> s == selected.quiver)
                || CurioEquipment.quivers(selected.player).stream().anyMatch(s -> s == selected.quiver);
        return accessible && ItemStack.matches(QuiverItem.contents(selected.quiver).get(selected.slot), selected.original);
    }

    public static void commit(LivingEntity shooter, ItemStack preview, List<ItemStack> loaded) {
        Selection selected = PREVIEWS.remove(preview);
        if (selected == null || shooter != selected.player || loaded.isEmpty()) return;
        ItemStack quiver = selected.quiver;
        var items = QuiverItem.contents(quiver);
        int used = selected.original.getCount() - preview.getCount();
        if (used > 0) items.get(selected.slot).shrink(used);
        if (((QuiverItem) quiver.getItem()).mode == QuiverItem.Mode.CYCLE) {
            quiver.set(ModDataComponents.QUIVER_CURSOR.get(), (selected.slot + 1) % QuiverItem.INPUT);
        }
        int points = QuiverItem.points(quiver);
        if (points > 0) {
            PotionContents effect = QuiverItem.effects(quiver);
            if (effect.hasEffects()) {
                for (ItemStack shot : loaded) shot.set(ModDataComponents.QUIVER_SHOT.get(), effect);
            }
            quiver.set(ModDataComponents.QUIVER_POINTS.get(), points - 1);
            if (points == 1) quiver.remove(ModDataComponents.ABSORBED_POTION.get());
        }
        boolean refilled = QuiverItem.charge(selected.player, quiver, items);
        if (used > 0 || refilled) QuiverItem.store(quiver, items);
    }

    public static void attach(Projectile projectile, PotionContents effects) {
        if (effects == null) return;
        var ops = projectile.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        PotionContents.CODEC.encodeStart(ops, effects).result().ifPresent(nbt -> projectile.getPersistentData().put(PAYLOAD, nbt));
    }

    public static void hit(LivingDamageEvent.Post event) {
        if (event.getNewDamage() <= 0 || !(event.getSource().getDirectEntity() instanceof Projectile projectile)) return;
        var tag = projectile.getPersistentData().get(PAYLOAD);
        if (tag == null) return;
        var target = event.getEntity();
        var ops = projectile.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        // 瞬间伤害会再次进入受伤事件，暂时移除标记以免重复触发。
        projectile.getPersistentData().remove(PAYLOAD);
        try {
            PotionContents.CODEC.parse(ops, tag).result().ifPresent(contents -> contents.forEachEffect(effect -> {
                if (effect.getEffect().value().isInstantenous()) {
                    // 箭伤刚触发的受伤冷却不应吞掉同一次命中的瞬间伤害。
                    int cooldown = target.invulnerableTime;
                    target.invulnerableTime = 0;
                    try {
                        effect.getEffect().value().applyInstantenousEffect(projectile, projectile.getOwner(), target, effect.getAmplifier(), 1.0);
                    } finally {
                        target.invulnerableTime = Math.max(cooldown, target.invulnerableTime);
                    }
                } else {
                    target.addEffect(new MobEffectInstance(effect), projectile.getOwner() != null ? projectile.getOwner() : projectile);
                }
            }));
        } finally {
            // 穿透箭和有爆炸伤害的烟花可以命中多个目标。
            projectile.getPersistentData().put(PAYLOAD, tag);
        }
    }
}
