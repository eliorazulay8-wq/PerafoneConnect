package com.perafone.calls;

import dev.cinebloco.client.peraos.PeraOS;
import dev.cinebloco.client.peraos.Tela;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;

import java.util.UUID;

public final class ClientHooks {
    private ClientHooks() { }

    public static void receive(int type, UUID other, String name, String text, boolean video, boolean outgoing) {
        Minecraft mc = Minecraft.getInstance();
        if(type==26){LiveVideoClient.receive(other,text);
        } else if(type==25){PeraWorkspaceScreen.receive(other,text);
        } else if(type==24){if(other.equals(new UUID(0,0)))PeraEcosystemApp.receive(text);else PeraWorkspaceScreen.receive(other,text);
        } else if(type==22){mc.setScreen("os_update".equals(text)?new PeraOsLaptopScreen():new LaptopStudioScreen());
        } else if(type==23){StoreClient.catalogDirty=true;notice(text);
        } else if(type==21){StoreClient.receive(other,text);
        } else if(type==20){AiClient.receive(other,text);
        } else if(type==17){DeviceGate.receive(other,text);
        } else if(type==18){MailClient.receive(text);
        } else if(type==19){MailClient.status=text;notice(text);
        } else if(type==15){mc.setScreen(new AssemblyScreen(other,text));
        } else if(type==16){if(mc.screen instanceof AssemblyScreen a&&a.token().equals(other))a.update(text);
        } else if(type==12){
            BankClient.receive(text);
        } else if(type==14){
            mc.setScreen(new BankTerminalScreen());
        } else if(type==10){
            mc.setScreen(new RepairScreen(other,text));
        } else if(type==11){
            if(mc.screen instanceof RepairScreen repair && repair.token().equals(other))repair.update(text);
            else if(mc.screen instanceof CaseColorScreen cases && cases.parent().token().equals(other)){
                cases.parent().update(text);cases.refresh();
            }
        } else if (type == 2) {
            PhoneClientState.addMessage(other, name, text, outgoing);
            if (!outgoing) notice("Message from " + name);
        } else if (type == 0) {
            PhoneClientState.setIncoming(other, name, video);
            notice((video ? "Video" : "Voice") + " call from " + name);
        } else if (type == 1) {
            PhoneClientState.setCallState(other, name, text, video);
        } else if (type == 6) {
            PhoneClientState.clearGps();
        } else if (type == 5) {
            try {
                String[] p = text.split(";", 2); String[] xyz = p[0].split(",");
                if (xyz.length == 3) PhoneClientState.putGps(other, name, Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2]), p.length > 1 ? p[1] : "");
            } catch (RuntimeException ignored) { }
        } else if (type == 4) {
            try {
                PhoneClientState.setBattery(Integer.parseInt(text), video);
            } catch (NumberFormatException ignored) { }
            if (PhoneClientState.batteryPercent == 0) {
                PeraOS.de(Tela.Modelo.CELULAR).fecharApp();
                PeraOS.de(Tela.Modelo.TABLET).fecharApp();
            }
        } else if (type == 7 || type == 8) {
            try {
                String[] state = text.split(";");
                String[] xyz = state[0].split(",");
                if (xyz.length != 3 || state.length < 4) return;
                BlockPos pos = new BlockPos(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2]));
                boolean powered = Boolean.parseBoolean(state[1]);
                boolean internet = Boolean.parseBoolean(state[2]);
                boolean monitor = Boolean.parseBoolean(state[3]);
                if (type == 7) mc.setScreen(new ComputerScreen(pos, "gaming".equals(name), powered, internet, monitor));
                else if (mc.screen instanceof ComputerScreen screen) screen.updateStatus(powered, internet, monitor);
            } catch (RuntimeException ignored) { }
        } else if (type == 3) {
            PhoneClientState.setStatus(text);
            notice(text);
        } else if (type == 9) {
            WeatherClientState.receive(name, text);
        }
    }

    private static void notice(String text) {
        PeraOS.de(Tela.Modelo.CELULAR).aviso("[Perafone] " + text);
        PeraOS.de(Tela.Modelo.TABLET).aviso("[Perafone] " + text);
    }

    public static PlayerInfo findPlayer(UUID id) {
        Minecraft mc = Minecraft.getInstance();
        return id == null || mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(id);
    }
}
