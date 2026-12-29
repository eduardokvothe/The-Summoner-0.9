package com.thesummoner.network;

import com.thesummoner.TheSummonerMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record VesselActionPayload(String bondId, int action) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<VesselActionPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "vessel_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, VesselActionPayload> CODEC = StreamCodec.of(
            (buf, val) -> {
                buf.writeUtf(val.bondId());
                buf.writeVarInt(val.action());
            },
            buf -> new VesselActionPayload(buf.readUtf(64), buf.readVarInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
