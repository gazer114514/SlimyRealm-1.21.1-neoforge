package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import software.bernie.geckolib.animation.RawAnimation;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * 繁花史莱姆：繁花森林中的中立跳跃史莱姆。
 * 血量16 / 防御2 / 伤害按难度 1/2/3；夜晚睡觉，受击后 30 秒内不再受伤才会重新入睡。
 * 用剪刀右键会转化为森林史莱姆并掉落一朵随机花；驯服状态可装入史莱姆桶。
 * 可被苹果、胡萝卜、马铃薯、西瓜、饼干、蜜脾和蜂蜜瓶繁殖，后代是默认驯服的森林史莱姆幼崽。
 */
public class BlossomSlimeEntity extends ForestSlimeBaseEntity {
    private static final RawAnimation IDLE =
            RawAnimation.begin().thenLoop("animation.forest_slime_reset_idle");
    private static final RawAnimation JUMP =
            RawAnimation.begin().thenPlayAndHold("animation.forest_slime_reset_jump");
    private static final RawAnimation LAND =
            RawAnimation.begin().thenPlay("animation.forest_slime_reset_land");
    private static final RawAnimation SLEEP =
            RawAnimation.begin().thenLoop("animation.forest_slime_reset_sleep");

    /** 繁花史莱姆比森林史莱姆更爱吃甜食，额外接受蜜脾与蜂蜜瓶。 */
    private static final Ingredient BLOSSOM_BREEDING_FOOD = Ingredient.of(
            Items.APPLE, Items.CARROT, Items.POTATO, Items.MELON, Items.MELON_SLICE,
            Items.COOKIE, Items.HONEYCOMB, Items.HONEY_BOTTLE);

    private static final net.minecraft.world.item.Item[] RANDOM_FLOWERS = {
            Items.DANDELION, Items.POPPY, Items.ALLIUM, Items.AZURE_BLUET,
            Items.RED_TULIP, Items.ORANGE_TULIP, Items.WHITE_TULIP, Items.PINK_TULIP,
            Items.OXEYE_DAISY, Items.CORNFLOWER, Items.LILY_OF_THE_VALLEY, Items.TORCHFLOWER
    };

    public BlossomSlimeEntity(EntityType<? extends BlossomSlimeEntity> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            double damage = switch (level.getDifficulty()) {
                case HARD -> 3.0;
                case NORMAL -> 2.0;
                default -> 1.0;
            };
            AttributeInstance attack = getAttribute(Attributes.ATTACK_DAMAGE);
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
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new BreedGoal(this, 1.0, BlossomSlimeEntity.class));
        goalSelector.addGoal(2, new SlimeHopGoal(this, 0.30, 0.45));
        targetSelector.addGoal(2, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return !BlossomSlimeEntity.this.isTamed() && super.canUse();
            }
        });
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.SHEARS)) {
            if (!level().isClientSide) {
                ForestSlimeEntity forest = ModEntities.FOREST_SLIME.get().create(level());
                if (forest != null) {
                    forest.moveTo(getX(), getY(), getZ(), getYRot(), getXRot());
                    forest.setTamed(isTamed());
                    level().addFreshEntity(forest);
                    spawnAtLocation(new ItemStack(RANDOM_FLOWERS[getRandom().nextInt(RANDOM_FLOWERS.length)]));
                    level().playSound(null, getX(), getY(), getZ(),
                            SoundEvents.SHEEP_SHEAR, SoundSource.NEUTRAL, 1.0F,
                            1.0F / (getRandom().nextFloat() * 0.4F + 0.8F));
                    discard();
                    if (!player.getAbilities().instabuild) {
                        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND
                                ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                        stack.hurtAndBreak(1, player, slot);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected Ingredient breedingFood() {
        return BLOSSOM_BREEDING_FOOD;
    }

    @Override
    protected boolean defaultTamed() {
        return false;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        ForestSlimeBabyEntity baby = ModEntities.FOREST_SLIME_BABY.get().create(level);
        if (baby != null) {
            baby.setTamed(true);
        }
        return baby;
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return ModLoot.BLOSSOM_SLIME;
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

    @Override
    protected int jumpAnticipationTicks() {
        return 1;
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
        return 9;
    }
}
