package cn.blockforge.generated.neoforgeworneoforgewo.blockentity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModBlockEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class EvilCocoonBlockEntity extends BlockEntity implements GeoBlockEntity {
    private static final int HATCH_TICKS = 120;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int elapsed = -1;

    public EvilCocoonBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.EVIL_COCOON.get(), pos, state); }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    public void begin() {
        if (elapsed >= 0 || !(level instanceof ServerLevel server)) return;
        elapsed = 0;
        setChanged();
        server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public boolean isHatching() { return elapsed >= 0; }
    public float progress(float partial) { return elapsed < 0 ? 0 : Math.min(1, (elapsed + partial) / HATCH_TICKS); }

    public static float hatchScale(float progress) { return 1 + progress; }

    public static void tick(Level level, BlockPos pos, BlockState state, EvilCocoonBlockEntity cocoon) {
        if (!cocoon.isHatching()) return;
        if (cocoon.elapsed < HATCH_TICKS) cocoon.elapsed++;
        if (level instanceof ServerLevel server) {
            if (cocoon.elapsed >= HATCH_TICKS) cocoon.hatch(server, pos);
            else if (cocoon.elapsed % 20 == 0) cocoon.setChanged();
        } else if (cocoon.elapsed < HATCH_TICKS) {
            float progress = cocoon.progress(0);
            double scale = hatchScale(progress);
            double x = pos.getX() + 0.5, y = pos.getY() + 2 * progress + 0.75 * scale, z = pos.getZ() + 0.5;
            for (int i = 0; i < 5; i++) {
                double angle = cocoon.elapsed * 0.23 + i * Math.PI * 2 / 5;
                double radius = (0.7 + 0.9 * level.random.nextDouble()) * scale;
                double px = Math.cos(angle) * radius, pz = Math.sin(angle) * radius;
                double py = Math.sin(angle * 2) * radius * 0.36;
                level.addParticle(ParticleTypes.SQUID_INK, x + px, y + py, z + pz,
                        -px * 0.23 - pz * 0.08, -py * 0.23, -pz * 0.23 + px * 0.08);
            }
        }
    }

    private void hatch(ServerLevel server, BlockPos pos) {
        var boss = ModEntities.SHOGGOTH_MARROW.get().create(server);
        if (boss == null) return;
        double x = pos.getX() + 0.5, z = pos.getZ() + 0.5;
        server.removeBlock(pos, false);
        double blastY = pos.getY() + 3.5;
        server.explode(null, null, null, x, blastY, z, 1.25F, false, Level.ExplosionInteraction.NONE,
                ModParticles.COCOON_BLAST.get(), ModParticles.COCOON_BLAST.get(), SoundEvents.GENERIC_EXPLODE);
        server.sendParticles(ModParticles.COCOON_BLAST.get(), x, blastY, z, 50, 1.9, 1.1, 1.9, 0);
        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLACK_CONCRETE.defaultBlockState()),
                x, blastY, z, 104, 0.8, 0.8, 0.8, 0.85);
        for (int dy = 0; dy <= 8; dy++) {
            boss.moveTo(x, pos.getY() + dy, z, 0, 0);
            if (server.noCollision(boss)) break;
        }
        server.addFreshEntity(boss);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("HatchElapsed", elapsed);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        elapsed = tag.contains("HatchElapsed") ? Math.clamp(tag.getInt("HatchElapsed"), -1, HATCH_TICKS) : -1;
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
