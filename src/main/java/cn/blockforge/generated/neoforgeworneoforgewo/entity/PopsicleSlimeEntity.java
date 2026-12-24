package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public final class PopsicleSlimeEntity extends SnowSlimeEntity {
    public PopsicleSlimeEntity(EntityType<? extends SnowSlimeEntity> type, Level level) { super(type, level); }

    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        var shears = player.getItemInHand(hand);
        if (!isAlive() || !shears.is(Items.SHEARS)) return super.mobInteract(player, hand);
        if (level() instanceof ServerLevel) {
            boolean tamed = isTamed();
            float health = getHealth();
            var normal = convertTo(ModEntities.SNOW_SLIME.get(), false);
            if (normal == null) return InteractionResult.FAIL;
            normal.setTamed(tamed);
            normal.setHealth(Math.min(normal.getMaxHealth(), health));
            normal.spawnAtLocation(ModItems.POPSICLE.get());
            normal.playSound(SoundEvents.SHEEP_SHEAR, 1, 1);
            shears.hurtAndBreak(1, player, getSlotForHand(hand));
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        spawnAtLocation(ModItems.POPSICLE.get());
    }
}
