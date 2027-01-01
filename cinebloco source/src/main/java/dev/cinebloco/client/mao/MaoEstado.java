/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.client.renderer.ItemInHandRenderer
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.server.packs.resources.PreparableReloadListener
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.HumanoidArm
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.RegisterClientReloadListenersEvent
 *  net.minecraftforge.client.event.RegisterKeyMappingsEvent
 *  net.minecraftforge.client.settings.IKeyConflictContext
 *  net.minecraftforge.client.settings.KeyConflictContext
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  net.minecraftforge.fml.util.ObfuscationReflectionHelper
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 */
package dev.cinebloco.client.mao;

import com.mojang.blaze3d.platform.InputConstants;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.mao.AnimacaoMao;
import dev.cinebloco.client.mao.Mola;
import dev.cinebloco.client.peraos.PeraOS;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.peraos.ZoomRapido;
import dev.cinebloco.item.PhoneItem;
import dev.cinebloco.item.TabletItem;
import dev.cinebloco.net.C2SFoco;
import dev.cinebloco.net.C2SInspecionar;
import dev.cinebloco.net.CBNetwork;
import java.lang.invoke.CallSite;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.MOD)
public final class MaoEstado {
    public static final KeyMapping INSPECIONAR = new KeyMapping("key.cinebloco.inspecionar", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 72, "key.categories.cinebloco");
    public static final KeyMapping BOTAO_LIGAR = new KeyMapping("key.cinebloco.botao_ligar", (IKeyConflictContext)KeyConflictContext.GUI, InputConstants.Type.KEYSYM, 76, "key.categories.cinebloco");
    private static final float MISTURA = 0.15f;
    private static final float MISTURA_CORTE = 0.2f;
    private static final float MISTURA_GUARDAR = 0.12f;
    private static final float GUARDAR = 0.65f;
    private static final Lado PRINCIPAL = new Lado();
    private static final Lado SECUNDARIA = new Lado();
    private static final AnimacaoMao.Pose TB = new AnimacaoMao.Pose();
    private static final AnimacaoMao.Pose TB2 = new AnimacaoMao.Pose();
    private static final AnimacaoMao.Pose TC = new AnimacaoMao.Pose();
    private static final Primeira SUMIU = new Primeira(false, 0, false);
    private static final AnimacaoMao.Pose TPECA = new AnimacaoMao.Pose();
    private static final Item[] SAIU = new Item[2];
    private static final long[] SAIU_EM = new long[]{-4611686018427387904L, -4611686018427387904L};
    private static final Map<Item, Integer> PROXIMA = new HashMap<Item, Integer>();
    private static final AnimacaoMao.Pose TI = new AnimacaoMao.Pose();
    private static final AnimacaoMao.Pose TP = new AnimacaoMao.Pose();
    private static final AnimacaoMao.Pose TD = new AnimacaoMao.Pose();
    private static Field altura;
    private static Field alturaAntes;
    private static Field alturaOutra;
    private static Field alturaOutraAntes;
    private static Field itemPrincipal;
    private static Field itemOutra;
    private static boolean semCampos;
    private static final Map<Integer, Foco> FOCOS;
    private static final float MISTURA_FOCO = 0.32f;
    private static final Map<Integer, Inspecao> INSPECOES;
    private static final AnimacaoMao.Pose T3;

    private MaoEstado() {
    }

    @SubscribeEvent
    public static void teclas(RegisterKeyMappingsEvent e) {
        e.register(INSPECIONAR);
        e.register(BOTAO_LIGAR);
        e.register(ZoomRapido.TECLA);
    }

    @SubscribeEvent
    public static void recarregar(RegisterClientReloadListenersEvent e) {
        e.registerReloadListener((PreparableReloadListener)AnimacaoMao.INSTANCIA);
    }

    public static Lado lado(InteractionHand mao) {
        return mao == InteractionHand.MAIN_HAND ? PRINCIPAL : SECUNDARIA;
    }

    public static Primeira posePrimeira(Lado l, AnimacaoMao.Conjunto c, AnimacaoMao.Pose braco, AnimacaoMao.Pose braco2, AnimacaoMao.Pose item) {
        float t;
        AnimacaoMao.Clipe clipe;
        long agora = Util.m_137550_();
        if ("guardar".equals(l.clipe)) {
            clipe = c.p("puxar");
            if (clipe == null) {
                return SUMIU;
            }
            float tg = (float)(agora - l.inicio) / 1000.0f;
            float g = clipe.duracao * 0.65f;
            if (tg >= g) {
                return SUMIU;
            }
            t = clipe.duracao * (1.0f - tg / g);
        } else {
            clipe = c.p(l.clipe);
            if (clipe == null) {
                l.clipe = "parado";
                l.inicio = agora;
                clipe = c.p("parado");
                if (clipe == null) {
                    return new Primeira(true, 1, false);
                }
            }
            t = (float)(agora - l.inicio) / 1000.0f;
            if (!clipe.laco && t >= clipe.duracao && c.p("parado") != null) {
                l.inicio += (long)(clipe.duracao * 1000.0f);
                l.clipe = "parado";
                clipe = c.p("parado");
                t = (float)(agora - l.inicio) / 1000.0f;
            }
        }
        clipe.osso("braco", t, braco);
        clipe.osso("braco2", t, braco2);
        clipe.osso("item", t, item);
        if (agora < l.misturaFim) {
            float a = MaoEstado.suave((float)(agora - l.misturaInicio) / (float)(l.misturaFim - l.misturaInicio));
            braco.set(TB.set(l.deBraco).mistura(braco, a));
            if (clipe.tem("braco2")) {
                braco2.set(TB2.set(l.deBraco2).mistura(braco2, a));
            }
            item.set(TC.set(l.deItem).mistura(item, a));
        }
        return new Primeira(true, clipe.nivelLuz(t), clipe.tem("braco2"));
    }

    private static float suave(float x) {
        x = Math.max(0.0f, Math.min(1.0f, x));
        return x * x * (3.0f - 2.0f * x);
    }

    static AnimacaoMao.Pose pecaPrimeira(Lado l, AnimacaoMao.Conjunto c, String osso, AnimacaoMao.Pose out) {
        AnimacaoMao.Clipe clipe;
        MaoEstado.repouso(c, osso, c.escala(), out);
        long agora = Util.m_137550_();
        if (!"guardar".equals(l.clipe) && (clipe = c.p(l.clipe)) != null && clipe.tem(osso)) {
            clipe.osso(osso, (float)(agora - l.inicio) / 1000.0f, out);
        }
        if (agora < l.misturaFim) {
            AnimacaoMao.Pose de = l.dePecas.get(osso);
            float a = MaoEstado.suave((float)(agora - l.misturaInicio) / (float)(l.misturaFim - l.misturaInicio));
            out.set((de == null ? MaoEstado.repouso(c, osso, c.escala(), TPECA) : TPECA.set(de)).mistura(out, a));
        }
        return out;
    }

    static AnimacaoMao.Pose repouso(AnimacaoMao.Conjunto c, String osso, float escala, AnimacaoMao.Pose out) {
        AnimacaoMao.Peca p = c.pecas().get(osso.startsWith("peca_") ? osso.substring(5) : osso);
        out.rot.identity();
        if (p == null) {
            out.pos.zero();
        } else {
            p.repouso(escala, out.pos);
        }
        return out;
    }

    private static void trocar(Lado l, AnimacaoMao.Conjunto c, String clipe, float mistura) {
        AnimacaoMao.Pose b = new AnimacaoMao.Pose();
        AnimacaoMao.Pose b2 = new AnimacaoMao.Pose();
        AnimacaoMao.Pose it = new AnimacaoMao.Pose();
        MaoEstado.posePrimeira(l, c, b, b2, it);
        HashMap<CallSite, AnimacaoMao.Pose> pecas = new HashMap<CallSite, AnimacaoMao.Pose>();
        for (String nome : c.pecas().keySet()) {
            pecas.put((CallSite)((Object)("peca_" + nome)), MaoEstado.pecaPrimeira(l, c, "peca_" + nome, new AnimacaoMao.Pose()));
        }
        l.dePecas.clear();
        l.dePecas.putAll(pecas);
        long agora = Util.m_137550_();
        l.deBraco.set(b);
        l.deBraco2.set(b2);
        l.deItem.set(it);
        l.misturaInicio = agora;
        l.misturaFim = agora + (long)(mistura * 1000.0f);
        l.clipe = clipe;
        l.inicio = agora;
    }

    public static ItemStack desenhando(InteractionHand mao) {
        Lado l = MaoEstado.lado(mao);
        return l.ativo && l.stack != null ? l.stack : ItemStack.f_41583_;
    }

    private static void comecar(Lado l, ItemStack s, int slot) {
        boolean trocou;
        l.ativo = true;
        l.item = s.m_41720_();
        l.stack = s;
        l.slot = slot;
        l.clipe = "puxar";
        l.inicio = Util.m_137550_();
        l.misturaFim = 0L;
        l.umaMao.zerar();
        l.espaco.zerar();
        l.olhando.zerar();
        l.ligou = true;
        int outra = l == PRINCIPAL ? 1 : 0;
        boolean bl = trocou = SAIU[outra] == s.m_41720_() && Util.m_137550_() - SAIU_EM[outra] < 1500L;
        if (trocou) {
            MaoEstado.SAIU[outra] = null;
        }
        if (PhoneItem.is(s) && !trocou) {
            AnimacaoMao.Conjunto c = AnimacaoMao.de(s.m_41720_());
            AnimacaoMao.Clipe px = c == null ? null : c.p("puxar");
            l.ligarEm = l.inicio + (long)((px == null ? 0.4f : px.duracao) * 1000.0f * 0.82f);
            l.ligou = false;
            PeraOS.de(TabletItem.is(s) ? Tela.Modelo.TABLET : Tela.Modelo.CELULAR).apagar();
        }
    }

    private static void guardar(Lado l, AnimacaoMao.Conjunto c) {
        AnimacaoMao.Clipe px = c.p("puxar");
        if (px == null) {
            l.ativo = false;
            return;
        }
        long agora = Util.m_137550_();
        float g = px.duracao * 0.65f;
        if ("puxar".equals(l.clipe)) {
            float tp = Math.min(px.duracao, (float)(agora - l.inicio) / 1000.0f);
            l.clipe = "guardar";
            l.inicio = agora - (long)(g * (1.0f - tp / px.duracao) * 1000.0f);
        } else {
            MaoEstado.trocar(l, c, "guardar", 0.12f);
        }
    }

    private static void desguardar(Lado l, AnimacaoMao.Conjunto c) {
        AnimacaoMao.Clipe px = c.p("puxar");
        if (px == null) {
            return;
        }
        long agora = Util.m_137550_();
        float g = px.duracao * 0.65f;
        float tg = Math.min(g, (float)(agora - l.inicio) / 1000.0f);
        l.clipe = "puxar";
        l.inicio = agora - (long)(px.duracao * (1.0f - tg / g) * 1000.0f);
    }

    private static boolean guardado(Lado l, AnimacaoMao.Conjunto c) {
        AnimacaoMao.Clipe px = c.p("puxar");
        return px == null || (float)(Util.m_137550_() - l.inicio) / 1000.0f >= px.duracao * 0.65f;
    }

    public static void tick(Minecraft mc) {
        ItemStack s;
        Lado l;
        LocalPlayer p = mc.f_91074_;
        if (p == null) {
            while (INSPECIONAR.m_90859_()) {
            }
            return;
        }
        boolean primeira = mc.f_91066_.m_92176_().m_90612_();
        for (InteractionHand mao : InteractionHand.values()) {
            l = MaoEstado.lado(mao);
            s = p.m_21120_(mao);
            if (!l.ativo || l.item == null || !s.m_41619_() && s.m_41720_() == l.item) continue;
            MaoEstado.SAIU[mao.ordinal()] = l.item;
            MaoEstado.SAIU_EM[mao.ordinal()] = Util.m_137550_();
        }
        for (InteractionHand mao : InteractionHand.values()) {
            AnimacaoMao.Conjunto c;
            int slot;
            l = MaoEstado.lado(mao);
            s = p.m_21120_(mao);
            Item item = s.m_41619_() ? null : s.m_41720_();
            int n = slot = mao == InteractionHand.MAIN_HAND ? p.m_150109_().f_35977_ : -1;
            if (l.ativo) {
                boolean mesmo;
                c = l.item == null ? null : AnimacaoMao.de(l.item);
                boolean bl = mesmo = item == l.item && slot == l.slot;
                if (c == null || c.primeira().isEmpty()) {
                    l.ativo = false;
                } else if ("guardar".equals(l.clipe)) {
                    if (mesmo) {
                        MaoEstado.desguardar(l, c);
                        l.stack = s;
                    } else if (MaoEstado.guardado(l, c)) {
                        l.ativo = false;
                    }
                    MaoEstado.segurarJogo(mao);
                } else if (mesmo) {
                    l.stack = s;
                    if (MaoEstado.eInspecao(l.clipe) && (p.f_20911_ || p.m_6117_() || mc.f_91080_ != null)) {
                        MaoEstado.trocar(l, c, "parado", 0.2f);
                        INSPECOES.remove(p.m_19879_());
                    }
                } else {
                    if (slot != l.slot && slot >= 0 && l.slot >= 0) {
                        MaoEstado.guardar(l, c);
                        MaoEstado.segurarJogo(mao);
                    } else {
                        l.ativo = false;
                    }
                    if (mao == InteractionHand.MAIN_HAND) {
                        INSPECOES.remove(p.m_19879_());
                    }
                }
                if (l.ativo) continue;
            }
            AnimacaoMao.Conjunto conjunto = c = item == null ? null : AnimacaoMao.de(item);
            if (c == null || c.primeira().isEmpty() || primeira && MaoEstado.campos() && MaoEstado.mostrando(mc, mao) != item) continue;
            MaoEstado.comecar(l, s, slot);
            if (mao != InteractionHand.MAIN_HAND) continue;
            INSPECOES.remove(p.m_19879_());
        }
        for (InteractionHand mao : InteractionHand.values()) {
            l = MaoEstado.lado(mao);
            if (!l.ativo || l.ligou || !PhoneItem.is(l.stack) || Util.m_137550_() - l.ligarEm < (long)(primeira ? 450 : 100)) continue;
            l.ligou = true;
            mc.m_91106_().m_120367_((SoundInstance)SimpleSoundInstance.m_119755_((SoundEvent)((SoundEvent)SoundEvents.f_12490_.m_203334_()), (float)2.0f, (float)0.16f));
            PeraOS.de(TabletItem.is(l.stack) ? Tela.Modelo.TABLET : Tela.Modelo.CELULAR).acender();
        }
        while (INSPECIONAR.m_90859_()) {
            if (mc.f_91080_ != null) continue;
            MaoEstado.inspecionar(p);
        }
    }

    private static void inspecionar(LocalPlayer p) {
        for (InteractionHand mao : InteractionHand.values()) {
            int v;
            AnimacaoMao.Conjunto c;
            Lado l = MaoEstado.lado(mao);
            if (!l.ativo || l.item == null || "guardar".equals(l.clipe) || (c = AnimacaoMao.de(l.item)) == null || c.p("inspecionar") == null) continue;
            int n = MaoEstado.variacoes(c);
            if (MaoEstado.eInspecao(l.clipe)) {
                if (n <= 1) {
                    return;
                }
                v = (MaoEstado.variacao(l.clipe) + 1) % n;
            } else {
                v = PROXIMA.getOrDefault(l.item, 0) % n;
            }
            PROXIMA.put(l.item, (v + 1) % n);
            MaoEstado.trocar(l, c, MaoEstado.clipeInspecao(v), "puxar".equals(l.clipe) || MaoEstado.eInspecao(l.clipe) ? 0.2f : 0.15f);
            INSPECOES.put(p.m_19879_(), new Inspecao(Util.m_137550_(), mao == InteractionHand.MAIN_HAND, v, l.item));
            CBNetwork.sendToServer(new C2SInspecionar(mao == InteractionHand.MAIN_HAND, v));
            return;
        }
    }

    static String clipeInspecao(int v) {
        return v <= 0 ? "inspecionar" : "inspecionar" + (v + 1);
    }

    static int variacao(String clipe) {
        if (clipe == null || clipe.length() <= "inspecionar".length()) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(clipe.substring("inspecionar".length())) - 1);
        }
        catch (NumberFormatException e) {
            return 0;
        }
    }

    static boolean eInspecao(String clipe) {
        return clipe != null && clipe.startsWith("inspecionar");
    }

    static int variacoes(AnimacaoMao.Conjunto c) {
        int n = 0;
        while (c.p(MaoEstado.clipeInspecao(n)) != null) {
            ++n;
        }
        return Math.max(1, n);
    }

    static boolean inspecao(LocalPlayer p, AnimacaoMao.Pose agora, AnimacaoMao.Pose descanso) {
        for (InteractionHand mao : InteractionHand.values()) {
            AnimacaoMao.Clipe pa;
            Lado l = MaoEstado.lado(mao);
            if (!l.ativo || l.item == null || !MaoEstado.eInspecao(l.clipe)) continue;
            AnimacaoMao.Conjunto c = AnimacaoMao.de(l.item);
            AnimacaoMao.Clipe in = c == null ? null : c.p(l.clipe);
            AnimacaoMao.Clipe clipe = pa = c == null ? null : c.p("parado");
            if (in == null || pa == null) continue;
            in.osso("item", (float)(Util.m_137550_() - l.inicio) / 1000.0f, agora);
            pa.osso("item", 0.0f, descanso);
            if (mao == InteractionHand.MAIN_HAND != (p.m_5737_() == HumanoidArm.RIGHT)) {
                MaoEstado.espelho(agora);
                MaoEstado.espelho(descanso);
            }
            return true;
        }
        return false;
    }

    static boolean inspecionando(InteractionHand mao) {
        Lado l = MaoEstado.lado(mao);
        return l.ativo && MaoEstado.eInspecao(l.clipe);
    }

    static boolean duasMaosNoMeio(AnimacaoMao.Conjunto c) {
        AnimacaoMao.Clipe pa = c.p("parado");
        if (pa == null || !pa.tem("braco2")) {
            return false;
        }
        return Math.abs(pa.osso((String)"item", (float)0.0f, (AnimacaoMao.Pose)MaoEstado.TD).pos.x) < 2.5f;
    }

    static boolean duasMaos(InteractionHand mao) {
        AnimacaoMao.Conjunto c;
        Lado l = MaoEstado.lado(mao);
        AnimacaoMao.Conjunto conjunto = c = l.ativo && l.item != null ? AnimacaoMao.de(l.item) : null;
        AnimacaoMao.Clipe k = c == null ? null : c.p("guardar".equals(l.clipe) ? "puxar" : l.clipe);
        return k != null && k.tem("braco2");
    }

    static void espelho(AnimacaoMao.Pose pose) {
        pose.pos.x = -pose.pos.x;
        pose.rot.set(pose.rot.x, -pose.rot.y, -pose.rot.z, pose.rot.w);
    }

    private static boolean campos() {
        if (semCampos) {
            return false;
        }
        if (altura != null) {
            return true;
        }
        try {
            altura = ObfuscationReflectionHelper.findField(ItemInHandRenderer.class, (String)"f_109302_");
            alturaAntes = ObfuscationReflectionHelper.findField(ItemInHandRenderer.class, (String)"f_109303_");
            alturaOutra = ObfuscationReflectionHelper.findField(ItemInHandRenderer.class, (String)"f_109304_");
            alturaOutraAntes = ObfuscationReflectionHelper.findField(ItemInHandRenderer.class, (String)"f_109305_");
            itemPrincipal = ObfuscationReflectionHelper.findField(ItemInHandRenderer.class, (String)"f_109300_");
            itemOutra = ObfuscationReflectionHelper.findField(ItemInHandRenderer.class, (String)"f_109301_");
            return true;
        }
        catch (RuntimeException ex) {
            semCampos = true;
            altura = null;
            CineBloco.LOG.warn("[CineBloco] sem acesso \u00e0 m\u00e3o do jogo (o guardar no bolso fica sem segurar o pr\u00f3ximo): {}", (Object)ex.toString());
            return false;
        }
    }

    @Nullable
    private static Item mostrando(Minecraft mc, InteractionHand mao) {
        if (!MaoEstado.campos()) {
            return null;
        }
        try {
            ItemStack st;
            Object s = (mao == InteractionHand.MAIN_HAND ? itemPrincipal : itemOutra).get(mc.f_91063_.f_109055_);
            return s instanceof ItemStack && !(st = (ItemStack)s).m_41619_() ? st.m_41720_() : null;
        }
        catch (IllegalAccessException ex) {
            return null;
        }
    }

    private static void segurarJogo(InteractionHand mao) {
        if (!MaoEstado.campos()) {
            return;
        }
        try {
            ItemInHandRenderer r = Minecraft.m_91087_().f_91063_.f_109055_;
            boolean principal = mao == InteractionHand.MAIN_HAND;
            (principal ? altura : alturaOutra).setFloat(r, 0.0f);
            (principal ? alturaAntes : alturaOutraAntes).setFloat(r, 0.0f);
        }
        catch (IllegalAccessException | IllegalArgumentException ex) {
            semCampos = true;
        }
    }

    public static void focoRemoto(int entidade, boolean ativo, boolean principal) {
        MaoEstado.mudarFoco(entidade, ativo, principal);
    }

    public static void focoLocal(boolean ativo, boolean principal) {
        LocalPlayer p = Minecraft.m_91087_().f_91074_;
        if (p == null) {
            return;
        }
        MaoEstado.mudarFoco(p.m_19879_(), ativo, principal);
        CBNetwork.sendToServer(new C2SFoco(ativo, principal));
    }

    private static void mudarFoco(int entidade, boolean ativo, boolean principal) {
        long agora;
        Foco f = FOCOS.get(entidade);
        if (f != null && f.ativo() == ativo && f.principal() == principal) {
            return;
        }
        long desde = agora = Util.m_137550_();
        if (f != null && f.ativo() != ativo) {
            float a = Math.min(1.0f, (float)(agora - f.desde()) / 1000.0f / 0.32f);
            desde = agora - (long)((1.0f - a) * 0.32f * 1000.0f);
        }
        FOCOS.put(entidade, new Foco(ativo, principal, desde));
    }

    static float foco(LivingEntity e, boolean principal) {
        Foco f = FOCOS.get(e.m_19879_());
        if (f == null || f.principal() != principal) {
            return 0.0f;
        }
        float a = MaoEstado.suave(Math.min(1.0f, (float)(Util.m_137550_() - f.desde()) / 1000.0f / 0.32f));
        if (f.ativo()) {
            return a;
        }
        if (a >= 1.0f) {
            FOCOS.remove(e.m_19879_());
        }
        return 1.0f - a;
    }

    static boolean emFoco(LivingEntity e) {
        return FOCOS.containsKey(e.m_19879_());
    }

    static Map<Integer, Inspecao> inspecoes() {
        return INSPECOES;
    }

    static int luzTerceira(LivingEntity e, AnimacaoMao.Conjunto c, boolean principal) {
        AnimacaoMao.Clipe clipe;
        Inspecao in = INSPECOES.get(e.m_19879_());
        AnimacaoMao.Clipe clipe2 = clipe = in == null ? null : c.p(MaoEstado.clipeInspecao(in.variacao()));
        if (in == null || clipe == null || in.principal() != principal) {
            return 0;
        }
        float t = (float)(Util.m_137550_() - in.inicio()) / 1000.0f;
        return t >= 0.0f && t < clipe.duracao ? clipe.nivelLuz(t) : 0;
    }

    public static void inspecaoRemota(int entidade, boolean principal, int variacao) {
        Entity entity;
        Minecraft mc = Minecraft.m_91087_();
        Item item = null;
        if (mc.f_91073_ != null && (entity = mc.f_91073_.m_6815_(entidade)) instanceof LivingEntity) {
            LivingEntity le = (LivingEntity)entity;
            ItemStack s = principal ? le.m_21205_() : le.m_21206_();
            item = s.m_41619_() ? null : s.m_41720_();
        }
        INSPECOES.put(entidade, new Inspecao(Util.m_137550_(), principal, variacao, item));
    }

    public static void limpar() {
        INSPECOES.clear();
        for (Lado l : new Lado[]{PRINCIPAL, SECUNDARIA}) {
            l.ativo = false;
            l.item = null;
            l.stack = ItemStack.f_41583_;
            l.slot = -2;
        }
    }

    public static void poseTerceira(LivingEntity e, AnimacaoMao.Conjunto c, boolean principal, Terceira out) {
        ItemStack segura;
        Inspecao in;
        AnimacaoMao.Clipe insp;
        AnimacaoMao.Clipe foco;
        float kf;
        long agora = Util.m_137550_();
        AnimacaoMao.Clipe segurar = c.t("segurar");
        out.braco.identity();
        out.braco2.identity();
        out.cabeca.identity();
        out.item.pos.zero();
        out.item.rot.identity();
        out.esquerdo = false;
        out.pecas.clear();
        if (segurar != null) {
            float ts = (float)((agora + (long)e.m_19879_() * 977L) % Math.max(1L, (long)(segurar.duracao * 1000.0f))) / 1000.0f;
            out.braco.set((Quaternionfc)segurar.osso((String)"braco", (float)ts, (AnimacaoMao.Pose)MaoEstado.T3).rot);
            out.braco2.set((Quaternionfc)segurar.osso((String)"braco2", (float)ts, (AnimacaoMao.Pose)MaoEstado.T3).rot);
            out.cabeca.set((Quaternionfc)segurar.osso((String)"cabeca", (float)ts, (AnimacaoMao.Pose)MaoEstado.T3).rot);
            out.item.set(segurar.osso("item", ts, T3));
            out.esquerdo = segurar.tem("braco2");
        }
        float f = kf = (foco = c.t("foco")) == null ? 0.0f : MaoEstado.foco(e, principal);
        if (kf > 0.001f) {
            float tf = (float)((agora + (long)e.m_19879_() * 613L) % Math.max(1L, (long)(foco.duracao * 1000.0f))) / 1000.0f;
            out.braco.slerp((Quaternionfc)foco.osso((String)"braco", (float)tf, (AnimacaoMao.Pose)MaoEstado.T3).rot, kf);
            if (foco.tem("braco2")) {
                if (!out.esquerdo) {
                    out.braco2.identity();
                }
                out.braco2.slerp((Quaternionfc)foco.osso((String)"braco2", (float)tf, (AnimacaoMao.Pose)MaoEstado.T3).rot, kf);
                out.esquerdo = true;
            }
            out.cabeca.slerp((Quaternionfc)foco.osso((String)"cabeca", (float)tf, (AnimacaoMao.Pose)MaoEstado.T3).rot, kf);
            out.item.mistura(foco.osso("item", tf, T3), kf);
        }
        AnimacaoMao.Clipe clipe = insp = (in = INSPECOES.get(e.m_19879_())) == null ? null : c.t(MaoEstado.clipeInspecao(in.variacao()));
        if (insp == null && in != null) {
            insp = c.t("inspecionar");
        }
        if (in == null || insp == null || in.principal() != principal) {
            return;
        }
        float ti = (float)(agora - in.inicio()) / 1000.0f;
        ItemStack itemStack = segura = principal ? e.m_21205_() : e.m_21206_();
        if (ti >= insp.duracao || e.f_20911_ || in.item() != null && (segura.m_41619_() || segura.m_41720_() != in.item())) {
            INSPECOES.remove(e.m_19879_());
            return;
        }
        float a = MaoEstado.suave(Math.min(ti, insp.duracao - ti) / 0.15f);
        out.braco.slerp((Quaternionfc)insp.osso((String)"braco", (float)ti, (AnimacaoMao.Pose)MaoEstado.T3).rot, a);
        if (insp.tem("braco2")) {
            out.braco2.slerp((Quaternionfc)insp.osso((String)"braco2", (float)ti, (AnimacaoMao.Pose)MaoEstado.T3).rot, a);
            out.esquerdo = true;
        }
        out.cabeca.slerp((Quaternionfc)insp.osso((String)"cabeca", (float)ti, (AnimacaoMao.Pose)MaoEstado.T3).rot, a);
        out.item.mistura(insp.osso("item", ti, T3), a);
        for (String nome : c.pecas().keySet()) {
            String osso = "peca_" + nome;
            if (!insp.tem(osso)) continue;
            out.pecas.put(osso, MaoEstado.repouso(c, osso, c.escala3p(), new AnimacaoMao.Pose()).mistura(insp.osso(osso, ti, T3), a));
        }
    }

    static {
        FOCOS = new HashMap<Integer, Foco>();
        INSPECOES = new HashMap<Integer, Inspecao>();
        T3 = new AnimacaoMao.Pose();
    }

    public static final class Lado {
        boolean ativo;
        @Nullable
        Item item;
        ItemStack stack = ItemStack.f_41583_;
        int slot = -2;
        String clipe = "parado";
        long inicio;
        final AnimacaoMao.Pose deBraco = new AnimacaoMao.Pose();
        final AnimacaoMao.Pose deBraco2 = new AnimacaoMao.Pose();
        final AnimacaoMao.Pose deItem = new AnimacaoMao.Pose();
        final Map<String, AnimacaoMao.Pose> dePecas = new HashMap<String, AnimacaoMao.Pose>();
        long misturaInicio;
        long misturaFim;
        final Mola umaMao = new Mola(2.2f, 0.85f, 0.0f);
        final Mola espaco = new Mola(2.4f, 0.8f, 0.0f);
        final Mola olhando = new Mola(2.6f, 0.9f, 0.0f);
        long nanosConviver;
        long ligarEm = -4611686018427387904L;
        boolean ligou = true;
    }

    public record Primeira(boolean visivel, int luz, boolean esquerdo) {
    }

    record Inspecao(long inicio, boolean principal, int variacao, @Nullable Item item) {
    }

    record Foco(boolean ativo, boolean principal, long desde) {
    }

    public static final class Terceira {
        public final Quaternionf braco = new Quaternionf();
        public final Quaternionf braco2 = new Quaternionf();
        public final Quaternionf cabeca = new Quaternionf();
        public final AnimacaoMao.Pose item = new AnimacaoMao.Pose();
        public boolean esquerdo;
        public final Map<String, AnimacaoMao.Pose> pecas = new HashMap<String, AnimacaoMao.Pose>();
    }
}

