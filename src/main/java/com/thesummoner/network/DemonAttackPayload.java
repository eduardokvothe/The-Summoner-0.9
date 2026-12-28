package com.thesummoner.network;

import com.thesummoner.TheSummonerMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record DemonAttackPayload(String bondId, int attackIndex) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<DemonAttackPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "demon_attack"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DemonAttackPayload> CODEC = StreamCodec.of(
            (buf, val) -> {
                buf.writeUtf(val.bondId());
                buf.writeVarInt(val.attackIndex());
            },
            buf -> new DemonAttackPayload(buf.readUtf(), buf.readVarInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
