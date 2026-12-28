package com.thesummoner.network;

import com.thesummoner.TheSummonerMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record OpenAcademyPayload(String professor) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OpenAcademyPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "open_academy"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenAcademyPayload> CODEC = StreamCodec.of(
            (buf, val) -> buf.writeUtf(val.professor()),
            buf -> new OpenAcademyPayload(buf.readUtf())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
