/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.math.Axis
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.util.FormattedCharSequence
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.client.gui.player;

import com.mojang.math.Axis;
import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.AjustesEmGrupos;
import dev.cinebloco.client.gui.player.AjustesProprios;
import dev.cinebloco.client.gui.player.Mesa;
import dev.cinebloco.client.gui.player.PeleProjetor;
import dev.cinebloco.client.gui.player.Sala;
import dev.cinebloco.client.gui.player.SettingsScreen;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.net.C2SControl;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaProgram;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

public final class AjustesProjetor
extends AjustesEmGrupos {
    private static final int IX = 62;
    private static final int IY = 10;
    private static final int IW = 416;
    private static final int IH = 234;
    private static final int IX1 = 478;
    private static final int IY1 = 244;
    private static final int PX = 68;
    private static final int PY = 16;
    private static final int PW = 404;
    private static final int PH = 222;
    private static final int LATERAL = 104;
    private static final int C1X = 12;
    private static final int C2X = 336;
    private static final int CY = 262;
    private static final int CW = 192;
    private static final int CH = 58;
    private static final String[] PARTES = new String[]{"proj.aj.instalacao", "proj.aj.imagem", "pc.aj.som", "pc.aj.quem", "pc.aj.canais"};
    private static final Glifo[] GLIFOS = new Glifo[]{Glifo.PROJETOR, Glifo.SOL, Glifo.VOLUME, Glifo.PESSOA, Glifo.TRANSMITIR};
    private static final float[] PROPORCOES = new float[]{1.7777778f, 1.3333334f, 1.0f, 2.3333333f};
    private static final int BRANCO = -1;
    private static final int CLARO = -2565404;
    private static final int FRACO = -6644568;
    private final Anim luz = new Anim(4.0f);
    private final List<Passo> passos = new ArrayList<Passo>();
    private int parte;
    private boolean presas = true;
    private float proporcao;

    public AjustesProjetor(ScreenBlockEntity be, int permissions, boolean viaRemote, @Nullable Screen parent) {
        super(be, permissions, viaRemote, parent, 540, 330, true, -7562241, 182, 282, 38, 232);
        this.chave3d = "cinebloco.proj.aj.s3d_desc";
        this.proporcao = this.draft.width / Math.max(0.01f, this.draft.height);
    }

    @Override
    AjustesProprios outra() {
        AjustesProjetor a = new AjustesProjetor(this.be, this.permissions, this.viaRemote, this.parent);
        a.parte = this.parte;
        return a;
    }

    private static String tp(String chave, Object ... a) {
        return Component.m_237110_((String)("cinebloco." + chave), (Object[])a).getString();
    }

    @Override
    void desenhar(GuiGraphics g) {
        Font f = this.f_96547_;
        long agora = System.currentTimeMillis();
        this.comecar();
        this.passos.clear();
        boolean ligado = this.be.isOn();
        float forca = this.luz.to(ligado ? 1.0f : 0.0f);
        Sala.fundo(g);
        Sala.luz(g, forca, agora);
        if (ligado) {
            g.m_280509_(62, 10, 478, 244, -16448250);
            ScreenRuntime.Content content = this.rt.content();
            if (content != null) {
                this.quadro(g, content, 62.0f, 10.0f, 416.0f, 234.0f, forca);
            }
        }
        Sala.aparelho(g, ligado, PeleProjetor.corDoPendrive(this.be), false, agora);
        Sala.painel(g, 68, 16, 404, 222, 0.9f);
        this.lateral(g, f);
        Mesa.negrito(g, f, AjustesProjetor.tp(PARTES[this.parte], new Object[0]), this.GX, 25, -1);
        switch (this.parte) {
            case 0: {
                this.parteInstalacao(g, f);
                break;
            }
            case 1: {
                this.parteTela(g, f);
                break;
            }
            case 2: {
                this.parteSom(g, f);
                break;
            }
            case 3: {
                this.parteQuemMexe(g, f);
                break;
            }
            default: {
                this.parteCanais(g, f);
            }
        }
        this.cartaoDeVoltar(g, f);
        this.cartaoDoAparelho(g, f, ligado);
    }

    private void quadro(GuiGraphics g, ScreenRuntime.Content content, float x, float y, float w, float h, float forca) {
        float ta = (float)content.width() / (float)Math.max(1, content.height());
        float bw = w;
        float bh = w / ta;
        if (bh > h) {
            bh = h;
            bw = h * ta;
        }
        int b = Math.round(255.0f * Math.max(0.05f, Math.min(1.0f, this.draft.brightness)) * forca);
        Draw.texRound(g, content.texture(), x + (w - bw) / 2.0f, y + (h - bh) / 2.0f, bw, bh, 0.0f, this.draft.flipX ? 1.0f : 0.0f, this.draft.flipY ? 1.0f : 0.0f, this.draft.flipX ? 0.0f : 1.0f, this.draft.flipY ? 0.0f : 1.0f, 0xFF000000 | b << 16 | b << 8 | b);
    }

    private void lateral(GuiGraphics g, Font f) {
        int x = 68;
        int y = 16;
        Mesa.redondo(g, x + 1, y + 1, 104, 220, 4, -15395299);
        g.m_280509_(x + 104 - 3, y + 1, x + 104 + 1, y + 222 - 1, -15395299);
        g.m_280509_(x + 104 + 1, y + 1, x + 104 + 2, y + 222 - 1, 0x26FFFFFF);
        Mesa.pera(g, x + 9, y + 8, -7562241);
        Mesa.negrito(g, f, Mesa.cortarNegrito(f, this.be.displayName().getString(), 76), x + 20, y + 9, -1);
        String dono = this.be.access().ownerName.isEmpty() ? "\u2014" : this.be.access().ownerName;
        Mesa.glifo(g, Glifo.PESSOA, x + 8, y + 20, -6644568);
        Mesa.texto(g, f, Mesa.cortar(f, dono, 74), x + 21, y + 21, -6644568);
        g.m_280509_(x + 8, y + 34, x + 104 - 6, y + 35, 0x26FFFFFF);
        for (int i = 0; i < PARTES.length; ++i) {
            int ly = y + 40 + i * 18;
            int qual = i;
            float a = this.m.zona("parte_" + i, x + 4, ly, x + 104 - 2, ly + 17, () -> this.irPara(qual), null, true);
            if (i == this.parte) {
                Mesa.redondo(g, x + 4, ly, 98, 17, 5, -7562241);
            } else if (a > 0.01f) {
                Mesa.redondo(g, x + 4, ly, 98, 17, 5, Draw.alpha(-1, 0.09f * a));
            }
            int cor = i == this.parte ? -15724262 : -2565404;
            Mesa.glifo(g, GLIFOS[i], x + 10, ly + 4, cor);
            Mesa.texto(g, f, AjustesProjetor.tp(PARTES[i], new Object[0]), x + 24, ly + 5, cor);
        }
        Sala.tecla(this.m, g, f, "resize", x + 6, y + 222 - 22, 94, Glifo.TELA_CHEIA, AjustesProjetor.tp("proj.aj.na_parede", new Object[0]), this::ajustarNaParede, (Component)Component.m_237115_((String)"cinebloco.proj.ajustar_dica"), this.canEdit && this.be.type().resizable(), false);
    }

    private void irPara(int qual) {
        this.parte = qual;
        this.focar(null);
    }

    private void ajustarNaParede() {
        SettingsScreen s = new SettingsScreen(this.be, this.permissions, this.viaRemote, this.parent);
        s.resizeOnly();
        Minecraft.m_91087_().m_91152_((Screen)s);
    }

    private static float de16(float v) {
        return (float)Math.round(v * 16.0f) / 16.0f;
    }

    private static float entre(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    private void tamanho(float w, float h) {
        this.draft.width = AjustesProjetor.de16(AjustesProjetor.entre(w, 0.25f, 32.0f));
        this.draft.height = AjustesProjetor.de16(AjustesProjetor.entre(h, 0.25f, 32.0f));
        this.mudou();
    }

    private void mexer(char qual, int dir) {
        boolean fino = AjustesProjetor.m_96638_();
        float passo = fino ? 0.0625f : 0.25f;
        switch (qual) {
            case 'w': {
                float w = this.draft.width + (float)dir * passo;
                this.tamanho(w, this.presas ? w / this.proporcao : this.draft.height);
                break;
            }
            case 'h': {
                float h = this.draft.height + (float)dir * passo;
                this.tamanho(this.presas ? h * this.proporcao : this.draft.width, h);
                break;
            }
            case 'x': {
                this.draft.offsetX = AjustesProjetor.de16(AjustesProjetor.entre(this.draft.offsetX + (float)dir * passo, -32.0f, 32.0f));
                break;
            }
            case 'y': {
                this.draft.offsetY = AjustesProjetor.de16(AjustesProjetor.entre(this.draft.offsetY + (float)dir * passo, -32.0f, 32.0f));
                break;
            }
            case 'r': {
                this.draft.rotation = Mth.m_14177_((float)(this.draft.rotation + (float)(dir * (fino ? 1 : 5))));
                break;
            }
            default: {
                this.draft.projectionDistance = AjustesProjetor.entre(this.draft.projectionDistance + (float)dir * (fino ? 0.1f : 0.5f), 0.1f, 32.0f);
                this.draft.autoFoco = false;
            }
        }
        this.mudou();
    }

    private void passo(GuiGraphics g, Font f, String id, int x, int y, int w, String valor, char qual, boolean pode) {
        Mesa.caixa(g, x, y, w, 12, 3, this.m.campo, this.m.campoBorda);
        this.m.botaoGlifo(g, id + "_menos", Glifo.VOLTAR, x + 2, y + 2, () -> this.mexer(qual, -1), null, pode, false, this.m.texto);
        this.m.botaoGlifo(g, id + "_mais", Glifo.SEGUIR, x + w - 11, y + 2, () -> this.mexer(qual, 1), null, pode, false, this.m.texto);
        Mesa.centro(g, f, valor, x + w / 2, y + 2, pode ? this.m.texto : this.m.apagado);
        this.passos.add(new Passo(x, y, w, pode, d -> this.mexer(qual, d)));
    }

    private void parteInstalacao(GuiGraphics g, Font f) {
        boolean edit = this.canEdit;
        int y = this.TOPO;
        int fim = this.GX + this.GW - 8;
        int para = ScreenBlock.Projetor.posicaoDe(this.be.m_58900_());
        this.desenho(g, f, y, para);
        int y2 = this.grupo(g, y += 64, 2);
        this.rotulo(g, f, AjustesProjetor.tp("proj.aj.tamanho", new Object[0]), y + 1, edit);
        this.passo(g, f, "alt", fim - 58, y + 3, 58, PeleProjetor.num(this.draft.height, 2), 'h', edit);
        float ap = this.m.zona("prender", fim - 74, y + 2, fim - 60, y + 15, () -> {
            this.presas = !this.presas;
            this.proporcao = this.draft.width / Math.max(0.01f, this.draft.height);
        }, (Component)Component.m_237115_((String)(this.presas ? "cinebloco.settings.lock_ratio_on" : "cinebloco.settings.lock_ratio_off")), edit);
        if (this.presas) {
            g.m_280509_(fim - 72, y + 8, fim - 62, y + 9, edit ? -7562241 : this.m.apagado);
            g.m_280509_(fim - 72, y + 6, fim - 71, y + 11, edit ? -7562241 : this.m.apagado);
            g.m_280509_(fim - 63, y + 6, fim - 62, y + 11, edit ? -7562241 : this.m.apagado);
        } else {
            g.m_280509_(fim - 72, y + 8, fim - 69, y + 9, Draw.mix(this.m.apagado, this.m.texto, ap));
            g.m_280509_(fim - 65, y + 8, fim - 62, y + 9, Draw.mix(this.m.apagado, this.m.texto, ap));
        }
        this.passo(g, f, "larg", fim - 134, y + 3, 58, PeleProjetor.num(this.draft.width, 2), 'w', edit);
        ScreenRuntime.Content c = this.rt.content();
        float midia = c != null && c.width() > 0 && c.height() > 0 ? (float)c.width() / (float)c.height() : 0.0f;
        float agora = this.draft.width / Math.max(0.01f, this.draft.height);
        int qual = -1;
        for (int i2 = 0; i2 < PROPORCOES.length; ++i2) {
            if (qual >= 0 || !(Math.abs(agora - PROPORCOES[i2]) < 0.02f)) continue;
            qual = i2;
        }
        if (qual < 0 && midia > 0.0f && Math.abs(agora - midia) < 0.02f) {
            qual = PROPORCOES.length;
        }
        this.abasDaLinha(g, f, "prop", AjustesProjetor.tp("proj.aj.proporcao", new Object[0]), y + 1 + 16, 190, new String[]{"16:9", "4:3", "1:1", "21:9", AjustesProjetor.tp("proj.aj.midia", new Object[0])}, qual, i -> {
            float p;
            float f = p = i < PROPORCOES.length ? PROPORCOES[i] : midia;
            if (p <= 0.0f) {
                return;
            }
            this.proporcao = p;
            this.tamanho(this.draft.width, this.draft.width / p);
        }, edit);
        y = y2;
        y2 = this.grupo(g, y, 1);
        this.rotulo(g, f, AjustesProjetor.tp("proj.aj.posicao", new Object[0]), y + 1, edit);
        this.passo(g, f, "giro", fim - 50, y + 3, 50, Math.round(this.draft.rotation) + "\u00b0", 'r', edit);
        Mesa.glifo(g, Glifo.VIRAR, fim - 62, y + 4, this.m.fraco);
        this.passo(g, f, "py", fim - 122, y + 3, 54, PeleProjetor.num(this.draft.offsetY, 2), 'y', edit);
        Mesa.direita(g, f, "Y", fim - 125, y + 5, this.m.fraco);
        this.passo(g, f, "px", fim - 190, y + 3, 54, PeleProjetor.num(this.draft.offsetX, 2), 'x', edit);
        Mesa.direita(g, f, "X", fim - 193, y + 5, this.m.fraco);
        y = y2;
        this.grupo(g, y, 3);
        float d = this.draft.projectionDistance;
        this.barra(g, f, "dist", AjustesProjetor.tp("proj.aj.distancia", new Object[0]), y + 1, d / 32.0f, AjustesProjetor.tp("pc.aj.blocos", PeleProjetor.num(d, 1)), edit, p -> {
            this.draft.projectionDistance = Math.max(0.1f, (float)Math.round(p.floatValue() * 64.0f) / 2.0f);
            this.draft.autoFoco = false;
            this.mudou();
        }, dir -> this.mexer('d', dir));
        this.interruptorDaLinha(g, f, "foco", Component.m_237115_((String)"cinebloco.settings.auto_foco").getString(), y + 1 + 16, this.draft.autoFoco, () -> {
            this.draft.autoFoco = !this.draft.autoFoco;
            this.mudou();
        }, edit);
        this.abasDaLinha(g, f, "projetar", AjustesProjetor.tp("proj.aj.projetar", new Object[0]), y + 1 + 32, 216, new String[]{AjustesProjetor.tp("settings.projetar_frente", new Object[0]), AjustesProjetor.tp("settings.projetar_teto", new Object[0]), AjustesProjetor.tp("settings.projetar_chao", new Object[0])}, para, i -> CBNetwork.sendToServer(new C2SControl(this.be.m_58899_(), ControlAction.POSICAO, i)), edit);
    }

    private void desenho(GuiGraphics g, Font f, int y, int para) {
        ScreenRuntime.Content content;
        Mesa.caixa(g, this.GX, y, this.GW, 58, 4, -15395299, this.m.fio);
        int meio = this.GX + 146;
        g.m_280509_(meio, y + 6, meio + 1, y + 52, this.m.fio);
        int ax = this.GX + 8;
        int ay = y + 6;
        int aw = 130;
        int ah = 34;
        float longe = 26.0f + Math.min(1.0f, this.draft.projectionDistance / 16.0f) * (float)(aw - 34);
        float meiaAltura = AjustesProjetor.entre(this.draft.height * 2.4f, 4.0f, (float)ah / 2.0f - 1.0f);
        int luzCor = Draw.alpha(-3616001, this.be.isOn() ? 0.34f : 0.12f);
        int fio = -7697256;
        if (para == 0) {
            int py = ay + ah / 2;
            AjustesProjetor.aparelhinho(g, ax, py - 4);
            float wx = (float)ax + longe;
            Draw.convex(g, new float[]{ax + 17, py, wx, (float)py - meiaAltura, wx, (float)py + meiaAltura}, luzCor);
            g.m_280509_(Math.round(wx), ay, Math.round(wx) + 2, ay + ah, fio);
            g.m_280509_(Math.round(wx) - 1, Math.round((float)py - meiaAltura), Math.round(wx), Math.round((float)py + meiaAltura), -7562241);
        } else {
            float[] fArray;
            float ly;
            int px = ax + aw / 2 - 8;
            boolean teto = para == 1;
            int py = teto ? ay + ah - 9 : ay;
            AjustesProjetor.aparelhinho(g, px, py);
            float alcance = 8.0f + Math.min(1.0f, this.draft.projectionDistance / 16.0f) * (float)(ah - 20);
            float wy = teto ? (float)py - alcance + 2.0f : (float)(py + 9) + alcance - 2.0f;
            float meiaLargura = AjustesProjetor.entre(this.draft.width * 2.4f, 5.0f, (float)aw / 2.0f - 2.0f);
            float lx = px + 8;
            float f2 = ly = teto ? (float)py : (float)(py + 9);
            if (teto) {
                float[] fArray2 = new float[6];
                fArray2[0] = lx;
                fArray2[1] = ly;
                fArray2[2] = lx + meiaLargura;
                fArray2[3] = wy;
                fArray2[4] = lx - meiaLargura;
                fArray = fArray2;
                fArray2[5] = wy;
            } else {
                float[] fArray3 = new float[6];
                fArray3[0] = lx;
                fArray3[1] = ly;
                fArray3[2] = lx - meiaLargura;
                fArray3[3] = wy;
                fArray3[4] = lx + meiaLargura;
                fArray = fArray3;
                fArray3[5] = wy;
            }
            Draw.convex(g, fArray, luzCor);
            int iy = Math.round(wy) - (teto ? 2 : 0);
            g.m_280509_(ax, iy, ax + aw, iy + 2, fio);
            g.m_280509_(Math.round(lx - meiaLargura), iy + (teto ? 2 : -1), Math.round(lx + meiaLargura), iy + (teto ? 3 : 0), -7562241);
        }
        String ate = AjustesProjetor.tp(para == 1 ? "proj.aj.ate_teto" : (para == 2 ? "proj.aj.ate_chao" : "proj.aj.ate_parede"), PeleProjetor.num(this.draft.projectionDistance, 1));
        Mesa.texto(g, f, Mesa.cortar(f, ate, 134), ax, y + 44, -2565404);
        int bx = meio + 8;
        int by = y + 6;
        int bw = this.GX + this.GW - 8 - bx;
        int bh = 36;
        float k = Math.min((float)(bw - 22) / Math.max(this.draft.width, 6.0f), (float)(bh - 2) / Math.max(this.draft.height, 3.4f));
        int chao = by + bh;
        g.m_280509_(bx, chao, bx + bw, chao + 1, fio);
        int alto = Math.max(4, Math.round(2.0f * k));
        int hx = bx + 4;
        g.m_280509_(hx + 1, chao - alto, hx + 4, chao - alto + Math.max(2, alto / 4), -4604986);
        g.m_280509_(hx, chao - alto + Math.max(2, alto / 4), hx + 5, chao - alto / 3, -7697256);
        g.m_280509_(hx + 1, chao - alto / 3, hx + 2, chao, -7697256);
        g.m_280509_(hx + 3, chao - alto / 3, hx + 4, chao, -7697256);
        float iw = this.draft.width * k;
        float ih = this.draft.height * k;
        float cx = (float)(bx + 14) + (float)(bw - 14) / 2.0f + AjustesProjetor.entre(this.draft.offsetX * k, (float)(-bw) / 3.0f, (float)bw / 3.0f);
        float cy = (float)by + (float)bh / 2.0f - AjustesProjetor.entre(this.draft.offsetY * k, (float)(-bh) / 3.0f, (float)bh / 3.0f);
        this.escala.recortar(g, bx, by - 2, bx + bw, chao);
        g.m_280168_().m_85836_();
        g.m_280168_().m_252880_(cx, cy, 0.0f);
        g.m_280168_().m_252781_(Axis.f_252403_.m_252977_(this.draft.rotation));
        float x0 = -iw / 2.0f;
        float y0 = -ih / 2.0f;
        Draw.round(g, x0 - 1.0f, y0 - 1.0f, iw + 2.0f, ih + 2.0f, 0.0f, -7562241);
        Draw.round(g, x0, y0, iw, ih, 0.0f, -16448250);
        ScreenRuntime.Content content2 = content = this.be.isOn() ? this.rt.content() : null;
        if (content != null) {
            this.quadro(g, content, x0, y0, iw, ih, 1.0f);
        }
        g.m_280168_().m_85849_();
        g.m_280618_();
        Mesa.direita(g, f, PeleProjetor.num(this.draft.width, 2) + " \u00d7 " + PeleProjetor.num(this.draft.height, 2), this.GX + this.GW - 8, y + 44, -2565404);
    }

    private static void aparelhinho(GuiGraphics g, int x, int y) {
        g.m_280509_(x, y, x + 15, y + 8, -3552044);
        g.m_280509_(x, y, x + 15, y + 1, -855050);
        g.m_280509_(x + 15, y + 2, x + 17, y + 6, -14013384);
        g.m_280509_(x + 1, y + 8, x + 3, y + 9, -15724268);
        g.m_280509_(x + 12, y + 8, x + 14, y + 9, -15724268);
    }

    private void cartaoDeVoltar(GuiGraphics g, Font f) {
        Sala.painel(g, 12, 262, 192, 58, 0.78f);
        Mesa.glifo(g, Glifo.ENGRENAGEM, 20, 269, -7562241);
        Mesa.negrito(g, f, AjustesProjetor.tp("proj.aj.menu", new Object[0]), 33, 270, -1);
        int ly = 282;
        for (FormattedCharSequence linha : f.m_92923_((FormattedText)Component.m_237115_((String)"cinebloco.proj.aj.salva"), 176)) {
            if (ly > 292) break;
            g.m_280649_(f, linha, 20, ly, -6644568, false);
            ly += 10;
        }
        String voltar = AjustesProjetor.tp("proj.aj.voltar", new Object[0]);
        Sala.tecla(this.m, g, f, "voltar", 20, 301, f.m_92895_(voltar) + 23, Glifo.VOLTAR, voltar, this::m_7379_, null, true, true);
    }

    private void cartaoDoAparelho(GuiGraphics g, Font f, boolean ligado) {
        Sala.painel(g, 336, 262, 192, 58, 0.78f);
        int x = 344;
        int fim = 520;
        MediaProgram prog = this.rt.program();
        boolean tem = prog != null && prog.hasMedia();
        boolean tocando = tem && prog.clock().playing() && ligado;
        this.m.botaoGlifo(g, "next", Glifo.PROXIMO, fim - 9, 269, () -> this.controle(ControlAction.NEXT), (Component)Component.m_237115_((String)"cinebloco.gui.next"), this.canControl, false, -1);
        this.m.botaoGlifo(g, "toggle", tocando ? Glifo.PAUSA : Glifo.PLAY, fim - 23, 269, () -> this.controle(ControlAction.TOGGLE), (Component)Component.m_237115_((String)(tocando ? "cinebloco.player.pause" : "cinebloco.player.play")), this.canControl, false, -1);
        this.m.botaoGlifo(g, "prev", Glifo.ANTERIOR, fim - 37, 269, () -> this.controle(ControlAction.PREV), (Component)Component.m_237115_((String)"cinebloco.gui.prev"), this.canControl, false, -1);
        String nome = tem ? this.rt.title() : Component.m_237115_((String)(ligado ? "cinebloco.player.empty_title" : "cinebloco.proj.desligado")).getString();
        int corte = nome.indexOf(" \u2014 ");
        Mesa.negrito(g, f, Mesa.cortarNegrito(f, corte > 0 ? nome.substring(0, corte) : nome, fim - 44 - x), x, 270, -1);
        int ty = 285;
        int meio = 86;
        Sala.tecla(this.m, g, f, "area", x, ty, meio, Glifo.CAIXA, AjustesProjetor.tp("proj.area", new Object[0]), this::abrirArea, (Component)Component.m_237115_((String)"cinebloco.settings.zone_edit_tip"), true, false);
        Sala.tecla(this.m, g, f, "energia", x + meio + 4, ty, meio, Glifo.LIGAR, AjustesProjetor.tp(ligado ? "proj.desligar" : "proj.ligar", new Object[0]), () -> this.controle(ControlAction.POWER), null, this.canControl, !ligado);
    }

    @Override
    void desenharAviso(GuiGraphics g, Component aviso, boolean ok, long desde) {
        Sala.aviso(g, this.f_96547_, aviso, ok, desde, 270);
    }

    @Override
    void desenharDica(GuiGraphics g, String texto) {
        this.m.dica(g, this.f_96547_, texto, 0, 0, 540, 330);
    }

    @Override
    boolean apertou(double mx, double my, int botao) {
        return this.pegarBarra(mx, my);
    }

    @Override
    boolean rolou(double mx, double my, double delta) {
        if (this.parte == 0) {
            for (Passo p : this.passos) {
                if (!p.pode() || !this.dentro(mx, my, p.x(), p.y() - 2, p.x() + p.w(), p.y() + 14)) continue;
                p.passo().accept(delta > 0.0 ? 1 : -1);
                return true;
            }
        }
        return this.rolouNosGrupos(mx, my, delta, this.parte == 3, this.parte == 4);
    }

    @Override
    public boolean m_7933_(int tecla, int scan, int mods) {
        EditBox campo = this.campoFocado();
        if (campo == null) {
            if (tecla == 258) {
                this.irPara(Math.floorMod(this.parte + ((mods & 1) != 0 ? -1 : 1), PARTES.length));
                Sala.som();
                return true;
            }
            if (tecla == 32 && this.canControl) {
                this.controle(ControlAction.TOGGLE);
                return true;
            }
        }
        return super.m_7933_(tecla, scan, mods);
    }

    @Override
    void som(String zona) {
        Sala.som();
    }

    private record Passo(int x, int y, int w, boolean pode, IntConsumer passo) {
    }
}

