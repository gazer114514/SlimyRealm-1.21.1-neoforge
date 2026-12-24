package cn.blockforge.generated.neoforgeworneoforgewo.items;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * 末影凝胶：吃下后随机瞬移，行为参照原版紫颂果。
 */
public class EnderGelItem extends GelItem {
    public EnderGelItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        ItemStack result = super.finishUsingItem(stack, level, livingEntity);
        if (!level.isClientSide) {
            double oldX = livingEntity.getX();
            double oldY = livingEntity.getY();
            double oldZ = livingEntity.getZ();
            RandomSource random = livingEntity.getRandom();
            for (int attempt = 0; attempt < 16; attempt++) {
                double x = oldX + (random.nextDouble() - 0.5) * 16.0;
                double y = Mth.clamp(livingEntity.getY() + (random.nextInt(16) - 3),
                        level.getMinBuildHeight(),
                        level.getMinBuildHeight() + ((ServerLevel) level).getLogicalHeight() - 1);
                double z = oldZ + (random.nextDouble() - 0.5) * 16.0;
                if (livingEntity.isPassenger()) {
                    livingEntity.stopRiding();
                }
                if (livingEntity.randomTeleport(x, y, z, true)) {
                    level.gameEvent(GameEvent.TELEPORT, livingEntity.position(), GameEvent.Context.of(livingEntity));
                    break;
                }
            }
            if (oldX != livingEntity.getX() || oldY != livingEntity.getY() || oldZ != livingEntity.getZ()) {
                level.playSound(null, oldX, oldY, oldZ, net.minecraft.sounds.SoundEvents.FOX_TELEPORT,
                        net.minecraft.sounds.SoundSource.NEUTRAL, 0.5F, 1.0F);
                level.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(),
                        net.minecraft.sounds.SoundEvents.CHORUS_FRUIT_TELEPORT,
                        net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
                livingEntity.resetFallDistance();
            }
            if (livingEntity instanceof Player player) {
                player.getCooldowns().addCooldown(this, 20);
            }
        }
        return result;
    }
}
