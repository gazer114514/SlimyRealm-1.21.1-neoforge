package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import software.bernie.geckolib.animation.RawAnimation;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * 森林史莱姆幼崽：默认被驯服（友好），伤害0、防御0，不掉落任何物品。
 * 食性与行为与成体一致；不可直接驯服，也不会参与繁殖。
 */
public class ForestSlimeBabyEntity extends ForestSlimeBaseEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.grassland_slime.idle");
    private static final RawAnimation JUMP = RawAnimation.begin().thenPlayAndHold("animation.grassland_slime.jump");
    private static final RawAnimation LAND = RawAnimation.begin().thenPlay("animation.grassland_slime.land");
    private static final RawAnimation SLEEP = RawAnimation.begin().thenLoop("animation.grassland_slime.sleep");

    public ForestSlimeBabyEntity(EntityType<? extends ForestSlimeBabyEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ATTACK_DAMAGE, 0.0)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SlimeHopGoal(this, 0.24, 0.40));
        // 幼崽不反击、不主动攻击
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult mutation = SlimeMutation.feed(this, player, hand);
        if (mutation != InteractionResult.PASS) return mutation;
        return super.mobInteract(player, hand);
    }

    @Override
    public net.minecraft.world.entity.AgeableMob getBreedOffspring(
            net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.AgeableMob otherParent) {
        return null; // 幼崽不可繁殖
    }

    @Override
    public boolean canFallInLove() {
        return false; // 幼崽不参与繁殖
    }

    @Override
    protected boolean defaultTamed() {
        return true;
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return ModLoot.FOREST_SLIME_BABY;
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
    protected RawAnimation landAnimation() {
        return LAND;
    }

    @Override
    protected RawAnimation sleepAnimation() {
        return SLEEP;
    }
}
