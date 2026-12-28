package com.thesummoner.network;

import com.thesummoner.TheSummonerMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ToggleTargetingPayload(boolean targeting) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ToggleTargetingPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "toggle_targeting"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleTargetingPayload> CODEC = StreamCodec.of(
            (buf, val) -> buf.writeBoolean(val.targeting()),
            buf -> new ToggleTargetingPayload(buf.readBoolean())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
