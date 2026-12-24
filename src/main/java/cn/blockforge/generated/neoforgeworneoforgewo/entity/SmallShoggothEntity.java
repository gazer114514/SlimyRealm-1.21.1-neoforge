package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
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
 * 小型修格斯：敌对生物，血量24 / 防御2 / 伤害按难度 2/3/4。
 * 行为：待机播待机动画；移动播移动动画并向前蠕动；攻击播攻击动画。
 * 特殊行为：无差别攻击周围除同类以外的任何生物。
 * 掉落：100% 邪恶淤泥 x2-4。
 */
public class SmallShoggothEntity extends PathfinderMob implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.small_shoggoth.idle");
    private static final RawAnimation MOVE = RawAnimation.begin().thenLoop("animation.small_shoggoth.move");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.small_shoggoth.attack");
    private static final EntityDataAccessor<Boolean> DATA_ATTACKING =
            SynchedEntityData.defineId(SmallShoggothEntity.class, EntityDataSerializers.BOOLEAN);
    /** animation.small_shoggoth.attack 长 0.9 秒 ≈ 18 tick（按用户模型转出的动画时长） */
    private static final int ATTACK_ANIM_TICKS = 18;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private AnimationController<SmallShoggothEntity> mainController;
    private int attackTicks;
    private static final int MINUTE = 20 * 60;
    private static final int GROWTH_TICKS = 30 * MINUTE;
    private int growthTicks;

    public static boolean isShoggoth(Entity entity) {
        return entity instanceof SmallShoggothEntity || entity instanceof ShoggothMob;
    }

    private void advanceGrowth(int ticks) {
        growthTicks = Math.min(GROWTH_TICKS, growthTicks + ticks);
    }

    @Override
    public boolean killedEntity(net.minecraft.server.level.ServerLevel level, LivingEntity victim) {
        if (!mature()) advanceGrowth(8 * MINUTE);
        return super.killedEntity(level, victim);
    }

    private void eatSludge() {
        var sludge = level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                getBoundingBox().inflate(1.0), item -> item.isAlive() && item.getItem().is(ModItems.EVIL_SLUDGE.get()));
        for (var item : sludge) {
            int count = Math.min(item.getItem().getCount(), (GROWTH_TICKS - growthTicks + 5 * MINUTE - 1) / (5 * MINUTE));
            if (count <= 0) break;
            advanceGrowth(count * 5 * MINUTE);
            var remaining = item.getItem().copy();
            remaining.shrink(count);
            if (remaining.isEmpty()) item.discard();
            else item.setItem(remaining);
        }
    }

    protected boolean mature() { return false; }

    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (mature() || !isAlive() || !stack.is(ModItems.EVIL_SLUDGE.get())) return super.mobInteract(player, hand);
        if (!level().isClientSide) {
            advanceGrowth(5 * MINUTE);
            stack.consume(1, player);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!mature()) tag.putInt("GrowthTicks", growthTicks);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        growthTicks = Math.max(0, Math.min(GROWTH_TICKS, tag.getInt("GrowthTicks")));
    }

    public SmallShoggothEntity(EntityType<? extends SmallShoggothEntity> type, Level level) {
        super(type, level);

    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 18.0)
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
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        if (!mature()) goalSelector.addGoal(3, new net.minecraft.world.entity.ai.goal.Goal() {
            private net.minecraft.world.entity.item.ItemEntity food;
            { setFlags(java.util.EnumSet.of(Flag.MOVE)); }

            @Override public boolean canUse() {
                if (tickCount % 11 != 0 || growthTicks >= GROWTH_TICKS) return false;
                food = level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, getBoundingBox().inflate(6),
                        item -> item.isAlive() && item.getItem().is(ModItems.EVIL_SLUDGE.get()))
                        .stream().min(java.util.Comparator.comparingDouble(SmallShoggothEntity.this::distanceToSqr)).orElse(null);
                return food != null;
            }

            @Override public void start() { getNavigation().moveTo(food.getX(), food.getY(), food.getZ(), 1.0); }
            @Override public boolean canContinueToUse() { return food != null && food.isAlive() && !getNavigation().isDone(); }
            @Override public void stop() { food = null; getNavigation().stop(); }
        });
        goalSelector.addGoal(4, new RandomStrollGoal(this, 0.9));
        // 无差别攻击：视野内除同类以外的任何活物（创造/旁观玩家除外）
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 5, true, false,
                target -> !isShoggoth(target)
                        && !(target instanceof Player p && (p.isCreative() || p.isSpectator()))));

    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (isShoggoth(target) || attackTicks > 0) return false;
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue((mature() ? 1 : 0) + switch (level().getDifficulty()) {
            case HARD -> 4;
            case NORMAL -> 3;
            default -> 2;
        });
        boolean hit = super.doHurtTarget(target);
        if (hit && !level().isClientSide) {
            attackTicks = mature() ? 40 : ATTACK_ANIM_TICKS;
            entityData.set(DATA_ATTACKING, true);
            if (mainController != null) {
                mainController.forceAnimationReset();
            }
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && !mature() && isAlive() && tickCount % 10 == 0) eatSludge();
        if (!level().isClientSide && !mature() && isAlive() && ++growthTicks >= GROWTH_TICKS) {
            growthTicks = GROWTH_TICKS;
            if (tickCount % 20 == 0) {
                var adult = ModEntities.SHOGGOTH_MUD.get().create(level());
                if (adult != null) {
                    adult.moveTo(getX(), getY(), getZ(), getYRot(), getXRot());
                    adult.setCustomName(getCustomName());
                    adult.setCustomNameVisible(isCustomNameVisible());
                    adult.setHealth(adult.getMaxHealth() * getHealth() / getMaxHealth());
                    if (!level().getBlockCollisions(adult, adult.getBoundingBox()).iterator().hasNext()
                            && level().addFreshEntity(adult)) {
                        discard();
                        return;
                    }
                }
            }
        }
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

    private PlayState poseMain(AnimationState<SmallShoggothEntity> state) {
        if (entityData.get(DATA_ATTACKING)) {
            state.setAnimation(mature() ? MudShoggothEntity.ATTACK : ATTACK);
        } else if (state.isMoving() || getDeltaMovement().horizontalDistanceSqr() > 1.0E-5) {
            state.setAnimation(mature() ? MudShoggothEntity.MOVE : MOVE);
        } else {
            state.setAnimation(mature() ? MudShoggothEntity.IDLE : IDLE);
        }
        return PlayState.CONTINUE;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return ModLoot.SMALL_SHOGGOTH;
    }
}
