package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import software.bernie.geckolib.animation.RawAnimation;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * 沼泽史莱姆（成体）：中立生物，驯服状态下是友好生物、不会攻击任何生物。
 * 血量14 / 防御4 / 伤害按难度 1/2/3；
 * 可繁殖食物：苹果、胡萝卜、马铃薯、西瓜、饼干、甘蔗、蘑菇、腐肉；
 * 繁殖后代为沼泽史莱姆幼崽（默认被驯服）。
 * 行为：待机播待机动画；跳跃播跳跃动画；碰撞箱每次接触地面播落地动画；
 * 夜晚睡觉（受击打断，30 秒内不再受伤害且仍是夜晚则重新入睡）。
 */
public class SwampSlimeEntity extends ForestSlimeBaseEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.swamp_slime.idle");
    private static final RawAnimation JUMP = RawAnimation.begin().thenPlayAndHold("animation.swamp_slime.jump");
    private static final RawAnimation LAND = RawAnimation.begin().thenPlay("animation.swamp_slime.land");
    private static final RawAnimation SLEEP = RawAnimation.begin().thenLoop("animation.swamp_slime.sleep");

    /** 沼泽史莱姆食性更杂：甘蔗、蘑菇、腐肉也能用来繁殖。 */
    private static final Ingredient SWAMP_BREEDING_FOOD = Ingredient.of(
            Items.APPLE, Items.CARROT, Items.POTATO, Items.MELON, Items.MELON_SLICE,
            Items.COOKIE, Items.SUGAR_CANE,
            Items.RED_MUSHROOM, Items.BROWN_MUSHROOM, Items.ROTTEN_FLESH);

    public SwampSlimeEntity(EntityType<? extends SwampSlimeEntity> type, Level level) {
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
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 20.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new BreedGoal(this, 1.0, SwampSlimeEntity.class));
        this.goalSelector.addGoal(2, new SlimeHopGoal(this, 0.30, 0.45));
        // 中立：被打后反击；驯服状态下完全不攻击
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return !SwampSlimeEntity.this.isTamed() && super.canUse();
            }
        });
    }

    @Override
    protected boolean defaultTamed() {
        return false;
    }

    @Override
    protected Ingredient breedingFood() {
        return SWAMP_BREEDING_FOOD;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        SwampSlimeBabyEntity baby = ModEntities.SWAMP_SLIME_BABY.get().create(level);
        if (baby != null) {
            baby.setTamed(true); // 繁殖出的幼崽默认被驯服
        }
        return baby;
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return ModLoot.SWAMP_SLIME;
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
        return 1; // 与森林史莱姆一致：起播 1 tick 后离地
    }

    @Override
    protected boolean waitForRenderedLanding() {
        return true; // 画面里的模型真正贴地后，再延后 1 tick 播落地动画
    }

    @Override
    protected int animationTransitionTicks() {
        return 0;
    }

    @Override
    protected int landAnimationTicks() {
        return 14; // animation.swamp_slime.land 长 0.7 秒 ≈ 14 tick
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
