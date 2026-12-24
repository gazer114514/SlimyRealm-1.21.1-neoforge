package cn.blockforge.generated.neoforgeworneoforgewo.mixin;

import cn.blockforge.generated.neoforgeworneoforgewo.items.SeaGodHelmetItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PowderSnowBlock.class)
public abstract class PowderSnowBlockMixin {
    @Inject(method = "canEntityWalkOnPowderSnow", at = @At("HEAD"), cancellable = true)
    private static void slimeRealm$allowHelmetOnSnow(Entity entity, CallbackInfoReturnable<Boolean> callback) {
        if (entity instanceof LivingEntity wearer && (SeaGodHelmetItem.isWornBy(wearer)
                || cn.blockforge.generated.neoforgeworneoforgewo.items.SandstriderBootsItem.isWornBy(wearer))) {
            callback.setReturnValue(true);
        }
    }

    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void slimeRealm$preventHelmetSnowSlowdown(BlockState state, Level level, BlockPos pos,
                                                      Entity entity, CallbackInfo callback) {
        if (entity instanceof LivingEntity wearer && (SeaGodHelmetItem.isWornBy(wearer)
                || cn.blockforge.generated.neoforgeworneoforgewo.items.SandstriderBootsItem.isWornBy(wearer))) {
            callback.cancel();
        }
    }
}
