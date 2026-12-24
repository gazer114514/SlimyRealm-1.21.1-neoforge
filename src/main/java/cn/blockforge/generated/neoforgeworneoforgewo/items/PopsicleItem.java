package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.ModEffects;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.IceTornadoEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

public final class PopsicleItem extends SwordItem implements GeoItem {
    public enum Flavor {
        PLAIN("popsicle", 5, 0.8, 2), FRUIT("fruit_popsicle", 6, 0.8, 2),
        MILK("milk_popsicle", 6, 0.8, 1), CHOCOLATE("chocolate_popsicle", 6, 0.8, 2),
        PERFECT("perfect_popsicle", 8, 1, 2);

        public final String id;
        final int damage;
        final double speed;
        public final int knockback;

        Flavor(String id, int damage, double speed, int knockback) {
            this.id = id;
            this.damage = damage;
            this.speed = speed;
            this.knockback = knockback;
        }
    }

    private record PopsicleTier(boolean perfect) implements net.minecraft.world.item.Tier {
        @Override public int getUses() { return perfect ? 2048 : 1024; }
        @Override public float getSpeed() { return Tiers.STONE.getSpeed(); }
        @Override public float getAttackDamageBonus() { return Tiers.STONE.getAttackDamageBonus(); }
        @Override public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() { return Tiers.STONE.getIncorrectBlocksForDrops(); }
        @Override public int getEnchantmentValue() { return Tiers.STONE.getEnchantmentValue(); }
        @Override public net.minecraft.world.item.crafting.Ingredient getRepairIngredient() {
            return net.minecraft.world.item.crafting.Ingredient.of(perfect ? ModItems.AURORA_GEL.get() : ModItems.ICE_CRYSTAL_GEL.get());
        }
    }

    private final Flavor flavor;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public PopsicleItem(Properties props, Flavor flavor) {
        super(new PopsicleTier(flavor == Flavor.PERFECT), props
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, flavor.damage - 1,
                                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, flavor.speed - 4,
                                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(GeneratedMod.loc("popsicle_reach"), 1,
                                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build()));
        this.flavor = flavor;
    }

    public Flavor flavor() { return flavor; }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack material) {
        return material.is(flavor == Flavor.PERFECT ? ModItems.AURORA_GEL.get() : ModItems.ICE_CRYSTAL_GEL.get());
    }

    private int cooldownTicks() {
        return flavor == Flavor.PERFECT ? 30 * 20 : 3 * 20;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            player.clearFire();
            for (MobEffectInstance effect : lickEffects()) player.addEffect(effect);
            if (flavor == Flavor.MILK) shortenHarmfulEffects(player);
            player.getCooldowns().addCooldown(this, cooldownTicks());
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private List<MobEffectInstance> lickEffects() {
        var fireResistance = lickEffect(MobEffects.FIRE_RESISTANCE, 0);
        return switch (flavor) {
            case FRUIT -> List.of(fireResistance, lickEffect(MobEffects.MOVEMENT_SPEED, 0));
            case CHOCOLATE -> List.of(fireResistance, lickEffect(MobEffects.DIG_SPEED, 0));
            case PERFECT -> List.of(fireResistance, lickEffect(MobEffects.DAMAGE_RESISTANCE, 0),
                    lickEffect(ModEffects.AURORA_VEIL, 0), lickEffect(MobEffects.ABSORPTION, 1));
            default -> List.of(fireResistance);
        };
    }

    private static MobEffectInstance lickEffect(Holder<MobEffect> effect, int amplifier) {
        return new MobEffectInstance(effect, 6000, amplifier);
    }

    private static void shortenHarmfulEffects(Player player) {
        for (MobEffectInstance effect : List.copyOf(player.getActiveEffects())) {
            if (effect.isInfiniteDuration() || effect.getEffect().value().getCategory() != MobEffectCategory.HARMFUL) continue;
            if (effect.getDuration() <= 200) player.removeEffect(effect.getEffect());
            else player.forceAddEffect(new MobEffectInstance(effect.getEffect(), effect.getDuration() - 200,
                    effect.getAmplifier(), effect.isAmbient(), effect.isVisible(), effect.showIcon()), player);
        }
    }

    public static boolean hasTornadoCharge(Player attacker) {
        return attacker.getAttackStrengthScale(0.0F) > 0.80F;
    }

    public void tryLaunchTornadoes(Player attacker, float pitch, float yaw) {
        if (flavor != Flavor.PERFECT || attacker.level().isClientSide || !hasTornadoCharge(attacker)) return;
        Vec3 forward = Vec3.directionFromRotation(pitch, yaw);
        Vec3 side = Vec3.directionFromRotation(0, yaw + 90);
        Vec3 origin = attacker.getEyePosition().add(forward.scale(.25));
        for (int lane = -1; lane <= 1; lane++) {
            IceTornadoEntity tornado = new IceTornadoEntity(attacker.level(), attacker);
            Vec3 start = origin.add(side.scale(lane * .45));
            double angle = Math.toRadians(lane * 12.0);
            Vec3 direction = forward.scale(Math.cos(angle)).add(side.scale(Math.sin(angle)));
            tornado.setPos(start.x, start.y, start.z);
            tornado.shoot(direction.x, direction.y, direction.z, 1.05F, 0);
            attacker.level().addFreshEntity(tornado);
        }
    }

    @Override public boolean isFoil(ItemStack stack) {
        return flavor == Flavor.PERFECT || super.isFoil(stack);
    }

    @Override public Component getName(ItemStack stack) {
        return flavor == Flavor.PERFECT ? super.getName(stack).copy().withStyle(ChatFormatting.LIGHT_PURPLE) : super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        if (flavor == Flavor.MILK) {
            lines.add(Component.translatable("tooltip." + GeneratedMod.MOD_ID + ".milk_popsicle").withStyle(ChatFormatting.GRAY));
        }
        lines.add(Component.translatable("tooltip." + GeneratedMod.MOD_ID + ".popsicle.after_lick"));
        for (MobEffectInstance effect : lickEffects()) lines.add(GelItem.effectLine(effect));
    }

    public ResourceLocation texture() { return GeneratedMod.loc("textures/item/model/" + flavor.id + ".png"); }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) { }
}
