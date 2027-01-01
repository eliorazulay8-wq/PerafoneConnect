/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  javax.annotation.Nullable
 *  net.minecraft.network.chat.Component
 *  net.minecraft.util.Mth
 */
package dev.cinebloco.client.peraos;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.media.PhoneRuntime;
import dev.cinebloco.client.peraos.Aparelhos;
import dev.cinebloco.client.peraos.Capas;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.Mola;
import dev.cinebloco.client.peraos.PeraOS;
import dev.cinebloco.client.peraos.Preferencias;
import dev.cinebloco.client.peraos.Tela;
import dev.cinebloco.client.peraos.Zonas;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

final class Central {
    private static final int BRANCO = -1;
    private static final int CAIXA = -1942341056;
    private static final int LIGADO = -218103809;
    private static final int ESCURO = -15395044;
    private final PeraOS os;
    private final Mola mola = new Mola(0.38f, 0.9f, 0.0f);
    private boolean aberta;
    private final Zonas zonas = new Zonas();
    @Nullable
    private int[] rBrilho;
    @Nullable
    private int[] rVolume;
    private int barra;
    private float barraF0;
    private int barraY0;
    private int puxaY0;
    private float a;

    Central(PeraOS os) {
        this.os = os;
    }

    boolean visivel() {
        return this.aberta || this.mola.valor() > 0.003f || this.mola.presa();
    }

    boolean aberta() {
        return this.aberta;
    }

    void fechar() {
        this.aberta = false;
        this.barra = 0;
        this.mola.soltar(0.0f);
    }

    void fecharJa() {
        this.aberta = false;
        this.barra = 0;
        this.mola.ir(0.0f);
    }

    void puxar(int y, int py0) {
        this.puxaY0 = py0;
        this.mola.segurar(Mth.m_14036_((float)((float)(y - py0) / ((float)this.os.h * 0.42f)), (float)0.0f, (float)1.0f));
    }

    void soltouPuxada(float vy) {
        this.mola.soltar(this.mola.valor());
        if (this.mola.valor() > 0.33f || vy > 300.0f) {
            this.aberta = true;
            this.mola.soltar(1.0f);
        } else {
            this.fechar();
        }
    }

    boolean apertou(int x, int y) {
        int n = this.rBrilho != null && Central.dentro(this.rBrilho, x, y) ? 1 : (this.barra = this.rVolume != null && Central.dentro(this.rVolume, x, y) ? 2 : 0);
        if (this.barra == 0) {
            return false;
        }
        this.barraF0 = this.barra == 1 ? Central.brilho() : Central.volume();
        this.barraY0 = y;
        return true;
    }

    void arrastou(int y, int py0, boolean movido) {
        if (this.barra != 0) {
            int[] r;
            int[] nArray = r = this.barra == 1 ? this.rBrilho : this.rVolume;
            if (r == null) {
                return;
            }
            float f = Mth.m_14036_((float)(this.barraF0 - (float)(y - this.barraY0) / (float)r[3]), (float)0.0f, (float)1.0f);
            if (this.barra == 1) {
                Preferencias.brilho = 0.35f + 0.65f * f;
            } else {
                PhoneRuntime.get().control(ControlAction.VOLUME, Math.round(f * 100.0f));
            }
            return;
        }
        if (movido) {
            this.mola.segurar(Mth.m_14036_((float)(1.0f + (float)Math.min(0, y - py0) / ((float)this.os.h * 0.42f)), (float)0.0f, (float)1.0f));
        }
    }

    void soltou(int x, int y, boolean movido, float vy) {
        if (this.barra != 0) {
            if (this.barra == 1) {
                Preferencias.salvar();
            }
            this.barra = 0;
            return;
        }
        if (!movido) {
            if (this.zonas.tocar(x, y)) {
                this.os.clique();
            } else {
                this.fechar();
            }
            return;
        }
        this.mola.soltar(this.mola.valor());
        if (this.mola.valor() < 0.7f || vy < -300.0f) {
            this.fechar();
        } else {
            this.mola.soltar(1.0f);
        }
    }

    boolean rolou(int x, int y, double delta) {
        if (this.rBrilho == null || !Central.dentro(this.rBrilho, x, y)) {
            return false;
        }
        Preferencias.brilho = Mth.m_14036_((float)(Preferencias.brilho + (float)delta * 0.06f * 0.65f), (float)0.35f, (float)1.0f);
        Preferencias.salvar();
        return true;
    }

    private static float brilho() {
        return Mth.m_14036_((float)((Preferencias.brilho - 0.35f) / 0.65f), (float)0.0f, (float)1.0f);
    }

    private static float volume() {
        float v = PhoneRuntime.get().volume();
        return Mth.m_14036_((float)(v > 1.001f ? v / 100.0f : v), (float)0.0f, (float)1.0f);
    }

    private static boolean dentro(int[] r, int x, int y) {
        return x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3];
    }

    private int c(int argb) {
        return Math.round((float)(argb >>> 24) * this.a) << 24 | argb & 0xFFFFFF;
    }

    void desenhar(Tela t) {
        int[] nArray;
        float v = this.mola.get();
        if (v <= 0.003f && !this.aberta && !this.mola.presa()) {
            this.rVolume = null;
            this.rBrilho = null;
            return;
        }
        this.a = Mth.m_14036_((float)v, (float)0.0f, (float)1.0f);
        this.zonas.limpar();
        boolean toca = this.aberta && this.a > 0.92f;
        int w = this.os.w;
        int h = this.os.h;
        t.desfocar(this.a);
        t.ret(0, 0, w, h, Math.round(this.a * 0.4f * 255.0f) << 24);
        if (this.a < 0.04f) {
            return;
        }
        PoseStack ps = t.g().m_280168_();
        ps.m_85836_();
        ps.m_252880_(0.0f, (float)Math.round(-(1.0f - this.a) * 28.0f), 0.0f);
        boolean tab = this.os.tablet;
        int pw = tab ? 236 : w - 16;
        int px = (w - pw) / 2;
        int y = 22;
        int th = tab ? 44 : 50;
        this.tocando(t, px, y, pw, th, toca);
        int y2 = y + th + 8;
        int d = 28;
        int g = 6;
        this.interruptor(t, px, y2, d, Preferencias.somToque ? Glifo.VOLUME : Glifo.MUDO, Preferencias.somToque, toca, () -> {
            Preferencias.somToque = !Preferencias.somToque;
            Preferencias.salvar();
            this.avisar(Preferencias.somToque ? Glifo.VOLUME : Glifo.MUDO, Preferencias.somToque);
        });
        this.interruptor(t, px + d + g, y2, d, Glifo.PROXIMO, Preferencias.automatico, toca, () -> {
            Preferencias.automatico = !Preferencias.automatico;
            Preferencias.salvar();
            this.avisar(Glifo.PROXIMO, Preferencias.automatico);
        });
        this.interruptor(t, px, y2 + d + g, d, Glifo.LUA, Preferencias.alarmeNoite, toca, () -> {
            Preferencias.alarmeNoite = !Preferencias.alarmeNoite;
            Preferencias.salvar();
            this.avisar(Glifo.LUA, Preferencias.alarmeNoite);
        });
        this.interruptor(t, px + d + g, y2 + d + g, d, Glifo.SOL, Preferencias.alarmeDia, toca, () -> {
            Preferencias.alarmeDia = !Preferencias.alarmeDia;
            Preferencias.salvar();
            this.avisar(Glifo.SOL, Preferencias.alarmeDia);
        });
        int bh = 2 * d + g;
        int bx = tab ? px + 70 : px + pw - 2 * d - g;
        this.rBrilho = new int[]{bx, y2, d, bh};
        this.rVolume = new int[]{bx + d + g, y2, d, bh};
        this.barraDePe(t, this.rBrilho, Central.brilho(), Glifo.SOL);
        float vol = PhoneRuntime.get().isMuted() ? 0.0f : Central.volume();
        this.barraDePe(t, this.rVolume, vol, vol <= 0.001f ? Glifo.MUDO : Glifo.VOLUME);
        if (tab) {
            int[] nArray2 = new int[4];
            nArray2[0] = px + 140;
            nArray2[1] = y2;
            nArray2[2] = pw - 140;
            nArray = nArray2;
            nArray2[3] = bh;
        } else {
            int[] nArray3 = new int[4];
            nArray3[0] = px;
            nArray3[1] = y2 + bh + 8;
            nArray3[2] = pw;
            nArray = nArray3;
            nArray3[3] = 34;
        }
        int[] rp = nArray;
        this.perto(t, rp, toca);
        int y4 = tab ? y2 + bh + 8 : rp[1] + rp[3] + 8;
        String[] ids = new String[]{"camera", "relogio", "transmitir", "ajustes"};
        Glifo[] gs = new Glifo[]{Glifo.FOTO, Glifo.RELOGIO, Glifo.TRANSMITIR, Glifo.ENGRENAGEM};
        float passo = (float)(pw - d) / 3.0f;
        for (int i = 0; i < 4; ++i) {
            int bxx = Math.round((float)px + (float)i * passo);
            t.arred(bxx, y4, d, d, d / 2, this.c(-1942341056));
            gs[i].desenhar(t, (float)bxx + (float)(d - 9) / 2.0f, (float)y4 + (float)(d - 9) / 2.0f, this.c(-1));
            String id = ids[i];
            int[] r = new int[]{bxx, y4, d, d};
            if (!toca) continue;
            this.zonas.zona(bxx, y4, d, d, () -> {
                this.fechar();
                this.os.abrirDireto(id, r, null);
            });
        }
        ps.m_85849_();
    }

    private void avisar(Glifo g, boolean ligado) {
        if (ligado) {
            this.os.aviso(g, -1, Glifo.CHECK, -13577896);
        } else {
            this.os.aviso(g, -7434605, Glifo.FECHAR, -7434605);
        }
    }

    private void tocando(Tela t, int x, int y, int w, int h, boolean toca) {
        t.arred(x, y, w, h, 10, this.c(-1942341056));
        PhoneRuntime pr = PhoneRuntime.get();
        MediaItem it = PeraOS.itemDoCelular(pr);
        float k = 0.6666667f;
        if (it == null) {
            t.texto(t.cabe(Component.m_237115_((String)"cinebloco.peraos.cc.nada").getString(), w - 16, k), x + 8, y + 9, this.c(-1), k);
            t.texto(t.cabe(Component.m_237115_((String)"cinebloco.peraos.cc.abra").getString(), w - 16, k), x + 8, y + 19, this.c(-1493172225), k);
            if (toca) {
                this.zonas.zona(x, y, w, h, () -> {
                    this.fechar();
                    this.os.abrirDireto("musica", new int[]{x, y, w, h}, null);
                });
            }
            return;
        }
        if (this.a > 0.6f) {
            this.os.capas.desenhar(t, Capas.de(it), x + 7, y + 7, 22, 22, -12834696, Glifo.MUSICA);
        }
        t.texto(t.cabe(PeraOS.titulo(it), w - 44, k), x + 35, y + 9, this.c(-1), k);
        String sub = Component.m_237115_((String)(pr.playing() ? "cinebloco.peraos.tocando_celular" : "cinebloco.peraos.cc.pausado")).getString();
        t.texto(t.cabe(sub, w - 44, k), x + 35, y + 18, this.c(-1493172225), k);
        int cy = y + h - 15;
        int cx = x + w / 2;
        Glifo[] gs = new Glifo[]{Glifo.ANTERIOR, pr.playing() ? Glifo.PAUSA : Glifo.PLAY, Glifo.PROXIMO};
        ControlAction[] ac = new ControlAction[]{ControlAction.PREV, ControlAction.TOGGLE, ControlAction.NEXT};
        for (int i = 0; i < 3; ++i) {
            int bx = cx - 4 + (i - 1) * 22;
            gs[i].desenhar(t, bx, cy, this.c(-1));
            ControlAction acao = ac[i];
            if (!toca) continue;
            this.zonas.zona(bx - 6, cy - 5, 21, 19, () -> pr.control(acao, 0L));
        }
    }

    private void interruptor(Tela t, int x, int y, int d, Glifo g, boolean ligado, boolean toca, Runnable trocar) {
        t.arred(x, y, d, d, d / 2, this.c(ligado ? -218103809 : -1942341056));
        g.desenhar(t, (float)x + (float)(d - 9) / 2.0f, (float)y + (float)(d - 9) / 2.0f, this.c(ligado ? -15395044 : -1));
        if (toca) {
            this.zonas.zona(x, y, d, d, trocar);
        }
    }

    private void barraDePe(Tela t, int[] r, float f, Glifo g) {
        t.arred(r[0], r[1], r[2], r[3], 9, this.c(-1942341056));
        int fh = Math.round((float)r[3] * Mth.m_14036_((float)f, (float)0.0f, (float)1.0f));
        if (fh > 0) {
            t.recortar(r[0], r[1] + r[3] - fh, r[2], fh);
            t.arred(r[0], r[1], r[2], r[3], 9, this.c(-218103809));
            t.soltar();
        }
        g.desenhar(t, (float)r[0] + (float)(r[2] - 9) / 2.0f, r[1] + r[3] - 14, this.c(f > 0.16f ? -12961216 : -1));
    }

    private void perto(Tela t, int[] r, boolean toca) {
        int x = r[0];
        int y = r[1];
        int w = r[2];
        int h = r[3];
        t.arred(x, y, w, h, 10, this.c(-1942341056));
        ScreenBlockEntity be = this.os.pertoAgora();
        float k = 0.6666667f;
        if (be == null) {
            List<String> ls = t.quebrar(Component.m_237115_((String)"cinebloco.phone.none").getString(), w - 16, k, 2);
            for (int i = 0; i < ls.size(); ++i) {
                t.texto(ls.get(i), x + 8, y + (h > 40 ? 10 : 9) + i * 8, this.c(-855638017), k);
            }
            return;
        }
        boolean dePe = h > 40;
        int lx = x + 8;
        int ly = dePe ? y + 8 : y + 7;
        t.arred(lx, ly, 20, 20, 5, this.c(Aparelhos.cor(be.type()) | 0xFF000000));
        Aparelhos.glifo(be.type()).desenhar(t, (float)lx + 5.5f, (float)ly + 5.5f, this.c(-1));
        int tx = dePe ? x + 8 : x + 34;
        int ty = dePe ? y + 32 : y + 8;
        int tw = w - (dePe ? 16 : 60);
        t.texto(t.cabe(be.displayName().getString(), tw, k), tx, ty, this.c(-1), k);
        t.texto(t.cabe(Aparelhos.status(be), tw, k), tx, ty + 9, this.c(-1493172225), k);
        int bx = dePe ? x + w - 24 : x + w - 24;
        int by = dePe ? y + 8 : y + 9;
        t.arred(bx, by, 16, 16, 8, this.c(-218103809));
        (!be.isOn() ? Glifo.LIGAR : (Aparelhos.tocando(be) ? Glifo.PAUSA : Glifo.PLAY)).desenhar(t, (float)bx + 3.3333333f, (float)by + 3.3333333f, this.c(-15395044));
        if (toca) {
            this.zonas.zona(x, y, w, h, () -> {
                this.fechar();
                this.os.abrirDireto("controle", new int[]{x, y, w, h}, ap -> {
                    if (ap instanceof PeraOS.AbreAparelho) {
                        PeraOS.AbreAparelho ab = (PeraOS.AbreAparelho)((Object)ap);
                        ab.abrirAparelho(be);
                    }
                });
            });
            this.zonas.zona(bx - 4, by - 4, 24, 24, () -> Aparelhos.mandar(be, be.isOn() ? ControlAction.TOGGLE : ControlAction.POWER, 0L));
        }
    }
}

