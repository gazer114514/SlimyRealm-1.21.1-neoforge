package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.level.BlockEvent;

/** 手雷、雷管、药水形状的冰块和隧道炸弹的飞行实体。 */
public class ExplosiveProjectileEntity extends ThrowableItemProjectile {
    private static final double ICE_RADIUS = 3.0;
    private static final double TUNNEL_LENGTH = 8.0;
    private static final double TUNNEL_RADIUS = 1.45;

    public ExplosiveProjectileEntity(EntityType<? extends ExplosiveProjectileEntity> type, Level level) {
        super(type, level);
    }

    public ExplosiveProjectileEntity(EntityType<? extends ExplosiveProjectileEntity> type, double x, double y, double z, Level level) {
        super(type, x, y, z, level);
    }

    @Override
    protected Item getDefaultItem() {
        if (getType() == ModEntities.WATER_MINE.get()) return ModItems.WATER_MINE.get();
        if (getType() == ModEntities.ICE_POTION_BOMB.get()) return ModItems.ICE_POTION_BOMB.get();
        if (getType() == ModEntities.TUNNEL_BOMB.get()) return ModItems.TUNNEL_BOMB.get();
        if (getType() == ModEntities.DETONATOR.get()) return ModItems.DETONATOR.get();
        return ModItems.HAND_GRENADE.get();
    }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel level && getType() == ModEntities.ICE_POTION_BOMB.get()) {
            Vec3 start = position();
            BlockHitResult fluidHit = level.clip(new ClipContext(start, start.add(getDeltaMovement()),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
            if (fluidHit.getType() == HitResult.Type.BLOCK && !level.getFluidState(fluidHit.getBlockPos()).isEmpty()) {
                HitResult solidHit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
                if ((solidHit.getType() == HitResult.Type.MISS
                        || start.distanceToSqr(fluidHit.getLocation()) < start.distanceToSqr(solidHit.getLocation()))
                        && !EventHooks.onProjectileImpact(this, fluidHit)) {
                    shatterIce(level, fluidHit.getLocation(), null);
                    discard();
                    return;
                }
            }
        }
        super.tick();
    }

    @Override
    public boolean isPushedByFluid() {
        return getType() != ModEntities.WATER_MINE.get() && super.isPushedByFluid();
    }

    @Override
    protected void applyGravity() {
        if (getType() == ModEntities.WATER_MINE.get() && isInWater()) {
            // 抵消投掷物在水中受到的额外阻力，保留与空气中一致的飞行手感。
            setDeltaMovement(getDeltaMovement().scale(0.99F / 0.8F));
        }
        super.applyGravity();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel level) || isRemoved()) return;

        Vec3 impact = result.getLocation();
        if (getType() == ModEntities.WATER_MINE.get()) {
            // 方块命中点正好位于分界面，把爆心移回弹体一侧，避免落入实心方块。
            if (result instanceof BlockHitResult blockHit) {
                impact = impact.add(Vec3.atLowerCornerOf(blockHit.getDirection().getNormal()).scale(0.01));
            }
            level.explode(this, null, WaterBlast.INSTANCE, impact, 4.0F, false, Level.ExplosionInteraction.TNT);
        } else if (getType() == ModEntities.ICE_POTION_BOMB.get()) {
            Entity directHit = result instanceof EntityHitResult hit ? hit.getEntity() : null;
            shatterIce(level, impact, directHit);
        } else if (getType() == ModEntities.TUNNEL_BOMB.get()) {
            carveTunnel(level, impact, getDeltaMovement().normalize());
        } else if (getType() == ModEntities.DETONATOR.get()) {
            level.explode(getOwner(), getX(), getY(), getZ(), 4.0F, false, Level.ExplosionInteraction.TNT);
        } else {
            level.explode(getOwner(), getX(), getY(), getZ(), 1.5F, false, Level.ExplosionInteraction.NONE);
        }
        discard();
    }

    private void shatterIce(ServerLevel level, Vec3 impact, Entity directHit) {
        BlockState ice = Blocks.PACKED_ICE.defaultBlockState();
        level.playSound(null, impact.x, impact.y, impact.z, ice.getSoundType().getBreakSound(), SoundSource.NEUTRAL, 1.0F, 1.15F);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ice),
                impact.x, impact.y, impact.z, 36, 0.55, 0.4, 0.55, 0.12);

        Entity owner = getOwner();
        var source = damageSources().thrown(this, owner);
        if (directHit != null) directHit.hurt(source, 7.0F);
        AABB area = new AABB(impact, impact).inflate(ICE_RADIUS);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                target -> target.isAlive() && target != directHit && target != owner
                        && (target instanceof Enemy || target.getType().getCategory() == MobCategory.MONSTER)
                        && (owner == null || !owner.isAlliedTo(target)))) {
            if (target.getBoundingBox().distanceToSqr(impact) <= ICE_RADIUS * ICE_RADIUS) {
                target.hurt(source, 3.0F);
            }
        }

        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(impact.subtract(ICE_RADIUS, ICE_RADIUS, ICE_RADIUS)),
                BlockPos.containing(impact.add(ICE_RADIUS, ICE_RADIUS, ICE_RADIUS)))) {
            if (Vec3.atCenterOf(pos).distanceToSqr(impact) > ICE_RADIUS * ICE_RADIUS || !isLoadedPosition(level, pos)) continue;
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof LiquidBlock)) continue;
            FluidState fluid = state.getFluidState();
            BlockState frozen = fluid.is(FluidTags.WATER) ? ice
                    : fluid.is(FluidTags.LAVA) ? Blocks.OBSIDIAN.defaultBlockState() : null;
            if (frozen != null && canChangeBlock(level, pos, state)) {
                level.setBlock(pos, frozen, Block.UPDATE_ALL);
            }
        }
    }

    private void carveTunnel(ServerLevel level, Vec3 impact, Vec3 direction) {
        level.playSound(null, impact.x, impact.y, impact.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.1F, 0.9F);
        level.sendParticles(ParticleTypes.EXPLOSION, impact.x, impact.y, impact.z, 2, 0.25, 0.25, 0.25, 0.0);
        if (direction.lengthSqr() == 0.0) return;

        // 沿命中前的飞行方向取样，再按到轴线的距离筛成直圆筒。
        Set<BlockPos> candidates = new LinkedHashSet<>();
        for (double distance = 0.25; distance <= TUNNEL_LENGTH; distance += 0.5) {
            BlockPos center = BlockPos.containing(impact.add(direction.scale(distance)));
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, -2, -2), center.offset(2, 2, 2))) {
                Vec3 offset = Vec3.atCenterOf(pos).subtract(impact);
                double along = offset.dot(direction);
                if (along >= -0.45 && along <= TUNNEL_LENGTH
                        && offset.subtract(direction.scale(along)).lengthSqr() <= TUNNEL_RADIUS * TUNNEL_RADIUS) {
                    candidates.add(pos.immutable());
                }
            }
        }
        for (BlockPos pos : candidates) {
            if (!isLoadedPosition(level, pos)) continue;
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || state.getBlock() instanceof LiquidBlock || state.getDestroySpeed(level, pos) < 0) continue;
            if (canChangeBlock(level, pos, state)) {
                level.destroyBlock(pos, true, getOwner(), 32);
            }
        }
    }

    private static boolean isLoadedPosition(ServerLevel level, BlockPos pos) {
        return !level.isOutsideBuildHeight(pos) && level.hasChunkAt(pos) && level.getWorldBorder().isWithinBounds(pos);
    }

    private boolean canChangeBlock(ServerLevel level, BlockPos pos, BlockState state) {
        if (!(getOwner() instanceof Player player)) return true;
        return level.mayInteract(player, pos)
                && !NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player)).isCanceled();
    }
}
