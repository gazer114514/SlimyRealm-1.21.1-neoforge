package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

public final class PumpkinDragonBreathCloudEntity extends AreaEffectCloud {
    private static final int DURATION = 60;
    private static final DustParticleOptions CLOUD_PARTICLE =
            new DustParticleOptions(new Vector3f(0.95F, 0.55F, 0.1F), 1.1F);

    private final Set<UUID> affectedPlayers = new HashSet<>();

    public PumpkinDragonBreathCloudEntity(EntityType<? extends PumpkinDragonBreathCloudEntity> type, Level level) {
        super(type, level);
        setRadius(1.0F);
        setDuration(DURATION);
        setWaitTime(0);
        setParticle(CLOUD_PARTICLE);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || isRemoved()) {
            return;
        }

        float radius = getRadius();
        AABB cloudBox = getBoundingBox().inflate(0.0, 0.15, 0.0);
        for (Player player : level().getEntitiesOfClass(Player.class, cloudBox,
                player -> player.isAlive() && !player.isSpectator())) {
            // 按玩家身体和粒子范围的接触判定，走到云边缘也能触发。
            AABB playerBox = player.getBoundingBox();
            double dx = Math.max(0.0, Math.max(playerBox.minX - getX(), getX() - playerBox.maxX));
            double dz = Math.max(0.0, Math.max(playerBox.minZ - getZ(), getZ() - playerBox.maxZ));
            if (dx * dx + dz * dz <= radius * radius && !affectedPlayers.contains(player.getUUID())) {
                // 直接添加持续状态，避开原版云对饱和的单次瞬发处理。
                if (player.addEffect(new MobEffectInstance(MobEffects.SATURATION, DURATION), this)) {
                    affectedPlayers.add(player.getUUID());
                }
            }
        }
    }
}
