package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import software.bernie.geckolib.animation.RawAnimation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;

public class DesertSlimeBabyEntity extends ForestSlimeBaseEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.desert_slime_baby.idle");
    private static final RawAnimation JUMP = RawAnimation.begin().thenLoop("animation.desert_slime_baby.jump");
    private static final RawAnimation LAND = RawAnimation.begin().thenPlay("animation.desert_slime_baby.land");
    private static final RawAnimation SLEEP = RawAnimation.begin().thenLoop("animation.desert_slime_baby.sleep");

    public DesertSlimeBabyEntity(EntityType<? extends DesertSlimeBabyEntity> type, Level level) { super(type, level); }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ATTACK_DAMAGE, 0.0).add(Attributes.FOLLOW_RANGE, 16.0);
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SlimeHopGoal(this, 0.24, 0.40));
    }
    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult mutation = SlimeMutation.feed(this, player, hand);
        if (mutation != InteractionResult.PASS) return mutation;
        return super.mobInteract(player, hand);
    }
    @Override public AgeableMob getBreedOffspring(net.minecraft.server.level.ServerLevel level, AgeableMob otherParent) { return null; }
    @Override public boolean canFallInLove() { return false; }
    @Override protected boolean defaultTamed() { return true; }
    @Override protected ResourceKey<LootTable> getDefaultLootTable() { return ModLoot.DESERT_SLIME_BABY; }
    @Override protected RawAnimation idleAnimation() { return IDLE; }
    @Override protected RawAnimation jumpAnimation() { return JUMP; }
    @Override protected RawAnimation landAnimation() { return LAND; }
    @Override protected RawAnimation sleepAnimation() { return SLEEP; }
}
