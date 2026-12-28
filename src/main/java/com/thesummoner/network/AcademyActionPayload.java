package com.thesummoner.network;

import com.thesummoner.TheSummonerMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record AcademyActionPayload(String professor, String action, String missionId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<AcademyActionPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "academy_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AcademyActionPayload> CODEC = StreamCodec.of(
            (buf, val) -> {
                buf.writeUtf(val.professor());
                buf.writeUtf(val.action());
                buf.writeUtf(val.missionId());
            },
            buf -> new AcademyActionPayload(buf.readUtf(), buf.readUtf(), buf.readUtf())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
