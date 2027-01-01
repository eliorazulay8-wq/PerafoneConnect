/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.core.BlockPos
 *  net.minecraft.util.Mth
 *  net.minecraft.world.level.block.entity.BlockEntity
 */
package dev.cinebloco.client.peraos.apps;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.ScreenButtons;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.peraos.Aparelhos;
import dev.cinebloco.client.peraos.AppComum;
import dev.cinebloco.client.peraos.Capas;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.Midia;
import dev.cinebloco.client.peraos.PeraOS;
import dev.cinebloco.client.peraos.Rolagem;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.render.UsbMenu;
import dev.cinebloco.net.C2SOpenPlayer;
import dev.cinebloco.net.C2STapeOp;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.RepeatMode;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class Controle
extends AppComum
implements PeraOS.AbreAparelho {
    private static final int FUNDO = -15921388;
    private static final int VERMELHO_LIGA = -1750963;
    private static final int AZUL = -12747777;
    private static final int VERDE = -12723068;
    private static final long VOL_A_CADA_MS = 150L;
    private static final long VOL_LOCAL_MS = 1500L;
    @Nullable
    private BlockPos escolhido;
    private boolean saindoAparelho;
    private final Rolagem rolLista = new Rolagem();
    private float fracTempo = -1.0f;
    private int volLocal = -1;
    private int volPendente = -1;
    private long volTocadoEm;
    private long volEnviadoEm;
    private BlockPos volDe;
    @Nullable
    private ScreenBlockEntity ultimo;

    @Override
    public String id() {
        return "controle";
    }

    @Override
    public int fundo() {
        return -15921388;
    }

    @Override
    public void abrirAparelho(ScreenBlockEntity be) {
        this.escolhido = be.m_58899_();
        this.volLocal = -1;
    }

    @Override
    protected Runnable paginaDeTras() {
        return this.escolhido != null && this.aparelho() != null ? this::lista : null;
    }

    @Override
    public boolean voltar() {
        if (this.escolhido != null) {
            this.fechar();
            return true;
        }
        return false;
    }

    @Override
    public void tick() {
        this.enviarVolume();
        if (this.escolhido != null && this.aparelho() == null) {
            this.fechar();
        }
    }

    @Override
    public void fechou() {
        this.enviarVolume();
        this.escolhido = null;
    }

    private void abrir(ScreenBlockEntity be) {
        this.escolhido = be.m_58899_();
        this.volLocal = -1;
        this.fracTempo = -1.0f;
        this.saindoAparelho = false;
        this.deslizar(1);
    }

    private void fechar() {
        this.enviarVolume();
        this.escolhido = null;
        this.fracTempo = -1.0f;
        this.saindoAparelho = true;
        this.deslizar(-1);
    }

    @Nullable
    private ScreenBlockEntity aparelho() {
        ScreenBlockEntity be;
        Minecraft mc = Minecraft.m_91087_();
        if (this.escolhido == null || mc.f_91073_ == null) {
            return null;
        }
        BlockEntity blockEntity = mc.f_91073_.m_7702_(this.escolhido);
        return blockEntity instanceof ScreenBlockEntity && !(be = (ScreenBlockEntity)blockEntity).m_58901_() ? (be.controller() != null ? be.controller() : be) : null;
    }

    @Override
    protected void quadro(float pt) {
        ScreenBlockEntity be = this.aparelho();
        if (be != null) {
            this.ultimo = be;
            this.paginas(this.saindoAparelho ? null : this::lista, () -> this.pagina(be));
        } else {
            ScreenBlockEntity u = this.ultimo;
            this.paginas(this.saindoAparelho && u != null ? () -> this.pagina(u) : null, this::lista);
        }
    }

    private void lista() {
        this.t.ret(0, 0, this.W, this.telaH, -15921388);
        List<ScreenBlockEntity> l = Aparelhos.perto();
        this.t.texto(Controle.txt("cinebloco.peraos.app.controle", new Object[0]), 8.0f, this.Y0 + 5, -1, 1.0f);
        this.t.texto(Controle.txt(l.size() == 1 ? "cinebloco.phone.count_one" : "cinebloco.phone.count", l.size()), 8.0f, this.Y0 + 16, -5592406, 0.6666667f);
        int ly0 = this.Y0 + 26;
        int ly1 = this.Y0 + this.H;
        if (l.isEmpty()) {
            this.vazio(ly0, ly1, Controle.txt("cinebloco.phone.none", new Object[0]) + ". " + Controle.txt("cinebloco.phone.none_sub", new Object[0]), Glifo.TV);
            return;
        }
        int cols = this.tablet() ? 2 : 1;
        int rh = 30;
        int cw = (this.W - 12 - (cols - 1) * 8) / cols;
        int linhas = (l.size() + cols - 1) / cols;
        this.t.recortar(0, ly0, this.W, ly1 - ly0);
        this.cortarZonas(0, ly0, this.W, ly1 - ly0);
        float sc = this.rolLista.pos(Math.max(0, linhas * rh + 4 - (ly1 - ly0)));
        for (int i = 0; i < l.size(); ++i) {
            int x = 6 + i % cols * (cw + 8);
            int y = Math.round((float)(ly0 + i / cols * rh) - sc);
            if (y + rh < ly0 || y > ly1) continue;
            ScreenBlockEntity be = l.get(i);
            this.linhaAparelho(be, x, y, cw, () -> this.abrir(be));
        }
        this.soltarZonas();
        this.t.soltar();
        this.area(0, ly0, this.W, ly1 - ly0, this.rolLista, false);
    }

    private void pagina(final ScreenBlockEntity be) {
        long mostra;
        Object fonte;
        int y;
        int tw;
        int tx;
        int pw;
        int py;
        int px;
        ScreenRuntime rt = MediaManager.runtime(be);
        MediaProgram prog = rt.program();
        MediaItem it = Aparelhos.atual(be);
        boolean pode = ScreenButtons.canControl(be);
        boolean on = be.isOn();
        boolean toca = Aparelhos.tocando(be);
        String capa = Capas.de(it);
        int cor = capa.isEmpty() ? 0 : this.capas().cor(capa);
        int tint = cor != 0 ? cor | 0xFF000000 : Aparelhos.cor(be.type());
        this.t.faixas(0, 0, this.W, this.telaH, Tela.mistura(-15921388, tint, 0.42f), -15921388, 6);
        Glifo.VOLTAR.desenhar(this.t, 5.0f, this.Y0 + 5, -1);
        this.zona(0, this.Y0, 17, 22, this::fechar);
        boolean usb = be.hasPendrive() && !be.usbNaTela();
        int direita = 26 + (usb ? 20 : 0);
        this.t.texto(this.t.cabe(be.displayName().getString(), this.W - 18 - direita, 1.0f), 18.0f, this.Y0 + 4, -1, 1.0f);
        String tipo = Controle.txt("block.cinebloco." + be.type().id, new Object[0]);
        String sub = Math.round(Aparelhos.distancia(be)) + " m" + (String)(be.settings().name.isBlank() ? "" : " \u00b7 " + tipo);
        this.t.texto(this.t.cabe(sub, this.W - 18 - direita, 0.6666667f), 18.0f, this.Y0 + 14, -5592406, 0.6666667f);
        this.botaoRedondo(this.W - 24, this.Y0 + 3, on ? -1750963 : -14606047, Glifo.LIGAR, pode, () -> Controle.mandar(be, ControlAction.POWER, 0L));
        if (usb) {
            this.botaoRedondo(this.W - 44, this.Y0 + 3, -14606047, Glifo.USB, pode, () -> {
                boolean tela = be.type().hasScreen();
                CBNetwork.sendToServer(new C2STapeOp(be.m_58899_(), tela ? 3 : 2, 0));
                this.aviso(Glifo.USB, -1, Glifo.CHECK, -13577896);
            });
        }
        if (this.tablet()) {
            px = 10;
            py = this.Y0 + 28;
            pw = 160;
            tx = 182;
            tw = this.W - tx - 10;
            y = this.Y0 + 28;
        } else {
            px = 8;
            py = this.Y0 + 25;
            pw = this.W - 16;
            tx = 8;
            tw = this.W - 16;
            y = py + Math.round((float)(pw * 9) / 16.0f) + 6;
        }
        int ph = Math.round((float)(pw * 9) / 16.0f);
        this.imagem(be, rt, it, on, px, py, pw, ph, tint);
        String titulo = on ? Aparelhos.status(be) : Controle.txt("cinebloco.phone.off", new Object[0]);
        this.t.texto(this.t.cabe(titulo, tw, 1.0f), tx, y, -1, 1.0f);
        Object object = fonte = it == null ? "" : Midia.fonte(it);
        if (be.hasPendrive() && be.usbNaTela()) {
            fonte = Controle.txt("cinebloco.usb.title", new Object[0]) + " \u00b7 " + UsbMenu.nameOf(be);
        }
        this.t.texto(this.t.cabe((String)fonte, tw, 0.6666667f), tx, y + 11, -5592406, 0.6666667f);
        final long dur = rt.durationMs();
        long pos = Math.max(0L, rt.positionMs(ClientClock.serverNow()));
        boolean daTempo = pode && on && it != null && dur > 0L;
        int by = y + 25;
        float frac = this.fracTempo >= 0.0f ? this.fracTempo : (dur > 0L ? Mth.m_14036_((float)((float)pos / (float)dur), (float)0.0f, (float)1.0f) : 0.0f);
        this.barrinha(tx, by, tw, frac, -1, daTempo);
        long l = mostra = this.fracTempo >= 0.0f ? (long)(this.fracTempo * (float)dur) : pos;
        String esq = it == null || !on ? "" : (dur <= 0L ? Controle.txt("cinebloco.player.live", new Object[0]) : Midia.tempo(mostra));
        String dir = dur > 0L && on && it != null ? "-" + Midia.tempo(Math.max(0L, dur - mostra)) : "";
        this.t.texto(esq, tx, by + 5, -5592406, 0.6666667f);
        this.t.texto(dir, (float)(tx + tw) - this.t.largura(dir, 0.6666667f), by + 5, -5592406, 0.6666667f);
        if (daTempo) {
            this.barra(tx - 2, by - 5, tw + 4, 12, new AppComum.Arraste(){

                @Override
                public void mover(int x, int yy) {
                    Controle.this.fracTempo = Mth.m_14036_((float)((float)(x - tx) / (float)tw), (float)0.0f, (float)1.0f);
                }

                @Override
                public void soltar(int x, int yy) {
                    Controle.mandar(be, ControlAction.SEEK, (long)(Controle.this.fracTempo * (float)dur));
                    Controle.this.fracTempo = -1.0f;
                }
            });
        }
        int cx = tx + tw / 2;
        int cy = by + 29;
        boolean temItem = pode && on && it != null;
        boolean varios = temItem && prog != null && prog.size() > 1;
        Glifo.ANTERIOR.desenhar(this.t, cx - 34, cy - 4, temItem ? -1 : 0x59FFFFFF);
        if (temItem) {
            this.zona(cx - 40, cy - 10, 22, 20, () -> Controle.mandar(be, ControlAction.PREV, 0L));
        }
        boolean ap = pode && this.apertado(cx - 13, cy - 13, 26, 26);
        this.t.arred(cx - 13 - (ap ? 1 : 0), cy - 13 - (ap ? 1 : 0), 26 + (ap ? 2 : 0), 26 + (ap ? 2 : 0), 13, pode ? -1 : 0x59FFFFFF);
        (!on ? Glifo.LIGAR : (toca ? Glifo.PAUSA : Glifo.PLAY)).desenhar(this.t, (float)(cx - 9), (float)(cy - 9), 2.0f, -15790321);
        if (pode) {
            this.zona(cx - 14, cy - 14, 28, 28, () -> Controle.mandar(be, on ? ControlAction.TOGGLE : ControlAction.POWER, 0L));
        }
        Glifo.PROXIMO.desenhar(this.t, cx + 25, cy - 4, varios ? -1 : 0x59FFFFFF);
        if (varios) {
            this.zona(cx + 18, cy - 10, 22, 20, () -> Controle.mandar(be, ControlAction.NEXT, 0L));
        }
        int vy = cy + 22;
        boolean mudo = be.settings().muted;
        int vol = this.volumeMostrado(be);
        (mudo || vol == 0 ? Glifo.MUDO : Glifo.VOLUME).desenhar(this.t, tx, vy, pode ? -5592406 : 0x59AAAAAA);
        if (pode) {
            this.zona(tx - 3, vy - 3, 15, 15, () -> Controle.mandar(be, ControlAction.MUTE, 0L));
        }
        int vx = tx + 14;
        int vw = tw - 16;
        float vf = mudo ? 0.0f : (float)vol / 100.0f;
        this.t.ret(vx, vy + 4, vw, 1, 0x40FFFFFF);
        this.t.ret(vx, vy + 4, Math.round((float)vw * vf), 1, mudo ? -7696488 : -1);
        this.t.arred(vx + Math.round((float)vw * vf) - 2, vy + 2, 5, 5, 2, -1);
        if (pode) {
            this.barra(vx - 4, vy - 3, vw + 8, 15, (x, yy) -> this.volume(be, Mth.m_14036_((float)((float)(x - vx) / (float)vw), (float)0.0f, (float)1.0f)));
        }
        int ry = vy + 16;
        if (pode) {
            boolean aleat = prog != null && prog.shuffle();
            RepeatMode rep = prog != null ? prog.repeat() : RepeatMode.NENHUM;
            boolean temLista = on && prog != null && prog.hasMedia();
            int x2 = tx;
            x2 += this.pilula(x2, ry, Glifo.ALEATORIO, Controle.txt("cinebloco.peraos.ct.aleatorio", new Object[0]), aleat, temLista, () -> Controle.mandar(be, ControlAction.SHUFFLE, 0L)) + 4;
            String r = Controle.txt(rep == RepeatMode.UM ? "cinebloco.peraos.ct.repetir_um" : (rep == RepeatMode.TODOS ? "cinebloco.peraos.ct.repetir_todos" : "cinebloco.peraos.ct.sem_repetir"), new Object[0]);
            this.pilula(x2, ry, Glifo.REPETIR, r, rep != RepeatMode.NENHUM, temLista, () -> Controle.mandar(be, ControlAction.REPEAT, 0L));
        } else {
            List<String> ls = this.t.quebrar(Controle.txt("cinebloco.gui.no_control", new Object[0]), tw, 0.6666667f, 2);
            for (int i = 0; i < ls.size(); ++i) {
                this.t.texto(ls.get(i), tx, ry + 2 + i * 8, -5592406, 0.6666667f);
            }
        }
        int oy = ry + 20;
        boolean apO = this.apertado(tx, oy, tw, 15);
        this.t.arred(tx, oy, tw, 15, 6, apO ? Tela.mistura(-12747777, -1, 0.15f) : -12747777);
        String s = Controle.txt("cinebloco.phone.open_player", new Object[0]);
        float lw = this.t.largura(s, 0.6666667f);
        int gx = Math.round((float)tx + ((float)tw - lw - 13.0f) / 2.0f);
        Glifo.FILA.desenhar(this.t, gx, oy + 3, -1);
        this.t.texto(s, gx + 13, (float)oy + 5.3333335f, -1, 0.6666667f);
        this.zona(tx, oy, tw, 15, () -> CBNetwork.sendToServer(new C2SOpenPlayer(be.m_58899_())));
    }

    private void imagem(ScreenBlockEntity be, ScreenRuntime rt, @Nullable MediaItem it, boolean on, int x, int y, int w, int h, int tint) {
        ScreenRuntime.Content c;
        this.t.arred(x - 2, y - 2, w + 4, h + 4, 4, -16250612);
        if (!on) {
            this.t.ret(x, y, w, h, -16447992);
            Glifo.LIGAR.desenhar(this.t, (float)x + (float)w / 2.0f - 9.0f, (float)y + (float)h / 2.0f - 9.0f, 2.0f, 0x4DFFFFFF);
            return;
        }
        ScreenRuntime.Content content = c = be.type().hasScreen() ? rt.content() : null;
        if (c != null && c.width() > 0 && c.height() > 0) {
            this.t.ret(x, y, w, h, -16777216);
            float ma = (float)c.width() / (float)c.height();
            float fw = w;
            float fh = h;
            if (ma > (float)w / (float)h) {
                fh = (float)w / ma;
            } else {
                fw = (float)h * ma;
            }
            this.t.imgParte(c.texture(), (float)x + ((float)w - fw) / 2.0f, (float)y + ((float)h - fh) / 2.0f, fw, fh, 0.0f, 0.0f, c.width(), c.height(), c.width(), c.height());
        } else if (it != null) {
            this.capas().desenhar(this.t, Capas.de(it), x, y, w, h, Tela.mistura(-15394787, tint, 0.3f), Aparelhos.glifo(be.type()));
        } else {
            this.t.ret(x, y, w, h, Tela.mistura(-15394787, tint, 0.3f));
            (be.usbMenu() ? Glifo.USB : Aparelhos.glifo(be.type())).desenhar(this.t, (float)x + (float)w / 2.0f - 9.0f, (float)y + (float)h / 2.0f - 9.0f, 2.0f, 0x66FFFFFF);
        }
    }

    private void botaoRedondo(int x, int y, int cor, Glifo g, boolean pode, Runnable acao) {
        boolean ap;
        boolean bl = ap = pode && this.apertado(x - 2, y - 2, 20, 20);
        this.t.arred(x, y, 16, 16, 8, ap ? Tela.mistura(cor, -1, 0.2f) : (pode ? cor : Tela.mistura(cor, 0, 0.5f)));
        g.desenhar(this.t, (float)x + 3.5f - 0.16666667f, (float)y + 3.5f - 0.16666667f, pode ? -1 : -2130706433);
        if (pode) {
            this.zona(x - 2, y - 2, 20, 20, acao);
        }
    }

    @Override
    public void autotest(String acao, String arg) {
        ScreenBlockEntity be = this.aparelho();
        if (be == null) {
            return;
        }
        switch (acao) {
            case "acao": {
                Controle.mandar(be, ControlAction.valueOf(arg), 0L);
                break;
            }
            case "volume": {
                this.volume(be, (float)Integer.parseInt(arg) / 100.0f);
                break;
            }
        }
    }

    @Override
    public String autotestEstado() {
        ScreenBlockEntity be = this.aparelho();
        return be == null ? "lista" : "aparelho=" + be.displayName().getString() + " tocando=" + Aparelhos.tocando(be) + " vol=" + this.volumeMostrado(be) + " t\u00edtulo=\"" + Aparelhos.status(be) + "\"";
    }

    private static void mandar(ScreenBlockEntity be, ControlAction a, long valor) {
        Aparelhos.mandar(be, a, valor);
    }

    private int volumeMostrado(ScreenBlockEntity be) {
        boolean meu = this.volLocal >= 0 && be.m_58899_().equals((Object)this.volDe) && Util.m_137550_() - this.volTocadoEm < 1500L;
        return meu ? this.volLocal : Math.round(be.settings().volume * 100.0f);
    }

    private void volume(ScreenBlockEntity be, float f) {
        this.volPendente = this.volLocal = Math.round(f * 100.0f);
        this.volDe = be.m_58899_();
        this.volTocadoEm = Util.m_137550_();
        this.enviarVolume();
    }

    private void enviarVolume() {
        BlockEntity blockEntity;
        if (this.volPendente < 0 || this.volDe == null || Util.m_137550_() - this.volEnviadoEm < 150L) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ != null && (blockEntity = mc.f_91073_.m_7702_(this.volDe)) instanceof ScreenBlockEntity) {
            ScreenBlockEntity be = (ScreenBlockEntity)blockEntity;
            Controle.mandar(be.controller() != null ? be.controller() : be, ControlAction.VOLUME, this.volPendente);
        }
        this.volEnviadoEm = Util.m_137550_();
        this.volPendente = -1;
    }

    @Override
    public boolean rolou(int x, int y, double delta) {
        ScreenBlockEntity be = this.aparelho();
        if (be != null && !this.trocando()) {
            if (ScreenButtons.canControl(be)) {
                this.volume(be, Mth.m_14036_((float)((float)this.volumeMostrado(be) / 100.0f + (float)delta * 0.05f), (float)0.0f, (float)1.0f));
            }
            return true;
        }
        return super.rolou(x, y, delta);
    }
}

