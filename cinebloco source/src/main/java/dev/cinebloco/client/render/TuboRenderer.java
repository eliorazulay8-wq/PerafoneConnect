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
 *  net.minecraft.util.Mth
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
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.peraos.Relogio;
import dev.cinebloco.client.render.FitaDesenho;
import dev.cinebloco.client.render.ScreenRenderer;
import dev.cinebloco.item.TapeItem;
import dev.cinebloco.screen.MediaProgram;
import java.lang.invoke.LambdaMetafactory;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

final class TuboRenderer {
    private static final ResourceLocation TEX = CineBloco.id("textures/block/tubo_partes.png");
    private static final float PAINEL_Z = 3.25f;
    private static final float VIDEO_Z = 2.75f;
    private static final float[] DIAL = new float[]{3.25f, 11.75f, 1.0f, 0.5f, 0.75f};
    private static final float[] VOLUME = new float[]{3.25f, 9.25f, 0.75f, 0.375f, 0.5f};
    private static final float[][] TECLAS = new float[][]{{6.15f, 6.75f}, {5.4f, 6.0f}, {4.65f, 5.25f}, {3.9f, 4.5f}, {3.15f, 3.75f}};
    private static final Controles.Part[] TECLA_PART = new Controles.Part[]{Controles.Part.EJETAR, Controles.Part.VOLTAR, Controles.Part.TOCAR, Controles.Part.AVANCAR, Controles.Part.PARAR};
    private static final float[] BOTAO_FRENTE = new float[]{0.0f, 0.0f, 16.0f, 16.0f};
    private static final float[] BOTAO_LADO = new float[]{16.0f, 0.0f, 16.0f, 4.0f};
    private static final float[] BRANCO = new float[]{17.0f, 9.0f, 2.0f, 2.0f};
    private static final float[] FITA = new float[]{0.0f, 16.0f, 32.0f, 8.0f};
    private static final int[] VERDE = new int[]{120, 255, 160};
    private static final int[] AMBAR = new int[]{255, 176, 64};
    private static final long CONTADOR_MS = 3000L;
    private static final Map<ScreenBlockEntity, Anim> ANIM = new WeakHashMap<ScreenBlockEntity, Anim>();
    private static final float SLOT_X = 10.5f;
    private static final float SLOT_Y = 0.68f;
    private static final float MEIO_X = 2.5f;
    private static final float MEIO_Y = 0.3f;
    private static final float MEIO_Z = 1.375f;
    private static final float LOMBADA_DENTRO = 2.0f;
    private static final float LOMBADA_METADE = 1.2f;
    private static final float LOMBADA_FORA = -0.4f;
    private static final int[] PRETO_FITA = new int[]{24, 24, 27};

    private TuboRenderer() {
    }

    /*
     * Unable to fully structure code
     */
    static void render(ScreenBlockEntity be, PoseStack pose, MultiBufferSource buffers, int light) {
        if (be.m_58904_() == null) {
            return;
        }
        ctl = be.controller() != null ? be.controller() : be;
        rt = MediaManager.runtime(be);
        look = rt.lookSettings();
        st = rt.status();
        a = TuboRenderer.ANIM.computeIfAbsent(be, (Function<ScreenBlockEntity, Anim>)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;)Ljava/lang/Object;, lambda$render$0(dev.cinebloco.block.ScreenBlockEntity ), (Ldev/cinebloco/block/ScreenBlockEntity;)Ldev/cinebloco/client/render/TuboRenderer$Anim;)());
        now = System.nanoTime();
        dt = a.last == 0L ? 0.0f : Math.min(0.1f, (float)(now - a.last) / 1.0E9f);
        a.last = now;
        alvo = TuboRenderer.canal(ctl, rt.program());
        if (a.canal < 0.0f) {
            a.canal = alvo;
        }
        a.canal += (alvo - a.canal) * (1.0f - (float)Math.exp(-dt * 2.6f));
        v0 = vol = look.muted != false ? 0.0f : look.volume;
        if (a.vol < 0.0f) {
            a.vol = vol;
        }
        a.vol += (vol - a.vol) * (1.0f - (float)Math.exp(-dt * 12.0f));
        pose.m_85836_();
        ScreenRenderer.orient(pose, be.facing());
        vc = buffers.m_6299_(RenderType.m_110452_((ResourceLocation)TuboRenderer.TEX));
        TuboRenderer.knob(vc, pose, light, TuboRenderer.DIAL, -135.0f + a.canal * 270.0f);
        TuboRenderer.knob(vc, pose, light, TuboRenderer.VOLUME, -135.0f + a.vol * 270.0f);
        tape = ctl.tape();
        var18_15 = tape.m_41720_();
        if (!(var18_15 instanceof TapeItem)) ** GOTO lbl-1000
        t = (TapeItem)var18_15;
        if (t.kind == TapeItem.Kind.VHS) {
            v1 = true;
        } else lbl-1000:
        // 2 sources

        {
            v1 = false;
        }
        fita = v1;
        te = FitaDesenho.desde(ctl, ctl.fitaEntrou(), false);
        v2 = anima = fita != false && ctl.fitaEntrou() > 0L && te < 900L;
        if (anima) {
            if (te >= 0L) {
                TuboRenderer.vhsEntrando(vc, pose, light, ctl, te);
            }
        } else if (fita) {
            TuboRenderer.fita(vc, pose.m_85850_(), light);
        }
        ts = FitaDesenho.desde(ctl, ctl.fitaSaiu(), true);
        if (ctl.fitaSaiu() > 0L && ctl.fitaSaiuTipo() == 1 && ts >= 0L && ts < 900L) {
            TuboRenderer.vhsSaindo(vc, pose, light, ctl, ts);
        }
        carregando = fita != false && ctl.fitaEntrou() > 0L && te >= 0L && te < 1500L;
        tecla = be.m_58904_().m_46467_() - ctl.lastKeyTime();
        for (i = 0; i < TuboRenderer.TECLAS.length; ++i) {
            aperto = tecla >= 0L && tecla < 6L && ctl.lastKey() == TuboRenderer.TECLA_PART[i].ordinal();
            v3 = tocando = TuboRenderer.TECLA_PART[i] == Controles.Part.TOCAR && (st == ScreenRuntime.Status.PLAYING || carregando != false && te >= 900L);
            if (!aperto && !tocando) continue;
            TuboRenderer.quadN(vc, pose.m_85850_(), light, TuboRenderer.TECLAS[i][0], 0.55f, TuboRenderer.TECLAS[i][1], 0.95f, 2.73f, TuboRenderer.BRANCO, 124, 126, 131, 255);
            TuboRenderer.quadN(vc, pose.m_85850_(), light, TuboRenderer.TECLAS[i][0], 0.86f, TuboRenderer.TECLAS[i][1], 0.95f, 2.725f, TuboRenderer.BRANCO, 44, 44, 48, 255);
        }
        prog = rt.program();
        video = ctl.isOn() != false && prog != null && prog.hasMedia() != false && prog.isImage() == false && (st == ScreenRuntime.Status.PLAYING || st == ScreenRuntime.Status.PAUSED);
        ms = System.currentTimeMillis();
        v4 = tocando = st == ScreenRuntime.Status.PLAYING;
        if (tocando && !a.tocava) {
            a.tocouEm = ms;
        }
        a.tocava = tocando;
        contador = video != false && (ms - a.tocouEm < 3000L || ctl.lastKey() >= 0 && be.m_58904_().m_46467_() - ctl.lastKeyTime() < 60L);
        inicio = 4.8f;
        if (carregando) {
            texto = "LOAd";
            pontos = false;
            cor = TuboRenderer.VERDE;
            inicio = 4.66f;
        } else if (!contador) {
            texto = Relogio.hora();
            pontos = ms % 1000L < 500L;
            cor = TuboRenderer.AMBAR;
        } else {
            s = Math.max(0L, rt.positionMs(ClientClock.serverNow())) / 1000L;
            texto = s >= 6000L ? String.format("%02d:%02d", new Object[]{s / 3600L, s / 60L % 60L}) : String.format("%02d:%02d", new Object[]{s / 60L, s % 60L});
            pontos = st != ScreenRuntime.Status.PAUSED || ms % 1000L < 500L;
            cor = TuboRenderer.VERDE;
        }
        TuboRenderer.visor(buffers.m_6299_(RenderType.m_234338_((ResourceLocation)TuboRenderer.TEX)), pose.m_85850_(), texto, pontos, cor, inicio);
        pose.m_85849_();
    }

    private static void vhsEntrando(VertexConsumer vc, PoseStack pose, int light, ScreenBlockEntity ctl, long t) {
        Vector3f fora = new Vector3f(10.5f, 0.68f, 0.975f);
        if (t < 380L) {
            float x = FitaDesenho.u(t, 0.0f, 380.0f);
            Vector3f de = FitaDesenho.origem(ctl, fora, 12.0f);
            Vector3f pos = new Vector3f((Vector3fc)de).lerp((Vector3fc)fora, FitaDesenho.chega(x));
            pos.y += (float)Math.sin(Math.PI * (double)x) * 0.9f;
            Quaternionf giro = FitaDesenho.giroNaMao(de, fora).slerp((Quaternionfc)new Quaternionf(), FitaDesenho.suave(x));
            TuboRenderer.vhs(vc, pose, light, pos, giro);
            return;
        }
        float lombada = t < 700L ? Mth.m_14179_((float)FitaDesenho.suave(FitaDesenho.u(t, 380.0f, 700.0f)), (float)-0.4f, (float)1.2f) : (t < 760L ? 1.2f : Mth.m_14179_((float)FitaDesenho.entra(FitaDesenho.u(t, 760.0f, 900.0f)), (float)1.2f, (float)2.0f));
        TuboRenderer.vhs(vc, pose, light, new Vector3f(10.5f, 0.68f, lombada + 1.375f), new Quaternionf());
    }

    private static void vhsSaindo(VertexConsumer vc, PoseStack pose, int light, ScreenBlockEntity ctl, long t) {
        if (t < 420L) {
            float lombada = t < 120L ? Mth.m_14179_((float)FitaDesenho.sai(FitaDesenho.u(t, 0.0f, 120.0f)), (float)2.0f, (float)0.9f) : Mth.m_14179_((float)FitaDesenho.suave(FitaDesenho.u(t, 120.0f, 420.0f)), (float)0.9f, (float)-0.4f);
            TuboRenderer.vhs(vc, pose, light, new Vector3f(10.5f, 0.68f, lombada + 1.375f), new Quaternionf());
            return;
        }
        float x = FitaDesenho.u(t, 420.0f, 900.0f);
        Vector3f fora = new Vector3f(10.5f, 0.68f, 0.975f);
        Vector3f para = FitaDesenho.origem(ctl, fora, 9.0f);
        Vector3f pos = new Vector3f((Vector3fc)fora).lerp((Vector3fc)para, FitaDesenho.entra(x));
        pos.y += (float)Math.sin(Math.PI * (double)x) * 0.7f;
        TuboRenderer.vhs(vc, pose, light, pos, new Quaternionf().slerp((Quaternionfc)FitaDesenho.giroNaMao(para, fora), FitaDesenho.suave(x)));
    }

    private static void vhs(VertexConsumer vc, PoseStack pose, int light, Vector3f pos, Quaternionf giro) {
        pose.m_85836_();
        pose.m_252880_(pos.x / 16.0f, pos.y / 16.0f, pos.z / 16.0f);
        pose.m_252781_(giro);
        FitaDesenho.caixa(vc, pose.m_85850_(), light, 2.5f, 0.3f, 1.375f, FITA, BRANCO, PRETO_FITA, 64.0f);
        FitaDesenho.cima(vc, pose.m_85850_(), light, -1.3f, -0.55f, 1.3f, 0.45f, 0.30400002f, BRANCO, 78, 58, 44, 64.0f);
        pose.m_85849_();
    }

    private static float canal(ScreenBlockEntity ctl, MediaProgram p) {
        float t = 0.5f;
        if (!ctl.channelId().isEmpty()) {
            t = (float)Math.floorMod(ctl.channelId().hashCode(), 1000) / 999.0f;
        } else if (p != null && p.size() > 0) {
            t = ((float)p.index() + 0.5f) / (float)p.size();
        }
        return 0.04f + 0.92f * t;
    }

    private static void knob(VertexConsumer vc, PoseStack pose, int light, float[] k, float graus) {
        pose.m_85836_();
        pose.m_252880_(k[0] / 16.0f, k[1] / 16.0f, 0.203125f);
        pose.m_252781_(Axis.f_252403_.m_252977_(graus));
        TuboRenderer.knobBox(vc, pose.m_85850_(), light, k[2], k[3], k[4], k[2], 0.0f);
        TuboRenderer.knobBox(vc, pose.m_85850_(), light, k[3], k[2], k[4], k[2], 0.01f);
        pose.m_85849_();
    }

    private static void knobBox(VertexConsumer vc, PoseStack.Pose p, int light, float hx, float hy, float d, float r, float off) {
        float s = 0.0625f;
        float t = 0.015625f;
        float x = hx * s;
        float y = hy * s;
        float z = (-d - off) * s;
        float u0 = (BOTAO_FRENTE[0] + BOTAO_FRENTE[2] * (0.5f - hx / (2.0f * r))) * t;
        float u1 = (BOTAO_FRENTE[0] + BOTAO_FRENTE[2] * (0.5f + hx / (2.0f * r))) * t;
        float v0 = (BOTAO_FRENTE[1] + BOTAO_FRENTE[3] * (0.5f - hy / (2.0f * r))) * t;
        float v1 = (BOTAO_FRENTE[1] + BOTAO_FRENTE[3] * (0.5f + hy / (2.0f * r))) * t;
        TuboRenderer.quad(vc, p, light, 0.0f, 0.0f, -1.0f, 255, 255, 255, 255, x, y, z, u0, v0, x, -y, z, u0, v1, -x, -y, z, u1, v1, -x, y, z, u1, v0);
        float lu0 = BOTAO_LADO[0] * t;
        float lu1 = (BOTAO_LADO[0] + BOTAO_LADO[2]) * t;
        float lv0 = BOTAO_LADO[1] * t;
        float lv1 = (BOTAO_LADO[1] + BOTAO_LADO[3]) * t;
        TuboRenderer.quad(vc, p, light, 0.0f, 1.0f, 0.0f, 255, 255, 255, 255, -x, y, z, lu0, lv0, -x, y, 0.0f, lu0, lv1, x, y, 0.0f, lu1, lv1, x, y, z, lu1, lv0);
        TuboRenderer.quad(vc, p, light, 0.0f, -1.0f, 0.0f, 255, 255, 255, 255, -x, -y, 0.0f, lu0, lv1, -x, -y, z, lu0, lv0, x, -y, z, lu1, lv0, x, -y, 0.0f, lu1, lv1);
        TuboRenderer.quad(vc, p, light, 1.0f, 0.0f, 0.0f, 255, 255, 255, 255, x, y, 0.0f, lu0, lv1, x, -y, 0.0f, lu1, lv1, x, -y, z, lu1, lv0, x, y, z, lu0, lv0);
        TuboRenderer.quad(vc, p, light, -1.0f, 0.0f, 0.0f, 255, 255, 255, 255, -x, y, z, lu0, lv0, -x, -y, z, lu1, lv0, -x, -y, 0.0f, lu1, lv1, -x, y, 0.0f, lu0, lv1);
    }

    private static void fita(VertexConsumer vc, PoseStack.Pose p, int light) {
        float s = 0.0625f;
        float x0 = 8.0f * s;
        float x1 = 13.0f * s;
        float y0 = 0.38f * s;
        float y1 = 0.98f * s;
        float z0 = 2.0f * s;
        float z1 = 2.75f * s;
        float u0 = FITA[0] / 64.0f;
        float u1 = (FITA[0] + FITA[2]) / 64.0f;
        float v0 = FITA[1] / 64.0f;
        float v1 = (FITA[1] + FITA[3]) / 64.0f;
        TuboRenderer.quad(vc, p, light, 0.0f, 0.0f, -1.0f, 255, 255, 255, 255, x1, y1, z0, u0, v0, x1, y0, z0, u0, v1, x0, y0, z0, u1, v1, x0, y1, z0, u1, v0);
        float b0 = BRANCO[0] / 64.0f;
        float b1 = (BRANCO[0] + BRANCO[2]) / 64.0f;
        float c0 = BRANCO[1] / 64.0f;
        float c1 = (BRANCO[1] + BRANCO[3]) / 64.0f;
        TuboRenderer.quad(vc, p, light, 0.0f, 1.0f, 0.0f, 26, 26, 28, 255, x0, y1, z0, b0, c0, x0, y1, z1, b0, c1, x1, y1, z1, b1, c1, x1, y1, z0, b1, c0);
        TuboRenderer.quad(vc, p, light, 0.0f, -1.0f, 0.0f, 20, 20, 22, 255, x0, y0, z1, b0, c1, x0, y0, z0, b0, c0, x1, y0, z0, b1, c0, x1, y0, z1, b1, c1);
        TuboRenderer.quad(vc, p, light, 1.0f, 0.0f, 0.0f, 22, 22, 24, 255, x1, y1, z1, b0, c0, x1, y0, z1, b0, c1, x1, y0, z0, b1, c1, x1, y1, z0, b1, c0);
        TuboRenderer.quad(vc, p, light, -1.0f, 0.0f, 0.0f, 22, 22, 24, 255, x0, y1, z0, b0, c0, x0, y0, z0, b0, c1, x0, y0, z1, b1, c1, x0, y1, z1, b1, c0);
    }

    private static void visor(VertexConsumer vc, PoseStack.Pose p, String texto, boolean pontos, int[] cor, float esq) {
        float base = 1.575f;
        float topo = 2.175f;
        float larg = 0.5f;
        float gap = 0.08f;
        float th = 0.07f;
        float z = 2.71f;
        float x = esq;
        for (char ch : texto.toCharArray()) {
            if (ch == ':') {
                if (pontos) {
                    TuboRenderer.seg(vc, p, cor, x - 0.13f, base + 0.14f, x - 0.06f, base + 0.21f, z);
                    TuboRenderer.seg(vc, p, cor, x - 0.13f, topo - 0.21f, x - 0.06f, topo - 0.14f, z);
                }
                x -= 0.2f + gap;
                continue;
            }
            String on = switch (ch) {
                case '0' -> "abcdef";
                case '1' -> "bc";
                case '2' -> "abged";
                case '3' -> "abgcd";
                case '4' -> "fgbc";
                case '5' -> "afgcd";
                case '6' -> "afgedc";
                case '7' -> "abc";
                case '8' -> "abcdefg";
                case '9' -> "abcdfg";
                case 'L' -> "def";
                case 'O' -> "abcdef";
                case 'A' -> "abcefg";
                case 'd' -> "bcdeg";
                default -> "";
            };
            float l = x;
            float r = x - larg;
            float mid = (base + topo) / 2.0f;
            block26: for (char sgm : on.toCharArray()) {
                switch (sgm) {
                    case 'a': {
                        TuboRenderer.seg(vc, p, cor, r + th, topo - th, l - th, topo, z);
                        continue block26;
                    }
                    case 'b': {
                        TuboRenderer.seg(vc, p, cor, r, mid, r + th, topo - th, z);
                        continue block26;
                    }
                    case 'c': {
                        TuboRenderer.seg(vc, p, cor, r, base + th, r + th, mid, z);
                        continue block26;
                    }
                    case 'd': {
                        TuboRenderer.seg(vc, p, cor, r + th, base, l - th, base + th, z);
                        continue block26;
                    }
                    case 'e': {
                        TuboRenderer.seg(vc, p, cor, l - th, base + th, l, mid, z);
                        continue block26;
                    }
                    case 'f': {
                        TuboRenderer.seg(vc, p, cor, l - th, mid, l, topo - th, z);
                        continue block26;
                    }
                    case 'g': {
                        TuboRenderer.seg(vc, p, cor, r + th, mid - th / 2.0f, l - th, mid + th / 2.0f, z);
                        continue block26;
                    }
                }
            }
            x -= larg + gap;
        }
    }

    private static void seg(VertexConsumer vc, PoseStack.Pose p, int[] cor, float x0, float y0, float x1, float y1, float z) {
        TuboRenderer.quadN(vc, p, 0xF000F0, Math.min(x0, x1), Math.min(y0, y1), Math.max(x0, x1), Math.max(y0, y1), z, BRANCO, cor[0], cor[1], cor[2], 255);
    }

    private static void quadN(VertexConsumer vc, PoseStack.Pose p, int light, float x0, float y0, float x1, float y1, float z, float[] uv, int r, int g, int b, int alpha) {
        float s = 0.0625f;
        float u0 = uv[0] / 64.0f;
        float v0 = uv[1] / 64.0f;
        float u1 = (uv[0] + uv[2]) / 64.0f;
        float v1 = (uv[1] + uv[3]) / 64.0f;
        TuboRenderer.quad(vc, p, light, 0.0f, 0.0f, -1.0f, r, g, b, alpha, x1 * s, y1 * s, z * s, u0, v0, x1 * s, y0 * s, z * s, u0, v1, x0 * s, y0 * s, z * s, u1, v1, x0 * s, y1 * s, z * s, u1, v0);
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose p, int light, float nx, float ny, float nz, int r, int g, int b, int alpha, float ... v) {
        for (int i = 0; i < 20; i += 5) {
            vc.m_252986_(p.m_252922_(), v[i], v[i + 1], v[i + 2]).m_6122_(r, g, b, alpha).m_7421_(v[i + 3], v[i + 4]).m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(p.m_252943_(), nx, ny, nz).m_5752_();
        }
    }

    private static /* synthetic */ Anim lambda$render$0(ScreenBlockEntity k) {
        return new Anim();
    }

    private static final class Anim {
        float canal = -1.0f;
        float vol = -1.0f;
        long last;
        long tocouEm;
        boolean tocava;

        private Anim() {
        }
    }
}

