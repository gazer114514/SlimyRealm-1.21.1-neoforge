package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 被点燃的黏性TNT：引信、爆炸与原版 TNT 一致（80 tick、威力 4），
 * 但每一 tick 都会检查上下左右六个方向——只要贴着任意"完整物块"
 * （该方块朝向自己的这一面是完整实心面）就吸附在原位不动；
 * 六面都没有接触完整物块时才受重力下落。
 */
public class StickyPrimedTntEntity extends Entity {
    private static final EntityDataAccessor<Integer> DATA_FUSE =
            SynchedEntityData.defineId(StickyPrimedTntEntity.class, EntityDataSerializers.INT);
    private static final int DEFAULT_FUSE = 80;

    public StickyPrimedTntEntity(EntityType<? extends StickyPrimedTntEntity> type, Level level) {
        super(type, level);
        setDeltaMovement(Vec3.ZERO);
    }

    public StickyPrimedTntEntity(Level level, double x, double y, double z, LivingEntity igniter) {
        this(ModEntities.STICKY_TNT.get(), level);
        setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_FUSE, DEFAULT_FUSE);
    }

    public int getFuse() {
        return this.entityData.get(DATA_FUSE);
    }

    public void setFuse(int fuse) {
        this.entityData.set(DATA_FUSE, fuse);
    }

    /** 六面中任意一面贴着完整实心方块即视为"吸附上去"。 */
    private boolean isStuck() {
        BlockPos own = this.blockPosition();
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = own.relative(direction);
            BlockState state = this.level().getBlockState(neighbor);
            if (state.isFaceSturdy(this.level(), neighbor, direction.getOpposite())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        int fuse = this.getFuse() - 1;
        this.setFuse(fuse);
        if (fuse <= 0) {
            this.discard();
            if (!this.level().isClientSide) {
                this.explode();
            }
            return;
        }
        if (this.isStuck()) {
            // 吸附状态：钉在原位，不移动
            this.setDeltaMovement(Vec3.ZERO);
        } else {
            // 下落状态：与原版 TNT 相同的重力与弹跳手感（客户端同步做本地模拟，观感更顺）
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, motion.y - 0.04, motion.z);
            this.move(MoverType.SELF, this.getDeltaMovement());
            if (this.onGround()) {
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.7, -0.5, 0.7));
            } else {
                this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
            }
        }
        if (this.level().isClientSide) {
            this.level().addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE,
                    this.getX(), this.getY() + 0.5, this.getZ(), 0.0, 0.0, 0.0);
        }
    }

    private void explode() {
        this.level().explode(this, this.getX(), this.getY() + this.getBbHeight() / 2.0, this.getZ(),
                4.0F, Level.ExplosionInteraction.TNT);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Fuse")) {
            this.setFuse(tag.getInt("Fuse"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Fuse", this.getFuse());
    }
}
