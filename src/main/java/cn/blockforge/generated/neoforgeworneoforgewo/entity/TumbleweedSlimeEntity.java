package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

/** 风滚草史莱姆：两种移动方式——贴地滚动与边滚边跳；被剪刀右键后掉落 2 个木棍，并变成已驯服的沙漠史莱姆幼崽。 */
public class TumbleweedSlimeEntity extends Mob implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.tumbleweed_slime.idle");
    /** 滚动近似半径：方块 6/16，用来把位移换算成滚转角。 */
    private static final double ROLL_RADIUS = 0.375;
    /**
     * 翻滚减速系数。按用户要求取 0.5，即保留纯滚动转角的 50%。
     * 正常移动时每 tick 大约转 17 度，是上一版（18%）的近 3 倍。
     */
    private static final float ROLL_SPIN_SCALE = 0.5F;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int movementCooldown;
    private int rollTicks;
    private float rollHeading;
    private float rollSpeed;
    private float rollAngle;
    private float previousRollAngle;
    /** 滚动旋转方向：沿本地 X 轴负向旋转，与前进方向匹配（此前写反了）。 */
    private float rollDirection = -1.0F;

    public TumbleweedSlimeEntity(EntityType<? extends TumbleweedSlimeEntity> type, Level level) {
        super(type, level);
        setNoGravity(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8.0)
                .add(Attributes.ARMOR, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 8.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    public void tick() {
        previousRollAngle = rollAngle;
        super.tick();

        // 本 tick 的真实水平位移：xOld/zOld 是本 tick 移动开始前的位置，由原版每 tick 刷新。
        double travelledX = getX() - xOld;
        double travelledZ = getZ() - zOld;
        double travelled = Math.sqrt(travelledX * travelledX + travelledZ * travelledZ);
        if (travelled > 1.0E-4) {
            // 弧长 = 半径 × 弧度，把位移换算成角度后再转成度数，再乘上翻滚减速系数。
            // 用真实位移而不是速度计算，撞墙被挡住时模型也就跟着停转。
            // 根骨骼会随实体朝向转身，因此只需沿本地 X 轴滚动。
            rollAngle += Mth.RAD_TO_DEG * (float) (travelled / ROLL_RADIUS) * ROLL_SPIN_SCALE * rollDirection;
            // 角度只累加不归一，久了单精度浮点会丢掉小数、转起来发涩。
            // 这里每次减掉 360 的整数倍：朝向不变，上一帧与本帧的差值也不变。
            if (rollAngle > 36000.0F) {
                rollAngle -= 36000.0F;
                previousRollAngle -= 36000.0F;
            } else if (rollAngle < -36000.0F) {
                rollAngle += 36000.0F;
                previousRollAngle += 36000.0F;
            }
            setYRot((float) (Mth.atan2(-travelledX, travelledZ) * Mth.RAD_TO_DEG));
        }

        if (!level().isClientSide) {
            if (movementCooldown > 0) movementCooldown--;
            if (rollTicks > 0) {
                if (travelled < 0.1) {
                    // 撞上墙或障碍物：原地不动了，立刻停下并转入冷却，不再顶着墙滚。
                    stopRolling(15 + getRandom().nextInt(20));
                } else {
                    // 方式一：贴地滚动。起步一推后逐渐减速，滚两三格就自然停住，
                    // 方向逐 tick 轻微漂移，像被风吹着走的风滚草。
                    rollTicks--;
                    rollSpeed *= 0.93F;
                    if (onGround()) {
                        rollHeading += (getRandom().nextFloat() - 0.5F) * 0.08F;
                        setDeltaMovement(Mth.cos(rollHeading) * rollSpeed, getDeltaMovement().y,
                                Mth.sin(rollHeading) * rollSpeed);
                    }
                    if (rollTicks == 0) {
                        movementCooldown = 10 + getRandom().nextInt(20);
                    }
                }
            } else if (onGround() && movementCooldown <= 0) {
                float angle = getRandom().nextFloat() * Mth.TWO_PI;
                if (getRandom().nextBoolean()) {
                    rollHeading = angle;
                    rollSpeed = 0.22F + getRandom().nextFloat() * 0.06F;
                    rollTicks = 14 + getRandom().nextInt(10);
                    setDeltaMovement(Mth.cos(angle) * rollSpeed, getDeltaMovement().y,
                            Mth.sin(angle) * rollSpeed);
                } else {
                    // 方式二：边滚边跳。短促的弹跳，落地后靠摩擦自然减速。
                    setDeltaMovement(Mth.cos(angle) * 0.28, 0.42, Mth.sin(angle) * 0.28);
                    movementCooldown = 10 + getRandom().nextInt(18);
                }
            }
        }
    }

    /** 结束当前滚动：清零滚动计时与水平速度，进入一段冷却。 */
    private void stopRolling(int cooldownTicks) {
        rollTicks = 0;
        rollSpeed = 0.0F;
        movementCooldown = cooldownTicks;
        setDeltaMovement(0.0, getDeltaMovement().y, 0.0);
    }

    public float getRollAngle(float partialTick) {
        return Mth.lerp(partialTick, previousRollAngle, rollAngle);
    }

    public float getRollDirection() {
        return rollDirection;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.SHEARS)) {
            if (!level().isClientSide) {
                DesertSlimeBabyEntity baby = ModEntities.DESERT_SLIME_BABY.get().create(level());
                if (baby != null) {
                    // 用剪刀修剪风滚草：一边掉落 2 个木棍，一边变成已驯服的沙漠史莱姆幼崽
                    spawnAtLocation(new ItemStack(Items.STICK, 2));
                    level().playSound(null, getX(), getY(), getZ(),
                            SoundEvents.SHEEP_SHEAR, SoundSource.NEUTRAL, 1.0F,
                            1.0F / (getRandom().nextFloat() * 0.4F + 0.8F));
                    baby.moveTo(getX(), getY(), getZ(), getYRot(), getXRot());
                    baby.setTamed(true);
                    level().addFreshEntity(baby);
                    discard();
                    if (!player.getAbilities().instabuild) {
                        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                        stack.hurtAndBreak(1, player, slot);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, this::poseMain));
    }

    private PlayState poseMain(AnimationState<TumbleweedSlimeEntity> state) {
        state.setAnimation(IDLE);
        return PlayState.CONTINUE;
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override protected ResourceKey<LootTable> getDefaultLootTable() { return ModLoot.TUMBLEWEED_SLIME; }
}
