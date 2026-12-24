package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

final class SlimeMutation {
    private SlimeMutation() {}

    static InteractionResult feed(Mob baby, Player player, InteractionHand hand) {
        if (!baby.isAlive()) return InteractionResult.PASS;
        var stack = player.getItemInHand(hand);
        EntityType<? extends Mob> type;
        int color;
        if (stack.is(ModItems.GEL.get())) { type = ModEntities.FOREST_SLIME_BABY.get(); color = 0x71AC43; }
        else if (stack.is(ModItems.ICE_CRYSTAL_GEL.get())) { type = ModEntities.SNOW_SLIME_BABY.get(); color = 0x93DFFF; }
        else if (stack.is(ModItems.WEATHERED_GEL.get())) { type = ModEntities.DESERT_SLIME_BABY.get(); color = 0xD8AE60; }
        else if (stack.is(ModItems.TOXIC_GEL.get())) { type = ModEntities.SWAMP_SLIME_BABY.get(); color = 0x8CA933; }
        else if (stack.is(ModItems.HYDROGEL.get())) { type = ModEntities.PUFFER_SLIME_BABY.get(); color = 0x437DF0; }
        else if (stack.is(ModItems.EVIL_SLUDGE.get())) { type = ModEntities.SMALL_SHOGGOTH.get(); color = 0x493653; }
        else return InteractionResult.PASS;

        if (baby.level() instanceof ServerLevel level) {
            long now = level.getGameTime();
            if (now < baby.getPersistentData().getLong("SlimeMutationReadyAt")) return InteractionResult.FAIL;
            if (baby.getRandom().nextFloat() < 0.1F) {
                type = ModEntities.SMALL_SHOGGOTH.get();
                color = 0x493653;
            }
            if (baby.getType() != type) {
                Mob result = type.create(level);
                if (result == null) return InteractionResult.FAIL;
                result.moveTo(baby.getX(), baby.getY(), baby.getZ(), baby.getYRot(), baby.getXRot());
                result.setCustomName(baby.getCustomName());
                result.setCustomNameVisible(baby.isCustomNameVisible());
                result.setHealth(Math.min(baby.getHealth(), result.getMaxHealth()));
                if (result instanceof ForestSlimeBaseEntity slime && baby instanceof ForestSlimeBaseEntity original) {
                    slime.setTamed(original.isTamed());
                }
                result.getPersistentData().putLong("SlimeMutationReadyAt", now + 200);
                if (!level.addFreshEntity(result)) return InteractionResult.FAIL;
                baby.discard();
                level.sendParticles(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0xFF000000 | color),
                        result.getX(), result.getY() + result.getBbHeight() * 0.5, result.getZ(),
                        24, 0.28, 0.22, 0.28, 0.05);
            } else {
                baby.getPersistentData().putLong("SlimeMutationReadyAt", now + 200);
            }
            stack.consume(1, player);
        }
        return InteractionResult.sidedSuccess(baby.level().isClientSide);
    }
}
