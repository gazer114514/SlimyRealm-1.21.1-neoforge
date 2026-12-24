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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * 沼泽史莱姆幼崽：血量14 / 伤害0 / 防御0，不可直接驯服，不掉落任何物品。
 * 食性与行为和沼泽史莱姆成体一致（待机/跳跃/落地/睡觉）。
 * 特殊转化：
 * - 用风化凝胶右键 → 沙漠史莱姆幼崽（保留驯服状态）
 * - 用凝胶右键 → 森林史莱姆幼崽（保留驯服状态）
 */
public class SwampSlimeBabyEntity extends ForestSlimeBaseEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.swamp_slime_baby.idle");
    private static final RawAnimation JUMP = RawAnimation.begin().thenPlayAndHold("animation.swamp_slime_baby.jump");
    private static final RawAnimation LAND = RawAnimation.begin().thenPlay("animation.swamp_slime_baby.land");
    private static final RawAnimation SLEEP = RawAnimation.begin().thenLoop("animation.swamp_slime_baby.sleep");

    /** 食性与成体一致：苹果、胡萝卜、马铃薯、西瓜、饼干、甘蔗、蘑菇、腐肉。 */
    private static final Ingredient SWAMP_BREEDING_FOOD = Ingredient.of(
            Items.APPLE, Items.CARROT, Items.POTATO, Items.MELON, Items.MELON_SLICE,
            Items.COOKIE, Items.SUGAR_CANE,
            Items.RED_MUSHROOM, Items.BROWN_MUSHROOM, Items.ROTTEN_FLESH);

    public SwampSlimeBabyEntity(EntityType<? extends SwampSlimeBabyEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0)
                .add(Attributes.ARMOR, 0.0)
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
        return mutation != InteractionResult.PASS ? mutation : super.mobInteract(player, hand);
    }

    @Override
    protected boolean defaultTamed() {
        return true; // 繁殖出的幼崽默认被驯服
    }

    @Override
    public AgeableMob getBreedOffspring(net.minecraft.server.level.ServerLevel level, AgeableMob otherParent) {
        return null; // 幼崽不可繁殖
    }

    @Override
    public boolean canFallInLove() {
        return false;
    }

    @Override
    protected Ingredient breedingFood() {
        return SWAMP_BREEDING_FOOD;
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return ModLoot.SWAMP_SLIME_BABY;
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
    protected boolean waitForRenderedLanding() {
        return true;
    }

    @Override
    protected int animationTransitionTicks() {
        return 0;
    }

    @Override
    protected int landAnimationTicks() {
        return 12; // animation.swamp_slime_baby.land 长 0.58 秒 ≈ 12 tick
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
