/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.SharedConstants
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 */
package dev.cinebloco.client.peraos;

import dev.cinebloco.client.peraos.Tela;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class Campo {
    private static final float K = 0.6666667f;
    private String texto = "";
    private int cursor;
    private boolean foco;
    private boolean tudo;
    private long piscaDesde;
    private final int max;
    private float desloc;
    private int ux;
    private int uw;
    @Nullable
    public Runnable enviar;

    public Campo(int max) {
        this.max = max;
    }

    public String texto() {
        return this.texto;
    }

    public void texto(String s) {
        this.texto = this.limpar(s);
        this.cursor = this.texto.length();
        this.tudo = false;
        this.piscaDesde = Util.m_137550_();
    }

    public boolean foco() {
        return this.foco;
    }

    public void foco(boolean f) {
        this.foco = f;
        if (!f) {
            this.tudo = false;
        }
        this.piscaDesde = Util.m_137550_();
    }

    private String limpar(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length() && b.length() < this.max; ++i) {
            char c = s.charAt(i);
            if (c == '\n' || c == '\r' || c == '\t') {
                c = ' ';
            }
            if (!SharedConstants.m_136188_((char)c)) continue;
            b.append(c);
        }
        return b.toString();
    }

    public void desenhar(Tela t, int x, int y, int w, int h, String dica, int corTexto, int corCursor) {
        this.ux = x;
        this.uw = w;
        int ty = y + (h - 5) / 2;
        t.recortar(x, y, w, h);
        if (this.texto.isEmpty()) {
            t.texto(t.cabe(dica, w - 2, 0.6666667f), x, ty, corTexto & 0xFFFFFF | 0x73000000, 0.6666667f);
        } else {
            float antes = t.largura(this.texto.substring(0, this.cursor), 0.6666667f);
            float todo = t.largura(this.texto, 0.6666667f);
            if (antes - this.desloc > (float)(w - 2)) {
                this.desloc = antes - (float)(w - 2);
            }
            if (antes - this.desloc < 0.0f) {
                this.desloc = antes;
            }
            this.desloc = Math.max(0.0f, Math.min(this.desloc, Math.max(0.0f, todo - (float)(w - 2))));
            float tx = (float)x - this.desloc;
            if (this.tudo && this.foco) {
                t.ret(Math.round(tx) - 1, ty - 1, Math.round(todo) + 2, 7, corCursor & 0xFFFFFF | 0x66000000);
            }
            t.texto(this.texto, tx, ty, corTexto, 0.6666667f);
        }
        if (this.foco && !this.tudo && (Util.m_137550_() - this.piscaDesde) / 530L % 2L == 0L) {
            float cx = this.texto.isEmpty() ? (float)x : (float)x - this.desloc + t.largura(this.texto.substring(0, this.cursor), 0.6666667f);
            t.ret(Math.round(cx), ty - 1, 1, 7, corCursor);
        }
        t.soltar();
    }

    public void tocar(Tela t, int px) {
        this.foco(true);
        float alvo = (float)(px - this.ux) + this.desloc;
        int melhor = 0;
        float dist = Float.MAX_VALUE;
        for (int i = 0; i <= this.texto.length(); ++i) {
            float d = Math.abs(t.largura(this.texto.substring(0, i), 0.6666667f) - alvo);
            if (!(d < dist)) continue;
            dist = d;
            melhor = i;
        }
        this.cursor = melhor;
    }

    public boolean tecla(int key, int mods) {
        if (!this.foco) {
            return false;
        }
        boolean ctrl = Screen.m_96637_();
        this.piscaDesde = Util.m_137550_();
        if (key == 257 || key == 335) {
            this.tudo = false;
            if (this.enviar != null) {
                this.enviar.run();
            }
            return true;
        }
        if (Screen.m_96634_((int)key)) {
            this.tudo = !this.texto.isEmpty();
            return true;
        }
        if (Screen.m_96632_((int)key)) {
            if (!this.texto.isEmpty()) {
                Minecraft.m_91087_().f_91068_.m_90911_(this.texto);
            }
            return true;
        }
        if (Screen.m_96630_((int)key)) {
            this.inserir(Minecraft.m_91087_().f_91068_.m_90876_());
            return true;
        }
        switch (key) {
            case 259: {
                if (this.tudo) {
                    this.texto("");
                } else if (this.cursor > 0) {
                    int de = ctrl ? this.palavraAntes(this.cursor) : this.cursor - 1;
                    this.texto = this.texto.substring(0, de) + this.texto.substring(this.cursor);
                    this.cursor = de;
                }
                return true;
            }
            case 261: {
                if (this.tudo) {
                    this.texto("");
                } else if (this.cursor < this.texto.length()) {
                    int ate = ctrl ? this.palavraDepois(this.cursor) : this.cursor + 1;
                    this.texto = this.texto.substring(0, this.cursor) + this.texto.substring(ate);
                }
                return true;
            }
            case 263: {
                this.cursor = this.tudo ? 0 : (ctrl ? this.palavraAntes(this.cursor) : Math.max(0, this.cursor - 1));
                this.tudo = false;
                return true;
            }
            case 262: {
                this.cursor = this.tudo ? this.texto.length() : (ctrl ? this.palavraDepois(this.cursor) : Math.min(this.texto.length(), this.cursor + 1));
                this.tudo = false;
                return true;
            }
            case 268: {
                this.cursor = 0;
                this.tudo = false;
                return true;
            }
            case 269: {
                this.cursor = this.texto.length();
                this.tudo = false;
                return true;
            }
        }
        return key >= 32 && key <= 96 && !ctrl;
    }

    public boolean caractere(char c) {
        if (!this.foco || !SharedConstants.m_136188_((char)c)) {
            return false;
        }
        this.inserir(String.valueOf(c));
        return true;
    }

    private void inserir(String s) {
        s = this.limpar(s);
        if (this.tudo) {
            this.texto = "";
            this.cursor = 0;
            this.tudo = false;
        }
        int cabe = Math.max(0, this.max - this.texto.length());
        if (s.length() > cabe) {
            s = s.substring(0, cabe);
        }
        this.texto = this.texto.substring(0, this.cursor) + s + this.texto.substring(this.cursor);
        this.cursor += s.length();
        this.piscaDesde = Util.m_137550_();
    }

    private int palavraAntes(int i) {
        int j;
        for (j = i; j > 0 && this.texto.charAt(j - 1) == ' '; --j) {
        }
        while (j > 0 && this.texto.charAt(j - 1) != ' ') {
            --j;
        }
        return j;
    }

    private int palavraDepois(int i) {
        int j;
        for (j = i; j < this.texto.length() && this.texto.charAt(j) == ' '; ++j) {
        }
        while (j < this.texto.length() && this.texto.charAt(j) != ' ') {
            ++j;
        }
        return j;
    }
}

