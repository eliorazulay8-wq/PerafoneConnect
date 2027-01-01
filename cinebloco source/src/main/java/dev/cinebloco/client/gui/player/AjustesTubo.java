/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.CBSons;
import dev.cinebloco.CineBloco;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.channel.Channel;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.player.AjustesRetro;
import dev.cinebloco.client.gui.player.PeleTubo;
import dev.cinebloco.client.gui.player.Retro;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.render.NoiseTexture;
import dev.cinebloco.item.TapeItem;
import dev.cinebloco.net.C2SControl;
import dev.cinebloco.net.C2STapeOp;
import dev.cinebloco.net.C2SWallOp;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.AudioMode;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.FitMode;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.RepeatMode;
import dev.cinebloco.screen.RetroFilter;
import dev.cinebloco.screen.WallInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class AjustesTubo
extends AjustesRetro {
    private static final ResourceLocation FUNDO = CineBloco.id("textures/gui/retro/tubo_menu.png");
    private static final int W = 366;
    private static final int H = 254;
    private static final int TX0 = 24;
    private static final int TY0 = 18;
    private static final int TX1 = 268;
    private static final int TY1 = 190;
    private static final int COL_X = 313;
    private static final int CANAL_Y = 46;
    private static final int CANAL_R = 16;
    private static final int VOL_Y = 92;
    private static final int VOL_R = 13;
    private static final int PARTES_X = 38;
    private static final int ITENS_X = 112;
    private static final int BARRA_X = 184;
    private static final int FIM_X = 256;
    private static final int LINHA_Y = 50;
    private static final int PASSO = 14;
    private static final int LINHAS = 8;
    private static final int BRANCO = -986896;
    private static final int SOMBRA = -16777216;
    private static final int APAGADO = -7563576;
    private static final int TRACO = -15451046;
    private static final int CORPO_VCR = -14935008;
    private static final String[] PARTES = new String[]{"mn.imagem", "mn.som", "aj.quem", "aj.canal"};
    private int parte;
    private int item;
    private int rolagem;
    private List<Linha> linhas = List.of();
    private int barraPega = -1;
    private boolean girandoVolume;
    private int mouseAntesX = -1;
    private int mouseAntesY = -1;
    private float canalPos = -1.0f;
    private long ultimoQuadro;
    private String apertada = "";
    private long apertadaEm;

    public AjustesTubo(ScreenBlockEntity be, int permissions, boolean viaRemote, @Nullable Screen parent) {
        super(be, permissions, viaRemote, parent, 366, 254);
    }

    @Override
    AjustesRetro outra() {
        AjustesTubo a = new AjustesTubo(this.be, this.permissions, this.viaRemote, this.parent);
        a.parte = this.parte;
        a.item = this.item;
        return a;
    }

    @Override
    boolean avisoNaTela() {
        return true;
    }

    private static Linha barra(String id, String rotulo, String valor, float parte, boolean pode, IntConsumer muda, Consumer<Float> poe) {
        return new Linha(id, rotulo, Tipo.BARRA, valor, Math.max(0.0f, Math.min(1.0f, parte)), pode, muda, poe, null, null);
    }

    private static Linha escolha(String id, String rotulo, String valor, boolean pode, IntConsumer muda) {
        return new Linha(id, rotulo, Tipo.ESCOLHA, valor, 0.0f, pode, muda, null, null, null);
    }

    private static Linha acao(String id, String rotulo, String valor, boolean pode, Runnable faz) {
        return new Linha(id, rotulo, Tipo.ACAO, valor, 0.0f, pode, null, null, faz, null);
    }

    private static Linha texto(String rotulo, String valor) {
        return new Linha("", rotulo, Tipo.TEXTO, valor, 0.0f, true, null, null, null, null);
    }

    private static Linha campo(String id, String rotulo, EditBox campo, boolean pode) {
        return new Linha(id, rotulo, Tipo.CAMPO, "", 0.0f, pode, null, null, null, campo);
    }

    private static int entre(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private static String maiusculas(String s) {
        return s.toUpperCase(Locale.ROOT);
    }

    private List<Linha> montar() {
        ArrayList<Linha> l = new ArrayList<Linha>();
        switch (this.parte) {
            case 0: {
                this.parteImagem(l);
                break;
            }
            case 1: {
                this.parteSom(l);
                break;
            }
            case 2: {
                this.parteQuemMexe(l);
                break;
            }
            default: {
                this.parteCanal(l);
            }
        }
        return l;
    }

    private void parteImagem(List<Linha> l) {
        boolean edit = this.canEdit;
        int brilho = Math.round(this.draft.brightness * 100.0f);
        int opac = Math.round(this.draft.opacity * 100.0f);
        l.add(AjustesTubo.barra("brilho", AjustesTubo.t("mn.brilho", new Object[0]), String.valueOf(brilho), (float)(brilho - 5) / 95.0f, edit, d -> {
            this.draft.brightness = (float)AjustesTubo.entre(brilho + d * 5, 5, 100) / 100.0f;
            this.mudou();
        }, p -> {
            this.draft.brightness = (float)(5 + Math.round(p.floatValue() * 19.0f) * 5) / 100.0f;
            this.mudou();
        }));
        l.add(AjustesTubo.barra("opacidade", AjustesTubo.t("mn.opacidade", new Object[0]), String.valueOf(opac), (float)(opac - 5) / 95.0f, edit, d -> {
            this.draft.opacity = (float)AjustesTubo.entre(opac + d * 5, 5, 100) / 100.0f;
            this.mudou();
        }, p -> {
            this.draft.opacity = (float)(5 + Math.round(p.floatValue() * 19.0f) * 5) / 100.0f;
            this.mudou();
        }));
        l.add(AjustesTubo.escolha("enquadrar", AjustesTubo.t("mn.enquadrar", new Object[0]), AjustesTubo.maiusculas(Component.m_237115_((String)("cinebloco.fit." + this.draft.fit.name().toLowerCase(Locale.ROOT))).getString()), edit, d -> {
            this.draft.fit = FitMode.byIndex(Math.floorMod(this.draft.fit.ordinal() + d, FitMode.values().length));
            this.mudou();
        }));
        String[] filtros = new String[]{AjustesTubo.t("mn.sem", new Object[0]), "VHS", AjustesTubo.t("mn.antigo", new Object[0])};
        l.add(AjustesTubo.escolha("filtro", AjustesTubo.t("mn.filtro", new Object[0]), filtros[Math.min(this.draft.retroFilter.ordinal(), filtros.length - 1)], edit, d -> {
            this.draft.retroFilter = RetroFilter.byIndex(Math.floorMod(this.draft.retroFilter.ordinal() + d, RetroFilter.values().length));
            this.mudou();
        }));
        l.add(AjustesTubo.escolha("suavizar", AjustesTubo.t("mn.suavizar", new Object[0]), AjustesTubo.t(this.draft.smooth ? "mn.ligado" : "mn.desligado", new Object[0]), edit, d -> {
            this.draft.smooth = !this.draft.smooth;
            this.mudou();
        }));
        int esp = (this.draft.flipX ? 1 : 0) | (this.draft.flipY ? 2 : 0);
        String[] espelhos = new String[]{AjustesTubo.t("mn.nao", new Object[0]), AjustesTubo.t("mn.esp_lado", new Object[0]), AjustesTubo.t("mn.esp_alto", new Object[0]), AjustesTubo.t("mn.esp_dois", new Object[0])};
        l.add(AjustesTubo.escolha("espelhar", AjustesTubo.t("mn.espelhar", new Object[0]), espelhos[esp], edit, d -> {
            int n = Math.floorMod(esp + d, 4);
            this.draft.flipX = (n & 1) != 0;
            this.draft.flipY = (n & 2) != 0;
            this.mudou();
        }));
        int ve = this.draft.renderDistance;
        l.add(AjustesTubo.barra("ve", AjustesTubo.t("mn.ve", new Object[0]), String.valueOf(ve), (float)(ve - 16) / 112.0f, edit, d -> {
            this.draft.renderDistance = AjustesTubo.entre(ve + d * 4, 16, 128);
            this.mudou();
        }, p -> {
            this.draft.renderDistance = 16 + Math.round(p.floatValue() * 28.0f) * 4;
            this.mudou();
        }));
        WallInfo wi = this.be.wall();
        l.add(AjustesTubo.acao("parede", AjustesTubo.t(wi != null ? "mn.desfazer_parede" : "mn.formar_parede", new Object[0]), (String)(wi != null ? wi.cols() + "\u00d7" + wi.rows() : ""), edit, () -> CBNetwork.sendToServer(new C2SWallOp(this.be.m_58899_(), wi == null))));
    }

    private void parteSom(List<Linha> l) {
        boolean edit = this.canEdit;
        int vol = Math.round(this.draft.volume * 100.0f);
        l.add(AjustesTubo.barra("volume", AjustesTubo.t("volume", new Object[0]), String.valueOf(vol), (float)vol / 100.0f, edit, d -> this.volume(vol + d * 5), p -> this.volume(Math.round(p.floatValue() * 20.0f) * 5)));
        l.add(AjustesTubo.escolha("mudo", AjustesTubo.t("aj.mudo", new Object[0]), AjustesTubo.t(this.draft.muted ? "mn.sim" : "mn.nao", new Object[0]), edit, d -> {
            this.draft.muted = !this.draft.muted;
            this.mudou();
        }));
        boolean area = this.draft.zone.custom;
        int alc = this.draft.audioRange;
        if (area) {
            l.add(AjustesTubo.texto(AjustesTubo.t("aj.ouve", new Object[0]), AjustesTubo.t("aj.na_area", new Object[0])));
        } else {
            l.add(AjustesTubo.barra("alcance", AjustesTubo.t("aj.ouve", new Object[0]), String.valueOf(alc), (float)(alc - 2) / 94.0f, edit, d -> {
                this.draft.audioRange = AjustesTubo.entre(alc + d * 2, 2, 96);
                this.mudou();
            }, p -> {
                this.draft.audioRange = 2 + Math.round(p.floatValue() * 47.0f) * 2;
                this.mudou();
            }));
        }
        l.add(AjustesTubo.escolha("onde", AjustesTubo.t("aj.onde", new Object[0]), AjustesTubo.t(area ? "aj.numa_area" : "aj.em_volta", new Object[0]), edit, d -> this.areaDesenhada(!this.draft.zone.custom)));
        l.add(AjustesTubo.acao("desenhar", AjustesTubo.t("aj.desenhar", new Object[0]), "", true, this::abrirArea));
        l.add(AjustesTubo.escolha("saida", AjustesTubo.t("aj.saida", new Object[0]), AjustesTubo.t(this.draft.audioMode == AudioMode.ESTEREO ? "aj.estereo" : "aj.s3d", new Object[0]), edit, d -> {
            this.draft.audioMode = this.draft.audioMode == AudioMode.ESTEREO ? AudioMode.ESPACIAL : AudioMode.ESTEREO;
            this.mudou();
        }));
    }

    private void volume(int v) {
        this.draft.volume = (float)AjustesTubo.entre(v, 0, 100) / 100.0f;
        this.mudou();
    }

    private void parteQuemMexe(List<Linha> l) {
        Object dono;
        Object object = dono = this.be.access().ownerName.isEmpty() ? "\u2014" : this.be.access().ownerName;
        if (this.be.access().isOwner(this.me)) {
            dono = (String)dono + " " + Component.m_237115_((String)"cinebloco.settings.you").getString();
        }
        l.add(AjustesTubo.texto(AjustesTubo.t("aj.dono", new Object[0]), (String)dono));
        String[] modos = new String[]{AjustesTubo.t("aj.todos", new Object[0]), AjustesTubo.t("aj.so_tocar", new Object[0]), AjustesTubo.t("aj.so_dono", new Object[0])};
        int modo = this.be.access().mode.ordinal();
        l.add(AjustesTubo.escolha("acesso", AjustesTubo.t("mn.pode", new Object[0]), modos[modo], this.canManage, d -> this.modoDeAcesso(Math.floorMod(modo + d, modos.length))));
        l.add(AjustesTubo.campo("amigo", AjustesTubo.t("mn.amigo", new Object[0]), this.campoAmigo, this.canManage));
        ArrayList<Map.Entry<UUID, String>> amigos = new ArrayList<Map.Entry<UUID, String>>(this.be.access().trusted.entrySet());
        if (amigos.isEmpty()) {
            l.add(AjustesTubo.texto(AjustesTubo.t("mn.amigos", new Object[0]), AjustesTubo.t("mn.ninguem", new Object[0])));
        }
        for (int i = 0; i < amigos.size(); ++i) {
            UUID id = (UUID)((Map.Entry)amigos.get(i)).getKey();
            l.add(AjustesTubo.acao("tirar_" + i, (String)((Map.Entry)amigos.get(i)).getValue(), AjustesTubo.t("mn.tirar", new Object[0]), this.canManage, () -> this.tirarAmigo(id)));
        }
    }

    private void parteCanal(List<Linha> l) {
        Channel cur = this.canal();
        List<Channel> lista = this.canais();
        boolean sintonizado = !this.be.channelId().isEmpty();
        int achado = 0;
        for (int i = 0; i < lista.size(); ++i) {
            if (!lista.get((int)i).id.equals(this.be.channelId())) continue;
            achado = i + 1;
        }
        int qual = achado;
        String nome = cur != null ? cur.name : (sintonizado ? "?" : AjustesTubo.t("mn.nenhum", new Object[0]));
        l.add(AjustesTubo.escolha("canal", AjustesTubo.t("aj.canal", new Object[0]), nome, this.canEdit && !lista.isEmpty(), d -> {
            int n = Math.floorMod(qual + d, lista.size() + 1);
            if (n == 0) {
                this.sairDoCanal();
            } else {
                this.sintonizar(((Channel)lista.get((int)(n - 1))).id);
            }
        }));
        if (cur != null) {
            l.add(AjustesTubo.texto(AjustesTubo.t("mn.no_canal", new Object[0]), AjustesTubo.maiusculas(Component.m_237110_((String)"cinebloco.gui.channel.items", (Object[])new Object[]{cur.program.size()}).getString())));
        } else if (lista.isEmpty()) {
            l.add(AjustesTubo.texto(AjustesTubo.t("mn.sem_canais", new Object[0]), ""));
        }
        l.add(AjustesTubo.campo("canal_novo", AjustesTubo.t("mn.canal_novo", new Object[0]), this.campoCanal, this.canEdit));
        if (this.mandaNoCanal(cur)) {
            String[] modos = new String[]{AjustesTubo.t("aj.todos", new Object[0]), AjustesTubo.t("aj.so_tocar", new Object[0]), AjustesTubo.t("aj.so_dono", new Object[0])};
            l.add(AjustesTubo.escolha("canal_modo", AjustesTubo.t("mn.mexe_nele", new Object[0]), modos[cur.mode.ordinal()], true, d -> this.modoDoCanal(cur, Math.floorMod(cur.mode.ordinal() + d, modos.length))));
            boolean armado = System.currentTimeMillis() < this.apagarArmadoAte;
            l.add(AjustesTubo.acao("apagar", AjustesTubo.t("mn.apagar", new Object[0]), armado ? AjustesTubo.t("certeza", new Object[0]) : "", true, () -> this.apagarCanal(cur)));
        }
    }

    @Override
    void desenhar(GuiGraphics g) {
        Font f = this.f_96547_;
        long agora = System.currentTimeMillis();
        float dt = this.ultimoQuadro == 0L ? 0.0f : Math.min(0.1f, (float)(agora - this.ultimoQuadro) / 1000.0f);
        this.ultimoQuadro = agora;
        g.m_280163_(FUNDO, 0, 0, 0.0f, 0.0f, 366, 254, 366, 254);
        boolean ligado = this.be.isOn();
        MediaProgram prog = this.rt.program();
        this.campoAmigo.m_93674_(0);
        this.campoCanal.m_93674_(0);
        this.tubo(g, ligado);
        this.menu(g, f, prog, agora);
        this.coluna(g, f, prog, ligado, dt);
        this.videocassete(g, f, ligado, agora);
        this.mouseAntesX = this.mouseX;
        this.mouseAntesY = this.mouseY;
    }

    private void tubo(GuiGraphics g, boolean ligado) {
        ScreenRuntime.Content content;
        int w = 244;
        int h = 172;
        ScreenRuntime.Content content2 = content = ligado ? this.rt.content() : null;
        if (content != null) {
            float ta = (float)content.width() / (float)Math.max(1, content.height());
            float bw = w;
            float bh = (float)w / ta;
            if (bh > (float)h) {
                bh = h;
                bw = (float)h * ta;
            }
            int b = Math.round(255.0f * Math.max(0.05f, Math.min(1.0f, this.draft.brightness)));
            Draw.texRound(g, content.texture(), 24.0f + ((float)w - bw) / 2.0f, 18.0f + ((float)h - bh) / 2.0f, bw, bh, 0.0f, this.draft.flipX ? 1.0f : 0.0f, this.draft.flipY ? 1.0f : 0.0f, this.draft.flipX ? 0.0f : 1.0f, this.draft.flipY ? 0.0f : 1.0f, 0xFF000000 | b << 16 | b << 8 | b);
        } else if (ligado) {
            Draw.texRound(g, NoiseTexture.get(), 24.0f, 18.0f, w, h, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, -10855846);
        } else {
            g.m_280509_(24, 18, 268, 190, -16118770);
        }
        g.m_280509_(28, 22, 264, 186, Draw.alpha(-15588714, ligado ? 0.62f : 0.9f));
        PeleTubo.vidro(g, 24, 18, 268, 190, true);
    }

    private void menu(GuiGraphics g, Font f, @Nullable MediaProgram prog, long agora) {
        String titulo = AjustesTubo.t("mn.menu", new Object[0]);
        g.m_280056_(f, titulo, 37, 29, -16777216, false);
        g.m_280056_(f, titulo, 36, 28, -6054, false);
        g.m_280056_(f, titulo, 37, 28, -6054, false);
        String ch = "CH " + (prog == null || prog.size() == 0 ? "--" : String.format(Locale.ROOT, "%02d", prog.index() + 1));
        Retro.osd(g, f, ch, 256 - f.m_92895_(ch), 28);
        g.m_280509_(36, 40, 256, 41, -986896);
        g.m_280509_(36, 162, 256, 163, -986896);
        for (int i = 0; i < PARTES.length; ++i) {
            int y = 50 + i * 14;
            int qual = i;
            String nome = AjustesTubo.t(PARTES[i], new Object[0]);
            float a = this.zona("parte_" + i, 34, y - 2, 100, y + 10, () -> this.irParaParte(qual), null, true);
            if (i == this.parte) {
                g.m_280509_(34, y - 2, 100, y + 10, -986896);
                g.m_280056_(f, nome, 38, y, -15588714, false);
                continue;
            }
            Retro.osd(g, f, nome, 38, y, Draw.mix(-986896, -9506561, a), -16777216);
        }
        this.linhas = this.montar();
        int n = this.linhas.size();
        this.item = AjustesTubo.entre(this.item, 0, Math.max(0, n - 1));
        if (n > 0 && this.linhas.get(this.item).tipo() == Tipo.TEXTO) {
            this.item = this.proximo(this.item, 1);
        }
        if (this.item < this.rolagem) {
            this.rolagem = this.item;
        }
        if (this.item >= this.rolagem + 8) {
            this.rolagem = this.item - 8 + 1;
        }
        this.rolagem = AjustesTubo.entre(this.rolagem, 0, Math.max(0, n - 8));
        boolean mexeu = this.mouseX != this.mouseAntesX || this.mouseY != this.mouseAntesY;
        EditBox focado = this.campoFocado();
        for (int v = 0; v < 8 && v + this.rolagem < n; ++v) {
            int cor;
            boolean escolhida;
            int i = v + this.rolagem;
            Linha l = this.linhas.get(i);
            int y = 50 + v * 14;
            boolean em = this.dentro(this.mouseX, this.mouseY, 103, y - 2, 260, y + 14 - 2);
            if (em && mexeu && l.tipo() != Tipo.TEXTO && this.barraPega < 0 && focado == null) {
                this.item = i;
            }
            boolean bl = escolhida = i == this.item && l.tipo() != Tipo.TEXTO;
            int n2 = l.tipo() == Tipo.TEXTO ? -986896 : (!l.pode() ? -7563576 : (cor = escolhida ? -6054 : -986896));
            if (escolhida) {
                AjustesTubo.seta(g, 105, y, true, -9506561);
            }
            boolean largo = l.tipo() == Tipo.ACAO || l.tipo() == Tipo.TEXTO && l.valor().isEmpty();
            String rotulo = Retro.cortar(f, l.rotulo(), largo ? 144 - f.m_92895_(l.valor()) - 6 : 69);
            Retro.osd(g, f, rotulo, 112, y, cor, -16777216);
            switch (l.tipo()) {
                case BARRA: {
                    int cheios = Math.round(l.barra() * 10.0f);
                    for (int k = 0; k < 10; ++k) {
                        g.m_280509_(184 + k * 5, y + 1, 184 + k * 5 + 4, y + 8, k < cheios ? -8585334 : -15451046);
                    }
                    Retro.osd(g, f, l.valor(), 256 - f.m_92895_(l.valor()), y, cor, -16777216);
                    break;
                }
                case ESCOLHA: {
                    String valor = Retro.cortar(f, l.valor(), 56);
                    if (l.pode()) {
                        AjustesTubo.seta(g, 184, y, false, -9506561);
                        AjustesTubo.seta(g, 196 + f.m_92895_(valor), y, true, -9506561);
                    }
                    Retro.osd(g, f, valor, 192, y, cor, -16777216);
                    break;
                }
                case ACAO: {
                    Retro.osd(g, f, l.valor(), 256 - f.m_92895_(l.valor()), y, l.pode() ? -9506561 : -7563576, -16777216);
                    break;
                }
                case TEXTO: {
                    Retro.osd(g, f, Retro.cortar(f, l.valor(), 72), 184, y, -9506561, -16777216);
                    break;
                }
                case CAMPO: {
                    this.campoNaTela(g, f, l.campo(), 184, y, 72, l.pode(), agora);
                }
            }
            if (l.tipo() == Tipo.TEXTO) continue;
            this.zone("it_" + i, 103.0f, y - 2, 157.0f, 14.0f, () -> this.clicou(i), null, l.pode());
        }
        for (int k = 0; k < 3; ++k) {
            if (this.rolagem > 0) {
                g.m_280509_(250 + k, 45 - k, 255 - k, 46 - k, -986896);
            }
            if (this.rolagem + 8 >= n) continue;
            g.m_280509_(250 + k, 159 + k, 255 - k, 160 + k, -986896);
        }
        int ay = 168;
        if (this.aviso != null) {
            int cor;
            String texto = AjustesTubo.maiusculas(this.aviso.getString());
            int cabe = 218;
            int tw = f.m_92895_(texto);
            int n3 = cor = this.avisoOk ? -6054 : -30086;
            if (tw <= cabe) {
                Retro.osd(g, f, texto, 38, ay, cor, -16777216);
            } else {
                float p = Math.max(0.0f, Math.min(1.0f, (float)(agora - this.avisoEm - 700L) / 1700.0f));
                this.escala.recortar(g, 38, ay - 1, 256, ay + 10);
                Retro.osd(g, f, texto, 38 - Math.round(p * (float)(tw - cabe + 2)), ay, cor, -16777216);
                g.m_280618_();
            }
            return;
        }
        String sai = AjustesTubo.t("mn.sai", new Object[0]);
        int sx = 256 - f.m_92895_(sai);
        float as = this.zona("sair_texto", sx - 2, ay - 2, 258, ay + 10, this::m_7379_, null, true);
        Retro.osd(g, f, sai, sx, ay, Draw.mix(-9506561, -986896, as), -16777216);
        Retro.osd(g, f, Retro.cortar(f, AjustesTubo.t(focado != null ? "mn.ajuda_campo" : "mn.ajuda", new Object[0]), sx - 38 - 6), 38, ay, -9506561, -16777216);
    }

    private static void seta(GuiGraphics g, int x, int y, boolean direita, int cor) {
        for (int k = 0; k < 4; ++k) {
            int xx = direita ? x + k : x + 3 - k;
            g.m_280509_(xx + 1, y + 1 + k, xx + 2, y + 8 - k, -16777216);
            g.m_280509_(xx, y + k, xx + 1, y + 7 - k, cor);
        }
    }

    private void campoNaTela(GuiGraphics g, Font f, EditBox campo, int x, int y, int w, boolean pode, long agora) {
        int ini;
        campo.m_252865_(x);
        campo.m_253211_(y);
        campo.m_93674_(w);
        String v = campo.m_94155_();
        if (!campo.m_93696_() && v.isEmpty()) {
            for (int k = 0; k < w / 6; ++k) {
                g.m_280509_(x + k * 6, y + 7, x + k * 6 + 4, y + 8, pode ? -986896 : -7563576);
            }
            return;
        }
        int cur = AjustesTubo.entre(campo.m_94207_(), 0, v.length());
        for (ini = 0; ini < cur && f.m_92895_(v.substring(ini, cur)) > w - 6; ++ini) {
        }
        String vis = f.m_92834_(v.substring(ini), w - 4);
        Retro.osd(g, f, vis, x, y, -986896, -16777216);
        if (campo.m_93696_() && agora / 300L % 2L == 0L) {
            int cx = x + f.m_92895_(v.substring(ini, Math.max(ini, Math.min(cur, ini + vis.length()))));
            g.m_280509_(cx, y + 7, cx + 5, y + 8, -6054);
        }
    }

    private void coluna(GuiGraphics g, Font f, @Nullable MediaProgram prog, boolean ligado, float dt) {
        float al;
        float alvo;
        Retro.centro(g, f, AjustesTubo.t("tv.canal", new Object[0]), 313, 20, -13360622);
        float f2 = alvo = prog != null && prog.size() > 0 ? ((float)prog.index() + 0.5f) / (float)prog.size() : 0.5f;
        if (this.canalPos < 0.0f) {
            this.canalPos = alvo;
        }
        this.canalPos += (alvo - this.canalPos) * (1.0f - (float)Math.exp(-dt * 9.0f));
        Retro.botao(g, 313.0f, 46.0f, 16.0f, -135.0f + 270.0f * this.canalPos, 0.0f);
        Retro.centro(g, f, AjustesTubo.t("volume", new Object[0]), 313, 69, -13360622);
        boolean perto = this.canEdit && Math.hypot(this.mouseX - 313, this.mouseY - 92) <= 16.0;
        Retro.botao(g, 313.0f, 92.0f, 13.0f, -135.0f + 270.0f * (this.draft.muted ? 0.0f : this.draft.volume), this.hover("b_vol").to(perto || this.girandoVolume ? 1.0f : 0.0f));
        if (ligado) {
            Retro.caixa(g, 292, 148, 322, 160, Draw.mix(-1910076, -7172996, 0.35f), -7172996, -593435);
        }
        if ((al = this.zona("power", 290, 146, 334, 162, () -> this.controle(ControlAction.POWER), (Component)Component.m_237115_((String)(ligado ? "cinebloco.player.power_off" : "cinebloco.player.power_on")), this.canControl)) > 0.01f) {
            g.m_280509_(293, 149, 321, 159, Draw.alpha(-1, 0.25f * al));
        }
        Retro.centro(g, f, AjustesTubo.t("liga", new Object[0]), 307, ligado ? 151 : 150, -13360622);
        Retro.peca(g, 324, 151, ligado ? Retro.LUZ_VERDE : Retro.LUZ_VERMELHA);
    }

    private void controle(ControlAction a) {
        CBNetwork.sendToServer(new C2SControl(this.be.m_58899_(), a, 0L));
    }

    private void videocassete(GuiGraphics g, Font f, boolean ligado, long agora) {
        boolean tocando;
        MediaProgram prog = this.rt.program();
        boolean tem = prog != null && prog.hasMedia();
        boolean bl = tocando = tem && prog.clock().playing() && ligado;
        if (tem) {
            g.m_280509_(13, 220, 115, 232, -14803422);
            g.m_280509_(18, 221, 110, 231, -329488);
            g.m_280509_(18, 221, 22, 231, -2734532);
            String nome = this.rt.title();
            int corte = nome.indexOf(" \u2014 ");
            Retro.texto(g, f, Retro.cortar(f, corte > 0 ? nome.substring(0, corte) : nome, 83), 25, 222, -14141841);
        }
        Retro.texto(g, f, AjustesTubo.t("mn.menu", new Object[0]), 128, 219, ligado ? -8847456 : Draw.mix(-8847456, -16116208, 0.6f));
        ClientLevel mundo = Minecraft.m_91087_().f_91073_;
        if (mundo != null) {
            long dia = mundo.m_46468_() % 24000L;
            int ambar = ligado ? -20416 : Draw.mix(-20416, -16116208, 0.55f);
            String hh = String.format(Locale.ROOT, "%02d", (dia / 1000L + 6L) % 24L);
            String mm = String.format(Locale.ROOT, "%02d", dia % 1000L * 60L / 1000L);
            Retro.texto(g, f, hh, 128, 227, ambar);
            if (agora / 500L % 2L == 0L) {
                Retro.texto(g, f, ":", 128 + f.m_92895_(hh) + 1, 227, ambar);
            }
            Retro.texto(g, f, mm, 128 + f.m_92895_(hh) + 4, 227, ambar);
        }
        boolean fita = this.be.source() == ScreenBlockEntity.Source.TAPE && this.be.tape().m_41720_() instanceof TapeItem;
        String[] ids = new String[]{"eject", "prev", "toggle", "next", "stop"};
        Runnable[] acoes = new Runnable[]{() -> CBNetwork.sendToServer(new C2STapeOp(this.be.m_58899_())), () -> this.controle(ControlAction.PREV), () -> this.controle(ControlAction.TOGGLE), () -> this.controle(ControlAction.NEXT), () -> this.controle(ControlAction.STOP)};
        String[] dicas = new String[]{"cinebloco.gui.eject", "cinebloco.gui.prev", tocando ? "cinebloco.player.pause" : "cinebloco.player.play", "cinebloco.gui.next", "cinebloco.retro.parar"};
        boolean[] podem = new boolean[]{fita && this.canEdit, this.canControl, this.canControl, this.canControl, this.canControl};
        for (int i = 0; i < 5; ++i) {
            boolean baixa;
            int x = 194 + i * 15;
            boolean bl2 = baixa = i == 2 && tocando || ids[i].equals(this.apertada) && agora - this.apertadaEm < 160L;
            if (baixa) {
                g.m_280509_(x, 218, x + 14, 234, -14935008);
                Retro.teclaVcr(g, x, 218, i == 2 && tocando ? 5 : i);
            } else if (!podem[i]) {
                g.m_280509_(x, 218, x + 14, 232, 1881153572);
            }
            float a = this.zona(ids[i], x, 218, x + 14, 234, acoes[i], (Component)Component.m_237115_((String)dicas[i]), podem[i]);
            if (!(a > 0.01f) || baixa) continue;
            g.m_280509_(x + 1, 219, x + 13, 231, Draw.alpha(-1, 0.3f * a));
        }
        float am = this.zona("sair", 10, 239, 92, 250, this::m_7379_, null, true);
        if (am > 0.01f) {
            g.m_280509_(11, 240, 91, 249, Draw.alpha(-1, 0.25f * am));
        }
        Retro.centro(g, f, Retro.cortar(f, AjustesTubo.t("mn.sair_do_menu", new Object[0]), 76), 51, 241, -13360622);
        boolean mistura = prog != null && prog.shuffle();
        RepeatMode rep = prog != null ? prog.repeat() : RepeatMode.TODOS;
        boolean propria = this.be.source() == ScreenBlockEntity.Source.SELF && this.canEdit;
        boolean varias = prog != null && prog.size() > 1;
        int x = 102;
        String m = AjustesTubo.t("mistura", new Object[0]);
        Retro.texto(g, f, m, x, 241, -3226968);
        int lx = x + f.m_92895_(m) + 3;
        Retro.peca(g, lx, 241, mistura ? Retro.LUZ_VERDE : Retro.LUZ_APAGADA);
        this.zona("shuffle", x - 2, 238, lx + 9, 251, () -> this.controle(ControlAction.SHUFFLE), (Component)Component.m_237115_((String)(mistura ? "cinebloco.player.shuffle_on" : "cinebloco.player.shuffle_off")), propria && varias);
        x = lx + 16;
        String r = AjustesTubo.t("repete", new Object[0]);
        Retro.texto(g, f, r, x, 241, -3226968);
        lx = x + f.m_92895_(r) + 3;
        Retro.peca(g, lx, 241, rep != RepeatMode.NENHUM ? Retro.LUZ_VERDE : Retro.LUZ_APAGADA);
        String modo = AjustesTubo.t("rep." + rep.name().toLowerCase(Locale.ROOT), new Object[0]);
        Retro.texto(g, f, modo, lx + 10, 241, -6908260);
        this.zona("repeat", x - 2, 238, lx + 12 + f.m_92895_(modo), 251, () -> this.controle(ControlAction.REPEAT), (Component)Component.m_237115_((String)("cinebloco.player.repeat_" + rep.name().toLowerCase(Locale.ROOT))), propria);
    }

    private void irParaParte(int qual) {
        this.parte = Math.floorMod(qual, PARTES.length);
        this.item = 0;
        this.rolagem = 0;
        this.focar(null);
    }

    private int proximo(int de, int passo) {
        int n = this.linhas.size();
        for (int k = 1; k <= n; ++k) {
            int i = Math.floorMod(de + passo * k, n);
            if (this.linhas.get(i).tipo() == Tipo.TEXTO) continue;
            return i;
        }
        return de;
    }

    @Nullable
    private Linha escolhida() {
        return this.item >= 0 && this.item < this.linhas.size() ? this.linhas.get(this.item) : null;
    }

    private void mudar(Linha l, int d) {
        if (!l.pode()) {
            return;
        }
        if (l.muda() != null) {
            l.muda().accept(d);
        } else if (l.faz() != null && d > 0) {
            l.faz().run();
        } else if (l.campo() != null && d > 0) {
            this.focar(l.campo());
        } else {
            return;
        }
        Retro.som((SoundEvent)CBSons.VCR_TECLA.get(), 0.35f);
    }

    private void clicou(int i) {
        boolean volta;
        if (i >= this.linhas.size()) {
            return;
        }
        this.item = i;
        Linha l = this.linhas.get(i);
        if (l.tipo() == Tipo.BARRA) {
            return;
        }
        boolean bl = volta = l.tipo() == Tipo.ESCOLHA && this.mouseX >= 181 && this.mouseX < 191;
        if (l.muda() != null) {
            l.muda().accept(volta ? -1 : 1);
        } else if (l.faz() != null) {
            l.faz().run();
        } else if (l.campo() != null) {
            this.focar(l.campo());
        }
    }

    @Override
    boolean apertou(double mx, double my, int botao) {
        if (this.canEdit && Math.hypot(mx - 313.0, my - 92.0) <= 16.0) {
            this.girandoVolume = true;
            this.arrastando = true;
            this.girar(mx, my);
            Retro.som((SoundEvent)CBSons.TV_VOLUME.get(), 0.4f);
            return true;
        }
        for (int v = 0; v < 8 && v + this.rolagem < this.linhas.size(); ++v) {
            Linha l = this.linhas.get(v + this.rolagem);
            int y = 50 + v * 14;
            if (l.tipo() != Tipo.BARRA || !l.pode() || !this.dentro(mx, my, 181, y - 2, 237, y + 14 - 2)) continue;
            this.barraPega = this.item = v + this.rolagem;
            this.arrastando = true;
            l.poe().accept(Float.valueOf((float)Math.max(0.0, Math.min(1.0, (mx - 184.0) / 49.0))));
            Retro.som((SoundEvent)CBSons.VCR_TECLA.get(), 0.3f);
            return true;
        }
        return false;
    }

    @Override
    boolean arrastou(double mx, double my) {
        if (this.girandoVolume) {
            this.girar(mx, my);
            return true;
        }
        if (this.barraPega >= 0 && this.barraPega < this.linhas.size() && this.linhas.get(this.barraPega).poe() != null) {
            this.linhas.get(this.barraPega).poe().accept(Float.valueOf((float)Math.max(0.0, Math.min(1.0, (mx - 184.0) / 49.0))));
            return true;
        }
        return false;
    }

    @Override
    public boolean m_6348_(double mx, double my, int botao) {
        this.girandoVolume = false;
        this.barraPega = -1;
        return super.m_6348_(mx, my, botao);
    }

    private void girar(double mx, double my) {
        if (Math.hypot(mx - 313.0, my - 92.0) < 4.0) {
            return;
        }
        double graus = Math.toDegrees(Math.atan2(mx - 313.0, -(my - 92.0)));
        this.volume((int)Math.round(Math.max(0.0, Math.min(1.0, (graus + 135.0) / 270.0)) * 100.0));
    }

    @Override
    boolean rolou(double mx, double my, double delta) {
        if (Math.hypot(mx - 313.0, my - 92.0) <= 17.0) {
            if (this.canEdit) {
                this.volume(Math.round(this.draft.volume * 100.0f) + (delta > 0.0 ? 5 : -5));
            }
            return true;
        }
        if (this.dentro(mx, my, 103, 48, 260, 162)) {
            int v = (int)((my - 48.0) / 14.0) + this.rolagem;
            if (v >= 0 && v < this.linhas.size() && this.linhas.get(v).muda() != null && this.linhas.get(v).pode()) {
                this.item = v;
                this.linhas.get(v).muda().accept(delta > 0.0 ? 1 : -1);
            } else if (this.linhas.size() > 8) {
                this.item = AjustesTubo.entre(this.item + (delta > 0.0 ? -1 : 1), 0, this.linhas.size() - 1);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean m_7933_(int tecla, int scan, int mods) {
        if (this.campoFocado() != null) {
            return super.m_7933_(tecla, scan, mods);
        }
        Linha l = this.escolhida();
        switch (tecla) {
            case 265: {
                this.item = this.proximo(this.item, -1);
                break;
            }
            case 264: {
                this.item = this.proximo(this.item, 1);
                break;
            }
            case 263: {
                if (l != null) {
                    this.mudar(l, -1);
                }
                return true;
            }
            case 257: 
            case 262: 
            case 335: {
                if (l != null) {
                    this.mudar(l, 1);
                }
                return true;
            }
            case 32: {
                if (this.canControl) {
                    this.controle(ControlAction.TOGGLE);
                    this.som("toggle");
                }
                return true;
            }
            case 258: {
                this.irParaParte(this.parte + ((mods & 1) != 0 ? -1 : 1));
                break;
            }
            case 77: {
                this.m_7379_();
                return true;
            }
            default: {
                return super.m_7933_(tecla, scan, mods);
            }
        }
        Retro.som((SoundEvent)CBSons.VCR_TECLA.get(), 0.25f);
        return true;
    }

    @Override
    void som(String zona) {
        this.apertada = zona;
        this.apertadaEm = System.currentTimeMillis();
        Retro.som((SoundEvent)CBSons.VCR_TECLA.get(), zona.startsWith("it_") || zona.startsWith("parte_") ? 0.35f : 0.5f);
    }

    private record Linha(String id, String rotulo, Tipo tipo, String valor, float barra, boolean pode, @Nullable IntConsumer muda, @Nullable Consumer<Float> poe, @Nullable Runnable faz, @Nullable EditBox campo) {
    }

    private static enum Tipo {
        BARRA,
        ESCOLHA,
        ACAO,
        TEXTO,
        CAMPO;

    }
}

