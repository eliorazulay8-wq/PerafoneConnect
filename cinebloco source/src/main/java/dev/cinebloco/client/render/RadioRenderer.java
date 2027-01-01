/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.block.state.properties.Property
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.cinebloco.CineBloco;
import dev.cinebloco.block.Controles;
import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.render.FitaDesenho;
import dev.cinebloco.client.render.ScreenRenderer;
import dev.cinebloco.item.TapeItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.ScreenSettings;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.Property;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

final class RadioRenderer {
    private static final ResourceLocation TEX = CineBloco.id("textures/block/radio_partes.png");
    private static final float PZ = 5.25f;
    private static final float Y1 = 8.75f;
    private static final float[][] KNOBS = new float[][]{{5.25f, 4.4f}, {2.75f, 4.4f}};
    private static final float TECLA_X1 = 6.25f;
    private static final float TECLA_Z0 = 6.0f;
    private static final float TECLA_Z1 = 7.25f;
    private static final float[] DECK = new float[]{2.1f, 5.9f, 1.5f, 3.1f};
    private static final float[] FITA = new float[]{2.35f, 5.65f, 1.55f, 3.05f};
    private static final float ESCALA_ESQ = 4.62f;
    private static final float ESCALA_DIR = 2.12f;
    private static final float PONTEIRO_Y0 = 5.75f;
    private static final float PONTEIRO_Y1 = 7.6f;
    private static final float VU_X = 5.475f;
    private static final float VU_Y = 5.77f;
    static final int VOLTAR = 0;
    static final int TOCAR = 1;
    private static final float[] BOTAO_FRENTE = new float[]{0.0f, 0.0f, 16.0f, 16.0f};
    private static final float[] BOTAO_LADO = new float[]{16.0f, 0.0f, 16.0f, 4.0f};
    private static final float[] TECLA_LADO = new float[]{16.0f, 4.0f, 16.0f, 4.0f};
    private static final float[] FITA_UV = new float[]{0.0f, 16.0f, 32.0f, 16.0f};
    private static final float[] CARRETEL = new float[]{32.0f, 16.0f, 16.0f, 16.0f};
    private static final float[] BRANCO = new float[]{49.0f, 17.0f, 2.0f, 2.0f};
    private static final Map<ScreenBlockEntity, Anim> ANIM = new WeakHashMap<ScreenBlockEntity, Anim>();
    private static final float[] BANDS = new float[16];
    private static final float ABERTA = 32.0f;
    private static final float ACIMA = 1.6f;
    private static final float K7_X = (FITA[0] + FITA[1]) / 2.0f;
    private static final float K7_MEIO_X = (FITA[1] - FITA[0]) / 2.0f;
    private static final float K7_MEIO_Y = (FITA[3] - FITA[2]) / 2.0f;
    private static final float K7_MEIO_Z = 0.175f;
    private static final int[] CINZA_FITA = new int[]{34, 33, 36};

    private RadioRenderer() {
    }

    static void render(ScreenBlockEntity be, PoseStack pose, MultiBufferSource buffers, int light) {
        float tampa;
        long tecla;
        int apertada;
        float vol;
        if (be.m_58904_() == null) {
            return;
        }
        ScreenRuntime rt = MediaManager.runtime(be);
        ScreenSettings look = rt.lookSettings();
        ScreenRuntime.Status st = rt.status();
        boolean playing = st == ScreenRuntime.Status.PLAYING;
        ItemStack tape = be.tape();
        boolean fita = tape.m_41720_() instanceof TapeItem;
        long te = FitaDesenho.desde(be, be.fitaEntrou(), false);
        long ts = FitaDesenho.desde(be, be.fitaSaiu(), true);
        boolean entrando = fita && be.fitaEntrou() > 0L && te < 1150L;
        boolean saindo = be.fitaSaiu() > 0L && be.fitaSaiuTipo() == 2 && ts >= 0L && ts < 1000L;
        boolean teclaDaFita = fita && be.fitaEntrou() > 0L && te >= 1300L && te < 2050L;
        Anim a = ANIM.computeIfAbsent(be, k -> new Anim());
        long now = System.nanoTime();
        float dt = a.last == 0L ? 0.0f : Math.min(0.1f, (float)(now - a.last) / 1.0E9f);
        a.last = now;
        float alvo = RadioRenderer.estacao(be, rt.program());
        if (a.needle < 0.0f) {
            a.needle = alvo;
        }
        a.needle += (alvo - a.needle) * (1.0f - (float)Math.exp(-dt * 2.6f));
        float f = vol = look.muted ? 0.0f : look.volume;
        if (a.vol < 0.0f) {
            a.vol = vol;
        }
        a.vol += (vol - a.vol) * (1.0f - (float)Math.exp(-dt * 12.0f));
        if (playing && fita) {
            a.reel = (a.reel + dt * 220.0f) % 360.0f;
        }
        float nivel = 0.0f;
        if (playing && rt.spectrum(BANDS)) {
            float soma = 0.0f;
            for (float b : BANDS) {
                soma += b * b;
            }
            nivel = Math.min(1.0f, (float)Math.sqrt(soma / (float)BANDS.length) * 2.0f * a.vol);
        }
        int n = apertada = (tecla = be.m_58904_().m_46467_() - be.lastKeyTime()) >= 0L && tecla < 6L ? be.lastKey() : -1;
        if (tecla >= 0L && tecla < 14L && be.lastKey() == Controles.Part.VOLUME.ordinal()) {
            nivel = Math.max(nivel, a.vol);
        }
        if (tecla >= 0L && tecla < 9L && be.lastKey() == Controles.Part.SINTONIA.ordinal()) {
            nivel *= 0.15f;
        }
        a.vu = a.vu + (nivel - a.vu) * (1.0f - (float)Math.exp(-dt * (nivel > a.vu ? 22.0f : 3.5f)));
        pose.m_85836_();
        ScreenRenderer.orient(pose, be.facing());
        VertexConsumer vc = buffers.m_6299_(RenderType.m_110452_((ResourceLocation)TEX));
        RadioRenderer.knob(vc, pose, light, KNOBS[0][0], KNOBS[0][1], -135.0f + a.vol * 270.0f);
        RadioRenderer.knob(vc, pose, light, KNOBS[1][0], KNOBS[1][1], -135.0f + a.needle * 270.0f);
        for (int i = 0; i < 5; ++i) {
            float x1 = 6.17f - (float)i * 0.9f;
            float x0 = x1 - 0.82f;
            int baixa = i == 1 && (playing || teclaDaFita) || i == apertada ? 1 : 0;
            RadioRenderer.tecla(vc, pose.m_85850_(), light, i, x0, x1, 8.75f + (baixa != 0 ? 0.1f : 0.3f));
        }
        float f2 = entrando && te >= 0L ? RadioRenderer.tampaEntrando(te) : (tampa = saindo ? RadioRenderer.tampaSaindo(ts) : 0.0f);
        if (tampa > 0.01f) {
            RadioRenderer.quadN(vc, pose.m_85850_(), light, DECK[0], DECK[2], DECK[1], DECK[3], 5.246f, BRANCO, 14, 14, 16, 255);
        }
        if (entrando && te >= 150L) {
            RadioRenderer.k7Entrando(vc, pose, light, be, te, tampa);
        }
        if (saindo) {
            RadioRenderer.k7Saindo(vc, pose, light, be, ts, tampa);
        }
        if (fita && !entrando) {
            RadioRenderer.quadN(vc, pose.m_85850_(), light, FITA[0], FITA[2], FITA[1], FITA[3], 5.22f, FITA_UV, 255, 255, 255, 255);
            for (float rx : new float[]{FITA[1] - 0.3f * (FITA[1] - FITA[0]), FITA[1] - 0.7f * (FITA[1] - FITA[0])}) {
                pose.m_85836_();
                pose.m_252880_(rx / 16.0f, (FITA[3] - 0.52f * (FITA[3] - FITA[2])) / 16.0f, 0.0f);
                pose.m_252781_(Axis.f_252403_.m_252977_(a.reel));
                RadioRenderer.quadN(vc, pose.m_85850_(), light, -0.3f, -0.3f, 0.3f, 0.3f, 5.205f, CARRETEL, 255, 255, 255, 255);
                pose.m_85849_();
            }
        }
        int luz = (Boolean)be.m_58900_().m_61143_((Property)ScreenBlock.LIT) != false ? 0xF000F0 : light;
        float px = 4.62f + -2.5f * a.needle;
        RadioRenderer.quadN(vc, pose.m_85850_(), luz, px - 0.035f, 5.75f, px + 0.035f, 7.6f, 5.215f, BRANCO, 214, 38, 30, 255);
        pose.m_85836_();
        pose.m_252880_(0.3421875f, 0.360625f, 0.0f);
        pose.m_252781_(Axis.f_252403_.m_252977_(-46.0f + a.vu * 92.0f));
        RadioRenderer.quadN(vc, pose.m_85850_(), luz, -0.025f, 0.0f, 0.025f, 1.3f, 5.215f, BRANCO, 26, 24, 22, 255);
        pose.m_85849_();
        if (tampa > 0.01f) {
            pose.m_85836_();
            RadioRenderer.dobradica(pose, tampa);
            float alto = DECK[3] - DECK[2];
            PoseStack.Pose q = pose.m_85850_();
            RadioRenderer.quadN(vc, q, light, DECK[0], 0.0f, DECK[0] + 0.09f, alto, -0.005f, BRANCO, 38, 38, 42, 255);
            RadioRenderer.quadN(vc, q, light, DECK[1] - 0.09f, 0.0f, DECK[1], alto, -0.005f, BRANCO, 38, 38, 42, 255);
            RadioRenderer.quadN(vc, q, light, DECK[0], alto - 0.09f, DECK[1], alto, -0.005f, BRANCO, 38, 38, 42, 255);
            RadioRenderer.quadN(vc, q, light, DECK[0], 0.0f, DECK[1], 0.09f, -0.005f, BRANCO, 38, 38, 42, 255);
            FitaDesenho.cima(vc, q, light, DECK[0], -0.07f, DECK[1], 0.05f, alto, BRANCO, 52, 52, 56, 64.0f);
            RadioRenderer.quadN(buffers.m_6299_(RenderType.m_110473_((ResourceLocation)TEX)), q, light, DECK[0], 0.0f, DECK[1], alto, 0.0f, BRANCO, 70, 74, 84, 92);
            pose.m_85849_();
        } else {
            VertexConsumer glass = buffers.m_6299_(RenderType.m_110473_((ResourceLocation)TEX));
            RadioRenderer.quadN(glass, pose.m_85850_(), light, DECK[0], DECK[2], DECK[1], DECK[3], 5.13f, BRANCO, 70, 74, 84, 92);
        }
        pose.m_85849_();
    }

    private static void dobradica(PoseStack pose, float graus) {
        pose.m_252880_(0.0f, DECK[2] / 16.0f, 0.320625f);
        pose.m_252781_(Axis.f_252529_.m_252977_(-graus));
    }

    private static float tampaEntrando(long t) {
        if (t < 220L) {
            return 32.0f * FitaDesenho.mola(FitaDesenho.u(t, 0.0f, 220.0f));
        }
        if (t < 950L) {
            return 32.0f;
        }
        if (t < 1150L) {
            return 32.0f * (1.0f - FitaDesenho.suave(FitaDesenho.u(t, 950.0f, 1150.0f)));
        }
        return 0.0f;
    }

    private static float tampaSaindo(long t) {
        if (t < 200L) {
            return 32.0f * FitaDesenho.mola(FitaDesenho.u(t, 0.0f, 200.0f));
        }
        if (t < 700L) {
            return 32.0f;
        }
        return 32.0f * (1.0f - FitaDesenho.suave(FitaDesenho.u(t, 700.0f, 1000.0f)));
    }

    private static Vector3f naTampa(float graus, float acima) {
        Vector3f v = new Vector3f(0.0f, FITA[2] + K7_MEIO_Y - DECK[2] + acima, 0.26499987f);
        new Quaternionf().rotationX((float)Math.toRadians(-graus)).transform(v);
        return v.add(K7_X, DECK[2], 5.13f);
    }

    private static Quaternionf giroTampa(float graus) {
        return new Quaternionf().rotationX((float)Math.toRadians(-graus));
    }

    private static void k7Entrando(VertexConsumer vc, PoseStack pose, int light, ScreenBlockEntity be, long t, float tampa) {
        if (t < 650L) {
            float x = FitaDesenho.u(t, 150.0f, 650.0f);
            Vector3f alvo = RadioRenderer.naTampa(32.0f, 1.6f);
            Vector3f de = FitaDesenho.origem(be, alvo, 11.0f);
            Vector3f pos = new Vector3f((Vector3fc)de).lerp((Vector3fc)alvo, FitaDesenho.chega(x));
            pos.y += (float)Math.sin(Math.PI * (double)x) * 0.8f;
            RadioRenderer.k7(vc, pose, light, pos, FitaDesenho.giroNaMao(de, alvo).slerp((Quaternionfc)RadioRenderer.giroTampa(32.0f), FitaDesenho.suave(x)));
            return;
        }
        float acima = 1.6f * (1.0f - FitaDesenho.suave(FitaDesenho.u(t, 650.0f, 850.0f)));
        RadioRenderer.k7(vc, pose, light, RadioRenderer.naTampa(tampa, acima), RadioRenderer.giroTampa(tampa));
    }

    private static void k7Saindo(VertexConsumer vc, PoseStack pose, int light, ScreenBlockEntity be, long t, float tampa) {
        if (t < 450L) {
            float acima = 1.8f * FitaDesenho.sai(FitaDesenho.u(t, 250.0f, 450.0f));
            RadioRenderer.k7(vc, pose, light, RadioRenderer.naTampa(tampa, acima), RadioRenderer.giroTampa(tampa));
            return;
        }
        if (t >= 850L) {
            return;
        }
        float x = FitaDesenho.u(t, 450.0f, 850.0f);
        Vector3f de = RadioRenderer.naTampa(32.0f, 1.8f);
        Vector3f para = FitaDesenho.origem(be, de, 9.0f);
        Vector3f pos = new Vector3f((Vector3fc)de).lerp((Vector3fc)para, FitaDesenho.entra(x));
        pos.y += (float)Math.sin(Math.PI * (double)x) * 0.6f;
        RadioRenderer.k7(vc, pose, light, pos, RadioRenderer.giroTampa(32.0f).slerp((Quaternionfc)FitaDesenho.giroNaMao(para, de), FitaDesenho.suave(x)));
    }

    private static void k7(VertexConsumer vc, PoseStack pose, int light, Vector3f pos, Quaternionf giro) {
        pose.m_85836_();
        pose.m_252880_(pos.x / 16.0f, pos.y / 16.0f, pos.z / 16.0f);
        pose.m_252781_(giro);
        FitaDesenho.caixa(vc, pose.m_85850_(), light, K7_MEIO_X, K7_MEIO_Y, 0.175f, FITA_UV, BRANCO, CINZA_FITA, 64.0f);
        float w = FITA[1] - FITA[0];
        for (float rx : new float[]{K7_MEIO_X - 0.3f * w, K7_MEIO_X - 0.7f * w}) {
            float cy = K7_MEIO_Y - 0.52f * (FITA[3] - FITA[2]);
            RadioRenderer.quadN(vc, pose.m_85850_(), light, rx - 0.3f, cy - 0.3f, rx + 0.3f, cy + 0.3f, -0.19f, CARRETEL, 255, 255, 255, 255);
        }
        pose.m_85849_();
    }

    private static float estacao(ScreenBlockEntity be, MediaProgram p) {
        float t = 0.5f;
        if (!be.channelId().isEmpty()) {
            t = (float)Math.floorMod(be.channelId().hashCode(), 1000) / 999.0f;
        } else if (p != null && p.size() > 0) {
            t = ((float)p.index() + 0.5f) / (float)p.size();
        }
        return 0.04f + 0.92f * t;
    }

    private static void knob(VertexConsumer vc, PoseStack pose, int light, float cx, float cy, float graus) {
        pose.m_85836_();
        pose.m_252880_(cx / 16.0f, cy / 16.0f, 0.328125f);
        pose.m_252781_(Axis.f_252403_.m_252977_(graus));
        PoseStack.Pose p = pose.m_85850_();
        float r = 0.6f;
        float s = 0.35f;
        float d = 0.5f;
        RadioRenderer.knobBox(vc, p, light, r, s, d, 0.0f);
        RadioRenderer.knobBox(vc, p, light, s, r, d, 0.01f);
        pose.m_85849_();
    }

    private static void knobBox(VertexConsumer vc, PoseStack.Pose p, int light, float hx, float hy, float d, float off) {
        float s = 0.0625f;
        float t = 0.015625f;
        float x = hx * s;
        float y = hy * s;
        float z = (-d - off) * s;
        float u0 = (BOTAO_FRENTE[0] + BOTAO_FRENTE[2] * (0.5f - hx / 1.2f)) * t;
        float u1 = (BOTAO_FRENTE[0] + BOTAO_FRENTE[2] * (0.5f + hx / 1.2f)) * t;
        float v0 = (BOTAO_FRENTE[1] + BOTAO_FRENTE[3] * (0.5f - hy / 1.2f)) * t;
        float v1 = (BOTAO_FRENTE[1] + BOTAO_FRENTE[3] * (0.5f + hy / 1.2f)) * t;
        RadioRenderer.quad(vc, p, light, 0.0f, 0.0f, -1.0f, 255, 255, 255, 255, x, y, z, u0, v0, x, -y, z, u0, v1, -x, -y, z, u1, v1, -x, y, z, u1, v0);
        float[] l = BOTAO_LADO;
        float lu0 = l[0] * t;
        float lu1 = (l[0] + l[2]) * t;
        float lv0 = l[1] * t;
        float lv1 = (l[1] + l[3]) * t;
        RadioRenderer.quad(vc, p, light, 0.0f, 1.0f, 0.0f, 255, 255, 255, 255, -x, y, z, lu0, lv0, -x, y, 0.0f, lu0, lv1, x, y, 0.0f, lu1, lv1, x, y, z, lu1, lv0);
        RadioRenderer.quad(vc, p, light, 0.0f, -1.0f, 0.0f, 255, 255, 255, 255, -x, -y, 0.0f, lu0, lv1, -x, -y, z, lu0, lv0, x, -y, z, lu1, lv0, x, -y, 0.0f, lu1, lv1);
        RadioRenderer.quad(vc, p, light, 1.0f, 0.0f, 0.0f, 255, 255, 255, 255, x, y, 0.0f, lu0, lv1, x, -y, 0.0f, lu1, lv1, x, -y, z, lu1, lv0, x, y, z, lu0, lv0);
        RadioRenderer.quad(vc, p, light, -1.0f, 0.0f, 0.0f, 255, 255, 255, 255, -x, y, z, lu0, lv0, -x, -y, z, lu1, lv0, -x, -y, 0.0f, lu1, lv1, -x, y, 0.0f, lu0, lv1);
    }

    private static void tecla(VertexConsumer vc, PoseStack.Pose p, int light, int i, float x0, float x1, float topo) {
        float z0 = 6.0f;
        float z1 = 7.25f;
        float y0 = 8.7f;
        float u0 = (float)(32 + i * 6) / 64.0f;
        float u1 = (float)(38 + i * 6) / 64.0f;
        float v0 = 0.0f;
        float v1 = 0.125f;
        float s = 0.0625f;
        RadioRenderer.quad(vc, p, light, 0.0f, 1.0f, 0.0f, 255, 255, 255, 255, x0 * s, topo * s, z0 * s, u1, v1, x0 * s, topo * s, z1 * s, u1, v0, x1 * s, topo * s, z1 * s, u0, v0, x1 * s, topo * s, z0 * s, u0, v1);
        float lu0 = TECLA_LADO[0] / 64.0f;
        float lu1 = (TECLA_LADO[0] + TECLA_LADO[2]) / 64.0f;
        float lv0 = TECLA_LADO[1] / 64.0f;
        float lv1 = (TECLA_LADO[1] + TECLA_LADO[3]) / 64.0f;
        RadioRenderer.quad(vc, p, light, 0.0f, 0.0f, -1.0f, 255, 255, 255, 255, x1 * s, topo * s, z0 * s, lu0, lv0, x1 * s, y0 * s, z0 * s, lu0, lv1, x0 * s, y0 * s, z0 * s, lu1, lv1, x0 * s, topo * s, z0 * s, lu1, lv0);
        RadioRenderer.quad(vc, p, light, 0.0f, 0.0f, 1.0f, 255, 255, 255, 255, x0 * s, topo * s, z1 * s, lu0, lv0, x0 * s, y0 * s, z1 * s, lu0, lv1, x1 * s, y0 * s, z1 * s, lu1, lv1, x1 * s, topo * s, z1 * s, lu1, lv0);
        RadioRenderer.quad(vc, p, light, 1.0f, 0.0f, 0.0f, 255, 255, 255, 255, x1 * s, topo * s, z1 * s, lu0, lv0, x1 * s, y0 * s, z1 * s, lu0, lv1, x1 * s, y0 * s, z0 * s, lu1, lv1, x1 * s, topo * s, z0 * s, lu1, lv0);
        RadioRenderer.quad(vc, p, light, -1.0f, 0.0f, 0.0f, 255, 255, 255, 255, x0 * s, topo * s, z0 * s, lu0, lv0, x0 * s, y0 * s, z0 * s, lu0, lv1, x0 * s, y0 * s, z1 * s, lu1, lv1, x0 * s, topo * s, z1 * s, lu1, lv0);
    }

    private static void quadN(VertexConsumer vc, PoseStack.Pose p, int light, float x0, float y0, float x1, float y1, float z, float[] uv, int r, int g, int b, int alpha) {
        float s = 0.0625f;
        float u0 = uv[0] / 64.0f;
        float v0 = uv[1] / 64.0f;
        float u1 = (uv[0] + uv[2]) / 64.0f;
        float v1 = (uv[1] + uv[3]) / 64.0f;
        RadioRenderer.quad(vc, p, light, 0.0f, 0.0f, -1.0f, r, g, b, alpha, x1 * s, y1 * s, z * s, u0, v0, x1 * s, y0 * s, z * s, u0, v1, x0 * s, y0 * s, z * s, u1, v1, x0 * s, y1 * s, z * s, u1, v0);
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose p, int light, float nx, float ny, float nz, int r, int g, int b, int alpha, float ... v) {
        for (int i = 0; i < 20; i += 5) {
            vc.m_252986_(p.m_252922_(), v[i], v[i + 1], v[i + 2]).m_6122_(r, g, b, alpha).m_7421_(v[i + 3], v[i + 4]).m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(p.m_252943_(), nx, ny, nz).m_5752_();
        }
    }

    private static final class Anim {
        float needle = -1.0f;
        float vol = -1.0f;
        float reel;
        float vu;
        long last;

        private Anim() {
        }
    }
}

