package cn.blockforge.generated.neoforgeworneoforgewo.mixin;

import cn.blockforge.generated.neoforgeworneoforgewo.ModDataComponents;
import cn.blockforge.generated.neoforgeworneoforgewo.QuiverAmmo;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ProjectileWeaponItem.class)
public abstract class ProjectileWeaponQuiverMixin {
    @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
    private static void slimeRealm$validateQuiverAmmo(ItemStack weapon, ItemStack ammo, LivingEntity shooter,
            CallbackInfoReturnable<List<ItemStack>> result) {
        if (!QuiverAmmo.canDraw(shooter, ammo)) result.setReturnValue(List.of());
    }

    @Inject(method = "draw", at = @At("RETURN"))
    private static void slimeRealm$commitQuiverAmmo(ItemStack weapon, ItemStack ammo, LivingEntity shooter,
            CallbackInfoReturnable<List<ItemStack>> result) {
        QuiverAmmo.commit(shooter, ammo, result.getReturnValue());
    }

    @WrapOperation(method = "shoot", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/item/ProjectileWeaponItem;createProjectile(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/entity/projectile/Projectile;"))
    private Projectile slimeRealm$createQuiverShot(ProjectileWeaponItem weaponItem, Level level, LivingEntity shooter,
            ItemStack weapon, ItemStack ammo, boolean critical, Operation<Projectile> original) {
        var payload = ammo.get(ModDataComponents.QUIVER_SHOT.get());
        if (payload == null) return original.call(weaponItem, level, shooter, weapon, ammo, critical);
        // 充能随装好的弩保存，但不能留在落地后被捡起来的箭上。
        ItemStack cleanAmmo = ammo.copy();
        cleanAmmo.remove(ModDataComponents.QUIVER_SHOT.get());
        Projectile shot = original.call(weaponItem, level, shooter, weapon, cleanAmmo, critical);
        QuiverAmmo.attach(shot, payload);
        return shot;
    }
}
