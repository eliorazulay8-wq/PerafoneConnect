/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.util.FormattedCharSequence
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.CBSons;
import dev.cinebloco.CineBloco;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.channel.Channel;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.AjustesRetro;
import dev.cinebloco.client.gui.player.Retro;
import dev.cinebloco.screen.AccessMode;
import dev.cinebloco.screen.AudioMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FormattedCharSequence;

public final class AjustesRadio
extends AjustesRetro {
    private static final ResourceLocation FUNDO = CineBloco.id("textures/gui/retro/radio_ajustes.png");
    private static final int W = 428;
    private static final int H = 254;
    private static final int ALCANCE_X = 46;
    private static final int ALCANCE_Y = 132;
    private static final int ALCANCE_R = 12;
    private static final int ALCANCE_MIN = 2;
    private static final int ALCANCE_MAX = 96;
    private static final int CINZA = -6908260;
    private boolean girandoAlcance;
    private int rolaAmigos;
    private int rolaCanais;
    private float mudoPos = -1.0f;
    private float areaPos = -1.0f;
    private float saidaPos = -1.0f;
    private float modoPos = -1.0f;
    private long ultimoQuadro;

    public AjustesRadio(ScreenBlockEntity be, int permissions, boolean viaRemote, @Nullable Screen parent) {
        super(be, permissions, viaRemote, parent, 428, 254);
    }

    @Override
    AjustesRetro outra() {
        return new AjustesRadio(this.be, this.permissions, this.viaRemote, this.parent);
    }

    private static float para(float de, float alvo, float dt) {
        return de < 0.0f ? alvo : de + (alvo - de) * Math.min(1.0f, dt * 18.0f);
    }

    @Override
    void desenhar(GuiGraphics g) {
        Font f = this.f_96547_;
        long agora = System.currentTimeMillis();
        float dt = this.ultimoQuadro == 0L ? 0.0f : Math.min(0.1f, (float)(agora - this.ultimoQuadro) / 1000.0f);
        this.ultimoQuadro = agora;
        g.m_280509_(4, 6, 432, 260, 0x66000000);
        g.m_280163_(FUNDO, 0, 0, 0.0f, 0.0f, 428, 254, 428, 254);
        Retro.texto(g, f, AjustesRadio.t("aj.marca", new Object[0]), 26, 17, -13360622);
        Retro.texto(g, f, AjustesRadio.t("aj.modelo", new Object[0]), 30 + f.m_92895_(AjustesRadio.t("aj.marca", new Object[0])), 17, -9541540);
        Retro.texto(g, f, AjustesRadio.t("aj.nome", new Object[0]), 26, 27, -9541540);
        Retro.texto(g, f, Retro.cortar(f, this.be.displayName().getString(), 190 - f.m_92895_(AjustesRadio.t("aj.nome", new Object[0]))), 30 + f.m_92895_(AjustesRadio.t("aj.nome", new Object[0])), 27, -14141841);
        Retro.texto(g, f, Retro.cortar(f, AjustesRadio.t("aj.voltar", new Object[0]), 196), 26, 37, -9541540);
        float av = this.zona("virar", 362, 44, 412, 55, this::m_7379_, null, true);
        if (av > 0.01f) {
            g.m_280509_(363, 45, 411, 54, Draw.alpha(-1, 0.25f * av));
        }
        Retro.centro(g, f, AjustesRadio.t("aj.virar", new Object[0]), 387, 46, -13360622);
        this.som(g, f, dt);
        this.quemMexe(g, f, dt);
        this.antena(g, f);
    }

    private void som(GuiGraphics g, Font f, float dt) {
        boolean edit = this.canEdit;
        Retro.centro(g, f, AjustesRadio.t("aj.som", new Object[0]), 83, 65, -13360622);
        Retro.texto(g, f, AjustesRadio.t("aj.mudo", new Object[0]), 24, 82, this.draft.muted ? -3226968 : -6908260);
        Retro.peca(g, 124, 75, this.draft.muted ? Retro.ALAVANCA_ON : Retro.ALAVANCA_OFF);
        this.zona("mudo", 20, 76, 146, 97, () -> {
            this.draft.muted = !this.draft.muted;
            this.mudou();
        }, (Component)Component.m_237115_((String)"cinebloco.gui.mute"), edit);
        boolean area = this.draft.zone.custom;
        Retro.texto(g, f, AjustesRadio.t("aj.ouve", new Object[0]), 24, 104, -3226968);
        float parte = (float)(this.draft.audioRange - 2) / 94.0f;
        boolean perto = Math.hypot(this.mouseX - 46, this.mouseY - 132) <= 15.0;
        Retro.botao(g, 46.0f, 132.0f, 12.0f, -135.0f + 270.0f * Math.max(0.0f, Math.min(1.0f, parte)), this.hover("alcance").to(!area && edit && (perto || this.girandoAlcance) ? 1.0f : 0.0f));
        if (area) {
            g.m_280509_(30, 116, 63, 149, -1725421008);
        }
        Retro.etiqueta(g, f, 70, 126, area ? AjustesRadio.t("aj.na_area", new Object[0]) : AjustesRadio.t("aj.blocos", this.draft.audioRange), area ? -15461354 : -5625822, 0);
        Retro.texto(g, f, AjustesRadio.t("aj.onde", new Object[0]), 24, 151, -3226968);
        this.areaPos = AjustesRadio.para(this.areaPos, area ? 1.0f : 0.0f, dt);
        Retro.cursor(g, 24, 162, this.areaPos, 12);
        Retro.texto(g, f, Retro.cortar(f, AjustesRadio.t(area ? "aj.numa_area" : "aj.em_volta", new Object[0]), 92), 52, 162, -6908260);
        this.zona("onde", 20, 149, 146, 171, () -> this.areaDesenhada(!this.draft.zone.custom), (Component)Component.m_237115_((String)(area ? "cinebloco.zone.mode_area_tip" : "cinebloco.zone.mode_range_tip")), edit);
        float ad = this.zona("desenhar", 24, 174, 142, 188, this::abrirArea, (Component)Component.m_237115_((String)"cinebloco.settings.zone_edit_tip"), true);
        if (ad > 0.01f) {
            g.m_280509_(25, 175, 141, 187, Draw.alpha(-1, 0.25f * ad));
        }
        Retro.centro(g, f, AjustesRadio.t("aj.desenhar", new Object[0]), 83, 177, -13360622);
        boolean estereo = this.draft.audioMode == AudioMode.ESTEREO;
        Retro.texto(g, f, AjustesRadio.t("aj.saida", new Object[0]), 24, 196, -3226968);
        this.saidaPos = AjustesRadio.para(this.saidaPos, estereo ? 1.0f : 0.0f, dt);
        Retro.cursor(g, 24, 208, this.saidaPos, 12);
        Retro.texto(g, f, AjustesRadio.t(estereo ? "aj.estereo" : "aj.s3d", new Object[0]), 52, 208, -3226968);
        int ly = 219;
        for (FormattedCharSequence linha : f.m_92923_((FormattedText)Component.m_237115_((String)(estereo ? "cinebloco.retro.aj.estereo_desc" : "cinebloco.retro.aj.s3d_desc")), 160)) {
            if (ly > 228) break;
            Draw.text(g, f, linha, 24.0f, ly, -6908260, 0.75f);
            ly += 7;
        }
        this.zona("saida", 20, 194, 146, 217, () -> {
            this.draft.audioMode = this.draft.audioMode == AudioMode.ESTEREO ? AudioMode.ESPACIAL : AudioMode.ESTEREO;
            this.mudou();
        }, null, edit);
    }

    private void quemMexe(GuiGraphics g, Font f, float dt) {
        boolean emMais;
        int i;
        Retro.centro(g, f, AjustesRadio.t("aj.quem", new Object[0]), 223, 65, -13360622);
        Retro.texto(g, f, AjustesRadio.t("aj.dono", new Object[0]), 166, 80, -3226968);
        String dono = this.be.access().ownerName.isEmpty() ? "\u2014" : this.be.access().ownerName;
        Retro.centro(g, f, Retro.cortar(f, dono, 76), 238, 79, -13360622);
        int modo = this.be.access().mode.ordinal();
        String[] nomes = new String[]{AjustesRadio.t("aj.todos", new Object[0]), AjustesRadio.t("aj.so_tocar", new Object[0]), AjustesRadio.t("aj.so_dono", new Object[0])};
        String[] dicas = new String[]{"cinebloco.retro.aj.todos_dica", "cinebloco.retro.aj.so_tocar_dica", "cinebloco.retro.aj.so_dono_dica"};
        for (int i2 = 0; i2 < 3; ++i2) {
            int y = 98 + i2 * 11;
            int idx = i2;
            float a = this.zona("modo_" + i2, 162, y - 1, 276, y + 10, () -> this.modoDeAcesso(idx), (Component)Component.m_237115_((String)dicas[i2]), this.canManage);
            Retro.texto(g, f, nomes[i2], 166, y, i2 == modo ? -3226968 : Draw.mix(-6908260, -3226968, 0.6f * a));
        }
        this.modoPos = AjustesRadio.para(this.modoPos, modo, dt);
        int cy = 97 + Math.round(this.modoPos * 11.0f);
        Retro.caixa(g, 265, cy, 271, cy + 10, -3420717, -591878, -8749434);
        Retro.texto(g, f, AjustesRadio.t("aj.podem", new Object[0]), 171, 140, -13360622);
        ArrayList<Map.Entry<UUID, String>> amigos = new ArrayList<Map.Entry<UUID, String>>(this.be.access().trusted.entrySet());
        this.rolaAmigos = Math.max(0, Math.min(Math.max(0, amigos.size() - 4), this.rolaAmigos));
        if (amigos.isEmpty()) {
            Retro.texto(g, f, AjustesRadio.t("aj.ninguem", new Object[0]), 173, 151, -6646650);
        }
        for (i = 0; i < 4 && i + this.rolaAmigos < amigos.size(); ++i) {
            Map.Entry e = (Map.Entry)amigos.get(i + this.rolaAmigos);
            int y = 151 + i * 12;
            Retro.texto(g, f, Retro.cortar(f, (String)e.getValue(), 90), 173, y, -14141841);
            boolean em = this.canManage && this.dentro(this.mouseX, this.mouseY, 265, y - 1, 277, y + 9);
            Retro.simbolo(g, 'x', 268, y, em ? -6939110 : -9541540);
            UUID id = (UUID)e.getKey();
            this.zone("tirar_" + i, 265.0f, y - 1, 12.0f, 10.0f, () -> this.tirarAmigo(id), (Component)Component.m_237115_((String)"cinebloco.gui.remove"), this.canManage);
        }
        if (amigos.size() > 4) {
            Draw.text(g, f, AjustesRadio.t("aj.mais", amigos.size() - 4), 173.0f, 199.0f, -9541540, 0.75f, false);
        }
        for (i = 0; i < 6; ++i) {
            g.m_280509_(171 + i, 218 - i, 173 + i, 219 - i, -9541540);
        }
        this.campoDeTexto(g, this.campoAmigo, 181, 212, 82, AjustesRadio.t("aj.amigo_dica", new Object[0]), -14141841, -6646650);
        boolean pode = this.canManage && !this.campoAmigo.m_94155_().isBlank();
        boolean bl = emMais = pode && this.dentro(this.mouseX, this.mouseY, 265, 210, 277, 221);
        Retro.simbolo(g, '+', 268, 212, emMais ? -6939110 : (pode ? -13360622 : -6646650));
        this.zone("por_amigo", 265.0f, 210.0f, 12.0f, 11.0f, this::porAmigo, (Component)Component.m_237115_((String)"cinebloco.gui.add"), pode);
    }

    private void antena(GuiGraphics g, Font f) {
        String string;
        float zn;
        Channel cur = this.canal();
        boolean sintonizado = !this.be.channelId().isEmpty();
        boolean zapOk = sintonizado ? this.canControl : this.canEdit;
        Retro.centro(g, f, AjustesRadio.t("aj.antena", new Object[0]), 354, 65, -13360622);
        Retro.texto(g, f, AjustesRadio.t("aj.canal", new Object[0]), 304, 80, -3226968);
        float zp = this.zona("zap_prev", 350, 78, 361, 89, () -> this.zap(-1), (Component)Component.m_237115_((String)"cinebloco.gui.zap_prev"), zapOk);
        if (zp > 0.01f) {
            g.m_280509_(351, 79, 360, 88, Draw.alpha(-1, 0.3f * zp));
        }
        if ((zn = this.zona("zap_next", 364, 78, 375, 89, () -> this.zap(1), (Component)Component.m_237115_((String)"cinebloco.gui.zap_next"), zapOk)) > 0.01f) {
            g.m_280509_(365, 79, 374, 88, Draw.alpha(-1, 0.3f * zn));
        }
        if (sintonizado) {
            Retro.peca(g, 396, 81, Retro.LUZ_VERDE);
        }
        List<Channel> lista = this.canais();
        this.rolaCanais = Math.max(0, Math.min(Math.max(0, lista.size() - 4), this.rolaCanais));
        if (lista.isEmpty()) {
            int ly = 100;
            for (FormattedCharSequence linha : f.m_92923_((FormattedText)Component.m_237115_((String)"cinebloco.gui.channel.list_empty"), 100)) {
                if (ly > 144) break;
                g.m_280649_(f, linha, 304, ly, -6908260, false);
                ly += 10;
            }
        }
        for (int i = 0; i < 4 && i + this.rolaCanais < lista.size(); ++i) {
            Channel c = lista.get(i + this.rolaCanais);
            boolean este = c.id.equals(this.be.channelId());
            int y = 94 + i * 15;
            String id = c.id;
            float a = this.zona("canal_" + i, 304, y, 404, y + 13, () -> {
                if (!este) {
                    this.sintonizar(id);
                }
            }, null, this.canEdit);
            Retro.caixa(g, 304, y, 404, y + 13, este ? -338282 : Draw.mix(-988976, -1, 0.5f * a), -1304, -3753316);
            String itens = String.valueOf(c.program.size());
            Retro.texto(g, f, Retro.cortar(f, c.name, 84 - f.m_92895_(itens)), 308, y + 3, este ? -13360622 : -14141841);
            Retro.direita(g, f, itens, este ? 396 : 401, y + 3, -9541540);
            if (!este) continue;
            g.m_280509_(398, y + 2, 400, y + 11, -2734532);
        }
        this.campoDeTexto(g, this.campoCanal, 308, 160, 92, AjustesRadio.t("aj.canal_dica", new Object[0]), -14141841, -6646650);
        this.botao(g, f, "criar", 304, 174, 404, 187, AjustesRadio.t("aj.criar", new Object[0]), this::criarCanal, this.canEdit && !this.campoCanal.m_94155_().isBlank(), null);
        this.botao(g, f, "sair", 304, 191, 404, 204, AjustesRadio.t("aj.sair", new Object[0]), this::sairDoCanal, sintonizado && this.canEdit, null);
        boolean manda = this.mandaNoCanal(cur);
        if (cur == null) {
            string = AjustesRadio.t("aj.mexe", "\u2014");
        } else {
            Object[] objectArray = new Object[1];
            objectArray[0] = AjustesRadio.t(switch (cur.mode) {
                default -> throw new IncompatibleClassChangeError();
                case AccessMode.PUBLICO -> "aj.todos";
                case AccessMode.SO_CONTROLE -> "aj.so_tocar";
                case AccessMode.PRIVADO -> "aj.so_dono";
            }, new Object[0]);
            string = AjustesRadio.t("aj.mexe", objectArray);
        }
        String modo = string;
        this.botao(g, f, "modo_canal", 304, 208, 404, 221, modo, () -> this.modoDoCanal(cur, (cur.mode.ordinal() + 1) % AccessMode.values().length), manda, (Component)Component.m_237115_((String)"cinebloco.retro.aj.mexe_dica"));
        if (manda) {
            boolean armado = System.currentTimeMillis() < this.apagarArmadoAte;
            String texto = AjustesRadio.t(armado ? "certeza" : "aj.apagar", new Object[0]);
            int tw = f.m_92895_(texto) + 8;
            int tx = 354 - tw / 2;
            boolean em = this.dentro(this.mouseX, this.mouseY, tx, 224, tx + tw, 235);
            Retro.etiqueta(g, f, tx, 224, texto, armado || em ? -5625822 : -15461354, tw);
            this.zone("apagar", tx, 224.0f, tw, 11.0f, () -> this.apagarCanal(cur), null, true);
        }
    }

    private void botao(GuiGraphics g, Font f, String id, int x0, int y0, int x1, int y1, String nome, Runnable acao, boolean pode, @Nullable Component dica) {
        float a = this.zona(id, x0, y0, x1, y1, acao, dica, pode);
        if (a > 0.01f) {
            g.m_280509_(x0 + 1, y0 + 1, x1 - 1, y1 - 1, Draw.alpha(-1, 0.25f * a));
        }
        Retro.centro(g, f, Retro.cortar(f, nome, x1 - x0 - 6), (x0 + x1) / 2, y0 + 3, pode ? -13360622 : Draw.mix(-13360622, -3891116, 0.55f));
    }

    @Override
    boolean apertou(double mx, double my, int botao) {
        if (this.canEdit && !this.draft.zone.custom && Math.hypot(mx - 46.0, my - 132.0) <= 15.0) {
            this.girandoAlcance = true;
            this.arrastando = true;
            this.girar(mx, my);
            Retro.som((SoundEvent)CBSons.RADIO_VOLUME.get(), 0.4f);
            return true;
        }
        return false;
    }

    @Override
    boolean arrastou(double mx, double my) {
        if (!this.girandoAlcance) {
            return false;
        }
        this.girar(mx, my);
        return true;
    }

    @Override
    public boolean m_6348_(double mx, double my, int botao) {
        this.girandoAlcance = false;
        return super.m_6348_(mx, my, botao);
    }

    private void girar(double mx, double my) {
        if (Math.hypot(mx - 46.0, my - 132.0) < 3.0) {
            return;
        }
        double graus = Math.toDegrees(Math.atan2(mx - 46.0, -(my - 132.0)));
        int v = 2 + (int)Math.round(Math.max(0.0, Math.min(1.0, (graus + 135.0) / 270.0)) * 94.0);
        if (v != this.draft.audioRange) {
            this.draft.audioRange = v;
            this.mudou();
        }
    }

    @Override
    boolean rolou(double mx, double my, double delta) {
        if (this.canEdit && !this.draft.zone.custom && Math.hypot(mx - 46.0, my - 132.0) <= 18.0) {
            this.draft.audioRange = Math.max(2, Math.min(96, this.draft.audioRange + (delta > 0.0 ? 2 : -2)));
            this.mudou();
            return true;
        }
        if (this.dentro(mx, my, 166, 136, 280, 230)) {
            this.rolaAmigos -= (int)Math.signum(delta);
            return true;
        }
        if (this.dentro(mx, my, 296, 90, 412, 156)) {
            this.rolaCanais -= (int)Math.signum(delta);
            return true;
        }
        return false;
    }

    @Override
    void som(String zona) {
        if (zona.equals("virar")) {
            Retro.som((SoundEvent)CBSons.RADIO_PARAR.get(), 0.45f);
        } else {
            Retro.som((SoundEvent)CBSons.RADIO_VOLUME.get(), 0.5f);
        }
    }
}

