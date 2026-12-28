package com.thesummoner.network;

import com.thesummoner.TheSummonerMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record DemonTargetPayload(String bondId, int entityId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<DemonTargetPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "demon_target"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DemonTargetPayload> CODEC = StreamCodec.of(
            (buf, val) -> {
                buf.writeUtf(val.bondId());
                buf.writeVarInt(val.entityId());
            },
            buf -> new DemonTargetPayload(buf.readUtf(), buf.readVarInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
