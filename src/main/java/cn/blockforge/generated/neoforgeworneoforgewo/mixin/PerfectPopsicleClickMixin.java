package cn.blockforge.generated.neoforgeworneoforgewo.mixin;

import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import cn.blockforge.generated.neoforgeworneoforgewo.PerfectPopsicleSwing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
abstract class PerfectPopsicleClickMixin {
    @Shadow public LocalPlayer player;
    @Shadow public HitResult hitResult;

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void slimeRealm$onAttackPress(CallbackInfoReturnable<Boolean> callback) {
        if (player == null || !player.isAlive() || player.isSpectator() || player.isHandsBusy()
                || !player.getMainHandItem().is(ModItems.PERFECT_POPSICLE.get())) return;
        // Entity attacks check charge on the server before vanilla spends it.
        if (hitResult == null || hitResult.getType() == HitResult.Type.ENTITY) return;
        PacketDistributor.sendToServer(new PerfectPopsicleSwing(player.getXRot(), player.getYRot()));
        player.resetAttackStrengthTicker();
        if (hitResult.getType() == HitResult.Type.MISS) {
            player.swing(InteractionHand.MAIN_HAND);
            callback.setReturnValue(false);
        }
    }
}
