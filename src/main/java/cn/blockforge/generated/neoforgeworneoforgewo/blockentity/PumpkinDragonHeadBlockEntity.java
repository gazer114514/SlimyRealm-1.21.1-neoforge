package cn.blockforge.generated.neoforgeworneoforgewo.blockentity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** 南瓜龙头的方块实体：模型是静态的，不注册任何动画控制器。 */
public class PumpkinDragonHeadBlockEntity extends BlockEntity implements GeoBlockEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public PumpkinDragonHeadBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PUMPKIN_DRAGON_HEAD.get(), pos, state);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // 静态模型：无动画
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
