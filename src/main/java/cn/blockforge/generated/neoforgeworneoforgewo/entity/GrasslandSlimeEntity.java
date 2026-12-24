package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import software.bernie.geckolib.animation.RawAnimation;

/** 草原史莱姆：夜间睡觉、受击后醒来，并以跳跃方式攻击玩家。 */
public class GrasslandSlimeEntity extends ForestSlimeBaseEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.grassland_slime.idle");
    private static final RawAnimation JUMP = RawAnimation.begin().thenPlayAndHold("animation.grassland_slime.jump");
    private static final RawAnimation LAND = RawAnimation.begin().thenPlay("animation.grassland_slime.land");
    private static final RawAnimation SLEEP = RawAnimation.begin().thenLoop("animation.grassland_slime.sleep");

    private Player chargeTarget;

    public GrasslandSlimeEntity(EntityType<? extends GrasslandSlimeEntity> type, Level level) {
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
        return net.minecraft.world.entity.Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 20.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.25);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SlimeHopGoal(this, 0.30, 0.45));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    @Override
    protected void onHopLaunched(LivingEntity target) {
        this.chargeTarget = target instanceof Player player && player.isAlive() && this.canAttack(player)
                ? player : null;
    }

    @Override
    public void attemptAttack() {
        // 对玩家关闭普通近身伤害，只保留冲撞命中；对其他生物的反击不变。
        if (!(this.getTarget() instanceof Player)) {
            super.attemptAttack();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || this.chargeTarget == null) {
            return;
        }
        Player player = this.chargeTarget;
        if (this.onGround() || this.isSleeping() || !this.isAlive() || this.isInWaterOrBubble()
                || this.getTarget() != player || !player.isAlive() || !this.canAttack(player)) {
            this.chargeTarget = null;
        } else if (this.getBoundingBox().intersects(player.getBoundingBox())) {
            // 实际接触才出伤害，每次冲撞最多判定一次。
            this.chargeTarget = null;
            this.doHurtTarget(player);
        }
    }

    @Override
    public AgeableMob getBreedOffspring(net.minecraft.server.level.ServerLevel level, AgeableMob otherParent) {
        return null;
    }

    @Override
    public boolean canFallInLove() {
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    protected boolean defaultTamed() {
        return false;
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return ModLoot.GRASSLAND_SLIME;
    }

    @Override protected RawAnimation idleAnimation() { return IDLE; }
    @Override protected RawAnimation jumpAnimation() { return JUMP; }
    @Override protected RawAnimation landAnimation() { return LAND; }
    @Override protected RawAnimation sleepAnimation() { return SLEEP; }
}
