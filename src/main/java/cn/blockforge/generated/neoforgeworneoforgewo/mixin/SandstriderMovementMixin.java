package cn.blockforge.generated.neoforgeworneoforgewo.mixin;

import cn.blockforge.generated.neoforgeworneoforgewo.items.SandstriderBootsItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
abstract class SandstriderMovementMixin {
    @Inject(method = "getBlockSpeedFactor", at = @At("RETURN"), cancellable = true)
    private void slimeRealm$sandSpeed(CallbackInfoReturnable<Float> callback) {
        if (!((Object) this instanceof LivingEntity wearer) || !SandstriderBootsItem.isWornBy(wearer)) return;
        var under = wearer.level().getBlockState(BlockPos.containing(wearer.getX(), wearer.getY() - 0.22, wearer.getZ()));
        if (under.is(Blocks.SAND) || under.is(Blocks.RED_SAND) || under.is(Blocks.SOUL_SAND)) {
            callback.setReturnValue(Math.max(1.30F, callback.getReturnValueF()));
        }
    }
}
