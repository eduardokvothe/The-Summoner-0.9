package com.thesummoner.network;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.SummonerProfile;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public record SyncSummonerProfilePayload(
        int fulfilmentLevel,
        int xpPoints,
        int mana,
        int maxMana,
        List<BoundDemon> boundDemons,
        List<String> discoveredSpecies,
        boolean manaShield,
        int academyRank,
        List<String> completedMissions,
        List<String> activeMissions,
        List<String> missionProgressKeys,
        List<Integer> missionProgressValues,
        int academyArenaWins,
        int tournamentWins,
        boolean tournamentChampion
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncSummonerProfilePayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "sync_profile"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncSummonerProfilePayload> CODEC =
            StreamCodec.of(SyncSummonerProfilePayload::write, SyncSummonerProfilePayload::read);

    public static SyncSummonerProfilePayload fromProfile(SummonerProfile profile) {
        List<BoundDemon> copies = new ArrayList<>(profile.getBoundDemons().size());
        for (BoundDemon d : profile.getBoundDemons()) {
            BoundDemon copy = new BoundDemon(
                    d.getSpecies(),
                    d.getName(),
                    d.getDemonClass(),
                    d.getHealth(),
                    d.getMaxHealth(),
                    d.isInfused()
            );
            copy.setLevel(d.getLevel());
            copy.setXp(d.getXp());
            copy.setBondId(d.getBondId());
            copy.setResummonCooldown(d.getResummonCooldown());
            copy.setVessel(d.getVessel(), d.getVesselId());
            copies.add(copy);
        }
        return new SyncSummonerProfilePayload(
                profile.getFulfilmentLevel(),
                profile.getXpPoints(),
                profile.getMana(),
                profile.getMaxMana(),
                copies,
                new ArrayList<>(profile.getDiscoveredSpecies()),
                profile.isManaShield(),
                profile.getAcademyRank(),
                new ArrayList<>(profile.getCompletedMissions()),
                new ArrayList<>(profile.getActiveMissions()),
                new ArrayList<>(profile.getMissionProgress().keySet()),
                new ArrayList<>(profile.getMissionProgress().values()),
                profile.getAcademyArenaWins(),
                profile.getTournamentWins(),
                profile.isTournamentChampion()
        );
    }

    private static void write(RegistryFriendlyByteBuf buf, SyncSummonerProfilePayload payload) {
        buf.writeInt(payload.fulfilmentLevel);
        buf.writeInt(payload.xpPoints);
        buf.writeInt(payload.mana);
        buf.writeInt(payload.maxMana);

        buf.writeInt(payload.boundDemons.size());
        for (BoundDemon d : payload.boundDemons) {
            buf.writeUtf(d.getSpecies());
            buf.writeUtf(d.getName());
            buf.writeInt(d.getDemonClass());
            buf.writeInt(d.getLevel());
            buf.writeInt(d.getXp());
            buf.writeFloat(d.getHealth());
            buf.writeFloat(d.getMaxHealth());
            buf.writeBoolean(d.isInfused());
            buf.writeUtf(d.getBondId());
            buf.writeVarInt(d.getResummonCooldown());
            buf.writeVarInt(d.getVessel());
            buf.writeUtf(d.getVesselId());
        }

        buf.writeInt(payload.discoveredSpecies.size());
        for (String species : payload.discoveredSpecies) {
            buf.writeUtf(species);
        }
        buf.writeBoolean(payload.manaShield);
        buf.writeVarInt(payload.academyRank);
        buf.writeInt(payload.completedMissions.size());
        for (String id : payload.completedMissions) {
            buf.writeUtf(id);
        }
        buf.writeInt(payload.activeMissions.size());
        for (String id : payload.activeMissions) {
            buf.writeUtf(id);
        }
        buf.writeInt(payload.missionProgressKeys.size());
        for (int i = 0; i < payload.missionProgressKeys.size(); i++) {
            buf.writeUtf(payload.missionProgressKeys.get(i));
            buf.writeVarInt(payload.missionProgressValues.get(i));
        }
        buf.writeVarInt(payload.academyArenaWins);
        buf.writeVarInt(payload.tournamentWins);
        buf.writeBoolean(payload.tournamentChampion);
    }

    private static SyncSummonerProfilePayload read(RegistryFriendlyByteBuf buf) {
        int fulfilmentLevel = buf.readInt();
        int xpPoints = buf.readInt();
        int mana = buf.readInt();
        int maxMana = buf.readInt();

        int demonCount = buf.readInt();
        List<BoundDemon> demons = new ArrayList<>(demonCount);
        for (int i = 0; i < demonCount; i++) {
            String species = buf.readUtf();
            String name = buf.readUtf();
            int demonClass = buf.readInt();
            int level = buf.readInt();
            int xp = buf.readInt();
            float health = buf.readFloat();
            float maxHealth = buf.readFloat();
            boolean infused = buf.readBoolean();
            String bondId = buf.readUtf();

            BoundDemon demon = new BoundDemon(species, name, demonClass, health, maxHealth, infused);
            demon.setLevel(level);
            demon.setXp(xp);
            demon.setBondId(bondId);
            demon.setResummonCooldown(buf.readVarInt());
            int vessel = buf.readVarInt();
            demon.setVessel(vessel, buf.readUtf());
            demons.add(demon);
        }

        int count = buf.readInt();
        List<String> discovered = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            discovered.add(buf.readUtf());
        }

        boolean manaShield = buf.readBoolean();
        int academyRank = buf.readVarInt();
        int completedCount = buf.readInt();
        List<String> completed = new ArrayList<>(completedCount);
        for (int i = 0; i < completedCount; i++) {
            completed.add(buf.readUtf());
        }
        int activeCount = buf.readInt();
        List<String> active = new ArrayList<>(activeCount);
        for (int i = 0; i < activeCount; i++) {
            active.add(buf.readUtf());
        }
        int progressCount = buf.readInt();
        List<String> progressKeys = new ArrayList<>(progressCount);
        List<Integer> progressValues = new ArrayList<>(progressCount);
        for (int i = 0; i < progressCount; i++) {
            progressKeys.add(buf.readUtf());
            progressValues.add(buf.readVarInt());
        }
        int arenaWins = buf.readVarInt();
        int tournamentWins = buf.readVarInt();
        boolean tournamentChampion = buf.readBoolean();

        return new SyncSummonerProfilePayload(
                fulfilmentLevel,
                xpPoints,
                mana,
                maxMana,
                demons,
                discovered,
                manaShield,
                academyRank,
                completed,
                active,
                progressKeys,
                progressValues,
                arenaWins,
                tournamentWins,
                tournamentChampion
        );
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
