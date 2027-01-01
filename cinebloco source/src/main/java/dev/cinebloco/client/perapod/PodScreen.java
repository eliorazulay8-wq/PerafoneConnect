/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.Util
 *  net.minecraft.client.CameraType
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  org.lwjgl.glfw.GLFW
 */
package dev.cinebloco.client.perapod;

import dev.cinebloco.client.Mp3Keys;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.mao.Pod3D;
import dev.cinebloco.client.perapod.PodOS;
import dev.cinebloco.client.perapod.PodSom;
import dev.cinebloco.client.perapod.RodaClique;
import dev.cinebloco.net.C2SMp3Control;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.ControlAction;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import org.lwjgl.glfw.GLFW;

public class PodScreen
extends Screen {
    @Nullable
    private static PodScreen aberta;
    private final InteractionHand mao;
    private final PodOS os = PodOS.get();
    private final RodaClique roda = new RodaClique();
    private final boolean naCara;
    private boolean abriu;
    @Nullable
    private CameraType cameraAntes;
    private RodaClique.Zona apertada = RodaClique.Zona.NADA;
    private long apertouEm;
    private long avancouEm;
    private boolean apertando;
    private boolean girando;
    private boolean segurou;
    private float anguloDedo = 0.7853982f;
    private long soltarDedoEm;
    private double rodaSoma;

    public PodScreen(InteractionHand mao) {
        super((Component)Component.m_237115_((String)"item.cinebloco.mp3"));
        this.mao = mao;
        Minecraft mc = Minecraft.m_91087_();
        if (!mc.f_91066_.m_92176_().m_90612_() && Pod3D.temAnimacao(mao)) {
            this.cameraAntes = mc.f_91066_.m_92176_();
            mc.f_91066_.m_92157_(CameraType.FIRST_PERSON);
        }
        this.naCara = Pod3D.temAnimacao(mao);
    }

    public boolean m_7043_() {
        return false;
    }

    protected void m_7856_() {
        aberta = this;
        GLFW.glfwSetInputMode((long)Minecraft.m_91087_().m_91268_().m_85439_(), (int)208897, (int)212994);
        if (!this.abriu) {
            this.abriu = true;
            if (this.naCara) {
                Pod3D.abrir(this.mao);
            }
            this.os.levantou();
        }
    }

    public void m_88315_(GuiGraphics g, int mx, int my, float pt) {
        if (!this.naCara || Pod3D.semMao()) {
            this.m_7379_();
            return;
        }
        if (!this.apertando || this.apertada == RodaClique.Zona.NADA) {
            float r = this.apertando ? 2.6f : 3.4f;
            Draw.disc(g, mx, my, r + 1.2f, -1727000300);
            Draw.disc(g, mx, my, r, -218103809);
            Draw.disc(g, mx, my, r - 1.4f, 1712328980);
        }
    }

    public void m_280273_(GuiGraphics g) {
    }

    public void m_86600_() {
        long agora = Util.m_137550_();
        if (this.apertando && !this.girando && (this.apertada == RodaClique.Zona.PROXIMA || this.apertada == RodaClique.Zona.ANTERIOR) && agora - this.apertouEm > 450L && agora - this.avancouEm >= 250L) {
            this.avancouEm = agora;
            this.segurou = true;
            this.os.avancar(this.apertada == RodaClique.Zona.PROXIMA ? 1 : -1);
            PodSom.tique();
        }
        if (this.soltarDedoEm > 0L && agora >= this.soltarDedoEm) {
            this.soltarDedoEm = 0L;
            Pod3D.soltar();
        }
    }

    @Nullable
    private static float[] naRoda(double mx, double my) {
        float[] f = Pod3D.naFrente(mx, my);
        if (f == null) {
            return null;
        }
        return new float[]{(f[0] - 0.0f) / 1.85f, -(f[1] - -2.0f) / 1.85f, f[0], f[1]};
    }

    public boolean m_6375_(double mx, double my, int button) {
        if (button == 1) {
            this.m_7379_();
            return true;
        }
        if (button != 0 || !Pod3D.pronto()) {
            return true;
        }
        float[] r = PodScreen.naRoda(mx, my);
        if (r == null) {
            return true;
        }
        if (r[2] >= -2.45f && r[2] <= 2.45f && r[3] >= 0.775f && r[3] <= 4.45f) {
            float sx = (r[2] - -2.45f) / 4.9f * (float)PodOS.W;
            float sy = (4.45f - r[3]) / 3.6749997f * (float)PodOS.H;
            this.os.tocarTela(sx, sy);
            return true;
        }
        RodaClique.Zona z = RodaClique.zona(r[0], r[1], 1.0f, 0.33513513f);
        if (z == RodaClique.Zona.NADA) {
            return true;
        }
        this.apertando = true;
        this.apertada = z;
        this.apertouEm = this.avancouEm = Util.m_137550_();
        this.girando = false;
        this.segurou = false;
        this.soltarDedoEm = 0L;
        float[] c = RodaClique.centroDe(z, 0.33513513f);
        Pod3D.tocar(c[0], c[1], true);
        if (z == RodaClique.Zona.MEIO) {
            this.os.centro();
        } else {
            this.roda.encostar((float)Math.atan2(r[1], r[0]));
        }
        return true;
    }

    public boolean m_7979_(double mx, double my, int button, double dx, double dy) {
        if (button != 0 || !this.apertando || this.apertada == RodaClique.Zona.MEIO || this.apertada == RodaClique.Zona.NADA) {
            return true;
        }
        float[] r = PodScreen.naRoda(mx, my);
        if (r == null) {
            return true;
        }
        float a = (float)Math.atan2(r[1], r[0]);
        int passos = this.roda.girar(a);
        if (!this.girando && this.roda.girou() > 0.24f) {
            this.girando = true;
        }
        if (this.girando) {
            this.anguloDedo = a;
            Pod3D.tocar(Mth.m_14089_((float)a) * 0.68f, Mth.m_14031_((float)a) * 0.68f, false);
            if (passos != 0) {
                this.os.girar(passos);
            }
        }
        return true;
    }

    public boolean m_6348_(double mx, double my, int button) {
        if (button != 0 || !this.apertando) {
            return true;
        }
        this.apertando = false;
        if (!this.girando && !this.segurou) {
            switch (this.apertada) {
                case MENU: {
                    this.os.menu();
                    break;
                }
                case PROXIMA: {
                    this.os.proxima();
                    break;
                }
                case ANTERIOR: {
                    this.os.anterior();
                    break;
                }
                case TOCAR: {
                    this.os.tocarPausar();
                    break;
                }
            }
        }
        this.roda.soltar();
        Pod3D.soltar();
        this.apertada = RodaClique.Zona.NADA;
        this.girando = false;
        return true;
    }

    public boolean m_6050_(double mx, double my, double delta) {
        if (!Pod3D.pronto()) {
            return true;
        }
        this.rodaSoma += delta;
        while (Math.abs(this.rodaSoma) >= 1.0) {
            int n = this.rodaSoma > 0.0 ? 1 : -1;
            this.rodaSoma -= (double)n;
            this.girarDedo(this.os.rolar(n));
        }
        return true;
    }

    private void girarDedo(int passos) {
        if (this.os.querFoco()) {
            return;
        }
        this.anguloDedo += (float)passos * 0.31415927f;
        Pod3D.tocar(Mth.m_14089_((float)this.anguloDedo) * 0.68f, Mth.m_14031_((float)this.anguloDedo) * 0.68f, false);
        this.soltarDedoEm = Util.m_137550_() + 90L;
    }

    private void apertarPeloTeclado(RodaClique.Zona z, Runnable acao) {
        if (this.os.querFoco()) {
            acao.run();
            return;
        }
        float[] c = RodaClique.centroDe(z, 0.33513513f);
        Pod3D.tocar(c[0], c[1], true);
        this.soltarDedoEm = Util.m_137550_() + 120L;
        acao.run();
    }

    public boolean m_7933_(int key, int scan, int mods) {
        Minecraft mc = Minecraft.m_91087_();
        boolean digitando = this.os.digitando();
        if (key == 256 || !digitando && mc.f_91066_.f_92092_.m_90832_(key, scan)) {
            this.m_7379_();
            return true;
        }
        if (!Pod3D.pronto()) {
            return true;
        }
        if (digitando) {
            if (key == 265 || key == 264) {
                this.os.rolar(key == 265 ? 1 : -1);
            } else {
                this.os.tecla(key, mods);
            }
            return true;
        }
        switch (key) {
            case 265: {
                this.girarDedo(this.os.rolar(1));
                break;
            }
            case 264: {
                this.girarDedo(this.os.rolar(-1));
                break;
            }
            case 263: {
                this.apertarPeloTeclado(RodaClique.Zona.ANTERIOR, this.os::anterior);
                break;
            }
            case 262: {
                this.apertarPeloTeclado(RodaClique.Zona.PROXIMA, this.os::proxima);
                break;
            }
            case 257: 
            case 335: {
                this.apertarPeloTeclado(RodaClique.Zona.MEIO, this.os::centro);
                break;
            }
            case 32: {
                this.apertarPeloTeclado(RodaClique.Zona.TOCAR, this.os::tocarPausar);
                break;
            }
            case 259: {
                this.apertarPeloTeclado(RodaClique.Zona.MENU, this.os::menu);
                break;
            }
            case 77: {
                CBNetwork.sendToServer(new C2SMp3Control(ControlAction.MUTE, 0L));
                break;
            }
            default: {
                if (Mp3Keys.VOL_UP.m_90832_(key, scan) || Mp3Keys.VOL_UP_NUM.m_90832_(key, scan)) {
                    this.os.girarVolume(5);
                    break;
                }
                if (Mp3Keys.VOL_DOWN.m_90832_(key, scan) || Mp3Keys.VOL_DOWN_NUM.m_90832_(key, scan)) {
                    this.os.girarVolume(-5);
                    break;
                }
                return super.m_7933_(key, scan, mods);
            }
        }
        return true;
    }

    public boolean m_5534_(char c, int mods) {
        if (Pod3D.pronto() && this.os.digitando()) {
            return this.os.caractere(c);
        }
        return super.m_5534_(c, mods);
    }

    public void m_7400_(List<Path> paths) {
        this.os.arquivos(paths);
    }

    public void m_7379_() {
        if (!Pod3D.fechar(() -> super.m_7379_())) {
            super.m_7379_();
        }
    }

    public void m_7861_() {
        Pod3D.parar();
        if (aberta == this) {
            aberta = null;
        }
        Minecraft mc = Minecraft.m_91087_();
        if (this.cameraAntes != null) {
            mc.f_91066_.m_92157_(this.cameraAntes);
            this.cameraAntes = null;
        }
        GLFW.glfwSetInputMode((long)mc.m_91268_().m_85439_(), (int)208897, (int)212993);
        super.m_7861_();
    }

    public void autotest(String acao, String arg) {
        switch (acao) {
            case "girar": {
                int n = Integer.parseInt(arg);
                this.os.girar(n);
                this.girarDedo(n);
                break;
            }
            case "rolar": {
                this.girarDedo(this.os.rolar(Integer.parseInt(arg)));
                break;
            }
            case "meio": {
                this.apertarPeloTeclado(RodaClique.Zona.MEIO, this.os::centro);
                break;
            }
            case "menu": {
                this.apertarPeloTeclado(RodaClique.Zona.MENU, this.os::menu);
                break;
            }
            case "proxima": {
                this.apertarPeloTeclado(RodaClique.Zona.PROXIMA, this.os::proxima);
                break;
            }
            case "anterior": {
                this.apertarPeloTeclado(RodaClique.Zona.ANTERIOR, this.os::anterior);
                break;
            }
            case "tocar": {
                this.apertarPeloTeclado(RodaClique.Zona.TOCAR, this.os::tocarPausar);
                break;
            }
            case "tela": {
                String[] xy = arg.split(",");
                this.os.tocarTela(Float.parseFloat(xy[0]), Float.parseFloat(xy[1]));
                break;
            }
            case "pagina": {
                this.os.autotestPagina(arg);
                break;
            }
            case "digitar": {
                this.os.autotestDigitar(arg);
                break;
            }
            case "enter": {
                if (this.os.tecla(257, 0)) break;
                this.os.centro();
                break;
            }
            case "arquivos": {
                ArrayList<Path> ps = new ArrayList<Path>();
                for (String s : arg.split("\\|")) {
                    if (s.isBlank()) continue;
                    ps.add(Path.of(s.strip(), new String[0]));
                }
                this.os.arquivos(ps);
                break;
            }
        }
    }
}

