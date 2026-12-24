package cn.blockforge.generated.neoforgeworneoforgewo;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 自定义粒子类型。
 *
 * moistureproof_flame：防潮火把冒出的"偏黄绿色火光"。
 * 原版 flame 粒子贴图是橙色的（textures/particle/flame.png），模组里没法改颜色，
 * 所以复制一份原版 flame 贴图、把像素调成黄绿色，做成自己的粒子类型给火把用。
 */
public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, GeneratedMod.MOD_ID);

    /** 黄绿色火光（与原版 flame 行为完全一致，只是贴图换了色）。 */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> MOISTUREPROOF_FLAME =
            PARTICLES.register("moistureproof_flame", () -> new SimpleParticleType(true));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> COCOON_BLAST =
            PARTICLES.register("cocoon_blast", () -> new SimpleParticleType(true));

    private ModParticles() {}
}
