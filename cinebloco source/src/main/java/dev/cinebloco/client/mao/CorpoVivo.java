/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.player.Player
 *  org.joml.Vector3f
 */
package dev.cinebloco.client.mao;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cinebloco.client.mao.Mola;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.joml.Vector3f;

final class CorpoVivo {
    private static final float RESPIRO_PARADO = 4.2f;
    private static final float RESPIRO_ANDANDO = 3.3f;
    private static final float RESPIRO_CORRENDO = 2.3f;
    private static final float SOBE = 0.07f;
    private static final float CHEGA = 0.04f;
    private static final float INCLINA = 0.22f;
    private static final float TIRA_BALANCO = 0.88f;
    private static final float TIRA_GIRO = 0.65f;
    private static final Random SORTE = new Random();
    private static final Mola RITMO = new Mola(0.4f, 1.0f, 0.0f);
    private static final Mola AR = new Mola(0.6f, 1.0f, 0.0f);
    private static final Mola AX = new Mola(1.1f, 0.55f, 0.0f);
    private static final Mola AY = new Mola(1.1f, 0.55f, 0.0f);
    private static final Mola ROLA = new Mola(1.1f, 0.55f, 0.0f);
    private static final Mola GIRA = new Mola(1.1f, 0.55f, 0.0f);
    private static final Mola ARFA = new Mola(1.1f, 0.55f, 0.0f);
    private static final Mola P1X = new Mola(2.0f, 0.65f, 0.0f);
    private static final Mola P1Y = new Mola(2.0f, 0.65f, 0.0f);
    private static final Mola P2X = new Mola(2.0f, 0.65f, 0.0f);
    private static final Mola P2Y = new Mola(2.0f, 0.65f, 0.0f);
    private static final float[] ALVO = new float[9];
    private static long nanos;
    private static float fase;
    private static float proximo;
    private static float sobe;
    private static float chega;
    private static float inclina;
    private static float ax;
    private static float ay;
    private static float rola;
    private static float gira;
    private static float arfa;
    private static float p1x;
    private static float p1y;
    private static float p2x;
    private static float p2y;

    private CorpoVivo() {
    }

    static void quadro(LocalPlayer p, float a, boolean mira, boolean quieto) {
        long agora = Util.m_137569_();
        float dt = nanos == 0L ? 1.0f : (float)(agora - nanos) / 1.0E9f;
        nanos = agora;
        float dtc = Math.min(0.1f, dt);
        float pt = Minecraft.m_91087_().getPartialTick();
        float andar = Mth.m_14036_((float)(Mth.m_14179_((float)pt, (float)p.f_36099_, (float)p.f_36100_) / 0.1f), (float)0.0f, (float)1.0f);
        boolean correndo = p.m_20142_();
        float periodo = RITMO.passo(dt, correndo ? 2.3f : Mth.m_14179_((float)andar, (float)4.2f, (float)3.3f));
        fase = (fase + dtc / Math.max(1.0f, periodo)) % 1.0f;
        float forca = AR.passo(dt, (mira ? 0.3f : 1.0f) * (correndo ? 1.5f : 1.0f + 0.15f * andar));
        float th = fase < 0.4f ? fase / 0.4f * (float)Math.PI : (float)Math.PI * (1.0f + (fase - 0.4f) / 0.6f);
        float r = ((1.0f - Mth.m_14089_((float)th)) / 2.0f - 0.5f) * forca * Mth.m_14036_((float)a, (float)0.0f, (float)1.0f);
        sobe = 0.07f * r;
        chega = 0.04f * r;
        inclina = 0.22f * r;
        if (a < 0.95f || mira || andar > 0.05f) {
            Arrays.fill(ALVO, 0.0f);
            proximo = 1.0f + SORTE.nextFloat() * 1.5f;
        } else if (quieto) {
            float f;
            proximo -= dtc;
            if (f <= 0.0f) {
                CorpoVivo.ajeitar();
                proximo = 4.0f + SORTE.nextFloat() * 6.0f;
            }
        }
        ax = AX.passo(dt, ALVO[0]);
        ay = AY.passo(dt, ALVO[1]);
        rola = ROLA.passo(dt, ALVO[2]);
        gira = GIRA.passo(dt, ALVO[3]);
        arfa = ARFA.passo(dt, ALVO[4]);
        p1x = P1X.passo(dt, ALVO[5]);
        p1y = P1Y.passo(dt, ALVO[6]);
        p2x = P2X.passo(dt, ALVO[7]);
        p2y = P2Y.passo(dt, ALVO[8]);
    }

    private static void ajeitar() {
        CorpoVivo.ALVO[0] = CorpoVivo.faixa(0.05f);
        CorpoVivo.ALVO[1] = CorpoVivo.faixa(0.04f);
        CorpoVivo.ALVO[2] = CorpoVivo.faixa(0.5f);
        CorpoVivo.ALVO[3] = CorpoVivo.faixa(0.4f);
        CorpoVivo.ALVO[4] = CorpoVivo.faixa(0.4f);
        float s = SORTE.nextFloat();
        if (s < 0.45f) {
            CorpoVivo.ALVO[5] = CorpoVivo.faixa(0.22f);
            CorpoVivo.ALVO[6] = CorpoVivo.faixa(0.15f);
        } else if (s < 0.85f) {
            CorpoVivo.ALVO[7] = CorpoVivo.faixa(0.22f);
            CorpoVivo.ALVO[8] = CorpoVivo.faixa(0.15f);
        }
        AY.empurrar(-0.25f);
    }

    private static float faixa(float max) {
        return (SORTE.nextFloat() * 2.0f - 1.0f) * max;
    }

    static void firmar(PoseStack ps, LocalPlayer p, float firme) {
        if (firme <= 0.001f) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        float pt = mc.getPartialTick();
        float gx = (p.m_5686_(pt) - Mth.m_14179_((float)pt, (float)p.f_108588_, (float)p.f_108586_)) * 0.1f;
        float gy = (p.m_5675_(pt) - Mth.m_14179_((float)pt, (float)p.f_108587_, (float)p.f_108585_)) * 0.1f;
        ps.m_252781_(Axis.f_252436_.m_252977_(-gy));
        ps.m_252781_(Axis.f_252529_.m_252977_(-gx));
        if (((Boolean)mc.f_91066_.m_231830_().m_231551_()).booleanValue() && mc.m_91288_() instanceof Player) {
            float w = -(p.f_19787_ + (p.f_19787_ - p.f_19867_) * pt);
            float b = Mth.m_14179_((float)pt, (float)p.f_36099_, (float)p.f_36100_);
            float tx = Mth.m_14031_((float)(w * (float)Math.PI)) * b * 0.5f;
            float ty = -Math.abs(Mth.m_14089_((float)(w * (float)Math.PI)) * b);
            float rz = Mth.m_14031_((float)(w * (float)Math.PI)) * b * 3.0f;
            float rx = Math.abs(Mth.m_14089_((float)(w * (float)Math.PI - 0.2f)) * b) * 5.0f;
            float tira = 0.88f * firme;
            float fica = 1.0f - tira;
            ps.m_252781_(Axis.f_252529_.m_252977_(-rx));
            ps.m_252781_(Axis.f_252403_.m_252977_(-rz));
            ps.m_252880_(-tx * tira, -ty * tira, 0.0f);
            ps.m_252781_(Axis.f_252403_.m_252977_(rz * fica));
            ps.m_252781_(Axis.f_252529_.m_252977_(rx * fica));
        }
        float fica = 1.0f - 0.65f * firme;
        ps.m_252781_(Axis.f_252529_.m_252977_(gx * fica));
        ps.m_252781_(Axis.f_252436_.m_252977_(gy * fica));
    }

    static void aplicar(PoseStack ps, Vector3f centro) {
        ps.m_252880_((centro.x + ax) / 16.0f, (centro.y + ay + sobe) / 16.0f, (centro.z + chega) / 16.0f);
        ps.m_252781_(Axis.f_252403_.m_252977_(rola));
        ps.m_252781_(Axis.f_252436_.m_252977_(gira));
        ps.m_252781_(Axis.f_252529_.m_252977_(arfa + inclina));
        ps.m_252880_(-centro.x / 16.0f, -centro.y / 16.0f, -centro.z / 16.0f);
    }

    static float pegaX(int qual) {
        return qual == 1 ? p1x : (qual == 2 ? p2x : 0.0f);
    }

    static float pegaY(int qual) {
        return qual == 1 ? p1y : (qual == 2 ? p2y : 0.0f);
    }

    static {
        proximo = 1.5f;
    }
}

