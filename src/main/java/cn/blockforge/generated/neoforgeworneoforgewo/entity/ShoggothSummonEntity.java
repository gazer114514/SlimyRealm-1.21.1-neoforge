package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import java.util.UUID;
import cn.blockforge.generated.neoforgeworneoforgewo.ModEffects;
import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import software.bernie.geckolib.animation.RawAnimation;

public final class ShoggothSummonEntity extends ShoggothMob {
    private static final int APPEAR = 0, IDLE = 1, ATTACK = 2, DEATH = 3, BEAM = 4, DASH = 5;
    private static final RawAnimation IDLING = loop("idle"), APPEARING = hold("appear"), STRIKE = hold("attack"), DYING = hold("death");
    private static final DustParticleOptions LASER = new DustParticleOptions(new Vector3f(0.78F, 0.20F, 0.68F), 1.1F);
    private UUID bossId;
    private int cooldown = 25;
    private int deathDelay;
    private boolean beamNext = true;
    private boolean dashHit;

    public ShoggothSummonEntity(EntityType<ShoggothSummonEntity> type, Level level) {
        super(type, level);
        if (tentacle()) motion(APPEAR, 33);
        else { motion(IDLE, 0); setNoGravity(true); }
    }

    public static AttributeSupplier.Builder tentacleAttributes() {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, 25).add(Attributes.ARMOR, 14)
                .add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.FOLLOW_RANGE, 24)
                .add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }
    public static AttributeSupplier.Builder minionAttributes() {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, 25).add(Attributes.ARMOR, 10)
                .add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.FOLLOW_RANGE, 24);
    }
    private boolean tentacle() { return getType() == ModEntities.SHOGGOTH_TENTACLE.get(); }
    void bindTo(ShoggothMarrowEntity boss) { bossId = boss.getUUID(); setPersistenceRequired(); setTarget(boss.getTarget()); }
    @Override protected String modelId() { return tentacle() ? "shoggoth_tentacle" : "shoggoth_minion"; }
    @Override protected int difficultyAttack() { return tentacle() ? 5 : 4; }
    @Override protected RawAnimation animation(int motion) {
        if (!tentacle()) return IDLING;
        return switch (motion) { case APPEAR -> APPEARING; case ATTACK -> STRIKE; case DEATH -> DYING; default -> IDLING; };
    }

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server) || !isAlive()) return;
        LivingEntity target = getTarget();
        if (motionTicks > 0) motionTicks--;
        if (cooldown > 0) cooldown--;
        if (target != null && motion() != DASH) trackTarget();
        if (tentacle()) {
            if (motion() == APPEAR && motionTicks == 0) motion(IDLE, 0);
            if (motion() == IDLE && cooldown == 0 && canReach(target, 5.0)) motion(ATTACK, 28);
            if (motion() == ATTACK) {
                if (motionTicks == 13 && canReach(target, 5.5)) doHurtTarget(target);
                if (motionTicks == 0) { motion(IDLE, 0); cooldown = 26; }
            }
        } else if (motion() == BEAM) {
            setDeltaMovement(0, 0, 0);
            if (!canReach(target, 20)) { motion(IDLE, 0); cooldown = 25; return; }
            if (motionTicks % 2 == 0) drawBeam(server, target);
            if (motionTicks == 0) {
                doHurtTarget(target);
                playSound(SoundEvents.GUARDIAN_ATTACK, 0.7F, 1.35F);
                motion(IDLE, 0);
                cooldown = 42;
            }
        } else if (motion() == DASH) {
            if (!dashHit && target != null && getBoundingBox().inflate(0.4).intersects(target.getBoundingBox())) {
                dashHit = doHurtTarget(target);
            }
            if (motionTicks == 0 || dashHit || horizontalCollision || verticalCollision) { motion(IDLE, 0); cooldown = 45; }
        } else {
            hover(target);
            if (cooldown == 0 && canReach(target, beamNext ? 18 : 10)) {
                if (beamNext) motion(BEAM, 38);
                else {
                    Vec3 direction = target.getBoundingBox().getCenter().subtract(getBoundingBox().getCenter()).normalize();
                    setDeltaMovement(direction.scale(0.84));
                    dashHit = false;
                    motion(DASH, 17);
                }
                beamNext = !beamNext;
            }
        }
    }
    @Override public boolean doHurtTarget(Entity target) {
        if (!super.doHurtTarget(target)) return false;
        if (!level().isClientSide && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(ModEffects.BRAIN_EROSION, 10 * 20, 0), this);
        }
        return true;
    }

    private boolean canReach(LivingEntity target, double radius) {
        return target != null && target.isAlive() && distanceToSqr(target) <= radius * radius && hasLineOfSight(target);
    }
    private void hover(LivingEntity target) {
        if (target == null) {
            setDeltaMovement(0, Math.sin(tickCount * 0.13) * 0.023, 0);
            return;
        }
        Vec3 offset = target.position().subtract(position());
        double radius = beamNext ? 8 : 6;
        double horizontal = offset.horizontalDistance();
        double approach = horizontal > radius ? 0.16 : horizontal < radius - 2 ? -0.12 : 0;
        double dy = Math.clamp((target.getEyeY() + 1.6 - getY()) * 0.16, -0.18, 0.18);
        setDeltaMovement(horizontal > 0.1 ? offset.x / horizontal * approach : 0,
                dy + Math.sin(tickCount * 0.13) * 0.023,
                horizontal > 0.1 ? offset.z / horizontal * approach : 0);
    }
    private void drawBeam(ServerLevel server, LivingEntity target) {
        Vec3 origin = position().add(0, 0.61, 0).add(Vec3.directionFromRotation(0, getYRot()).scale(0.52));
        Vec3 end = target.getEyePosition();
        int segments = Math.max(2, (int)(origin.distanceTo(end) * 3));
        for (int i = 0; i <= segments; i++) {
            Vec3 p = origin.lerp(end, (double)i / segments);
            server.sendParticles(LASER, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
    }
    @Override public void die(DamageSource source) {
        if (!isAlive() && deathTime > 0) return;
        if (bossId != null && level() instanceof ServerLevel server && server.getEntity(bossId) instanceof ShoggothMarrowEntity boss) {
            boss.onSummonKilled(getUUID());
        }
        super.die(source);
    }
    @Override protected void tickDeath() {
        if (!tentacle()) { super.tickDeath(); return; }
        if (level().isClientSide) return;
        if (deathDelay == 0) motion(DEATH, 0);
        if (++deathDelay >= 19) super.tickDeath();
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (bossId != null) tag.putUUID("ShoggothBoss", bossId);
        tag.putBoolean("BeamNext", beamNext);
        tag.putInt("Cooldown", cooldown);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("ShoggothBoss")) bossId = tag.getUUID("ShoggothBoss");
        if (tag.contains("BeamNext")) beamNext = tag.getBoolean("BeamNext");
        if (tag.contains("Cooldown")) cooldown = tag.getInt("Cooldown");
    }
}
