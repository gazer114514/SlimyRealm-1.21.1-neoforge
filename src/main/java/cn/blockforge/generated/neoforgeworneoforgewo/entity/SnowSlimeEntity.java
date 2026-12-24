package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animation.RawAnimation;

public class SnowSlimeEntity extends ForestSlimeBaseEntity {
    private static final Ingredient FOOD = Ingredient.of(Items.APPLE, Items.CARROT, Items.POTATO,
            Items.MELON, Items.MELON_SLICE, Items.SWEET_BERRIES, Items.RABBIT);
    private static final String PREFIX = "animation.forest_slime_reset_";
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop(PREFIX + "idle");
    private static final RawAnimation JUMP = RawAnimation.begin().thenPlayAndHold(PREFIX + "jump");
    private static final RawAnimation LAND = RawAnimation.begin().thenPlay(PREFIX + "land");
    private static final RawAnimation SLEEP = RawAnimation.begin().thenLoop(PREFIX + "sleep");

    public SnowSlimeEntity(EntityType<? extends SnowSlimeEntity> type, Level level) { super(type, level); }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new BreedGoal(this, 1.0, SnowSlimeEntity.class));
        goalSelector.addGoal(2, new SlimeHopGoal(this, 0.30, 0.45));
        targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override public boolean canUse() { return !isTamed() && !isSleeping() && super.canUse(); }
            @Override public boolean canContinueToUse() { return !isTamed() && !isSleeping() && super.canContinueToUse(); }
        });
    }

    @Override public boolean doHurtTarget(Entity target) {
        if (isTamed() || isSleeping()) return false;
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(switch (level().getDifficulty()) {
            case HARD -> 3;
            case NORMAL -> 2;
            default -> 1;
        });
        return super.doHurtTarget(target);
    }

    @Override public void setTarget(LivingEntity target) {
        super.setTarget(isTamed() ? null : target);
    }

    @Override public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return ModEntities.SNOW_SLIME_BABY.get().create(level);
    }

    @Override protected Ingredient breedingFood() { return FOOD; }
    @Override protected boolean defaultTamed() { return false; }
    @Override protected RawAnimation idleAnimation() { return IDLE; }
    @Override protected RawAnimation jumpAnimation() { return JUMP; }
    @Override protected RawAnimation landAnimation() { return LAND; }
    @Override protected RawAnimation sleepAnimation() { return SLEEP; }
    @Override protected int jumpAnticipationTicks() { return 1; }
    @Override protected int animationTransitionTicks() { return 0; }
    @Override protected boolean waitForRenderedLanding() { return true; }
    @Override protected int landAnimationTicks() { return 9; }
}
