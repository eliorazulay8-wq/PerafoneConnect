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
 *  net.minecraft.util.FormattedCharSequence
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.channel.Channel;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.AjustesProprios;
import dev.cinebloco.client.gui.player.Mesa;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.net.C2SControl;
import dev.cinebloco.net.C2SWallOp;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.AudioMode;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.FitMode;
import dev.cinebloco.screen.RetroFilter;
import dev.cinebloco.screen.WallInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

abstract class AjustesEmGrupos
extends AjustesProprios {
    static final int LINHA = 16;
    final Mesa m;
    final int GX;
    final int GW;
    final int TOPO;
    final int FIM;
    String chave3d = "cinebloco.pc.aj.s3d_desc";
    boolean linhaDaParede = true;
    int rolaAmigos;
    int rolaCanais;
    final List<Barra> barras = new ArrayList<Barra>();
    @Nullable
    String barraPega;

    AjustesEmGrupos(ScreenBlockEntity be, int permissions, boolean viaRemote, @Nullable Screen parent, int w, int h, boolean escuro, int realce, int gx, int gw, int topo, int fim) {
        super(be, permissions, viaRemote, parent, w, h);
        this.m = new Mesa(this, escuro, realce);
        this.GX = gx;
        this.GW = gw;
        this.TOPO = topo;
        this.FIM = fim;
    }

    static String t(String chave, Object ... a) {
        return Component.m_237110_((String)("cinebloco.pc." + chave), (Object[])a).getString();
    }

    static int entre(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    void controle(ControlAction a) {
        CBNetwork.sendToServer(new C2SControl(this.be.m_58899_(), a, 0L));
    }

    void comecar() {
        this.barras.clear();
        this.campoAmigo.m_93674_(0);
        this.campoCanal.m_93674_(0);
    }

    int grupo(GuiGraphics g, int y, int linhas) {
        Mesa.caixa(g, this.GX, y, this.GW, linhas * 16 + 2, 4, this.m.grupo, this.m.fio);
        for (int i = 1; i < linhas; ++i) {
            g.m_280509_(this.GX + 8, y + i * 16, this.GX + this.GW - 8, y + i * 16 + 1, this.m.fio);
        }
        return y + linhas * 16 + 8;
    }

    void rotulo(GuiGraphics g, Font f, String nome, int y, boolean pode) {
        Mesa.texto(g, f, nome, this.GX + 8, y + 5, pode ? this.m.texto : this.m.apagado);
    }

    void barra(GuiGraphics g, Font f, String id, String nome, int y, float parteCheia, String valor, boolean pode, Consumer<Float> poe, IntConsumer passo) {
        this.rotulo(g, f, nome, y, pode);
        int x = this.GX + this.GW - 8 - 56 - 100;
        int by = y + 8;
        boolean viva = pode && (id.equals(this.barraPega) || this.dentro(this.mouseX, this.mouseY, x - 4, by - 6, x + 104, by + 7));
        this.m.barrinha(g, x, by, 100, parteCheia, pode, viva);
        Mesa.direita(g, f, valor, this.GX + this.GW - 8, y + 5, pode ? this.m.fraco : this.m.apagado);
        this.barras.add(new Barra(id, x, by, 100, pode, poe, passo));
    }

    void abasDaLinha(GuiGraphics g, Font f, String id, String nome, int y, int largura, String[] nomes, int escolhida, IntConsumer escolher, boolean pode) {
        this.rotulo(g, f, nome, y, pode);
        this.m.abas(g, f, id, this.GX + this.GW - 8 - largura, y + 2, largura, nomes, escolhida, escolher, pode, null);
    }

    void interruptorDaLinha(GuiGraphics g, Font f, String id, String nome, int y, boolean ligado, Runnable acao, boolean pode) {
        this.rotulo(g, f, nome, y, pode);
        this.m.interruptor(g, id, this.GX + this.GW - 8 - 16, y + 4, ligado, acao, pode);
    }

    void parteTela(GuiGraphics g, Font f) {
        boolean edit = this.canEdit;
        int y = this.TOPO;
        int brilho = Math.round(this.draft.brightness * 100.0f);
        int opac = Math.round(this.draft.opacity * 100.0f);
        int ve = this.draft.renderDistance;
        int y2 = this.grupo(g, y, 2);
        this.barra(g, f, "brilho", AjustesEmGrupos.t("aj.brilho", new Object[0]), y + 1, (float)(brilho - 5) / 95.0f, brilho + "%", edit, p -> {
            this.draft.brightness = (float)(5 + Math.round(p.floatValue() * 19.0f) * 5) / 100.0f;
            this.mudou();
        }, d -> {
            this.draft.brightness = (float)AjustesEmGrupos.entre(brilho + d * 5, 5, 100) / 100.0f;
            this.mudou();
        });
        this.barra(g, f, "opacidade", AjustesEmGrupos.t("aj.opacidade", new Object[0]), y + 1 + 16, (float)(opac - 5) / 95.0f, opac + "%", edit, p -> {
            this.draft.opacity = (float)(5 + Math.round(p.floatValue() * 19.0f) * 5) / 100.0f;
            this.mudou();
        }, d -> {
            this.draft.opacity = (float)AjustesEmGrupos.entre(opac + d * 5, 5, 100) / 100.0f;
            this.mudou();
        });
        y = y2;
        y2 = this.grupo(g, y, 5);
        String[] encaixes = new String[]{Component.m_237115_((String)"cinebloco.fit.ajustar").getString(), Component.m_237115_((String)"cinebloco.fit.preencher").getString(), Component.m_237115_((String)"cinebloco.fit.esticar").getString()};
        this.abasDaLinha(g, f, "fit", AjustesEmGrupos.t("aj.enquadrar", new Object[0]), y + 1, 180, encaixes, this.draft.fit.ordinal(), i -> {
            this.draft.fit = FitMode.byIndex(i);
            this.mudou();
        }, edit);
        String[] filtros = new String[]{AjustesEmGrupos.t("aj.filtro_nenhum", new Object[0]), "VHS", AjustesEmGrupos.t("aj.filtro_antigo", new Object[0])};
        this.abasDaLinha(g, f, "filtro", AjustesEmGrupos.t("aj.filtro", new Object[0]), y + 1 + 16, 180, filtros, Math.min(this.draft.retroFilter.ordinal(), 2), i -> {
            this.draft.retroFilter = RetroFilter.byIndex(i);
            this.mudou();
        }, edit);
        this.interruptorDaLinha(g, f, "suave", Component.m_237115_((String)"cinebloco.gui.smooth").getString(), y + 1 + 32, this.draft.smooth, () -> {
            this.draft.smooth = !this.draft.smooth;
            this.mudou();
        }, edit);
        this.interruptorDaLinha(g, f, "espelho_x", AjustesEmGrupos.t("aj.espelhar_x", new Object[0]), y + 1 + 48, this.draft.flipX, () -> {
            this.draft.flipX = !this.draft.flipX;
            this.mudou();
        }, edit);
        this.interruptorDaLinha(g, f, "espelho_y", AjustesEmGrupos.t("aj.espelhar_y", new Object[0]), y + 1 + 64, this.draft.flipY, () -> {
            this.draft.flipY = !this.draft.flipY;
            this.mudou();
        }, edit);
        y = y2;
        boolean parede = this.linhaDaParede && this.be.type().wallable();
        this.grupo(g, y, parede ? 2 : 1);
        this.barra(g, f, "ve", AjustesEmGrupos.t("aj.ve", new Object[0]), y + 1, (float)(ve - 16) / 112.0f, AjustesEmGrupos.t("aj.blocos", ve), edit, p -> {
            this.draft.renderDistance = 16 + Math.round(p.floatValue() * 28.0f) * 4;
            this.mudou();
        }, d -> {
            this.draft.renderDistance = AjustesEmGrupos.entre(ve + d * 4, 16, 128);
            this.mudou();
        });
        if (!parede) {
            return;
        }
        WallInfo wi = this.be.wall();
        this.rotulo(g, f, wi != null ? AjustesEmGrupos.t("aj.parede_de", wi.cols(), wi.rows()) : AjustesEmGrupos.t("aj.parede", new Object[0]), y + 1 + 16, true);
        String nome = AjustesEmGrupos.t(wi != null ? "aj.parede_desfazer" : "aj.parede_formar", new Object[0]);
        int bw = f.m_92895_(nome) + 14;
        this.m.botao(g, f, "parede", this.GX + this.GW - 8 - bw, y + 3 + 16, bw, nome, 0, () -> CBNetwork.sendToServer(new C2SWallOp(this.be.m_58899_(), wi == null)), (Component)(wi == null ? Component.m_237115_((String)"cinebloco.gui.wall.hint") : null), edit);
    }

    void parteSom(GuiGraphics g, Font f) {
        boolean edit = this.canEdit;
        int y = this.TOPO;
        int vol = Math.round(this.draft.volume * 100.0f);
        int alc = this.draft.audioRange;
        int y2 = this.grupo(g, y, 2);
        this.barra(g, f, "volume", Component.m_237115_((String)"cinebloco.gui.volume").getString(), y + 1, (float)vol / 100.0f, vol + "%", edit, p -> {
            this.draft.volume = (float)(Math.round(p.floatValue() * 20.0f) * 5) / 100.0f;
            this.mudou();
        }, d -> {
            this.draft.volume = (float)AjustesEmGrupos.entre(vol + d * 5, 0, 100) / 100.0f;
            this.mudou();
        });
        this.interruptorDaLinha(g, f, "mudo", Component.m_237115_((String)"cinebloco.gui.mute").getString(), y + 1 + 16, this.draft.muted, () -> {
            this.draft.muted = !this.draft.muted;
            this.mudou();
        }, edit);
        y = y2;
        y2 = this.grupo(g, y, 3);
        boolean area = this.draft.zone.custom;
        this.abasDaLinha(g, f, "onde", AjustesEmGrupos.t("aj.onde", new Object[0]), y + 1, 150, new String[]{AjustesEmGrupos.t("aj.em_volta", new Object[0]), AjustesEmGrupos.t("aj.numa_area", new Object[0])}, area ? 1 : 0, i -> this.areaDesenhada(i == 1), edit);
        if (area) {
            this.rotulo(g, f, AjustesEmGrupos.t("aj.alcance", new Object[0]), y + 1 + 16, false);
            Mesa.direita(g, f, AjustesEmGrupos.t("aj.pela_area", new Object[0]), this.GX + this.GW - 8, y + 6 + 16, this.m.fraco);
        } else {
            this.barra(g, f, "alcance", AjustesEmGrupos.t("aj.alcance", new Object[0]), y + 1 + 16, (float)(alc - 2) / 94.0f, AjustesEmGrupos.t("aj.blocos", alc), edit, p -> {
                this.draft.audioRange = 2 + Math.round(p.floatValue() * 47.0f) * 2;
                this.mudou();
            }, d -> {
                this.draft.audioRange = AjustesEmGrupos.entre(alc + d * 2, 2, 96);
                this.mudou();
            });
        }
        this.rotulo(g, f, Component.m_237115_((String)"cinebloco.zone.title").getString(), y + 1 + 32, true);
        String desenhar = AjustesEmGrupos.t("aj.desenhar", new Object[0]);
        int bw = f.m_92895_(desenhar) + 14;
        this.m.botao(g, f, "desenhar", this.GX + this.GW - 8 - bw, y + 3 + 32, bw, desenhar, 0, this::abrirArea, (Component)Component.m_237115_((String)"cinebloco.settings.zone_edit_tip"), true);
        y = y2;
        boolean estereo = this.draft.audioMode == AudioMode.ESTEREO;
        Mesa.caixa(g, this.GX, y, this.GW, 42, 4, this.m.grupo, this.m.fio);
        this.abasDaLinha(g, f, "saida", AjustesEmGrupos.t("aj.saida", new Object[0]), y + 1, 150, new String[]{Component.m_237115_((String)"cinebloco.audio.espacial").getString(), Component.m_237115_((String)"cinebloco.audio.estereo").getString()}, estereo ? 1 : 0, i -> {
            this.draft.audioMode = AudioMode.byIndex(i);
            this.mudou();
        }, edit);
        int ly = y + 16 + 3;
        for (FormattedCharSequence linha : f.m_92923_((FormattedText)Component.m_237115_((String)(estereo ? "cinebloco.settings.stereo_desc" : this.chave3d)), this.GW - 16)) {
            if (ly > y + 16 + 14) break;
            g.m_280649_(f, linha, this.GX + 8, ly, this.m.fraco, false);
            ly += 10;
        }
    }

    void parteQuemMexe(GuiGraphics g, Font f) {
        int i;
        Object dono;
        int y = this.TOPO;
        Object object = dono = this.be.access().ownerName.isEmpty() ? "\u2014" : this.be.access().ownerName;
        if (this.be.access().isOwner(this.me)) {
            dono = (String)dono + " " + Component.m_237115_((String)"cinebloco.settings.you").getString();
        }
        int modo = this.be.access().mode.ordinal();
        Mesa.caixa(g, this.GX, y, this.GW, 48, 4, this.m.grupo, this.m.fio);
        g.m_280509_(this.GX + 8, y + 16, this.GX + this.GW - 8, y + 16 + 1, this.m.fio);
        this.rotulo(g, f, AjustesEmGrupos.t("aj.dono", new Object[0]), y + 1, true);
        Mesa.direita(g, f, Mesa.cortar(f, (String)dono, 150), this.GX + this.GW - 8, y + 6, this.m.fraco);
        this.abasDaLinha(g, f, "acesso", AjustesEmGrupos.t("aj.acesso", new Object[0]), y + 1 + 16, 186, new String[]{AjustesEmGrupos.t("aj.todos", new Object[0]), AjustesEmGrupos.t("aj.so_tocar", new Object[0]), AjustesEmGrupos.t("aj.so_dono", new Object[0])}, modo, this::modoDeAcesso, this.canManage);
        Mesa.texto(g, f, Mesa.cortar(f, AjustesEmGrupos.t((new String[]{"aj.todos_dica", "aj.so_tocar_dica", "aj.so_dono_dica"})[modo], new Object[0]), this.GW - 16), this.GX + 8, y + 32 + 4, this.m.fraco);
        Mesa.texto(g, f, AjustesEmGrupos.t("aj.amigos", new Object[0]), this.GX + 2, y += 56, this.m.fraco);
        ArrayList<Map.Entry<UUID, String>> amigos = new ArrayList<Map.Entry<UUID, String>>(this.be.access().trusted.entrySet());
        int vis = 4;
        this.rolaAmigos = AjustesEmGrupos.entre(this.rolaAmigos, 0, Math.max(0, amigos.size() - vis));
        int linhas = Math.max(1, Math.min(vis, amigos.size()));
        Mesa.caixa(g, this.GX, y += 11, this.GW, (linhas + 1) * 16 + 2, 4, this.m.grupo, this.m.fio);
        for (i = 1; i <= linhas; ++i) {
            g.m_280509_(this.GX + 8, y + i * 16, this.GX + this.GW - 8, y + i * 16 + 1, this.m.fio);
        }
        if (amigos.isEmpty()) {
            Mesa.texto(g, f, AjustesEmGrupos.t("aj.ninguem", new Object[0]), this.GX + 8, y + 5, this.m.apagado);
        }
        for (i = 0; i < linhas && i + this.rolaAmigos < amigos.size(); ++i) {
            Map.Entry e = (Map.Entry)amigos.get(i + this.rolaAmigos);
            int ly = y + 1 + i * 16;
            Mesa.glifo(g, Glifo.PESSOA, this.GX + 8, ly + 3, this.m.fraco);
            Mesa.texto(g, f, Mesa.cortar(f, (String)e.getValue(), this.GW - 50), this.GX + 22, ly + 5, this.m.texto);
            UUID id = (UUID)e.getKey();
            this.m.botaoGlifo(g, "tirar_" + i, Glifo.FECHAR, this.GX + this.GW - 19, ly + 3, () -> this.tirarAmigo(id), (Component)Component.m_237115_((String)"cinebloco.gui.remove"), this.canManage, false, this.m.fraco);
        }
        if (amigos.size() > vis) {
            Mesa.direita(g, f, this.rolaAmigos + 1 + "\u2013" + (this.rolaAmigos + linhas) + " / " + amigos.size(), this.GX + this.GW - 2, y - 11, this.m.apagado);
        }
        int ly = y + 1 + linhas * 16;
        String por = Component.m_237115_((String)"cinebloco.gui.add").getString();
        int bw = f.m_92895_(por) + 14;
        this.m.campo(g, this.GX + 6, ly + 1, this.GW - 12 - bw - 4, 13, this.campoAmigo.m_93696_());
        this.campoDeTexto(g, this.campoAmigo, this.GX + 11, ly + 4, this.GW - 12 - bw - 14, AjustesEmGrupos.t("aj.amigo_dica", new Object[0]), this.canManage ? this.m.texto : this.m.apagado, this.m.apagado);
        this.m.botao(g, f, "por_amigo", this.GX + this.GW - 6 - bw, ly + 2, bw, por, 1, this::porAmigo, null, this.canManage && !this.campoAmigo.m_94155_().isBlank());
    }

    void parteCanais(GuiGraphics g, Font f) {
        boolean manda;
        Channel cur = this.canal();
        List<Channel> lista = this.canais();
        boolean sintonizado = !this.be.channelId().isEmpty();
        boolean zapOk = sintonizado ? this.canControl : this.canEdit;
        int y = this.TOPO;
        Mesa.caixa(g, this.GX, y, this.GW, 18, 4, this.m.grupo, this.m.fio);
        Mesa.glifo(g, Glifo.TRANSMITIR, this.GX + 8, y + 4, sintonizado ? this.m.realce : this.m.apagado);
        String onde = cur != null ? cur.name : (sintonizado ? Component.m_237115_((String)"cinebloco.gui.source.channel_missing").getString() : AjustesEmGrupos.t("aj.fora_de_canal", new Object[0]));
        String sair = AjustesEmGrupos.t("aj.sair", new Object[0]);
        int sw = f.m_92895_(sair) + 14;
        int rx = this.GX + this.GW - 8;
        if (sintonizado) {
            this.m.botao(g, f, "sair", rx - sw, y + 3, sw, sair, 0, this::sairDoCanal, null, this.canEdit);
            rx -= sw + 6;
        }
        this.m.botaoGlifo(g, "zap_next", Glifo.SEGUIR, rx - 9, y + 5, () -> this.zap(1), (Component)Component.m_237115_((String)"cinebloco.gui.zap_next"), zapOk && !lista.isEmpty(), false, this.m.texto);
        this.m.botaoGlifo(g, "zap_prev", Glifo.VOLTAR, rx - 23, y + 5, () -> this.zap(-1), (Component)Component.m_237115_((String)"cinebloco.gui.zap_prev"), zapOk && !lista.isEmpty(), false, this.m.texto);
        Mesa.negrito(g, f, Mesa.cortarNegrito(f, onde, rx - 30 - (this.GX + 22)), this.GX + 22, y + 6, sintonizado ? this.m.texto : this.m.fraco);
        Mesa.texto(g, f, AjustesEmGrupos.t("aj.todos_os_canais", new Object[0]), this.GX + 2, y += 26, this.m.fraco);
        int vis = 4;
        this.rolaCanais = AjustesEmGrupos.entre(this.rolaCanais, 0, Math.max(0, lista.size() - vis));
        int linhas = Math.max(1, Math.min(vis, lista.size()));
        Mesa.caixa(g, this.GX, y += 11, this.GW, linhas * 16 + 2, 4, this.m.grupo, this.m.fio);
        if (lista.isEmpty()) {
            Mesa.texto(g, f, Mesa.cortar(f, AjustesEmGrupos.t("aj.sem_canais", new Object[0]), this.GW - 16), this.GX + 8, y + 5, this.m.apagado);
        }
        for (int i2 = 0; i2 < linhas && i2 + this.rolaCanais < lista.size(); ++i2) {
            Channel c = lista.get(i2 + this.rolaCanais);
            boolean este = c.id.equals(this.be.channelId());
            int ly = y + 1 + i2 * 16;
            String id = c.id;
            float a = this.m.zona("canal_" + i2, this.GX + 1, ly, this.GX + this.GW - 1, ly + 16, () -> {
                if (!este) {
                    this.sintonizar(id);
                }
            }, null, this.canEdit);
            if (este) {
                Mesa.redondo(g, this.GX + 2, ly + 1, this.GW - 4, 14, 3, Draw.alpha(this.m.realce, this.m.escuro ? 0.3f : 0.16f));
            } else if (a > 0.01f) {
                Mesa.redondo(g, this.GX + 2, ly + 1, this.GW - 4, 14, 3, Draw.alpha(this.m.escuro ? -1 : -16777216, 0.06f * a));
            }
            if (i2 > 0) {
                g.m_280509_(this.GX + 8, ly, this.GX + this.GW - 8, ly + 1, this.m.fio);
            }
            if (este) {
                Mesa.glifo(g, Glifo.CHECK, this.GX + 8, ly + 3, this.m.realce);
            }
            String itens = Component.m_237110_((String)"cinebloco.gui.channel.items", (Object[])new Object[]{c.program.size()}).getString();
            Mesa.texto(g, f, Mesa.cortar(f, c.name, this.GW - 40 - f.m_92895_(itens)), this.GX + 22, ly + 5, this.canEdit ? this.m.texto : this.m.apagado);
            Mesa.direita(g, f, itens, this.GX + this.GW - 8, ly + 5, this.m.fraco);
        }
        if (lista.size() > vis) {
            Mesa.direita(g, f, this.rolaCanais + 1 + "\u2013" + (this.rolaCanais + linhas) + " / " + lista.size(), this.GX + this.GW - 2, y - 11, this.m.apagado);
        }
        Mesa.caixa(g, this.GX, y += linhas * 16 + 10, this.GW, ((manda = this.mandaNoCanal(cur)) ? 3 : 1) * 16 + 2, 4, this.m.grupo, this.m.fio);
        String criar = AjustesEmGrupos.t("aj.criar", new Object[0]);
        int bw = f.m_92895_(criar) + 14;
        this.m.campo(g, this.GX + 6, y + 2, this.GW - 12 - bw - 4, 13, this.campoCanal.m_93696_());
        this.campoDeTexto(g, this.campoCanal, this.GX + 11, y + 5, this.GW - 12 - bw - 14, AjustesEmGrupos.t("aj.canal_dica", new Object[0]), this.canEdit ? this.m.texto : this.m.apagado, this.m.apagado);
        this.m.botao(g, f, "criar", this.GX + this.GW - 6 - bw, y + 3, bw, criar, 1, this::criarCanal, null, this.canEdit && !this.campoCanal.m_94155_().isBlank());
        if (manda) {
            g.m_280509_(this.GX + 8, y + 16, this.GX + this.GW - 8, y + 16 + 1, this.m.fio);
            g.m_280509_(this.GX + 8, y + 32, this.GX + this.GW - 8, y + 32 + 1, this.m.fio);
            this.abasDaLinha(g, f, "canal_modo", AjustesEmGrupos.t("aj.acesso", new Object[0]), y + 1 + 16, 186, new String[]{AjustesEmGrupos.t("aj.todos", new Object[0]), AjustesEmGrupos.t("aj.so_tocar", new Object[0]), AjustesEmGrupos.t("aj.so_dono", new Object[0])}, cur.mode.ordinal(), i -> this.modoDoCanal(cur, i), true);
            this.rotulo(g, f, AjustesEmGrupos.t("aj.seu_canal", new Object[0]), y + 1 + 32, true);
            boolean armado = System.currentTimeMillis() < this.apagarArmadoAte;
            String apagar = AjustesEmGrupos.t(armado ? "certeza" : "aj.apagar", new Object[0]);
            int aw = f.m_92895_(apagar) + 14;
            this.m.botao(g, f, "apagar", this.GX + this.GW - 8 - aw, y + 3 + 32, aw, apagar, 2, () -> this.apagarCanal(cur), null, true);
        }
    }

    @Nullable
    Barra barraEm(double mx, double my) {
        for (Barra b : this.barras) {
            if (!b.pode() || !this.dentro(mx, my, b.x() - 5, b.y() - 7, b.x() + b.w() + 5, b.y() + 8)) continue;
            return b;
        }
        return null;
    }

    boolean pegarBarra(double mx, double my) {
        Barra b = this.barraEm(mx, my);
        if (b == null) {
            return false;
        }
        this.barraPega = b.id();
        this.arrastando = true;
        b.poe().accept(Float.valueOf(Mesa.parteNaBarrinha(mx, b.x(), b.w())));
        this.som("barra");
        return true;
    }

    @Override
    boolean arrastou(double mx, double my) {
        if (this.barraPega == null) {
            return false;
        }
        for (Barra b : this.barras) {
            if (!b.id().equals(this.barraPega)) continue;
            b.poe().accept(Float.valueOf(Mesa.parteNaBarrinha(mx, b.x(), b.w())));
        }
        return true;
    }

    @Override
    public boolean m_6348_(double mx, double my, int botao) {
        this.barraPega = null;
        return super.m_6348_(mx, my, botao);
    }

    boolean rolouNosGrupos(double mx, double my, double delta, boolean amigos, boolean canais) {
        Barra b = this.barraEm(mx, my);
        if (b != null) {
            b.passo().accept(delta > 0.0 ? 1 : -1);
            return true;
        }
        if (amigos && this.dentro(mx, my, this.GX, this.TOPO + 48, this.GX + this.GW, this.FIM)) {
            this.rolaAmigos -= (int)Math.signum(delta);
            return true;
        }
        if (canais && this.dentro(mx, my, this.GX, this.TOPO + 28, this.GX + this.GW, this.FIM)) {
            this.rolaCanais -= (int)Math.signum(delta);
            return true;
        }
        return false;
    }

    record Barra(String id, int x, int y, int w, boolean pode, Consumer<Float> poe, IntConsumer passo) {
    }
}

