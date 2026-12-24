package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.core.registries.Registries;
import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import software.bernie.geckolib.animation.RawAnimation;

public final class MudShoggothEntity extends SmallShoggothEntity {
    static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    static final RawAnimation MOVE = RawAnimation.begin().thenLoop("move");
    static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("attack");

    public MudShoggothEntity(EntityType<? extends MudShoggothEntity> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return SmallShoggothEntity.createAttributes().add(Attributes.MAX_HEALTH, 100)
                .add(Attributes.ARMOR, 10).add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.19).add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.Goal() {
            private MudShoggothEntity leader;
            private java.util.List<MudShoggothEntity> trio = java.util.List.of();
            private int regroupTicks;
            { setFlags(java.util.EnumSet.of(Flag.MOVE)); }

            @Override public boolean canUse() {
                if (tickCount % 11 != 0) return false;
                var nearby = level().getEntitiesOfClass(MudShoggothEntity.class, getBoundingBox().inflate(8),
                        mob -> mob.isAlive() && !mob.isNoAi() && distanceToSqr(mob) <= 64);
                if (nearby.size() < 3) return false;
                nearby.sort(java.util.Comparator.comparingInt(MudShoggothEntity::getId));
                trio = java.util.List.copyOf(nearby.subList(0, 3));
                if (!trio.contains(MudShoggothEntity.this)) return false;
                leader = trio.getFirst();
                return true;
            }

            @Override public boolean canContinueToUse() {
                return regroupTicks < 80 && trio.stream().allMatch(mob -> mob.isAlive() && distanceToSqr(mob) <= 100);
            }

            @Override public void start() { regroupTicks = 0; }
            @Override public void stop() { getNavigation().stop(); }

            @Override public void tick() {
                regroupTicks++;
                if (leader != MudShoggothEntity.this) {
                    if (distanceToSqr(leader) > 2.8 && regroupTicks % 5 == 1) getNavigation().moveTo(leader, 1.15);
                    return;
                }
                getNavigation().stop();
                if (!trio.stream().allMatch(mob -> mob.isAlive() && distanceToSqr(mob) <= 5.0)) return;
                var pos = blockPosition();
                var cocoon = cn.blockforge.generated.neoforgeworneoforgewo.ModBlocks.EVIL_COCOON.get().defaultBlockState();
                if (level().isEmptyBlock(pos) && level().getBlockState(pos.below()).isFaceSturdy(level(), pos.below(), net.minecraft.core.Direction.UP)
                        && level().setBlockAndUpdate(pos, cocoon)) {
                    trio.forEach(MudShoggothEntity::discard);
                }
            }
        });
    }

    @Override protected boolean mature() { return true; }
    @Override protected ResourceKey<LootTable> getDefaultLootTable() {
        return ResourceKey.create(Registries.LOOT_TABLE, GeneratedMod.loc("entities/shoggoth_mud"));
    }
}
