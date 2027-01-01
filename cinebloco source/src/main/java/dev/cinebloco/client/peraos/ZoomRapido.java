/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.OptionInstance
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.client.sounds.SoundManager
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ClientPlayerNetworkEvent$LoggingOut
 *  net.minecraftforge.client.event.InputEvent$InteractionKeyMappingTriggered
 *  net.minecraftforge.client.event.InputEvent$MouseScrollingEvent
 *  net.minecraftforge.client.event.ScreenEvent$Opening
 *  net.minecraftforge.client.settings.IKeyConflictContext
 *  net.minecraftforge.client.settings.KeyConflictContext
 *  net.minecraftforge.event.GameShuttingDownEvent
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$RenderTickEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package dev.cinebloco.client.peraos;

import com.mojang.blaze3d.platform.InputConstants;
import dev.cinebloco.client.mao.Celular3D;
import dev.cinebloco.client.peraos.Galeria;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.peraos.Visor;
import dev.cinebloco.client.peraos.Zoom;
import dev.cinebloco.item.PhoneItem;
import dev.cinebloco.item.TabletItem;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.GameShuttingDownEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class ZoomRapido {
    public static final KeyMapping TECLA = new KeyMapping("key.cinebloco.zoom_celular", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 90, "key.categories.cinebloco");
    private static final int AMARELO = -11205;
    private static boolean ativo;
    private static boolean naMao;
    private static float nivel;
    private static ItemStack item;
    private static InteractionHand mao;
    @Nullable
    private static Double sensAntes;
    private static long flashEm;
    private static long fotoEm;
    private static long comecouEm;

    private ZoomRapido() {
    }

    public static boolean ativo() {
        return ativo;
    }

    public static ItemStack item() {
        return item;
    }

    public static InteractionHand mao() {
        return mao;
    }

    public static boolean naMao() {
        return naMao;
    }

    public static boolean tablet() {
        return TabletItem.is(item);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        boolean quer;
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        boolean bl = quer = mc.f_91074_ != null && mc.f_91080_ == null && TECLA.m_90857_() && mc.f_91066_.m_92176_().m_90612_() && !Celular3D.ativo();
        if (quer && !ativo) {
            ZoomRapido.comecar(mc);
        } else if (!quer && ativo) {
            ZoomRapido.parar();
        }
        if (ativo) {
            ZoomRapido.sensibilidade(mc);
        }
    }

    private static void comecar(Minecraft mc) {
        LocalPlayer p = mc.f_91074_;
        InteractionHand achouMao = null;
        ItemStack achou = ItemStack.f_41583_;
        if (PhoneItem.is(p.m_21205_())) {
            achou = p.m_21205_();
            achouMao = InteractionHand.MAIN_HAND;
        } else if (PhoneItem.is(p.m_21206_())) {
            achou = p.m_21206_();
            achouMao = InteractionHand.OFF_HAND;
        } else {
            Inventory inv = p.m_150109_();
            int sel = inv.f_35977_;
            block0: for (int d = 1; d < 9 && achou.m_41619_(); ++d) {
                for (int s : new int[]{sel - d, sel + d}) {
                    if (s < 0 || s >= 9 || !PhoneItem.is(inv.m_8020_(s))) continue;
                    achou = inv.m_8020_(s);
                    continue block0;
                }
            }
            for (int i = 9; i < inv.m_6643_() && achou.m_41619_(); ++i) {
                if (!PhoneItem.is(inv.m_8020_(i))) continue;
                achou = inv.m_8020_(i);
            }
        }
        if (achou.m_41619_()) {
            return;
        }
        ativo = true;
        item = achou.m_41777_();
        naMao = achouMao != null;
        mao = achouMao != null ? achouMao : InteractionHand.MAIN_HAND;
        comecouEm = Util.m_137550_();
        if (sensAntes == null) {
            sensAntes = (Double)mc.f_91066_.m_231964_().m_231551_();
        }
        mc.m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)SoundEvents.f_11678_, (float)1.6f, (float)0.5f));
    }

    private static void parar() {
        ativo = false;
        ZoomRapido.restaurarSensibilidade();
    }

    private static void sensibilidade(Minecraft mc) {
        if (sensAntes == null) {
            return;
        }
        double z = Math.max(1.0f, Zoom.atual());
        double s = ((0.6 * sensAntes + 0.2) / Math.cbrt(z) - 0.2) / 0.6;
        OptionInstance o = mc.f_91066_.m_231964_();
        s = Mth.m_14008_((double)s, (double)0.0, (double)1.0);
        if (Math.abs((Double)o.m_231551_() - s) > 1.0E-4) {
            o.m_231514_((Object)s);
        }
    }

    private static void restaurarSensibilidade() {
        if (sensAntes == null) {
            return;
        }
        Minecraft.m_91087_().f_91066_.m_231964_().m_231514_((Object)sensAntes);
        sensAntes = null;
    }

    @SubscribeEvent
    public static void tela(ScreenEvent.Opening e) {
        if (ativo || sensAntes != null) {
            ZoomRapido.parar();
        }
    }

    @SubscribeEvent
    public static void saiu(ClientPlayerNetworkEvent.LoggingOut e) {
        ZoomRapido.parar();
    }

    @SubscribeEvent
    public static void fechando(GameShuttingDownEvent e) {
        ZoomRapido.parar();
    }

    @SubscribeEvent
    public static void quadro(TickEvent.RenderTickEvent e) {
        if (e.phase == TickEvent.Phase.START && ativo) {
            Zoom.pedir(nivel);
        }
    }

    @SubscribeEvent
    public static void rodinha(InputEvent.MouseScrollingEvent e) {
        if (!ativo) {
            return;
        }
        nivel = Mth.m_14036_((float)(nivel * (float)Math.pow(1.15, e.getScrollDelta())), (float)1.5f, (float)10.0f);
        e.setCanceled(true);
    }

    @SubscribeEvent
    public static void clique(InputEvent.InteractionKeyMappingTriggered e) {
        if (!ativo) {
            return;
        }
        e.setCanceled(true);
        e.setSwingHand(false);
        if (e.isAttack()) {
            ZoomRapido.fotografar();
        }
    }

    private static void fotografar() {
        long agora = Util.m_137550_();
        if (agora - fotoEm < 600L) {
            return;
        }
        fotoEm = flashEm = agora;
        Minecraft mc = Minecraft.m_91087_();
        SoundManager sm = mc.m_91106_();
        sm.m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)((SoundEvent)SoundEvents.f_12490_.m_203334_()), (float)1.9f, (float)0.18f));
        sm.m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)SoundEvents.f_12493_, (float)1.6f, (float)0.45f));
        Visor.fotografar(img -> Galeria.salvar(img, nome -> mc.f_91065_.m_93063_((Component)Component.m_237115_((String)"cinebloco.peraos.ca.salva"), false)));
    }

    public static void desenharHud(Tela t) {
        long f;
        float[] marcas;
        int w = t.w;
        int h = t.h;
        ResourceLocation v = Visor.pedir(w, h, Zoom.atual());
        t.ret(0, 0, w, h, -16777216);
        if (Visor.pronto()) {
            t.imgVirada(v, 0.0f, 0.0f, w, h);
        }
        float z = Zoom.atual();
        String s = Zoom.texto(z);
        int lw = (int)Math.ceil(t.largura(s, 1.0f));
        int pw = lw + 14;
        t.arred((w - pw) / 2, 14, pw, 15, 6, -1728053248);
        t.texto(s, (float)(w - lw) / 2.0f, 18.0f, -11205, 1.0f);
        int x0 = 18;
        int x1 = w - 18;
        int y = h - 42;
        t.ret(x0 - 6, y - 8, x1 - x0 + 12, 30, 0x73000000);
        for (float m : marcas = new float[]{1.0f, 2.0f, 3.0f, 5.0f, 10.0f}) {
            int x = x0 + Math.round((float)(x1 - x0) * (float)(Math.log(m) / Math.log(10.0)));
            t.ret(x, y, 1, 5, -855638017);
            String ms = Zoom.texto(m).replace("\u00d7", "");
            t.texto(ms, (float)x - t.largura(ms, 0.6666667f) / 2.0f + 0.33333334f, y + 8, -1275068417, 0.6666667f);
        }
        for (int i = 0; i <= 20; ++i) {
            int x = x0 + Math.round((float)((x1 - x0) * i) / 20.0f);
            t.ret(x, y + 1, 1, 2, 0x66FFFFFF);
        }
        int mx = x0 + Math.round((float)(x1 - x0) * Mth.m_14036_((float)((float)(Math.log(z) / Math.log(10.0))), (float)0.0f, (float)1.0f));
        t.ret(mx - 1, y - 4, 3, 9, -11205);
        long d = Util.m_137550_() - comecouEm;
        if (d < 4000L) {
            String dica = Component.m_237115_((String)"cinebloco.peraos.zm.dica").getString();
            int a = d < 3200L ? 204 : Math.round(204.0f * (1.0f - (float)(d - 3200L) / 800.0f));
            t.texto(dica, ((float)w - t.largura(dica, 0.6666667f)) / 2.0f, 34.0f, a << 24 | 0xFFFFFF, 0.6666667f, true);
        }
        if ((f = Util.m_137550_() - flashEm) < 220L) {
            t.ret(0, 0, w, h, Math.round(204.0f * (1.0f - (float)f / 220.0f)) << 24 | 0xFFFFFF);
        }
        t.arred(w / 2 - 3, 2, 6, 6, 3, -16382455);
        t.arred(w / 2 - 1, 4, 2, 2, 1, -14801860);
    }

    static {
        nivel = 3.0f;
        item = ItemStack.f_41583_;
        mao = InteractionHand.MAIN_HAND;
        flashEm = -4611686018427387904L;
        fotoEm = -4611686018427387904L;
    }
}

