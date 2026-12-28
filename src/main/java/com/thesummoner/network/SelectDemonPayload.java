package com.thesummoner.network;

import com.thesummoner.TheSummonerMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SelectDemonPayload(String bondId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SelectDemonPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "select_demon"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SelectDemonPayload> CODEC =
            StreamCodec.of((buf, val) -> buf.writeUtf(val.bondId()), buf -> new SelectDemonPayload(buf.readUtf()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
