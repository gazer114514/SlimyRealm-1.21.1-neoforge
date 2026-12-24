package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import software.bernie.geckolib.animation.RawAnimation;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * 森林史莱姆（成体）：中立生物，攻击它会招致反击。
 * 血量16 / 防御2 / 伤害按难度 1/2/3；用苹果、胡萝卜、马铃薯、西瓜、饼干繁殖，
 * 繁殖出的幼崽默认被驯服。
 */
public class ForestSlimeEntity extends ForestSlimeBaseEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.forest_slime_reset_idle");
    private static final RawAnimation JUMP = RawAnimation.begin().thenPlayAndHold("animation.forest_slime_reset_jump");
    private static final RawAnimation LAND = RawAnimation.begin().thenPlay("animation.forest_slime_reset_land");
    private static final RawAnimation SLEEP = RawAnimation.begin().thenLoop("animation.forest_slime_reset_sleep");

    public ForestSlimeEntity(EntityType<? extends ForestSlimeEntity> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            double damage = switch (level.getDifficulty()) {
                case HARD -> 3.0;
                case NORMAL -> 2.0;
                default -> 1.0; // 和平与简单按 1
            };
            AttributeInstance attack = this.getAttribute(Attributes.ATTACK_DAMAGE);
            if (attack != null) {
                attack.setBaseValue(damage);
            }
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return net.minecraft.world.entity.Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 20.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        // 求爱后寻找另一只成体，食物由 ForestSlimeBaseEntity.isFood 提供。
        this.goalSelector.addGoal(1, new BreedGoal(this, 1.0, ForestSlimeEntity.class));
        this.goalSelector.addGoal(2, new SlimeHopGoal(this, 0.30, 0.45));
        // 中立：被打后反击；驯服状态下不反击
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return !ForestSlimeEntity.this.isTamed() && super.canUse();
            }
        });
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.OAK_LOG) || stack.is(Items.BIRCH_LOG)) {
            if (!level().isClientSide) {
                StumpSlimeEntity stump = ModEntities.STUMP_SLIME.get().create(level());
                if (stump != null) {
                    stump.moveTo(getX(), getY(), getZ(), getYRot(), getXRot());
                    stump.setBirch(stack.is(Items.BIRCH_LOG));
                    stump.setTamed(isTamed());
                    level().addFreshEntity(stump);
                    discard();
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected boolean defaultTamed() {
        return false;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        ForestSlimeBabyEntity baby = ModEntities.FOREST_SLIME_BABY.get().create(level);
        if (baby != null) {
            baby.setTamed(true); // 幼崽默认被驯服
        }
        return baby;
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return ModLoot.FOREST_SLIME;
    }

    @Override
    protected RawAnimation idleAnimation() {
        return IDLE;
    }

    @Override
    protected RawAnimation jumpAnimation() {
        return JUMP;
    }

    @Override
    protected int jumpAnticipationTicks() {
        return 1; // 跳跃动画起播 1 tick 后离地
    }

    @Override
    protected boolean waitForRenderedLanding() {
        return true; // 先等画面里的模型真正贴地，落地动画再延后 1 tick 播放
    }

    @Override
    protected int animationTransitionTicks() {
        return 0; // 不额外淡入，确保动画和物理动作同步
    }

    @Override
    protected int landAnimationTicks() {
        return 9; // 重置版落地动画 0.45s ≈ 9 tick
    }

    @Override
    protected RawAnimation landAnimation() {
        return LAND;
    }

    @Override
    protected RawAnimation sleepAnimation() {
        return SLEEP;
    }
}
