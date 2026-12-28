package com.gourdanium.network;

import com.gourdanium.Gourdanium;
import com.gourdanium.core.ChaosGearEffect;
import com.gourdanium.core.ChaosSetEffect;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ChaosTogglePayload(int armorMask, int toolMask, int swordMask) implements CustomPacketPayload {
    public static final Type<ChaosTogglePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "chaos_toggle"));
    public static final StreamCodec<ByteBuf, ChaosTogglePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ChaosTogglePayload::armorMask,
            ByteBufCodecs.VAR_INT, ChaosTogglePayload::toolMask,
            ByteBufCodecs.VAR_INT, ChaosTogglePayload::swordMask,
            ChaosTogglePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleServer(ChaosTogglePayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer sp)) return;
            int aMask = payload.armorMask() & ChaosSetEffect.ALL_MASK;
            int tMask = payload.toolMask() & ChaosGearEffect.ToolEffect.ALL_MASK;
            int sMask = payload.swordMask() & ChaosGearEffect.SwordEffect.ALL_MASK;

            ChaosSetEffect.setMask(sp, aMask);
            ChaosGearEffect.setToolMask(sp, tMask);
            ChaosGearEffect.setSwordMask(sp, sMask);

            for (ChaosSetEffect eff : ChaosSetEffect.values()) {
                if (!ChaosSetEffect.isEnabled(aMask, eff) && eff.getEffect() != null) sp.removeEffect(eff.getEffect());
            }
            for (ChaosGearEffect.ToolEffect eff : ChaosGearEffect.ToolEffect.values()) {
                if ((tMask & eff.bit()) == 0 && eff.getHeldEffect() != null) sp.removeEffect(eff.getHeldEffect());
            }
            PacketDistributor.sendToPlayer(sp, new ChaosTogglePayload(aMask, tMask, sMask));
        });
    }

    public static void handleClient(ChaosTogglePayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() != null) {
                ChaosSetEffect.setMask(ctx.player(), payload.armorMask());
                ChaosGearEffect.setToolMask(ctx.player(), payload.toolMask());
                ChaosGearEffect.setSwordMask(ctx.player(), payload.swordMask());
            }
        });
    }
}
