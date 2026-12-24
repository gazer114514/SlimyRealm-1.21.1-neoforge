package cn.blockforge.generated.neoforgeworneoforgewo.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * 黄绿色火光粒子：完全复用原版 FlameParticle 的行为（上升、缩小、加亮），
 * 只是换用模组自己的贴图（原版 flame 贴图调成黄绿色），所以只需要一个子类换个 Provider。
 */
@OnlyIn(Dist.CLIENT)
public class MoistureproofFlameParticle extends FlameParticle {
    protected MoistureproofFlameParticle(ClientLevel level, double x, double y, double z,
                                         double dx, double dy, double dz) {
        super(level, x, y, z, dx, dy, dz);
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z, double dx, double dy, double dz) {
            MoistureproofFlameParticle particle = new MoistureproofFlameParticle(level, x, y, z, dx, dy, dz);
            particle.pickSprite(this.sprite);
            return particle;
        }
    }
}
