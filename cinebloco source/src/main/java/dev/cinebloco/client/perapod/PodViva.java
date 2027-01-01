/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.renderer.texture.AbstractTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.packs.resources.ResourceManager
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
package dev.cinebloco.client.perapod;

import dev.cinebloco.CineBloco;
import dev.cinebloco.client.mao.MaoEstado;
import dev.cinebloco.client.mao.Pod3D;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.perapod.PodOS;
import dev.cinebloco.client.perapod.PodRoda;
import dev.cinebloco.client.perapod.PodTela;
import dev.cinebloco.item.Mp3Item;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class PodViva {
    public static final ResourceLocation TEXTURA = CineBloco.id("aparelho/tela_pod");
    private static boolean registrada;
    private static long vivaEm;
    private static long desenhadaEm;

    private PodViva() {
    }

    public static boolean viva() {
        return Util.m_137550_() - vivaEm <= 300L;
    }

    @SubscribeEvent
    public static void quadro(TickEvent.RenderTickEvent e) {
        long intervalo;
        if (e.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ == null || mc.f_91073_ == null) {
            vivaEm = -4611686018427387904L;
            return;
        }
        boolean levantado = Pod3D.ativo();
        boolean roda = mc.f_91080_ instanceof PodRoda;
        boolean naMao = false;
        for (ItemStack s : new ItemStack[]{mc.f_91074_.m_21205_(), mc.f_91074_.m_21206_(), MaoEstado.desenhando(InteractionHand.MAIN_HAND), MaoEstado.desenhando(InteractionHand.OFF_HAND)}) {
            if (!Mp3Item.is(s)) continue;
            naMao = true;
        }
        if (!(levantado || roda || naMao && (PodTela.acesa() || !(PodTela.brilho() <= 0.001f)))) {
            vivaEm = -4611686018427387904L;
            return;
        }
        PodViva.registrar();
        long agora = Util.m_137550_();
        long l = intervalo = levantado || roda ? 0L : 50L;
        if (!PodViva.viva() || agora - desenhadaEm >= intervalo) {
            Tela t = Tela.de(Tela.Modelo.POD);
            GuiGraphics g = new GuiGraphics(mc, mc.m_91269_().m_110104_());
            PodOS os = PodOS.get();
            os.soTocando(!levantado);
            t.comecar(g);
            os.desenhar(t);
            t.terminar();
            desenhadaEm = agora;
        }
        vivaEm = agora;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        PodTela.tick();
        if (Minecraft.m_91087_().f_91074_ != null) {
            PodOS.get().tickSempre();
        }
        if (PodViva.viva()) {
            PodOS.get().tick();
        }
    }

    public static void registrar() {
        if (registrada) {
            return;
        }
        Minecraft.m_91087_().m_91097_().m_118495_(TEXTURA, new AbstractTexture(){

            public void m_6704_(ResourceManager manager) {
            }

            public int m_117963_() {
                int i = Tela.de(Tela.Modelo.POD).texturaId();
                return i != 0 ? i : super.m_117963_();
            }

            public void m_117964_() {
            }

            public void close() {
            }
        });
        registrada = true;
    }

    static {
        vivaEm = -4611686018427387904L;
        desenhadaEm = -4611686018427387904L;
    }
}

