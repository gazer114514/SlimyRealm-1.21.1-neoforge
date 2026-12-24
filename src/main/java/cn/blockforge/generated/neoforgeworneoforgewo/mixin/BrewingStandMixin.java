package cn.blockforge.generated.neoforgeworneoforgewo.mixin;

import cn.blockforge.generated.neoforgeworneoforgewo.recipe.IcePotionBrewing;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BrewingStandBlockEntity.class)
abstract class BrewingStandMixin {
    @Shadow int brewTime;
    @Shadow private Item ingredient;

    @Inject(method = "serverTick", at = @At("HEAD"), remap = false)
    private static void slimeRealm$startFuelFreeBrew(Level level, BlockPos pos, BlockState state,
                                                    BrewingStandBlockEntity stand, CallbackInfo ci) {
        BrewingStandMixin data = (BrewingStandMixin) (Object) stand;
        if (data.brewTime == 0 && IcePotionBrewing.matches(stand)) {
            // 正常走酿造倒计时和产物处理，仅跳过启动时扣除燃料的步骤。
            data.brewTime = 401;
            data.ingredient = stand.getItem(3).getItem();
        }
    }
}
