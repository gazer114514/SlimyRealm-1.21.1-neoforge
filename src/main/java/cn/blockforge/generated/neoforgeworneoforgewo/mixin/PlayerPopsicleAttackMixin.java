package cn.blockforge.generated.neoforgeworneoforgewo.mixin;

import cn.blockforge.generated.neoforgeworneoforgewo.items.PopsicleItem;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class PlayerPopsicleAttackMixin extends net.minecraft.world.entity.LivingEntity {
    protected PlayerPopsicleAttackMixin(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity> type,
                                       net.minecraft.world.level.Level level) { super(type, level); }

    @Inject(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAttackStrengthScale(F)F"))
    private void slimeRealm$launchChargedTornadoes(Entity target, CallbackInfo callback) {
        Player player = (Player) (Object) this;
        if (player.getMainHandItem().getItem() instanceof PopsicleItem popsicle) {
            popsicle.tryLaunchTornadoes(player, player.getXRot(), player.getYRot());
        }
    }

    @Redirect(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getKnockback(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;)F"))
    private float slimeRealm$addPopsicleKnockback(Player player, Entity target, DamageSource source) {
        float base = getKnockback(target, source);
        return player.getMainHandItem().getItem() instanceof PopsicleItem popsicle ? base + popsicle.flavor().knockback : base;
    }

}
