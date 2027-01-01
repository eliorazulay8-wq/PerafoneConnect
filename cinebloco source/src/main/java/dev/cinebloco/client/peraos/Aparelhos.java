/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.client.peraos;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.net.C2SControl;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.ScreenGeometry;
import dev.cinebloco.screen.ScreenType;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

public final class Aparelhos {
    private Aparelhos() {
    }

    public static List<ScreenBlockEntity> perto() {
        Minecraft mc = Minecraft.m_91087_();
        ArrayList<ScreenBlockEntity> out = new ArrayList<ScreenBlockEntity>();
        if (mc.f_91074_ == null || mc.f_91073_ == null) {
            return out;
        }
        Vec3 olho = mc.f_91074_.m_146892_();
        double alcance = CBConfig.safe(CBConfig.REMOTE_RANGE, 48).intValue();
        HashSet<ScreenBlockEntity> vistos = new HashSet<ScreenBlockEntity>();
        for (ScreenBlockEntity any : MediaManager.loaded()) {
            ScreenBlockEntity be2;
            if (any.m_58901_() || any.m_58904_() != mc.f_91073_ || !vistos.add(be2 = any.controller() != null ? any.controller() : any) || be2.type() == ScreenType.SUPORTE && !be2.hasTablet() || !(ScreenGeometry.distance(be2.interactionBounds(), olho) <= alcance)) continue;
            out.add(be2);
        }
        out.sort(Comparator.comparingDouble(be -> ScreenGeometry.distance(be.interactionBounds(), olho)));
        return out;
    }

    public static double distancia(ScreenBlockEntity be) {
        Minecraft mc = Minecraft.m_91087_();
        return mc.f_91074_ == null ? 0.0 : ScreenGeometry.distance(be.interactionBounds(), mc.f_91074_.m_146892_());
    }

    @Nullable
    public static MediaItem atual(ScreenBlockEntity be) {
        MediaProgram p = MediaManager.runtime(be).program();
        if (p == null || !p.hasMedia()) {
            return null;
        }
        int i = p.index();
        return i >= 0 && i < p.items().size() ? p.items().get(i) : null;
    }

    public static String status(ScreenBlockEntity be) {
        String t;
        if (!be.isOn()) {
            return Component.m_237115_((String)"cinebloco.phone.off").getString();
        }
        if (be.usbMenu()) {
            return Component.m_237115_((String)"cinebloco.phone.usb_menu").getString();
        }
        ScreenRuntime rt = MediaManager.runtime(be);
        MediaProgram p = rt.program();
        if (p == null || !p.hasMedia()) {
            return Component.m_237115_((String)"cinebloco.player.nothing").getString();
        }
        MediaItem it = Aparelhos.atual(be);
        String string = t = it != null && !it.title().isEmpty() ? it.title() : rt.title();
        if (t.isEmpty() && it != null) {
            t = YtDlp.knownTitle(it.url());
        }
        return t.isEmpty() ? Component.m_237115_((String)("cinebloco.status." + rt.status().name().toLowerCase(Locale.ROOT))).getString() : t;
    }

    public static boolean tocando(ScreenBlockEntity be) {
        MediaProgram p = MediaManager.runtime(be).program();
        return be.isOn() && p != null && p.hasMedia() && p.clock().playing() && !be.usbMenu();
    }

    public static void mandar(ScreenBlockEntity be, ControlAction a, long valor) {
        CBNetwork.sendToServer(new C2SControl(be.m_58899_(), a, valor));
    }

    public static Glifo glifo(ScreenType tipo) {
        return switch (tipo) {
            case ScreenType.PROJETOR -> Glifo.PROJETOR;
            case ScreenType.TV_CRT -> Glifo.TUBO;
            case ScreenType.MONITOR, ScreenType.MONITOR_PRETO -> Glifo.MONITOR;
            case ScreenType.QUADRO -> Glifo.FOTO;
            case ScreenType.RADIO -> Glifo.RADIO;
            case ScreenType.CAIXA_SOM -> Glifo.CAIXA;
            default -> Glifo.TV;
        };
    }

    public static int cor(ScreenType t) {
        return switch (t) {
            case ScreenType.TV_CRT, ScreenType.RADIO -> -19129;
            case ScreenType.CAIXA_SOM -> -12723068;
            case ScreenType.PROJETOR -> -5157633;
            default -> -12747777;
        };
    }
}

