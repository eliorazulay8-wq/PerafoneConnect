/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$RenderTickEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package dev.cinebloco.client.peraos;

import dev.cinebloco.client.mao.Celular3D;
import dev.cinebloco.client.mao.MaoEstado;
import dev.cinebloco.client.media.PhoneRuntime;
import dev.cinebloco.client.peraos.PeraOS;
import dev.cinebloco.client.peraos.PeraScreen;
import dev.cinebloco.client.peraos.Preferencias;
import dev.cinebloco.client.peraos.Relogio;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.peraos.ZoomRapido;
import dev.cinebloco.item.PhoneItem;
import dev.cinebloco.item.TabletItem;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class TelaViva {
    private static final Viva CELULAR = new Viva();
    private static final Viva TABLET = new Viva();
    private static boolean assistia;

    private TelaViva() {
    }

    private static Viva de(Tela.Modelo m) {
        return m == Tela.Modelo.TABLET ? TABLET : CELULAR;
    }

    public static boolean vivaPara(ItemStack s) {
        return Util.m_137550_() - TelaViva.de((Tela.Modelo)(TabletItem.is((ItemStack)s) ? Tela.Modelo.TABLET : Tela.Modelo.CELULAR)).vivaEm <= 300L;
    }

    private static void esquecer() {
        TelaViva.TABLET.vivaEm = -4611686018427387904L;
        TelaViva.CELULAR.vivaEm = -4611686018427387904L;
    }

    @SubscribeEvent
    public static void quadro(TickEvent.RenderTickEvent e) {
        if (e.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ == null || mc.f_91073_ == null || mc.f_91080_ instanceof PeraScreen) {
            TelaViva.esquecer();
            return;
        }
        if (Celular3D.zoomVisivel()) {
            Tela t = Tela.de(ZoomRapido.tablet() ? Tela.Modelo.TABLET : Tela.Modelo.CELULAR);
            GuiGraphics g = new GuiGraphics(mc, mc.m_91269_().m_110104_());
            t.comecar(g);
            ZoomRapido.desenharHud(t);
            t.terminar();
            Celular3D.usarTela(t.texturaId());
            TelaViva.esquecer();
            return;
        }
        ItemStack[] vistos = new ItemStack[]{mc.f_91074_.m_21205_(), mc.f_91074_.m_21206_(), MaoEstado.desenhando(InteractionHand.MAIN_HAND), MaoEstado.desenhando(InteractionHand.OFF_HAND)};
        boolean celular = false;
        boolean tablet = false;
        for (ItemStack v : vistos) {
            if (TabletItem.is(v)) {
                tablet = true;
                continue;
            }
            if (!PhoneItem.is(v)) continue;
            celular = true;
        }
        if (!celular && !tablet || Celular3D.ativo()) {
            TelaViva.esquecer();
            if (assistia) {
                PhoneRuntime.setWatching(false);
                assistia = false;
            }
            return;
        }
        Preferencias.carregar();
        Celular3D.registrarTelas();
        boolean video = false;
        if (celular) {
            video = TelaViva.desenhar(mc, Tela.Modelo.CELULAR, e.renderTickTime);
        }
        if (tablet) {
            video |= TelaViva.desenhar(mc, Tela.Modelo.TABLET, e.renderTickTime);
        }
        if (!celular) {
            TelaViva.CELULAR.vivaEm = -4611686018427387904L;
        }
        if (!tablet) {
            TelaViva.TABLET.vivaEm = -4611686018427387904L;
        }
        PhoneRuntime.setWatching(video);
        assistia = true;
    }

    private static boolean desenhar(Minecraft mc, Tela.Modelo m, float pt) {
        boolean jaViva;
        Viva v = TelaViva.de(m);
        Tela t = Tela.de(m);
        long agora = Util.m_137550_();
        String hora = Relogio.hora();
        long intervalo = v.comVideo || PeraOS.de(m).animandoNaMao() ? 33L : 200L;
        boolean bl = jaViva = agora - v.vivaEm <= 300L;
        if (!jaViva || agora - v.desenhadaEm >= intervalo || !hora.equals(v.horaDesenhada)) {
            GuiGraphics g = new GuiGraphics(mc, mc.m_91269_().m_110104_());
            PhoneRuntime.setWatching(false);
            t.comecar(g);
            PeraOS.de(m).desenharNaMao(t, pt);
            float b = PeraOS.de(m).brilhoAgora();
            if (b < 0.999f) {
                t.ret(0, 0, t.w, t.h, (int)((1.0f - b) * 210.0f) << 24);
            }
            t.terminar();
            v.comVideo = PhoneRuntime.watching();
            v.desenhadaEm = agora;
            v.horaDesenhada = hora;
        }
        v.vivaEm = agora;
        return v.comVideo;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        long agora = Util.m_137550_();
        if (agora - TelaViva.CELULAR.vivaEm <= 500L) {
            PeraOS.de(Tela.Modelo.CELULAR).tickNaMao();
        }
        if (agora - TelaViva.TABLET.vivaEm <= 500L) {
            PeraOS.de(Tela.Modelo.TABLET).tickNaMao();
        }
    }

    private static final class Viva {
        long vivaEm = -4611686018427387904L;
        long desenhadaEm = -4611686018427387904L;
        boolean comVideo;
        String horaDesenhada = "";

        private Viva() {
        }
    }
}

