package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/** 食尸鬼史莱姆：原地跳跃，向玩家发射带灵魂火粒子拖尾的灵魂弹。 */
public class GhoulSlimeEntity extends PathfinderMob implements GeoEntity, net.minecraft.world.entity.monster.RangedAttackMob {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.ghoul_slime.idle");
    private static final RawAnimation JUMP = RawAnimation.begin().thenPlayAndHold("animation.ghoul_slime.jump");
    private static final RawAnimation LAND = RawAnimation.begin().thenPlay("animation.ghoul_slime.land");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.ghoul_slime.attack");
    private static final EntityDataAccessor<Boolean> DATA_ATTACKING = SynchedEntityData.defineId(GhoulSlimeEntity.class, EntityDataSerializers.BOOLEAN);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private AnimationController<GhoulSlimeEntity> mainController;
    private boolean airborne;
    private int landTicks;
    private int attackTicks;

    public GhoulSlimeEntity(EntityType<? extends GhoulSlimeEntity> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            AttributeInstance attack = getAttribute(Attributes.ATTACK_DAMAGE);
            if (attack != null) {
                attack.setBaseValue(switch (level.getDifficulty()) {
                    case HARD -> 3.0;
                    case NORMAL -> 2.0;
                    default -> 1.0;
                });
            }
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.ARMOR, 15.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ATTACKING, false);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new GhoulAttackGoal(this, 50));
        goalSelector.addGoal(2, new GhoulHopGoal(this));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        if (level().isClientSide) return;
        SoulProjectileEntity projectile = new SoulProjectileEntity(level(), this);
        double dx = target.getX() - getX();
        double dy = target.getY(0.5) - projectile.getY();
        double dz = target.getZ() - getZ();
        projectile.shoot(dx, dy, dz, 0.9F, 0.02F);
        level().addFreshEntity(projectile);
        attackTicks = 12;
        entityData.set(DATA_ATTACKING, true);
        if (mainController != null) mainController.forceAnimationReset();
    }

    public void attemptAttack() {
        LivingEntity target = getTarget();
        if (target != null && target.isAlive()) doHurtTarget(target);
    }

    @Override
    public void tick() {
        super.tick();
        if (attackTicks > 0) {
            attackTicks--;
            if (!level().isClientSide && attackTicks == 0) entityData.set(DATA_ATTACKING, false);
        }
        if (landTicks > 0) landTicks--;
        if (!onGround()) {
            airborne = true;
        } else if (airborne) {
            airborne = false;
            landTicks = 12;
            if (mainController != null) mainController.forceAnimationReset();
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        mainController = new AnimationController<>(this, "main", 4, this::poseMain);
        controllers.add(mainController);
    }

    private PlayState poseMain(AnimationState<GhoulSlimeEntity> state) {
        if (entityData.get(DATA_ATTACKING)) state.setAnimation(ATTACK);
        else if (airborne) state.setAnimation(JUMP);
        else if (landTicks > 0) state.setAnimation(LAND);
        else state.setAnimation(IDLE);
        return PlayState.CONTINUE;
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override protected ResourceKey<LootTable> getDefaultLootTable() { return ModLoot.GHOUL_SLIME; }
}
