package com.thesummoner.client.gui;

import com.thesummoner.TheSummonerClient;
import com.thesummoner.client.ClientSummonerCache;
import com.thesummoner.client.DemonHud;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.demon.VesselKind;
import com.thesummoner.demon.WornVessels;
import com.thesummoner.network.VesselActionPayload;
import com.thesummoner.registry.ModItems;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Lista os recipientes do invocador e permite chamar os demônios guardados neles. */
public class VesselScreen extends Screen {

    private static final int W = 340;
    private static final int H = 232;
    private static final int ROW = 28;

    private String signature = "";

    public VesselScreen() {
        super(Component.translatable("gui.the_summoner.vessels"));
    }

    private int left() {
        return (this.width - W) / 2;
    }

    private int top() {
        return (this.height - H) / 2;
    }

    @Override
    protected void init() {
        super.init();
        Player player = this.minecraft.player;
        if (player == null) {
            return;
        }
        signature = state(player);
        int left = left();
        int y = top() + 26;
        boolean wearing = !VesselKind.wornLeather(player).isEmpty();
        for (BoundDemon demon : ClientSummonerCache.getBoundDemons()) {
            String id = demon.getBondId();
            boolean ready = VesselKind.canCall(player, demon);
            Button call = Button.builder(Component.translatable(demon.isInfused()
                            ? "gui.the_summoner.vessels.call" : "gui.the_summoner.vessels.recall"),
                    btn -> {
                        send(id, WornVessels.CALL);
                        this.onClose();
                    }).bounds(left + W - 132, y + 4, 58, 18).build();
            call.active = !demon.isInfused() || (ready && !demon.isOnResummonCooldown());
            this.addRenderableWidget(call);

            if (demon.getVessel() == VesselKind.LEATHER && ready) {
                Button tattoo = Button.builder(Component.translatable("gui.the_summoner.vessels.tattoo"),
                        btn -> send(id, WornVessels.TATTOO)).bounds(left + W - 72, y + 4, 60, 18).build();
                this.addRenderableWidget(tattoo);
            } else if (demon.getVessel() != VesselKind.TATTOO) {
                Button store = Button.builder(Component.translatable("gui.the_summoner.vessels.store"),
                        btn -> send(id, WornVessels.TO_LEATHER)).bounds(left + W - 72, y + 4, 60, 18).build();
                store.active = wearing;
                this.addRenderableWidget(store);
            }
            y += ROW;
        }
        if (canSew(player)) {
            this.addRenderableWidget(Button.builder(Component.translatable("gui.the_summoner.vessels.sew"),
                    btn -> send("", WornVessels.SEW)).bounds(left + W - 132, top() + H - 26, 120, 18).build());
        }
    }

    private static boolean canSew(Player player) {
        return WornVessels.canSewInto(player.getItemBySlot(EquipmentSlot.CHEST))
                && !WornVessels.find(player, ModItems.WORN_LEATHER).isEmpty();
    }

    private static void send(String bondId, int action) {
        ClientPlayNetworking.send(new VesselActionPayload(bondId, action));
    }

    private static String state(Player player) {
        StringBuilder sb = new StringBuilder();
        ItemStack worn = VesselKind.wornLeather(player);
        sb.append(worn.isEmpty()).append(VesselKind.idOf(worn)).append(canSew(player));
        for (BoundDemon d : ClientSummonerCache.getBoundDemons()) {
            sb.append(d.getBondId()).append(d.getVessel()).append(d.getVesselId())
                    .append(d.isInfused()).append(d.isOnResummonCooldown());
        }
        return sb.toString();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.minecraft.player != null && !signature.equals(state(this.minecraft.player))) {
            this.rebuildWidgets();
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (TheSummonerClient.VESSEL_KEY.matches(event)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int left = left();
        int top = top();
        g.fill(0, 0, this.width, this.height, 0x9908060C);
        GrimoireStyle.drawParchment(g, left, top, W, H);
        g.text(this.font, Component.translatable("gui.the_summoner.vessels"), left + 14, top + 10, 0xFF3F2A14, false);
        super.extractRenderState(g);
        Player player = this.minecraft.player;
        if (player == null) {
            return;
        }
        List<BoundDemon> demons = ClientSummonerCache.getBoundDemons();
        ItemStack worn = VesselKind.wornLeather(player);
        Component header;
        if (worn.isEmpty()) {
            header = Component.translatable("gui.the_summoner.vessels.no_leather");
        } else {
            String id = VesselKind.idOf(worn);
            long used = demons.stream().filter(d -> d.getVessel() == VesselKind.LEATHER && !id.isEmpty()
                    && id.equals(d.getVesselId())).count();
            header = Component.translatable("gui.the_summoner.vessels.leather_count", used, VesselKind.LEATHER_CAPACITY);
        }
        g.text(this.font, header, left + W - 14 - this.font.width(header), top + 10, 0xFF6B4F2A, false);

        if (demons.isEmpty()) {
            g.centeredText(this.font, Component.translatable("gui.the_summoner.grimoire.no_summons"), left + W / 2, top + 90, 0xFF3F2A14);
        }
        int y = top + 26;
        for (BoundDemon demon : demons) {
            boolean ready = VesselKind.canCall(player, demon);
            g.fill(left + 10, y, left + W - 10, y + ROW - 2, 0x55C4A46A);
            g.fill(left + 10, y, left + 13, y + ROW - 2, switch (demon.getVessel()) {
                case VesselKind.TATTOO -> 0xFF4F46E5;
                case VesselKind.LEATHER -> ready ? 0xFF92400E : 0xFF9CA3AF;
                default -> 0xFFB8A27A;
            });
            ItemStack icon = DemonHud.iconFor(demon.getSpecies());
            if (!icon.isEmpty()) {
                g.item(icon, left + 17, y + 5);
            }
            g.text(this.font, GrimoireStyle.truncate(demon.getName(), 22) + "  Nv." + demon.getLevel(), left + 38, y + 4, 0xFF3F2A14, false);
            String status = Component.translatable(VesselKind.translationKey(demon.getVessel())).getString();
            if (demon.getVessel() == VesselKind.LEATHER && !ready) {
                status += " — " + Component.translatable("gui.the_summoner.vessels.missing").getString();
            } else if (demon.isOnResummonCooldown()) {
                status += " — " + (demon.getResummonCooldown() + 19) / 20 + "s";
            } else if (!demon.isInfused()) {
                status += " — " + Component.translatable("gui.the_summoner.grimoire.state_out").getString();
            }
            g.text(this.font, GrimoireStyle.truncate(status, 30), left + 38, y + 14, 0xFF6B4F2A, false);
            y += ROW;
        }
        Component footer = Component.translatable("gui.the_summoner.vessels.help", VesselKind.TATTOO_LEVEL,
                VesselKind.tattooCost(ClientSummonerCache.getMaxMana()));
        List<String> lines = GrimoireStyle.wrapText(footer.getString(), canSew(player) ? 34 : 58);
        for (int i = 0; i < Math.min(2, lines.size()); i++) {
            g.text(this.font, lines.get(i), left + 14, top + H - 28 + i * 10, 0xFF6B4F2A, false);
        }
    }
}
