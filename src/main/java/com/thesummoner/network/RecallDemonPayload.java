package com.thesummoner.network;

import com.thesummoner.TheSummonerMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RecallDemonPayload(String bondId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RecallDemonPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "recall_demon"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RecallDemonPayload> CODEC =
            StreamCodec.of((buf, val) -> buf.writeUtf(val.bondId()), buf -> new RecallDemonPayload(buf.readUtf()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
