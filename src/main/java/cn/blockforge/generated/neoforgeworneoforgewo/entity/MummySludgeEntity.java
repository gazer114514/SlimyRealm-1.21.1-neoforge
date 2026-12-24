package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 木乃伊烂泥怪：敌对、贴地蠕行的绷带烂泥。
 * 血量24 / 防御2 / 伤害按难度 1/2/3（命中附加 2 秒饥饿）；
 * 待机播待机动画；移动播移动动画向前蠕动行走；攻击播攻击动画。
 * 掉落：100% 风化凝胶 x1-2、50% 腐肉 x1-2。
 * 只在夜晚生成于沙漠 / 恶地系生物群系。
 */
public class MummySludgeEntity extends PathfinderMob implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.mummy_sludge.idle");
    private static final RawAnimation MOVE = RawAnimation.begin().thenLoop("animation.mummy_sludge.move");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.mummy_sludge.attack");
    private static final EntityDataAccessor<Boolean> DATA_ATTACKING =
            SynchedEntityData.defineId(MummySludgeEntity.class, EntityDataSerializers.BOOLEAN);
    /** animation.mummy_sludge.attack 长 0.8 秒 ≈ 16 tick */
    private static final int ATTACK_ANIM_TICKS = 16;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private AnimationController<MummySludgeEntity> mainController;
    private int attackTicks;

    public MummySludgeEntity(EntityType<? extends MummySludgeEntity> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            AttributeInstance attack = getAttribute(Attributes.ATTACK_DAMAGE);
            if (attack != null) {
                attack.setBaseValue(switch (level.getDifficulty()) {
                    case HARD -> 3.0;
                    case NORMAL -> 2.0;
                    default -> 1.0; // 和平与简单按 1
                });
            }
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 20.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ATTACKING, false);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new DelayedStrikeGoal());
        goalSelector.addGoal(3, new RandomStrollGoal(this, 0.9));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !level().isClientSide) {
            if (target instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.HUNGER, 40)); // 2 秒饥饿
            }
        }
        return hit;
    }

    /** 起播攻击动画；真正的命中由攻击 Goal 在 0.5 秒后安排 */
    public void beginAttackAnimation() {
        attackTicks = ATTACK_ANIM_TICKS;
        entityData.set(DATA_ATTACKING, true);
        if (mainController != null) {
            mainController.forceAnimationReset();
        }
    }

    /**
     * 攻击节奏：贴近后先播 0.8 秒攻击动画，起播 0.5 秒（10 tick）后才判定命中。
     * 挥击期间停下蠕动，动画没打完不会开始下一次。
     */
    private final class DelayedStrikeGoal extends net.minecraft.world.entity.ai.goal.Goal {
        private int cooldown;
        private int hitIn;
        private boolean swinging;

        DelayedStrikeGoal() {
            setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            cooldown = 0;
            swinging = false;
            hitIn = 0;
        }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (target == null || !target.isAlive()) {
                return;
            }
            getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (swinging) {
                getNavigation().stop();
                if (--hitIn <= 0) {
                    swinging = false;
                    if (isWithinMeleeAttackRange(target)) {
                        doHurtTarget(target);
                    }
                }
                return;
            }
            if (cooldown > 0) {
                cooldown--;
            }
            if (isWithinMeleeAttackRange(target) && cooldown <= 0) {
                swinging = true;
                hitIn = 10; // 0.5 秒
                cooldown = 30;
                beginAttackAnimation();
            } else {
                getNavigation().moveTo(target, 1.0);
            }
        }

        @Override
        public void stop() {
            swinging = false;
            hitIn = 0;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (attackTicks > 0) {
            attackTicks--;
            if (!level().isClientSide && attackTicks == 0) {
                entityData.set(DATA_ATTACKING, false);
            }
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        mainController = new AnimationController<>(this, "main", 4, this::poseMain);
        controllers.add(mainController);
    }

    private PlayState poseMain(AnimationState<MummySludgeEntity> state) {
        if (entityData.get(DATA_ATTACKING)) {
            state.setAnimation(ATTACK);
        } else if (getDeltaMovement().horizontalDistanceSqr() > 1.0E-5) {
            state.setAnimation(MOVE);
        } else {
            state.setAnimation(IDLE);
        }
        return PlayState.CONTINUE;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return ModLoot.MUMMY_SLUDGE;
    }
}
