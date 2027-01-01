/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ClientLevel
 */
package dev.cinebloco.client.peraos.apps;

import dev.cinebloco.client.peraos.AppComum;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.Mola;
import dev.cinebloco.client.peraos.Preferencias;
import dev.cinebloco.client.peraos.Relogio;
import dev.cinebloco.client.peraos.Rolagem;
import dev.cinebloco.client.peraos.Tela;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

public final class RelogioApp
extends AppComum {
    private static final int FUNDO = -16777216;
    private static final int GRUPO = -14935008;
    private static final int GRUPO2 = -13882320;
    private static final int LINHA = -13882318;
    private static final int LARANJA = -24822;
    private static final int VERDE = -13318311;
    private static final int VERMELHO = -47814;
    private static final int SOL = -11686;
    private static final int APAGADO = -7434605;
    private static final DateTimeFormatter HORA_PC = DateTimeFormatter.ofPattern("HH:mm");
    private static final int RODA = 14;
    private int aba;
    private final Mola abaMola = new Mola(0.32f, 0.86f, 0.0f);
    private static boolean rodando;
    private static long desde;
    private static long guardado;
    private static final List<Long> VOLTAS;
    private final Rolagem rolVoltas = new Rolagem();
    private final Rolagem rolAlarmes = new Rolagem();
    private final Mola folhaMola = new Mola(0.36f, 1.0f, 0.0f);
    private boolean folhaAberta;
    private int editando = -1;
    private final Rolagem rodaHora = new Rolagem().encaixe(14.0f);
    private final Rolagem rodaMinuto = new Rolagem().encaixe(14.0f);
    private int[] rodaHoraR;
    private int[] rodaMinutoR;

    @Override
    public String id() {
        return "relogio";
    }

    @Override
    public int fundo() {
        return -16777216;
    }

    @Override
    public void abriu() {
        Preferencias.carregar();
    }

    @Override
    public void fechou() {
        this.folhaAberta = false;
        this.folhaMola.ir(0.0f);
        this.editando = -1;
    }

    public void abrirAlarmes() {
        this.aba = 2;
        this.abaMola.ir(2.0f);
    }

    @Override
    public boolean voltar() {
        if (this.folhaAberta) {
            this.fecharFolha();
            return true;
        }
        return false;
    }

    private static long cronometro() {
        return guardado + (rodando ? Util.m_137550_() - desde : 0L);
    }

    @Override
    protected void quadro(float pt) {
        this.t.ret(0, 0, this.W, this.telaH, -16777216);
        boolean comFolha = this.editando != -1;
        boolean antes = this.vivo;
        if (comFolha) {
            this.vivo = false;
        }
        this.abas(this.Y0 + 4);
        switch (this.aba) {
            case 0: {
                this.mundo();
                break;
            }
            case 1: {
                this.cronometroPagina();
                break;
            }
            default: {
                this.alarmes();
            }
        }
        this.vivo = antes;
        if (comFolha) {
            this.folhaAlarme();
        }
    }

    private void abas(int y) {
        String[] nomes = new String[]{RelogioApp.txt("cinebloco.peraos.rl.mundo", new Object[0]), RelogioApp.txt("cinebloco.peraos.rl.cronometro", new Object[0]), RelogioApp.txt("cinebloco.peraos.rl.alarmes", new Object[0])};
        int w = this.tablet() ? 220 : this.W - 12;
        int x0 = (this.W - w) / 2;
        int cw = w / nomes.length;
        this.t.arred(x0, y, w, 14, 6, -14935008);
        float a = this.abaMola.alvo(this.aba).get();
        this.t.arred(Math.round((float)x0 + a * (float)cw) + 1, y + 1, cw - 2, 12, 5, -12566456);
        int i = 0;
        while (i < nomes.length) {
            int x = x0 + i * cw;
            boolean esta = Math.abs(a - (float)i) < 0.5f;
            this.t.texto(this.t.cabe(nomes[i], cw - 4, 0.6666667f), (float)x + ((float)cw - Math.min((float)(cw - 4), this.t.largura(nomes[i], 0.6666667f))) / 2.0f, y + 5, esta ? -1 : -5592406, 0.6666667f);
            int fi = i++;
            this.zona(x, y - 2, cw, 18, () -> {
                this.aba = fi;
            });
        }
    }

    private void mundo() {
        String hora = Relogio.hora();
        boolean tab = this.tablet();
        int k = 3;
        int hw = Tela.larguraRelogio(hora, k);
        int hy = this.Y0 + (tab ? 28 : 32);
        int hx = tab ? 14 : (this.W - hw) / 2;
        this.t.relogio(hora, hx, hy, k, -1);
        String dia = Relogio.dataCurta() + " \u00b7 " + Relogio.fase();
        long paraNoite = Relogio.faltam(18500L);
        long paraDia = Relogio.faltam(5500L);
        boolean noite = paraDia < paraNoite;
        String falta = RelogioApp.txt(noite ? "cinebloco.peraos.rl.amanhece" : "cinebloco.peraos.rl.anoitece", Relogio.emMinutos(noite ? paraDia : paraNoite));
        if (tab) {
            this.t.texto(dia, hx, hy + 52, -1, 1.0f);
            this.t.texto(falta, hx, hy + 64, noite ? -7429377 : -24822, 0.6666667f);
            this.semana(14 + hw / 2, hy + 78);
            this.arco(14 + hw / 2, this.Y0 + 168, 56, noite);
            this.info(this.W - 156, this.Y0 + 30, 150);
        } else {
            this.t.texto(this.t.cabe(dia, this.W - 8, 1.0f), ((float)this.W - Math.min((float)(this.W - 8), this.t.largura(dia, 1.0f))) / 2.0f, hy + 56, -1, 1.0f);
            this.t.texto(falta, ((float)this.W - this.t.largura(falta, 0.6666667f)) / 2.0f, hy + 68, noite ? -7429377 : -24822, 0.6666667f);
            this.semana(this.W / 2, hy + 80);
            this.arco(this.W / 2, this.Y0 + 166, 48, noite);
            this.info(6, this.Y0 + 184, this.W - 12);
        }
    }

    private void semana(int cx, int y) {
        long hoje = Relogio.dia();
        int s = Relogio.semana(hoje);
        int cw = 18;
        int x0 = cx - cw * 7 / 2;
        for (int i = 0; i < 7; ++i) {
            float k;
            long d = hoje - (long)s + (long)i;
            int x = x0 + i * cw;
            String ini = RelogioApp.txt("cinebloco.peraos.semana_letra." + i, new Object[0]);
            this.t.texto(ini, (float)x + ((float)cw - this.t.largura(ini, 0.6666667f)) / 2.0f, y, i >= 5 ? -7434605 : -5592406, 0.6666667f);
            if (d < 1L) continue;
            String n = String.valueOf(d);
            boolean eHoje = d == hoje;
            float f = k = n.length() > 3 ? 0.5f : 0.6666667f;
            if (eHoje) {
                this.t.arred(x + 2, y + 8, cw - 4, 13, 6, -24822);
            }
            this.t.texto(n, (float)x + ((float)cw - this.t.largura(n, k)) / 2.0f, y + 12 + (k < 0.6666667f ? 1 : 0), eHoje ? -1 : (d < hoje ? -7434605 : -1), k);
        }
    }

    private void arco(int cx, int cy, int r, boolean noite) {
        for (int i = 0; i <= 180; i += 3) {
            double ang = Math.toRadians(180 - i);
            this.t.ret(cx + (int)Math.round((double)r * Math.cos(ang)), cy - (int)Math.round((double)r * 0.55 * Math.sin(ang)), 1, 1, 0x4DFFFFFF);
        }
        this.t.ret(cx - r - 6, cy + 1, 2 * r + 12, 1, 0x66FFFFFF);
        long rel = Relogio.relogio();
        float f = noite ? (float)Math.floorMod(rel - 18000L, 24000L) / 12000.0f : (float)(rel - 6000L) / 12000.0f;
        f = Math.max(0.0f, Math.min(1.0f, f));
        double ang = Math.toRadians(180.0f - f * 180.0f);
        int gx = cx + (int)Math.round((double)r * Math.cos(ang)) - 4;
        int gy = cy - (int)Math.round((double)r * 0.55 * Math.sin(ang)) - 4;
        (noite ? Glifo.LUA : Glifo.SOL).desenhar(this.t, gx, gy, noite ? -2235393 : -11686);
        String a = noite ? "18:00" : "06:00";
        String b = noite ? "06:00" : "18:00";
        this.t.texto(a, cx - r - 10, cy + 5, -5592406, 0.6666667f);
        this.t.texto(b, (float)(cx + r + 10) - this.t.largura(b, 0.6666667f), cy + 5, -5592406, 0.6666667f);
    }

    private void info(int x, int y, int w) {
        this.t.arred(x, y, w, 62, 6, -14935008);
        String[][] l = new String[][]{{RelogioApp.txt("cinebloco.peraos.rl.lua", new Object[0]), Relogio.lua()}, {RelogioApp.txt("cinebloco.peraos.rl.tempo", new Object[0]), Relogio.tempo() + " \u00b7 " + Relogio.temperatura() + "\u00b0"}, {RelogioApp.txt("cinebloco.peraos.rl.hora_pc", new Object[0]), LocalTime.now().format(HORA_PC)}};
        ClientLevel nivel = Minecraft.m_91087_().f_91073_;
        Glifo ceu = nivel != null && nivel.m_46471_() ? Glifo.CHUVA : (Relogio.noite() ? Glifo.LUA : Glifo.SOL);
        Glifo[] g = new Glifo[]{Glifo.LUA, ceu, Glifo.RELOGIO};
        for (int i = 0; i < 3; ++i) {
            int yy = y + 3 + i * 20;
            g[i].desenhar(this.t, x + 6, yy + 4, -5592406);
            this.t.texto(l[i][0], x + 20, yy + 6, -1, 0.6666667f);
            String v = this.t.cabe(l[i][1], (float)(w - 30) - this.t.largura(l[i][0], 0.6666667f), 0.6666667f);
            this.t.texto(v, (float)(x + w - 6) - this.t.largura(v, 0.6666667f), yy + 6, -5592406, 0.6666667f);
            if (i >= 2) continue;
            this.t.ret(x + 20, yy + 18, w - 26, 1, -13882318);
        }
    }

    private static String tempo(long ms) {
        long cs = ms / 10L;
        return String.format(Locale.ROOT, "%02d:%02d,%02d", cs / 6000L, cs / 100L % 60L, cs % 100L);
    }

    private void cronometroPagina() {
        long ms = RelogioApp.cronometro();
        String s = RelogioApp.tempo(ms);
        boolean tab = this.tablet();
        float k = 3.0f;
        int ty = this.Y0 + (tab ? 30 : 44);
        int lado = tab ? 160 : this.W;
        this.t.texto(s, ((float)lado - this.t.largura(s, k)) / 2.0f, ty, -1, k);
        int by = ty + 40;
        int cx1 = lado / 4;
        int cx2 = lado * 3 / 4;
        boolean temAlgo = ms > 0L;
        this.botao(cx1, by, rodando ? RelogioApp.txt("cinebloco.peraos.rl.volta", new Object[0]) : RelogioApp.txt("cinebloco.peraos.rl.zerar", new Object[0]), -12829630, rodando || temAlgo ? -1 : 0x66FFFFFF, rodando || temAlgo, () -> {
            if (rodando) {
                VOLTAS.add(0, RelogioApp.cronometro());
            } else {
                guardado = 0L;
                VOLTAS.clear();
            }
        });
        this.botao(cx2, by, rodando ? RelogioApp.txt("cinebloco.peraos.rl.parar", new Object[0]) : RelogioApp.txt("cinebloco.peraos.rl.iniciar", new Object[0]), rodando ? Tela.mistura(-47814, -16777216, 0.15f) : Tela.mistura(-13318311, -16777216, 0.15f), -1, true, () -> {
            if (rodando) {
                guardado = RelogioApp.cronometro();
                rodando = false;
            } else {
                desde = Util.m_137550_();
                rodando = true;
            }
        });
        ArrayList<Long> parciais = new ArrayList<Long>();
        long ultimaVolta = 0L;
        for (int i = VOLTAS.size() - 1; i >= 0; --i) {
            parciais.add(0, VOLTAS.get(i) - ultimaVolta);
            ultimaVolta = VOLTAS.get(i);
        }
        int lx = tab ? 172 : 8;
        int lw = tab ? this.W - 180 : this.W - 16;
        int ly0 = tab ? this.Y0 + 24 : by + 30;
        int ly1 = this.Y0 + this.H;
        if (parciais.isEmpty() && !rodando) {
            return;
        }
        long minV = Long.MAX_VALUE;
        long maxV = Long.MIN_VALUE;
        Iterator iterator = parciais.iterator();
        while (iterator.hasNext()) {
            long v = (Long)iterator.next();
            minV = Math.min(minV, v);
            maxV = Math.max(maxV, v);
        }
        ArrayList<String[]> linhas = new ArrayList<String[]>();
        ArrayList<Integer> cores = new ArrayList<Integer>();
        linhas.add(new String[]{RelogioApp.txt("cinebloco.peraos.rl.volta_n", VOLTAS.size() + 1), RelogioApp.tempo(ms - ultimaVolta)});
        cores.add(-1);
        for (int i = 0; i < parciais.size(); ++i) {
            long v = (Long)parciais.get(i);
            linhas.add(new String[]{RelogioApp.txt("cinebloco.peraos.rl.volta_n", parciais.size() - i), RelogioApp.tempo(v)});
            cores.add(parciais.size() > 1 && v == minV ? -13318311 : (parciais.size() > 1 && v == maxV ? -47814 : -1));
        }
        this.t.recortar(lx - 2, ly0, lw + 4, ly1 - ly0);
        this.cortarZonas(lx - 2, ly0, lw + 4, ly1 - ly0);
        float sc = this.rolVoltas.pos(Math.max(0, linhas.size() * 18 + 4 - (ly1 - ly0)));
        for (int i = 0; i < linhas.size(); ++i) {
            int y = Math.round((float)(ly0 + i * 18) - sc);
            if (y + 18 < ly0 || y > ly1) continue;
            this.t.ret(lx, y, lw, 1, -13882318);
            this.t.texto(((String[])linhas.get(i))[0], lx + 2, y + 6, (Integer)cores.get(i), 0.6666667f);
            this.t.texto(((String[])linhas.get(i))[1], (float)(lx + lw - 2) - this.t.largura(((String[])linhas.get(i))[1], 0.6666667f), y + 6, (Integer)cores.get(i), 0.6666667f);
        }
        this.soltarZonas();
        this.t.soltar();
        this.area(lx - 2, ly0, lw + 4, ly1 - ly0, this.rolVoltas, false);
    }

    private void botao(int cx, int cy, String nome, int cor, int corTexto, boolean pode, Runnable acao) {
        boolean ap = pode && this.apertado(cx - 18, cy - 18, 36, 36);
        this.t.arred(cx - 18, cy - 18, 36, 36, 18, ap ? Tela.mistura(cor, -1, 0.15f) : cor);
        this.t.texto(nome, (float)cx - this.t.largura(nome, 0.6666667f) / 2.0f, cy - 2, corTexto, 0.6666667f);
        if (pode) {
            this.zona(cx - 18, cy - 18, 36, 36, acao);
        }
    }

    private void alarmes() {
        int i;
        int w = this.tablet() ? 236 : this.W - 12;
        int x = (this.W - w) / 2;
        int ya = this.Y0 + 22;
        int yb = this.Y0 + this.H;
        this.t.recortar(0, ya, this.W, yb - ya);
        this.cortarZonas(0, ya, this.W, yb - ya);
        List<String> dica = this.t.quebrar(RelogioApp.txt("cinebloco.peraos.rl.dica_alarme", new Object[0]), w - 8, 0.6666667f, 4);
        int n = Preferencias.alarmes.size();
        int conteudo = 92 + Math.max(1, n) * (n == 0 ? 26 : 32) + 8 + dica.size() * 8 + 6;
        int y = Math.round((float)(ya + 4) - this.rolAlarmes.pos(Math.max(0, conteudo - (yb - ya))));
        this.t.arred(x, y, w, 60, 7, -14935008);
        this.linhaCeu(x, y, w, Glifo.LUA, -24822, RelogioApp.txt("cinebloco.peraos.rl.ao_anoitecer", new Object[0]), RelogioApp.txt("cinebloco.peraos.rl.toca_as", "18:30"), Preferencias.alarmeNoite, () -> {
            Preferencias.alarmeNoite = !Preferencias.alarmeNoite;
        });
        this.t.ret(x + 20, y + 30, w - 20, 1, -13882318);
        this.linhaCeu(x, y + 30, w, Glifo.SOL, -11686, RelogioApp.txt("cinebloco.peraos.rl.ao_amanhecer", new Object[0]), RelogioApp.txt("cinebloco.peraos.rl.toca_as", "05:30"), Preferencias.alarmeDia, () -> {
            Preferencias.alarmeDia = !Preferencias.alarmeDia;
        });
        this.t.texto(RelogioApp.txt("cinebloco.peraos.rl.meus", new Object[0]), x + 4, (y += 72) + 3, -1, 1.0f);
        int bx = x + w - 15;
        boolean ap = this.apertado(bx - 4, y - 4, 22, 22);
        this.t.arred(bx, y - 1, 14, 14, 7, ap ? Tela.mistura(-24822, -1, 0.25f) : -24822);
        Glifo.MAIS.desenhar(this.t, (float)bx + 2.5f, (float)y + 1.5f, -15068666);
        this.zona(bx - 4, y - 4, 22, 22, () -> this.abrirFolha(-2));
        y += 16;
        if (n == 0) {
            this.t.arred(x, y, w, 26, 7, -14935008);
            this.t.texto(this.t.cabe(RelogioApp.txt("cinebloco.peraos.rl.nenhum", new Object[0]), w - 16, 0.6666667f), x + 8, y + 10, -7434605, 0.6666667f);
            this.zona(x, y, w, 26, () -> this.abrirFolha(-2));
            y += 26;
        } else {
            this.t.arred(x, y, w, n * 32, 7, -14935008);
            i = 0;
            while (i < n) {
                Preferencias.Alarme a = Preferencias.alarmes.get(i);
                int ry = y + i * 32;
                if (this.apertado(x, ry, w - 32, 32)) {
                    this.t.ret(x, ry + (i == 0 ? 3 : 0), w, 32 - (i == 0 ? 3 : 0) - (i == n - 1 ? 3 : 0), 0x12FFFFFF);
                }
                String hh = Relogio.hhmm(a.minuto);
                this.t.relogio(hh, x + 8, ry + 8, 1, a.ligado ? -1 : -7434605);
                this.t.texto(this.t.cabe(RelogioApp.txt("cinebloco.peraos.rl.todo_dia", new Object[0]), w - 70 - Tela.larguraRelogio(hh, 1), 0.6666667f), x + 14 + Tela.larguraRelogio(hh, 1), ry + 17, -7434605, 0.6666667f);
                this.interruptor(x + w - 26, ry + 11, a.ligado);
                if (i < n - 1) {
                    this.t.ret(x + 8, ry + 31, w - 8, 1, -13882318);
                }
                int fi = i++;
                this.zona(x, ry, w - 32, 32, () -> this.abrirFolha(fi));
                this.zona(x + w - 32, ry, 32, 32, () -> {
                    a.ligado = !a.ligado;
                    Preferencias.salvar();
                    if (a.ligado) {
                        this.avisoFalta(a.minuto);
                    }
                });
            }
            y += n * 32;
        }
        y += 8;
        for (i = 0; i < dica.size(); ++i) {
            this.t.texto(dica.get(i), x + 4, y + i * 8, -5592406, 0.6666667f);
        }
        this.soltarZonas();
        this.t.soltar();
        this.area(0, ya, this.W, yb - ya, this.rolAlarmes, false);
    }

    private void linhaCeu(int x, int y, int w, Glifo g, int cor, String nome, String sub, boolean ligado, Runnable trocar) {
        if (this.apertado(x, y, w, 30)) {
            this.t.ret(x, y + 2, w, 26, 0x12FFFFFF);
        }
        g.desenhar(this.t, x + 7, y + 6, cor);
        this.t.texto(this.t.cabe(nome, w - 20 - 32, 1.0f), x + 20, y + 6, -1, 1.0f);
        this.t.texto(this.t.cabe(sub, w - 20 - 32, 0.6666667f), x + 20, y + 18, -5592406, 0.6666667f);
        this.interruptor(x + w - 26, y + 10, ligado);
        this.zona(x, y, w, 30, () -> {
            trocar.run();
            Preferencias.salvar();
        });
    }

    private void interruptor(int x, int y, boolean ligado) {
        this.t.arred(x, y, 18, 10, 5, ligado ? -13318311 : -12039598);
        this.t.arred(x + (ligado ? 9 : 1), y + 1, 8, 8, 4, -1);
    }

    private void avisoFalta(int minuto) {
        this.aviso(Glifo.RELOGIO, -24822, Relogio.minutosCurto(Relogio.faltam(Relogio.ticks(minuto))));
    }

    private void abrirFolha(int qual) {
        this.editando = qual;
        this.folhaAberta = true;
        this.folhaMola.alvo(1.0f);
        int m = qual >= 0 && qual < Preferencias.alarmes.size() ? Preferencias.alarmes.get((int)qual).minuto : Relogio.minuto();
        this.rodaHora.pular(m / 60 * 14);
        this.rodaMinuto.pular(m % 60 * 14);
    }

    private void fecharFolha() {
        this.folhaAberta = false;
        this.folhaMola.soltar(0.0f);
    }

    private int escolhido() {
        int h = Math.max(0, Math.min(23, Math.round(this.rodaHora.pos(322.0f) / 14.0f)));
        int m = Math.max(0, Math.min(59, Math.round(this.rodaMinuto.pos(826.0f) / 14.0f)));
        return h * 60 + m;
    }

    private void folhaAlarme() {
        int altura;
        boolean editar = this.editando >= 0 && this.editando < Preferencias.alarmes.size();
        int fw = this.tablet() ? 240 : this.W;
        int y = this.folha(this.folhaMola, fw, altura = editar ? 176 : 150, -14935008, this::fecharFolha);
        if (y == Integer.MIN_VALUE) {
            if (!this.folhaAberta) {
                this.editando = -1;
            }
            return;
        }
        int x = (this.W - fw) / 2;
        String cancelar = RelogioApp.txt("cinebloco.peraos.rl.cancelar", new Object[0]);
        String salvar = RelogioApp.txt("cinebloco.peraos.rl.salvar", new Object[0]);
        String titulo = RelogioApp.txt(editar ? "cinebloco.peraos.rl.editar_alarme" : "cinebloco.peraos.rl.novo_alarme", new Object[0]);
        int ty = y + 13;
        boolean apC = this.apertado(x, y + 6, 50, 20);
        boolean apS = this.apertado(x + fw - 50, y + 6, 50, 20);
        this.t.texto(cancelar, x + 8, ty, apC ? Tela.mistura(-24822, -16777216, 0.4f) : -24822, 0.6666667f);
        this.t.texto(salvar, (float)(x + fw - 8) - this.t.largura(salvar, 0.6666667f), ty, apS ? Tela.mistura(-24822, -16777216, 0.4f) : -24822, 0.6666667f);
        this.t.texto(this.t.cabe(titulo, fw - 110, 0.6666667f), (float)x + ((float)fw - Math.min((float)(fw - 110), this.t.largura(titulo, 0.6666667f))) / 2.0f, ty, -1, 0.6666667f);
        this.zona(x, y + 6, 50, 20, this::fecharFolha);
        this.zona(x + fw - 50, y + 6, 50, 20, () -> this.salvar(editar));
        int yc = y + 70;
        int cx = this.W / 2;
        this.t.arred(cx - 44, yc - 7, 88, 14, 5, -13882320);
        this.rodaHoraR = new int[]{cx - 40, yc - 35, 34, 70};
        this.rodaMinutoR = new int[]{cx + 6, yc - 35, 34, 70};
        this.roda(this.rodaHoraR, 24, this.rodaHora);
        this.roda(this.rodaMinutoR, 60, this.rodaMinuto);
        this.t.texto(":", (float)cx - this.t.largura(":", 1.0f) / 2.0f, yc - 3, -1, 1.0f);
        String dica = RelogioApp.txt("cinebloco.peraos.rl.toca_todo_dia", Relogio.hhmm(this.escolhido()));
        this.t.texto(this.t.cabe(dica, fw - 16, 0.6666667f), (float)x + ((float)fw - Math.min((float)(fw - 16), this.t.largura(dica, 0.6666667f))) / 2.0f, yc + 44, -7434605, 0.6666667f);
        if (editar) {
            int ay;
            boolean apA = this.apertado(x + 8, ay = yc + 58, fw - 16, 20);
            this.t.arred(x + 8, ay, fw - 16, 20, 6, apA ? Tela.mistura(-13882320, -1, 0.08f) : -13882320);
            String ap = RelogioApp.txt("cinebloco.peraos.rl.apagar_alarme", new Object[0]);
            this.t.texto(ap, (float)x + ((float)fw - this.t.largura(ap, 0.6666667f)) / 2.0f, ay + 7, -47814, 0.6666667f);
            int qual = this.editando;
            this.zona(x + 8, ay, fw - 16, 20, () -> {
                if (qual >= 0 && qual < Preferencias.alarmes.size()) {
                    Preferencias.alarmes.remove(qual);
                    Preferencias.salvar();
                }
                this.fecharFolha();
            });
        }
    }

    private void roda(int[] r, int n, Rolagem rol) {
        float pos = rol.pos((n - 1) * 14);
        int yc = r[1] + r[3] / 2;
        this.t.recortar(r[0], r[1], r[2], r[3]);
        this.cortarZonas(r[0], r[1], r[2], r[3]);
        int i0 = Math.max(0, (int)Math.floor((pos - (float)r[3] / 2.0f) / 14.0f) - 1);
        int i1 = Math.min(n - 1, (int)Math.ceil((pos + (float)r[3] / 2.0f) / 14.0f) + 1);
        int i = i0;
        while (i <= i1) {
            float y = (float)yc - 7.0f + (float)(i * 14) - pos;
            float d = Math.min(1.0f, Math.abs(y + 7.0f - (float)yc) / ((float)r[3] / 2.0f));
            int a = Math.round(255.0f * Math.max(0.12f, 1.0f - d * 0.95f));
            int cor = d < 0.18f ? 0xFFFFFF : 11447986;
            String s = String.format(Locale.ROOT, "%02d", i);
            this.t.texto(s, (float)r[0] + ((float)r[2] - this.t.largura(s, 1.0f)) / 2.0f, y + 3.0f, a << 24 | cor, 1.0f);
            int fi = i++;
            this.zona(r[0], Math.round(y), r[2], 14, () -> rol.ir(fi * 14));
        }
        this.soltarZonas();
        this.t.soltar();
        this.area(r[0], r[1], r[2], r[3], rol, false);
    }

    private void salvar(boolean editar) {
        int m = this.escolhido();
        if (editar) {
            Preferencias.Alarme a = Preferencias.alarmes.get(this.editando);
            a.minuto = m;
            a.ligado = true;
            Preferencias.ordenarAlarmes();
            Preferencias.salvar();
        } else if (!Preferencias.novoAlarme(m)) {
            this.aviso(Glifo.RELOGIO, -24822, Glifo.FECHAR, -47814);
            this.fecharFolha();
            return;
        }
        this.avisoFalta(m);
        this.fecharFolha();
    }

    @Override
    public boolean rolou(int x, int y, double delta) {
        if (this.folhaAberta) {
            for (int[] r : new int[][]{this.rodaHoraR, this.rodaMinutoR}) {
                if (r == null || x < r[0] || x >= r[0] + r[2] || y < r[1] || y >= r[1] + r[3]) continue;
                (r == this.rodaHoraR ? this.rodaHora : this.rodaMinuto).rodinha(delta, 14.0f);
                return true;
            }
            return true;
        }
        return super.rolou(x, y, delta);
    }

    static {
        VOLTAS = new ArrayList<Long>();
    }
}

