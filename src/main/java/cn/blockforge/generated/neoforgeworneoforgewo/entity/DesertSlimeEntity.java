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
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;

public class DesertSlimeEntity extends ForestSlimeBaseEntity {
    private static final Ingredient DESERT_FOOD = Ingredient.of(Items.APPLE, Items.CARROT, Items.POTATO, Items.MELON, Items.MELON_SLICE, Items.COOKIE, Items.CACTUS, Items.SUGAR_CANE);
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.desert_slime_reset_idle");
    private static final RawAnimation JUMP = RawAnimation.begin().thenPlayAndHold("animation.desert_slime_reset_jump");
    private static final RawAnimation LAND = RawAnimation.begin().thenPlay("animation.desert_slime_reset_land");
    private static final RawAnimation SLEEP = RawAnimation.begin().thenLoop("animation.desert_slime_reset_sleep");

    public DesertSlimeEntity(EntityType<? extends DesertSlimeEntity> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            AttributeInstance attack = getAttribute(Attributes.ATTACK_DAMAGE);
            if (attack != null) attack.setBaseValue(level.getDifficulty() == net.minecraft.world.Difficulty.HARD ? 3.0 : level.getDifficulty() == net.minecraft.world.Difficulty.NORMAL ? 2.0 : 1.0);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return net.minecraft.world.entity.Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0).add(Attributes.ARMOR, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 20.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new BreedGoal(this, 1.0, DesertSlimeEntity.class));
        goalSelector.addGoal(2, new SlimeHopGoal(this, 0.30, 0.45));
        targetSelector.addGoal(2, new HurtByTargetGoal(this) {
            @Override public boolean canUse() { return !DesertSlimeEntity.this.isTamed() && super.canUse(); }
        });
    }

    @Override public boolean isFood(ItemStack stack) { return DESERT_FOOD.test(stack); }
    @Override protected boolean defaultTamed() { return false; }
    @Override public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        DesertSlimeBabyEntity baby = ModEntities.DESERT_SLIME_BABY.get().create(level);
        if (baby != null) baby.setTamed(true);
        return baby;
    }
    @Override protected ResourceKey<LootTable> getDefaultLootTable() { return ModLoot.DESERT_SLIME; }
    @Override protected RawAnimation idleAnimation() { return IDLE; }
    @Override protected RawAnimation jumpAnimation() { return JUMP; }
    @Override protected RawAnimation landAnimation() { return LAND; }
    @Override protected RawAnimation sleepAnimation() { return SLEEP; }

    // 重置版动画与森林史莱姆同一套骨骼节奏：蓄力 1 tick 后离地、落地 9 tick、不做淡入
    @Override protected int jumpAnticipationTicks() { return 1; }
    @Override protected boolean waitForRenderedLanding() { return true; }
    @Override protected int animationTransitionTicks() { return 0; }
    @Override protected int landAnimationTicks() { return 9; }
}
