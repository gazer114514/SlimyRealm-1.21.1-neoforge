package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class PufferSlimeEntity extends Animal implements Bucketable, GeoEntity {
    private static final int NORMAL = 0;
    private static final int INFLATE_SMALL = 1;
    private static final int INFLATE_LARGE = 2;
    private static final int INFLATED = 3;
    private static final int RECOVER_LARGE = 4;
    private static final int RECOVER_SMALL = 5;
    private static final int INFLATED_TICKS = 200;
    private static final EntityDataAccessor<Integer> PHASE =
            SynchedEntityData.defineId(PufferSlimeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SWIMMING =
            SynchedEntityData.defineId(PufferSlimeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<ItemStack> CONTENT =
            SynchedEntityData.defineId(PufferSlimeEntity.class, EntityDataSerializers.ITEM_STACK);

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.待机");
    private static final RawAnimation SWIM = RawAnimation.begin().thenLoop("animation.游泳");
    private static final RawAnimation INFLATE = RawAnimation.begin().thenPlayAndHold("animation.膨胀");
    private static final RawAnimation RECOVER = RawAnimation.begin().thenPlayAndHold("animation.复原");
    private static final Item[] NATURAL_CONTENT = {
            Items.COD, Items.SALMON, Items.TROPICAL_FISH, Items.PUFFERFISH,
            Items.HEART_OF_THE_SEA, Items.NAUTILUS_SHELL, Items.KELP, Items.SEA_PICKLE
    };

    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
    private boolean fromBucket;
    private int phaseTicks;
    private int dryTicks;
    private int hopCooldown;
    private int foodCheckTicks;
    private int renderedPhase = -1;

    public PufferSlimeEntity(EntityType<? extends PufferSlimeEntity> type, Level level) {
        super(type, level);
        moveControl = new SwimControl();
        setPathfindingMalus(PathType.WATER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10)
                .add(Attributes.ARMOR, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.12);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PHASE, NORMAL);
        builder.define(SWIMMING, false);
        builder.define(CONTENT, ItemStack.EMPTY);
    }

    @Override
    protected void registerGoals() {
        if (!isJuvenile()) {
            goalSelector.addGoal(1, new BreedGoal(this, 1.0) {
                @Override
                public boolean canUse() {
                    return isInWater() && super.canUse();
                }

                @Override
                public boolean canContinueToUse() {
                    return isInWater() && super.canContinueToUse();
                }
            });
        }
        goalSelector.addGoal(2, new RandomSwimmingGoal(this, 1.0, 30) {
            @Override
            public boolean canUse() {
                return isInWater() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return isInWater() && super.canContinueToUse();
            }
        });
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override
    public boolean canDrownInFluidType(FluidType type) {
        return type != NeoForgeMod.WATER_TYPE.value() && super.canDrownInFluidType(type);
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this) && level.noCollision(this);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return level.getFluidState(pos).is(FluidTags.WATER) ? 10.0F : -1.0F;
    }

    @Override
    public void travel(Vec3 input) {
        if (isEffectiveAi() && isInWater()) {
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.9));
        } else {
            super.travel(input);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(level() instanceof ServerLevel server) || !isAlive()) {
            return;
        }
        tickInflation();
        if (isInWater()) {
            dryTicks = 0;
            hopCooldown = 0;
            if (onGround() && !navigation.isDone()) {
                Vec3 velocity = getDeltaMovement();
                setDeltaMovement(velocity.x, Math.max(0.055, velocity.y), velocity.z);
            }
        } else if (!isJuvenile()) {
            if (onGround() && --hopCooldown <= 0) {
                float yaw = getYRot() + random.nextFloat() * 140 - 70;
                setYRot(yaw);
                setYBodyRot(yaw);
                setYHeadRot(yaw);
                float radians = yaw * Mth.DEG_TO_RAD;
                setDeltaMovement(-Mth.sin(radians) * 0.17, 0.31, Mth.cos(radians) * 0.17);
                hopCooldown = 6 + random.nextInt(7);
            }
            if (++dryTicks >= 320) {
                dryTicks = 300;
                hurt(server.damageSources().dryOut(), 1);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean explosives = content().is(Items.TNT);
        boolean damaged = super.hurt(source, amount);
        if (damaged && !isJuvenile() && level() instanceof ServerLevel server) {
            if (explosives) {
                setContent(ItemStack.EMPTY);
                if (isAlive()) {
                    changePhase(RECOVER_LARGE, 19);
                }
                server.explode(this, getX(), getY(0.5), getZ(), 4.0F, Level.ExplosionInteraction.TNT);
            } else if (isAlive()) {
                switch (entityData.get(PHASE)) {
                    case NORMAL, RECOVER_SMALL -> changePhase(INFLATE_SMALL, 8);
                    case RECOVER_LARGE -> changePhase(INFLATE_LARGE, 14);
                    case INFLATED -> phaseTicks = INFLATED_TICKS;
                    default -> { }
                }
            }
        }
        return damaged;
    }

    private void tickInflation() {
        if (isJuvenile()) {
            return;
        }
        int phase = entityData.get(PHASE);
        if (phase == INFLATED && !content().isEmpty()) {
            if (content().has(DataComponents.FOOD) && --foodCheckTicks <= 0) {
                foodCheckTicks = 100;
                if (random.nextInt(4) == 0) {
                    setContent(ItemStack.EMPTY);
                    playSound(SoundEvents.GENERIC_EAT, 1, 1);
                    changePhase(RECOVER_LARGE, 19);
                }
            }
            return;
        }
        if (phase == NORMAL || --phaseTicks > 0) {
            return;
        }
        switch (phase) {
            case INFLATE_SMALL -> changePhase(INFLATE_LARGE, 14);
            case INFLATE_LARGE -> changePhase(INFLATED, INFLATED_TICKS);
            case INFLATED -> changePhase(RECOVER_LARGE, 19);
            case RECOVER_LARGE -> changePhase(RECOVER_SMALL, 16);
            case RECOVER_SMALL -> changePhase(NORMAL, 0);
            default -> { }
        }
    }

    private void changePhase(int phase, int ticks) {
        phaseTicks = ticks;
        entityData.set(PHASE, phase);
    }

    public boolean isJuvenile() {
        return getType() == ModEntities.PUFFER_SLIME_BABY.get();
    }

    public boolean usesLargeModel() {
        int phase = entityData.get(PHASE);
        return phase >= INFLATE_LARGE && phase <= RECOVER_LARGE;
    }

    public ItemStack content() {
        return entityData.get(CONTENT);
    }

    private void setContent(ItemStack stack) {
        entityData.set(CONTENT, stack.copyWithCount(1));
        foodCheckTicks = 100;
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions regular = super.getDefaultDimensions(pose);
        return usesLargeModel() ? regular.scale(2.0F) : regular;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (PHASE.equals(key)) {
            refreshDimensions();
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH)
                || stack.is(Items.PUFFERFISH) || stack.is(Items.KELP) || stack.is(Items.SEA_PICKLE);
    }

    @Override
    public boolean canFallInLove() {
        return !isJuvenile() && super.canFallInLove();
    }

    @Override
    public boolean canMate(Animal other) {
        return !isJuvenile() && other instanceof PufferSlimeEntity mate && !mate.isJuvenile()
                && super.canMate(other);
    }

    @Override
    public void setAge(int age) {
        // 幼崽拥有独立实体类型和模型。繁殖流程设置的负年龄不再额外缩小这个模型。
        super.setAge(isJuvenile() ? 0 : age);
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return isJuvenile() ? null : ModEntities.PUFFER_SLIME_BABY.get().create(level);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, SpawnGroupData group) {
        if (!isJuvenile() && (reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION)
                && random.nextInt(20) == 0) {
            setContent(new ItemStack(NATURAL_CONTENT[random.nextInt(NATURAL_CONTENT.length)]));
            changePhase(INFLATED, INFLATED_TICKS);
        }
        return super.finalizeSpawn(level, difficulty, reason, group);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (isJuvenile()) {
            InteractionResult mutation = SlimeMutation.feed(this, player, hand);
            if (mutation != InteractionResult.PASS) return mutation;
        }
        InteractionResult capture = cn.blockforge.generated.neoforgeworneoforgewo.items.SlimeBucketItem.tryCapture(held, player, this, hand);
        if (capture != InteractionResult.PASS) return capture;
        if (held.is(Items.WATER_BUCKET)) {
            return Bucketable.bucketMobPickup(player, hand, this).orElse(InteractionResult.PASS);
        }
        if (!isJuvenile() && entityData.get(PHASE) == INFLATED) {
            if (held.isEmpty() && !content().isEmpty()) {
                if (!level().isClientSide) {
                    player.setItemInHand(hand, content().copy());
                    setContent(ItemStack.EMPTY);
                    phaseTicks = INFLATED_TICKS;
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            if (!held.isEmpty() && content().isEmpty()) {
                if (!level().isClientSide) {
                    setContent(held);
                    held.consume(1, player);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
        }
        return isJuvenile() ? InteractionResult.PASS : super.mobInteract(player, hand);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (!content().isEmpty() && !content().is(Items.TNT)) {
            spawnAtLocation(content().copy());
            setContent(ItemStack.EMPTY);
        }
    }

    public static boolean checkWaterSpawn(EntityType<PufferSlimeEntity> type, ServerLevelAccessor level,
                                          MobSpawnType reason, BlockPos pos, net.minecraft.util.RandomSource random) {
        return level.getFluidState(pos).is(FluidTags.WATER)
                && level.getFluidState(pos.below()).is(FluidTags.WATER);
    }

    @Override
    public boolean fromBucket() {
        return fromBucket;
    }

    @Override
    public void setFromBucket(boolean value) {
        fromBucket = value;
    }

    @Override
    public SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_FISH;
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(ModItems.PUFFER_SLIME_BUCKET.get());
    }

    @Override
    public void saveToBucketTag(ItemStack bucket) {
        Bucketable.saveDefaultDataToBucketTag(this, bucket);
        CustomData.update(DataComponents.BUCKET_ENTITY_DATA, bucket, tag -> {
            tag.putBoolean("PufferSlimeJuvenile", isJuvenile());
            tag.putInt("Age", getAge());
            saveInflation(tag);
        });
    }

    @Override
    public void loadFromBucketTag(CompoundTag tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
        setAge(tag.getInt("Age"));
        loadInflation(tag);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("FromBucket", fromBucket);
        saveInflation(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        fromBucket = tag.getBoolean("FromBucket");
        loadInflation(tag);
    }

    private void saveInflation(CompoundTag tag) {
        tag.putInt("PuffPhase", entityData.get(PHASE));
        tag.putInt("PuffTicks", phaseTicks);
        if (!content().isEmpty()) {
            tag.put("StoredItem", content().save(registryAccess()));
        }
    }

    private void loadInflation(CompoundTag tag) {
        if (isJuvenile()) {
            return;
        }
        setContent(ItemStack.parseOptional(registryAccess(), tag.getCompound("StoredItem")));
        int phase = content().isEmpty() ? Mth.clamp(tag.getInt("PuffPhase"), NORMAL, RECOVER_SMALL) : INFLATED;
        changePhase(phase, Math.max(0, tag.getInt("PuffTicks")));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 0, state -> {
            int phase = entityData.get(PHASE);
            if (phase != renderedPhase) {
                state.getController().forceAnimationReset();
                renderedPhase = phase;
            }
            boolean swimming = entityData.get(SWIMMING) || (!isJuvenile() && !isInWater());
            state.setAnimation(switch (phase) {
                case INFLATE_SMALL, INFLATE_LARGE -> INFLATE;
                case RECOVER_SMALL, RECOVER_LARGE -> RECOVER;
                // 膨胀和复原各有两段，动作完成后继续使用当前形态的待机和游泳动作。
                default -> swimming ? SWIM : IDLE;
            });
            return PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animationCache;
    }

    private final class SwimControl extends MoveControl {
        private SwimControl() {
            super(PufferSlimeEntity.this);
        }

        @Override
        public void tick() {
            if (operation != Operation.MOVE_TO || !isInWater() || navigation.isDone()) {
                entityData.set(SWIMMING, false);
                return;
            }
            Vec3 direction = new Vec3(wantedX - getX(), wantedY - getY(), wantedZ - getZ());
            if (direction.lengthSqr() < 0.0025) {
                entityData.set(SWIMMING, false);
                return;
            }
            direction = direction.normalize();
            if (direction.horizontalDistanceSqr() > 0.001) {
                float desiredYaw = (float) (Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG) - 90;
                setYRot(rotlerp(getYRot(), desiredYaw, 18));
                setYBodyRot(getYRot());
            }
            double speed = speedModifier * getAttributeValue(Attributes.MOVEMENT_SPEED);
            Vec3 velocity = getDeltaMovement().add(direction.scale(speed * 0.1));
            setDeltaMovement(velocity);
            entityData.set(SWIMMING, true);
        }
    }
}
