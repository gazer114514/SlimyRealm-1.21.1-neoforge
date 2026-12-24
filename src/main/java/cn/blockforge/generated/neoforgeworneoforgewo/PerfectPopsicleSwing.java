package cn.blockforge.generated.neoforgeworneoforgewo;

import cn.blockforge.generated.neoforgeworneoforgewo.items.PopsicleItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record PerfectPopsicleSwing(float pitch, float yaw) implements CustomPacketPayload {
    public static final Type<PerfectPopsicleSwing> TYPE = new Type<>(GeneratedMod.loc("perfect_popsicle_swing"));
    private static final StreamCodec<RegistryFriendlyByteBuf, PerfectPopsicleSwing> CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, PerfectPopsicleSwing::pitch,
            ByteBufCodecs.FLOAT, PerfectPopsicleSwing::yaw, PerfectPopsicleSwing::new);

    @Override public Type<PerfectPopsicleSwing> type() { return TYPE; }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, CODEC, (swing, context) -> {
            var player = context.player();
            if (!player.isAlive() || player.isSpectator() || !Float.isFinite(swing.yaw())
                    || !Float.isFinite(swing.pitch()) || Math.abs(swing.pitch()) > 90
                    || !player.getMainHandItem().is(ModItems.PERFECT_POPSICLE.get())) return;
            var item = (PopsicleItem) player.getMainHandItem().getItem();
            item.tryLaunchTornadoes(player, swing.pitch(), swing.yaw());
            player.resetAttackStrengthTicker();
        });
    }
}
