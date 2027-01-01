package com.perafone.calls;

import dev.cinebloco.client.peraos.App;
import dev.cinebloco.client.peraos.PeraOS;
import dev.cinebloco.client.peraos.Tela;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@net.neoforged.fml.common.EventBusSubscriber(modid = PerafoneCalls.MOD_ID, bus = net.neoforged.fml.common.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class PerafoneNativeApps {
    private PerafoneNativeApps() { }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            register(Tela.Modelo.CELULAR);
            register(Tela.Modelo.TABLET);
            PeraAiConfigRegistration.register();
        });
    }

    private static void register(Tela.Modelo modelo) {
        PeraOS os = PeraOS.de(modelo);
        add(os, PerafoneNativeApp.Feature.CONTACTS);
        add(os, PerafoneNativeApp.Feature.MESSAGES);
        add(os, PerafoneNativeApp.Feature.VOICE);
        add(os, PerafoneNativeApp.Feature.VIDEO);
        if (os.app("perafone_gps") == null) os.registrar(new PerafoneGpsApp());
        if (os.app("perafone_notes") == null) os.registrar(new PerafoneNotesApp());
        if (os.app("perafone_calculator") == null) os.registrar(new PerafoneCalculatorApp());
        if (os.app("perafone_clips") == null) os.registrar(new PerafoneClipsApp());
        if (os.app("perafone_weather") == null) os.registrar(new PerafoneWeatherApp());
        if (os.app("perafone_browser") == null) os.registrar(new PerafoneBrowserApp());
        if (os.app("perafone_bank") == null) os.registrar(new PerafoneBankApp());
        if (os.app("perafone_specs") == null) os.registrar(new PerafoneSpecsApp());
        if (os.app("perafone_arcade") == null) os.registrar(new PerafoneArcadeApp());
        if (modelo == Tela.Modelo.CELULAR && os.app("perafone_mail") == null) os.registrar(new PerafoneMailApp());
        if (modelo == Tela.Modelo.CELULAR && os.app("perafone_security") == null) os.registrar(new PerafoneSecurityApp());
        if (modelo == Tela.Modelo.CELULAR && os.app("perafone_ai") == null) os.registrar(new PerafoneAiApp());
        if (modelo == Tela.Modelo.CELULAR && os.app("perafone_store") == null) os.registrar(new PeraStoreApp());
        MinecraftStreamApp.register(os,modelo);
        PeraOsUpdateApp.register(os,modelo);
        if(modelo==Tela.Modelo.CELULAR && os.app("perafone_ecosystem")==null)os.registrar(new PeraEcosystemApp());
    }

    public static int extraIconIndex(String id) {
        return switch (id) {
            case "perafone_contacts" -> 0;
            case "perafone_messages" -> 1;
            case "perafone_voice" -> 2;
            case "perafone_video" -> 3;
            case "perafone_gps" -> 4;
            case "perafone_notes" -> 5;
            case "perafone_calculator" -> 6;
            case "perafone_clips" -> 7;
            case "perafone_weather" -> 8;
            case "perafone_browser" -> 9;
            case "perafone_bank" -> 10;
            case "perafone_specs" -> 11;
            case "perafone_arcade" -> 12;
            case "perafone_mail" -> 13;
            case "perafone_security" -> 14;
            case "perafone_ai" -> 15;
            case "perafone_store" -> 16;
            case "perafone_ecosystem" -> 19;
            default -> PeraOsUpdateApp.extraIconIndex(id);
        };
    }
    private static void add(PeraOS os, PerafoneNativeApp.Feature feature) {
        String id = "perafone_" + feature.id;
        if (os.app(id) == null) os.registrar(new PerafoneNativeApp(feature));
    }
}

final class PerafoneNativeApp extends App {
    enum Feature {
        CONTACTS("contacts", "Contacts"),
        MESSAGES("messages", "Messages"),
        VOICE("voice", "Voice Calls"),
        VIDEO("video", "Video Calls");

        final String id;
        final String title;
        Feature(String id, String title) {
            this.id = id;
            this.title = title;
        }
    }

    private static final int WHITE = 0xFFFFFFFF;
    private static final int MUTED = 0xFF9EB0C2;
    private static final int BLUE = 0xFF347DB5;
    private static final int GREEN = 0xFF32965F;
    private static final int RED = 0xFFB84C4C;

    private final Feature feature;
    private String draft = "";
    private boolean chatOpen;
    private int viewX;
    private int viewY;
    private int viewW;
    private int viewH;

    PerafoneNativeApp(Feature feature) {
        this.feature = feature;
    }

    @Override public String id() { return "perafone_" + feature.id; }
    @Override public String nome() { return feature.title; }
    @Override public ResourceLocation icone() {
        return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID, "textures/app/icons/" + feature.id + ".png");
    }
    @Override public int fundo() { return 0xFF111A24; }
    @Override public boolean barraEscura() { return true; }

    @Override public void abriu() { PerafoneCalls.sendAction(6, null, ""); }
    @Override public void fechou() { PerafoneCalls.sendAction(7, null, ""); }

    @Override
    public void desenhar(Tela tela, int x, int y, int w, int h, int mouseX, int mouseY, float partialTick) {
        viewX = x;
        viewY = y;
        viewW = w;
        viewH = h;
        int pad = Math.max(4, w / 22);
        tela.texto(feature.title, x + pad, y + 8, WHITE, 1.0F);
        String battery = "Battery " + PhoneClientState.batteryPercent + "%" +
                (PhoneClientState.batteryCharging ? "  Charging" : "");
        tela.texto(battery, x + pad, y + 20, PhoneClientState.batteryPercent <= 15 ? 0xFFFF8585 : MUTED, 0.85F);
        tela.ret(x + pad, y + 31, Math.max(1, w - pad * 2), 1, 0xFF344657);

        switch (feature) {
            case CONTACTS -> drawContacts(tela, x, y, w, h, pad);
            case MESSAGES -> drawMessages(tela, x, y, w, h, pad);
            case VOICE, VIDEO -> drawCalls(tela, x, y, w, h, pad, feature == Feature.VIDEO);
        }
    }

    private void drawContacts(Tela t, int x, int y, int w, int h, int pad) {
        List<PlayerInfo> online = contacts();
        int top = y + 39;
        int rowH = 19;
        int max = Math.max(0, Math.min(online.size(), (h - 91) / rowH));
        t.texto("ONLINE PLAYERS", x + pad, top, MUTED, 0.8F);
        for (int i = 0; i < max; i++) {
            PlayerInfo player = online.get(i);
            int rowY = top + 12 + i * rowH;
            boolean selected = player.getProfile().getId().equals(PhoneClientState.selected);
            t.arred(x + pad, rowY, w - pad * 2, rowH - 2, 4, selected ? 0xFF34516D : 0xFF1B2937);
            t.texto(shortName(player.getProfile().getName(), Math.max(5, (w - 30) / 6)),
                    x + pad + 5, rowY + 5, WHITE, 0.9F);
            t.texto("›", x + w - pad - 12, rowY + 3, 0xFF9FC8FF, 1.1F);
        }
        if (online.isEmpty()) t.texto("No other players online", x + pad, top + 18, MUTED, 0.9F);
        PlayerInfo selected = find(PhoneClientState.selected);
        int buttonY = y + h - 42;
        if (selected != null) {
            int buttonW = Math.max(25, (w - pad * 2 - 8) / 3);
            button(t, x + pad, buttonY, buttonW, 27, "Message", BLUE);
            button(t, x + pad + buttonW + 4, buttonY, buttonW, 27, "Voice", GREEN);
            button(t, x + pad + (buttonW + 4) * 2, buttonY, buttonW, 27, "Video", 0xFF8058B9);
            t.texto(shortName(selected.getProfile().getName(), Math.max(6, (w - pad * 2) / 6)),
                    x + pad, buttonY - 13, 0xFF9FC8FF, 0.8F);
        } else {
            t.texto("Tap a player to select", x + pad, y + h - 24, MUTED, 0.8F);
        }
    }

    private void drawMessages(Tela t, int x, int y, int w, int h, int pad) {
        if (!chatOpen || PhoneClientState.selected == null) {
            List<PlayerInfo> online = contacts();
            int top = y + 39;
            int rowH = 20;
            int max = Math.max(0, Math.min(online.size(), (h - 75) / rowH));
            t.texto("CHATS  ·  ONLINE", x + pad, top, MUTED, 0.8F);
            for (int i = 0; i < max; i++) {
                PlayerInfo player = online.get(i);
                int rowY = top + 12 + i * rowH;
                t.arred(x + pad, rowY, w - pad * 2, rowH - 2, 4, 0xFF1B2937);
                t.texto(shortName(player.getProfile().getName(), Math.max(5, (w - 28) / 6)),
                        x + pad + 5, rowY + 5, WHITE, 0.9F);
                List<PhoneClientState.Message> messages = PhoneClientState.messages(player.getProfile().getId());
                if (!messages.isEmpty()) t.texto("•", x + w - pad - 12, rowY + 4, 0xFF75C5FF, 0.9F);
            }
            if (online.isEmpty()) t.texto("No contacts online", x + pad, top + 18, MUTED, 0.9F);
            return;
        }

        PlayerInfo peer = find(PhoneClientState.selected);
        String peerName = peer == null ? "Chat" : peer.getProfile().getName();
        t.texto("‹  " + shortName(peerName, Math.max(6, (w - pad * 2) / 6)), x + pad, y + 39, 0xFF9FC8FF, 0.9F);
        List<PhoneClientState.Message> messages = PhoneClientState.messages(PhoneClientState.selected);
        int lineY = y + 55;
        int maxLines = Math.max(0, Math.min(8, (h - 106) / 14));
        int first = Math.max(0, messages.size() - maxLines);
        for (int i = first; i < messages.size(); i++) {
            PhoneClientState.Message message = messages.get(i);
            String line = (message.outgoing() ? "You: " : message.name() + ": ") + message.text();
            t.texto(shortName(line, Math.max(8, (w - pad * 2) / 5)), x + pad, lineY, WHITE, 0.8F);
            lineY += 14;
        }
        int inputY = y + h - 48;
        t.arred(x + pad, inputY, Math.max(1, w - pad * 2 - 38), 25, 4, 0xFF1B2937);
        String shownDraft = draft.isEmpty() ? "Type, then press Enter" : draft;
        t.texto(shortName(shownDraft, Math.max(8, (w - pad * 2 - 43) / 5)), x + pad + 5, inputY + 8, MUTED, 0.8F);
        button(t, x + w - pad - 34, inputY, 34, 25, "Send", BLUE);
    }

    private void drawCalls(Tela t, int x, int y, int w, int h, int pad, boolean video) {
        List<PlayerInfo> online = contacts();
        int top = y + 39;
        int rowH = 18;
        int buttonY = y + h - 32;
        int max = Math.max(0, Math.min(online.size(), Math.max(0, (buttonY - top - 76) / rowH)));
        t.texto("ONLINE PLAYERS", x + pad, top, MUTED, 0.8F);
        for (int i = 0; i < max; i++) {
            PlayerInfo player = online.get(i);
            int rowY = top + 12 + i * rowH;
            boolean selected = player.getProfile().getId().equals(PhoneClientState.selected);
            t.arred(x + pad, rowY, w - pad * 2, rowH - 2, 4, selected ? 0xFF34516D : 0xFF1B2937);
            t.texto(shortName(player.getProfile().getName(), Math.max(5, (w - 30) / 6)),
                    x + pad + 5, rowY + 4, WHITE, 0.85F);
        }
        if (online.isEmpty() && PhoneClientState.incomingPartner == null)
            t.texto("No other players online", x + pad, top + 16, MUTED, 0.8F);

        UUID peerId = PhoneClientState.incomingPartner != null ? PhoneClientState.incomingPartner :
                PhoneClientState.callPartner != null ? PhoneClientState.callPartner : PhoneClientState.selected;
        PlayerInfo peer = find(peerId);
        int panelY = top + 14 + max * rowH + 4;
        if (video) {
            int size = Math.max(24, Math.min(48, w / 3));
            int avatarX = x + (w - size) / 2;
            if (peer != null) drawAvatar(t.g(), peer, avatarX, panelY, size);
            else t.arred(avatarX, panelY, size, size, 5, 0xFF1B2937);
            String name = peer == null ? "Select a contact" : peer.getProfile().getName();
            t.meio(shortName(name, Math.max(7, (w - pad * 2) / 6)), panelY + size + 3, WHITE, 0.8F, false);
            t.meio("Minecraft skin only · no webcam", panelY + size + 14, 0xFF9FC8FF, 0.7F, false);
        } else {
            String name = peer == null ? "Select a contact" : peer.getProfile().getName();
            t.meio(shortName(name, Math.max(7, (w - pad * 2) / 6)), panelY + 8, WHITE, 0.9F, false);
            t.meio("Voice via Simple Voice Chat", panelY + 21, 0xFF9FC8FF, 0.7F, false);
        }

        String state = PhoneClientState.incomingPartner != null
                ? (PhoneClientState.callVideo ? "Incoming video call" : "Incoming voice call") + " · " + PhoneClientState.incomingName
                : PhoneClientState.callStatus;
        if (state != null && !state.isBlank())
            t.meio(shortName(state, Math.max(8, (w - pad * 2) / 5)), buttonY - 15, 0xFFFFD78A, 0.75F, false);

        if (PhoneClientState.incomingPartner != null) {
            int half = (w - pad * 2 - 4) / 2;
            button(t, x + pad, buttonY, half, 25, "Accept", GREEN);
            button(t, x + pad + half + 4, buttonY, half, 25, "Decline", RED);
        } else if (PhoneClientState.callPartner != null) {
            button(t, x + pad, buttonY, w - pad * 2, 25, "End call", RED);
        } else {
            button(t, x + pad, buttonY, w - pad * 2, 25, video ? "Start video call" : "Start voice call",
                    video ? 0xFF8058B9 : GREEN);
        }
    }

    private void button(Tela t, int x, int y, int w, int h, String label, int color) {
        t.arred(x, y, w, h, 5, color);
        t.meio(label, y + (h - 8) / 2.0F, WHITE, 0.72F, false);
    }

    @Override
    public boolean toque(int touchX, int touchY) {
        int x = viewX;
        int y = viewY;
        int w = viewW > 0 ? viewW : (os == null ? 0 : os.w);
        int h = viewH > 0 ? viewH : (os == null ? 0 : os.h);
        int pad = Math.max(4, w / 22);

        if (feature == Feature.CONTACTS) {
            List<PlayerInfo> online = contacts();
            int top = y + 39;
            int rowH = 19;
            int max = Math.max(0, Math.min(online.size(), (h - 91) / rowH));
            for (int i = 0; i < max; i++) {
                int rowY = top + 12 + i * rowH;
                if (hit(touchX, touchY, x + pad, rowY, w - pad * 2, rowH - 2)) {
                    PhoneClientState.selected = online.get(i).getProfile().getId();
                    PhoneClientState.setStatus("Contact selected: " + online.get(i).getProfile().getName());
                    return true;
                }
            }
            int buttonY = y + h - 42;
            PlayerInfo selected = find(PhoneClientState.selected);
            if (selected != null) {
                int buttonW = Math.max(25, (w - pad * 2 - 8) / 3);
                if (hit(touchX, touchY, x + pad, buttonY, buttonW, 27)) {
                    abrirOutro("perafone_messages", null); return true;
                }
                if (hit(touchX, touchY, x + pad + buttonW + 4, buttonY, buttonW, 27)) {
                    abrirOutro("perafone_voice", null); return true;
                }
                if (hit(touchX, touchY, x + pad + (buttonW + 4) * 2, buttonY, buttonW, 27)) {
                    abrirOutro("perafone_video", null); return true;
                }
            }
        } else if (feature == Feature.MESSAGES) {
            int top = y + 39;
            if (!chatOpen || PhoneClientState.selected == null) {
                List<PlayerInfo> online = contacts();
                int rowH = 20;
                int max = Math.max(0, Math.min(online.size(), (h - 75) / rowH));
                for (int i = 0; i < max; i++) {
                    int rowY = top + 12 + i * rowH;
                    if (hit(touchX, touchY, x + pad, rowY, w - pad * 2, rowH - 2)) {
                        PhoneClientState.selected = online.get(i).getProfile().getId();
                        chatOpen = true;
                        draft = "";
                        return true;
                    }
                }
            } else {
                int inputY = y + h - 48;
                if (hit(touchX, touchY, x + w - pad - 36, inputY, 36, 27)) {
                    sendMessage(); return true;
                }
                if (hit(touchX, touchY, x + pad, y + 37, w - pad * 2, 20)) {
                    chatOpen = false; draft = ""; return true;
                }
            }
        } else {
            List<PlayerInfo> online = contacts();
            int top = y + 39;
            int rowH = 18;
            int buttonY = y + h - 32;
            int max = Math.max(0, Math.min(online.size(), Math.max(0, (buttonY - top - 76) / rowH)));
            for (int i = 0; i < max; i++) {
                int rowY = top + 12 + i * rowH;
                if (hit(touchX, touchY, x + pad, rowY, w - pad * 2, rowH - 2)) {
                    PhoneClientState.selected = online.get(i).getProfile().getId();
                    PhoneClientState.setStatus("Selected " + online.get(i).getProfile().getName());
                    return true;
                }
            }
            if (PhoneClientState.incomingPartner != null) {
                int half = (w - pad * 2 - 4) / 2;
                if (hit(touchX, touchY, x + pad, buttonY, half, 27)) {
                    PerafoneCalls.sendAction(3, PhoneClientState.incomingPartner, ""); return true;
                }
                if (hit(touchX, touchY, x + pad + half + 4, buttonY, half, 27)) {
                    PerafoneCalls.sendAction(4, PhoneClientState.incomingPartner, ""); return true;
                }
            } else if (PhoneClientState.callPartner != null) {
                if (hit(touchX, touchY, x + pad, buttonY, w - pad * 2, 27)) {
                    PerafoneCalls.sendAction(5, PhoneClientState.callPartner, ""); return true;
                }
            } else if (hit(touchX, touchY, x + pad, buttonY, w - pad * 2, 27)) {
                if (PhoneClientState.selected == null) PhoneClientState.setStatus("Choose a player first.");
                else PerafoneCalls.sendAction(feature == Feature.VIDEO ? 2 : 1, PhoneClientState.selected, "");
                return true;
            }
        }
        return false;
    }

    @Override public boolean tecla(int key, int scanCode, int modifiers) {
        if (feature != Feature.MESSAGES || !chatOpen) return false;
        if (key == 257) { sendMessage(); return true; }
        if (key == 259 && !draft.isEmpty()) {
            draft = draft.substring(0, draft.length() - 1);
            return true;
        }
        return false;
    }

    @Override public boolean caractere(char character, int modifiers) {
        if (feature != Feature.MESSAGES || !chatOpen) return false;
        if (!Character.isISOControl(character) && draft.length() < 280) draft += character;
        return true;
    }

    @Override public boolean digitando() { return feature == Feature.MESSAGES && chatOpen; }

    @Override public boolean voltar() {
        if (feature == Feature.MESSAGES && chatOpen) {
            chatOpen = false;
            draft = "";
            return true;
        }
        return false;
    }

    private void sendMessage() {
        PlayerInfo peer = find(PhoneClientState.selected);
        String text = draft.strip();
        if (peer == null || text.isEmpty()) {
            PhoneClientState.setStatus("Choose an online player and type a message.");
            return;
        }
        PerafoneCalls.sendAction(0, peer.getProfile().getId(), text);
        draft = "";
    }

    private static List<PlayerInfo> contacts() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() == null || mc.player == null) return List.of();
        List<PlayerInfo> players = new ArrayList<>(mc.getConnection().getOnlinePlayers());
        UUID self = mc.player.getUUID();
        players.removeIf(player -> player.getProfile().getId().equals(self));
        return players;
    }

    private static PlayerInfo find(UUID id) {
        if (id == null) return null;
        Minecraft mc = Minecraft.getInstance();
        return mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(id);
    }

    private static String shortName(String value, int max) {
        if (value == null || max < 1) return "";
        if (value.length() <= max) return value;
        return max <= 3 ? value.substring(0, max) : value.substring(0, max - 1) + "…";
    }

    private static boolean hit(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static void drawAvatar(GuiGraphics graphics, PlayerInfo player, int x, int y, int size) {
        graphics.fill(x - 2, y - 2, x + size + 2, y + size + 2, 0xFF5D7083);
        graphics.fill(x, y, x + size, y + size, 0xFF1C2836);
        graphics.blit(player.getSkin().texture(), x, y, 8, 8, size, size, 64, 64);
        graphics.blit(player.getSkin().texture(), x, y, 40, 8, size, size, 64, 64);
    }
}
