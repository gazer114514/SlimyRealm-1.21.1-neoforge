package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.RawAnimation;

public final class ShoggothMarrowEntity extends ShoggothMob {
    public static final String BAR_KEY = "gui." + cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod.MOD_ID + ".shoggoth_boss";
    private static final int DORMANT = 0, RISE = 1, ROAR = 2, IDLE = 3, CAST = 4,
            FALL = 5, DOWN = 6, CHARGE = 7, FIRE = 8, DEAD_FALL = 9, DEAD_DOWN = 10;
    private static final RawAnimation STANDING = loop("idle"), PRONE = loop("down"),
            RISING = hold("rise"), ROARING = hold("roar"), FALLING = hold("fall"),
            WINDUP = hold("charge"), FIRING = hold("fire");
    private final Set<UUID> wave = new HashSet<>();
    private final Set<UUID> nearbySummons = new HashSet<>();
    private final ServerBossEvent bar = new ServerBossEvent(barTitle(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
    private int successfulSummons;
    private MobEffectInstance shieldResistance;
    private static final int SUMMON_RANGE = 32;
    private int phase = 1;
    private int shotsIn;
    private int contactIn;
    private int deathTicks;
    private boolean waveOpen;
    private boolean waveStunned;
    private Vec3 patrolCenter;
    private double patrolAngle;
    private static final double PATROL_RADIUS = 5.5;
    private static final double HOVER_HEIGHT = 0.8;
    private static final double MAX_HOVER_HEIGHT = 1.8;

    public ShoggothMarrowEntity(EntityType<ShoggothMarrowEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        motion(DORMANT, 25);
        refreshDimensions();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, 350).add(Attributes.ARMOR, 15)
                .add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.MOVEMENT_SPEED, 0);
    }

    @Override protected String modelId() { return "shoggoth_marrow"; }
    @Override protected RawAnimation animation(int motion) {
        return switch (motion) {
            case DORMANT, DOWN, DEAD_DOWN -> PRONE;
            case RISE -> RISING;
            case ROAR, CAST -> ROARING;
            case FALL, DEAD_FALL -> FALLING;
            case CHARGE -> WINDUP;
            case FIRE -> FIRING;
            default -> STANDING;
        };
    }

    private boolean isProne() {
        return switch (motion()) {
            case DORMANT, DOWN, DEAD_DOWN -> true;
            default -> false;
        };
    }

    @Override protected EntityDimensions getDefaultDimensions(Pose pose) {
        // Only the height changes; the bottom stays at the entity position on both sides.
        return getEntityData() != null && isProne()
                ? EntityDimensions.fixed(4.0F, 3.85F).withEyeHeight(1.7F)
                : super.getDefaultDimensions(pose).withEyeHeight(6.55F);
    }

    @Override protected void onMotionChanged() {
        refreshDimensions();
        if (!level().isClientSide) {
            switch (motion()) {
                case DORMANT, RISE, FALL, DOWN, DEAD_FALL, DEAD_DOWN -> setNoGravity(false);
                default -> { }
            }
            setDeltaMovement(0, isNoGravity() ? 0 : Math.min(0, getDeltaMovement().y), 0);
        }
    }

    @Override public boolean causeFallDamage(float distance, float multiplier, net.minecraft.world.damagesource.DamageSource source) {
        return false;
    }

    private Component barTitle() {
        return Component.translatable(BAR_KEY, getDisplayName(), Integer.toString(nearbySummons.size()), Integer.toString(successfulSummons));
    }

    private void updateShield(ServerLevel server) {
        if (tickCount > 20) wave.removeIf(id -> !(server.getEntity(id) instanceof ShoggothBoltEntity bolt)
                || distanceToSqr(bolt) > 64 * 64);
        if (tickCount > 20) nearbySummons.removeIf(id -> !(server.getEntity(id) instanceof ShoggothSummonEntity mob)
                || !mob.isAlive() || distanceToSqr(mob) > SUMMON_RANGE * SUMMON_RANGE);
        var resistance = getEffect(MobEffects.DAMAGE_RESISTANCE);
        if (!nearbySummons.isEmpty()) {
            if (resistance == null || (resistance.getAmplifier() <= 3 && resistance.endsWithin(6))) {
                if (addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 12, 3, true, false, false)))
                    shieldResistance = getEffect(MobEffects.DAMAGE_RESISTANCE);
            }
        } else {
            if (resistance != null && resistance == shieldResistance && resistance.getAmplifier() == 3
                    && resistance.endsWithin(12)) removeEffect(MobEffects.DAMAGE_RESISTANCE);
            shieldResistance = null;
        }
    }
    @Override public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (isAlive()) bar.addPlayer(player);
    }
    @Override public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server) || !isAlive()) return;
        updateShield(server);
        bar.setName(barTitle());
        bar.setProgress(getHealth() / getMaxHealth());
        if (contactIn > 0) contactIn--;
        if (shotsIn > 0) shotsIn--;
        if (motionTicks > 0) motionTicks--;
        LivingEntity target = getTarget();
        switch (motion()) {
            case DORMANT -> { if (motionTicks == 0) motion(RISE, 57); }
            case RISE -> {
                if (motionTicks == 0) {
                    if (phase == 2 && getHealth() <= getMaxHealth() / 3) startWave(3);
                    else if (phase == 1) { roar(); motion(ROAR, 78); }
                    else resumeFire();
                }
            }
            case ROAR -> {
                if (target != null) trackTarget();
                if (motionTicks == 0) resumeFire();
            }
            case CAST -> {
                if (motionTicks == 40) summonBatch(0, 3);
                if (phase == 3 && motionTicks == 30) summonBatch(3, 3);
                if (motionTicks == 0) { waveOpen = true; resumeFire(); }
            }
            case FALL -> {
                if (motionTicks == 0) {
                    if (phase == 2 && getHealth() <= getMaxHealth() / 3) motion(RISE, 57);
                    else motion(DOWN, 300);
                }
            }
            case DOWN -> {
                if (motionTicks == 0 || (phase == 2 && getHealth() <= getMaxHealth() / 3)) motion(RISE, 57);
            }
            case CHARGE -> {
                if (checkTransitions()) return;
                if (target != null) trackTarget();
                ShoggothBoltEntity.gather(server, mouth());
                if (motionTicks == 0) {
                    if (target != null) fireAt(target, ShoggothBoltEntity.HEAVY, 0);
                    shotsIn = 100;
                    motion(FIRE, 13);
                }
            }
            case FIRE -> {
                if (motionTicks == 8 && phase < 3 && target != null) {
                    trackTarget();
                    int count = phase == 1 ? 3 : 4;
                    for (int i = 0; i < count; i++) fireAt(target, ShoggothBoltEntity.NORMAL, (i - (count - 1) / 2.0) * 0.11);
                }
                if (motionTicks == 0) motion(IDLE, 0);
            }
            case IDLE -> {
                if (checkTransitions()) return;
                patrol(target);
                if (target == null) return;
                trackTarget();
                if (contactIn == 0 && target.getBoundingBox().intersects(getBoundingBox().inflate(0.4)) && hasLineOfSight(target)) {
                    if (doHurtTarget(target)) contactIn = 20;
                }
                if (shotsIn == 0 && hasLineOfSight(target)) {
                    if (phase == 3) motion(CHARGE, 40);
                    else { shotsIn = phase == 1 ? 200 : 100; motion(FIRE, 13); }
                }
            }
            default -> { }
        }
    }

    private void patrol(LivingEntity target) {
        if (patrolCenter == null) {
            patrolCenter = position();
            patrolAngle = random.nextDouble() * Math.PI * 2;
        }
        var box = getBoundingBox();
        Vec3 down = new Vec3(0, -3, 0);
        double floorGap = -Entity.collideBoundingBox(this, down, box, level(), List.of()).y;
        double lift = floorGap < 3 ? HOVER_HEIGHT - floorGap : -0.24;
        double dy = Mth.clamp(lift * 0.22, -0.13, 0.13);
        if (floorGap >= MAX_HOVER_HEIGHT) dy = Math.min(dy, -0.06);

        Vec3 waypoint = patrolCenter.add(Math.cos(patrolAngle) * PATROL_RADIUS, 0, Math.sin(patrolAngle) * PATROL_RADIUS);
        Vec3 offset = new Vec3(waypoint.x - getX(), 0, waypoint.z - getZ());
        if (offset.horizontalDistanceSqr() < 1.0 || horizontalCollision) patrolAngle += Math.PI / 4;
        Vec3 step = offset.normalize().scale(Math.min(0.15, offset.horizontalDistance()));
        Vec3 horizontal = new Vec3(step.x, 0, step.z);
        // Don't cruise over an edge with no nearby ground on the other side.
        var nextBox = box.move(horizontal);
        if (floorGap < 3 && Entity.collideBoundingBox(this, down, nextBox, level(), List.of()).y <= -3) {
            horizontal = Vec3.ZERO;
            patrolAngle += Math.PI / 4;
        }
        setNoGravity(true);
        setDeltaMovement(horizontal.x, dy, horizontal.z);
        if (target == null && horizontal.horizontalDistanceSqr() > 0.001) {
            float facing = (float)(Math.atan2(horizontal.z, horizontal.x) * 180 / Math.PI) - 90;
            float yaw = getYRot() + Mth.clamp(Mth.wrapDegrees(facing - getYRot()), -8, 8);
            setYRot(yaw);
            setYHeadRot(yaw);
            yBodyRot = yaw;
        }
    }

    private boolean checkTransitions() {
        if (phase == 1 && getHealth() <= getMaxHealth() * (2.0 / 3)) { startWave(2); return true; }
        if (phase == 2 && getHealth() <= getMaxHealth() / 3) { startWave(3); return true; }
        if (waveOpen && !waveStunned && wave.isEmpty() && nearbySummons.isEmpty()) {
            waveStunned = true;
            motion(FALL, 52);
            return true;
        }
        return false;
    }

    private void startWave(int next) {
        phase = next;
        wave.clear();
        nearbySummons.clear();
        successfulSummons = 0;
        waveOpen = false;
        waveStunned = false;
        if (getTarget() != null) trackTarget();
        roar();
        motion(CAST, 78);
    }

    private void resumeFire() {
        shotsIn = switch (phase) { case 1 -> 200; case 2 -> 100; default -> 60; };
        motion(IDLE, 0);
    }

    private void summonBatch(int first, int count) {
        int total = phase == 2 ? 3 : 6;
        for (int i = first; i < first + count; i++) {
            double angle = Math.PI * 2 * i / total + Math.toRadians(getYRot());
            int kind = i < 3 ? ShoggothBoltEntity.TENTACLE : ShoggothBoltEntity.MINION;
            ShoggothBoltEntity bolt = new ShoggothBoltEntity(this, kind);
            wave.add(bolt.getUUID());
            bolt.setPos(mouth());
            bolt.setDeltaMovement(Math.cos(angle) * 0.22, 0.63, Math.sin(angle) * 0.22);
            if (!level().addFreshEntity(bolt)) wave.remove(bolt.getUUID());
        }
    }

    void settleSummon(UUID bolt, UUID summoned) {
        if (wave.remove(bolt) && summoned != null && nearbySummons.add(summoned)) successfulSummons++;
    }

    void onSummonKilled(UUID summoned) { nearbySummons.remove(summoned); }
    boolean acceptsSummon(UUID bolt) { return isAlive() && wave.contains(bolt); }

    private Vec3 mouth() { return position().add(0, 6.55, 0).add(Vec3.directionFromRotation(0, getYRot()).scale(0.6)); }
    int boltErosionAmplifier() { return phase == 3 ? 1 : 0; }

    private void fireAt(LivingEntity target, int kind, double spread) {
        ShoggothBoltEntity bolt = new ShoggothBoltEntity(this, kind);
        Vec3 origin = mouth();
        bolt.setPos(origin);
        if (kind == ShoggothBoltEntity.HEAVY) bolt.setScatterTarget(target);
        Vec3 aim = kind == ShoggothBoltEntity.HEAVY ? new Vec3(0, 1, 0)
                : target.getBoundingBox().getCenter().subtract(origin).yRot((float) spread);
        bolt.shoot(aim.x, aim.y, aim.z, kind == ShoggothBoltEntity.HEAVY ? 1.1F : 1.5F, 0);
        level().addFreshEntity(bolt);
    }

    private void roar() { playSound(SoundEvents.RAVAGER_ROAR, 2.2F, 0.58F); }

    @Override protected void tickDeath() {
        if (!(level() instanceof ServerLevel server)) return;
        if (deathTicks == 0) {
            bar.removeAllPlayers();
            if (motion() == DOWN || motion() == DORMANT) {
                motion(DEAD_DOWN, 0);
                deathTicks = 37;
            } else motion(DEAD_FALL, 0);
        }
        if (++deathTicks == 53) {
            motion(DEAD_DOWN, 0);
            ShoggothBoltEntity.burst(server, position().add(0, 1, 0), true, true);
        }
        if (deathTicks >= 61) super.tickDeath();
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("BattlePhase", phase);
        tag.putInt("ShotsIn", shotsIn);
        tag.putBoolean("WaveOpen", waveOpen);
        tag.putBoolean("WaveStunned", waveStunned);
        ListTag ids = new ListTag();
        for (UUID uuid : wave) ids.add(NbtUtils.createUUID(uuid));
        tag.put("PendingSummons", ids);
        ListTag living = new ListTag();
        for (UUID uuid : nearbySummons) living.add(NbtUtils.createUUID(uuid));
        tag.put("NearbySummons", living);
        tag.putInt("SuccessfulSummons", successfulSummons);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        phase = Math.max(1, tag.getInt("BattlePhase"));
        shotsIn = tag.getInt("ShotsIn");
        waveOpen = tag.getBoolean("WaveOpen");
        waveStunned = tag.getBoolean("WaveStunned");
        wave.clear();
        for (Tag id : tag.getList("PendingSummons", Tag.TAG_INT_ARRAY)) wave.add(NbtUtils.loadUUID(id));
        nearbySummons.clear();
        for (Tag id : tag.getList("NearbySummons", Tag.TAG_INT_ARRAY)) nearbySummons.add(NbtUtils.loadUUID(id));
        successfulSummons = Math.max(nearbySummons.size(), tag.getInt("SuccessfulSummons"));
    }
}
