/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  it.unimi.dsi.fastutil.floats.FloatArrayList
 *  it.unimi.dsi.fastutil.ints.Int2ObjectMap
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.particle.ParticleEngine
 *  net.minecraft.client.renderer.LevelRenderer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.server.level.BlockDestructionProgress
 *  net.minecraft.util.Mth
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.extensions.common.IClientBlockExtensions
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.util.ObfuscationReflectionHelper
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cinebloco.CineBloco;
import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.Contorno;
import dev.cinebloco.client.render.CBRenderTypes;
import dev.cinebloco.client.render.ScreenRenderer;
import dev.cinebloco.client.render.quebra.Roteiros;
import dev.cinebloco.screen.ScreenType;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientBlockExtensions;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT})
public final class Quebra {
    public static final IClientBlockExtensions EXTENSOES = new IClientBlockExtensions(){

        public boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine engine) {
            Quebra.estourar(level, pos, state);
            return true;
        }

        public boolean addHitEffects(BlockState state, Level level, HitResult alvo, ParticleEngine engine) {
            if (alvo instanceof BlockHitResult) {
                BlockHitResult b = (BlockHitResult)alvo;
                Quebra.bater(level, b, state);
            }
            return true;
        }
    };
    private static final List<Sumindo> SUMINDO = new ArrayList<Sumindo>();
    private static Field campo;
    private static boolean semCampo;
    private static final Map<BlockPos, Estado> ESTADOS;
    private static final float TAU = (float)Math.PI * 2;
    private static final int[] LINHAS;
    private static final int VOLTAS = 7;

    private Quebra() {
    }

    static boolean cristal(ScreenType t) {
        return t != ScreenType.TV_CRT;
    }

    private static void estourar(Level level, BlockPos pos, BlockState state) {
        ClientLevel cl;
        block3: {
            block2: {
                if (!(level instanceof ClientLevel)) break block2;
                cl = (ClientLevel)level;
                if (state.m_60734_() instanceof ScreenBlock) break block3;
            }
            return;
        }
        Roteiros.quebrar(cl, pos, state);
        ESTADOS.remove(pos);
        SUMINDO.add(new Sumindo(pos.m_7949_(), state));
    }

    @SubscribeEvent
    public static void tique(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || SUMINDO.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null) {
            SUMINDO.clear();
            return;
        }
        Iterator<Sumindo> it = SUMINDO.iterator();
        while (it.hasNext()) {
            Sumindo s = it.next();
            BlockState agora = mc.f_91073_.m_8055_(s.pos);
            if (agora != s.state) {
                mc.f_91060_.m_109544_((BlockGetter)mc.f_91073_, s.pos, s.state, agora, 8);
                it.remove();
                continue;
            }
            if (--s.espera > 0) continue;
            it.remove();
        }
    }

    private static void bater(Level level, BlockHitResult alvo, BlockState state) {
        if (!(level instanceof ClientLevel)) {
            return;
        }
        ClientLevel cl = (ClientLevel)level;
        BlockPos pos = alvo.m_82425_();
        BlockPos meio = ScreenBlock.meio(pos, state);
        if (meio == null) {
            return;
        }
        Roteiros.bater(cl, alvo, meio, meio.equals((Object)pos) ? state : level.m_8055_(meio));
    }

    @Nullable
    private static Int2ObjectMap<BlockDestructionProgress> quebrando() {
        if (semCampo) {
            return null;
        }
        try {
            if (campo == null) {
                campo = ObfuscationReflectionHelper.findField(LevelRenderer.class, (String)"f_109408_");
            }
            return (Int2ObjectMap)campo.get(Minecraft.m_91087_().f_91060_);
        }
        catch (Throwable t) {
            semCampo = true;
            CineBloco.LOG.warn("CineBloco: sem o andamento da quebra dos blocos; as telas n\u00e3o v\u00e3o rachar", t);
            return null;
        }
    }

    @Nullable
    static Estado de(ScreenBlockEntity be, long agora) {
        int p;
        Int2ObjectMap<BlockDestructionProgress> mapa = Quebra.quebrando();
        if (mapa == null || mapa.isEmpty()) {
            if (!ESTADOS.isEmpty()) {
                ESTADOS.clear();
            }
            return null;
        }
        Level lvl = be.m_58904_();
        if (lvl == null) {
            return null;
        }
        BlockPos meu = be.m_58899_();
        BlockDestructionProgress quem = null;
        for (BlockDestructionProgress p2 : mapa.values()) {
            BlockPos pos = p2.m_139985_();
            if (Math.abs(pos.m_123341_() - meu.m_123341_()) > 2 || Math.abs(pos.m_123342_() - meu.m_123342_()) > 2 || Math.abs(pos.m_123343_() - meu.m_123343_()) > 2 || !meu.equals((Object)pos) && !meu.equals((Object)ScreenBlock.meio(pos, lvl.m_8055_(pos))) || quem != null && p2.m_139988_() <= quem.m_139988_()) continue;
            quem = p2;
        }
        if (quem == null || quem.m_139988_() < 0) {
            ESTADOS.remove(meu);
            return null;
        }
        Estado e = ESTADOS.get(meu);
        if (e == null) {
            e = Quebra.novo(be, quem, agora);
            ESTADOS.put(meu.m_7949_(), e);
        }
        if ((p = Math.min(9, quem.m_139988_())) != e.estagio) {
            boolean estalou = e.estagio >= 0 && p > e.estagio;
            e.antes = e.estagio < 0 ? 0.0f : e.quanto(agora);
            e.estagio = p;
            e.mudouEm = agora;
            if (estalou) {
                Quebra.estalo(be, e);
            }
        }
        return e;
    }

    private static Estado novo(ScreenBlockEntity be, BlockDestructionProgress quem, long agora) {
        BlockHitResult b;
        HitResult hitResult;
        Minecraft mc = Minecraft.m_91087_();
        Vec3 ponto = Vec3.m_82512_((Vec3i)quem.m_139985_());
        if (mc.f_91074_ != null && quem.m_142980_() == mc.f_91074_.m_19879_() && (hitResult = mc.f_91077_) instanceof BlockHitResult && (b = (BlockHitResult)hitResult).m_6662_() == HitResult.Type.BLOCK && b.m_82425_().equals((Object)quem.m_139985_())) {
            ponto = b.m_82450_();
        }
        Estado e = new Estado(be.m_58899_().m_121878_() * 31L + agora, ponto);
        float[] uv = Contorno.naTela(be, ponto);
        if (uv != null) {
            e.u = Mth.m_14036_((float)uv[0], (float)0.06f, (float)0.94f);
            e.v = Mth.m_14036_((float)uv[1], (float)0.08f, (float)0.92f);
        } else {
            Random r = new Random(e.semente);
            e.u = 0.3f + 0.4f * r.nextFloat();
            e.v = 0.3f + 0.4f * r.nextFloat();
        }
        return e;
    }

    private static void estalo(ScreenBlockEntity be, Estado e) {
        Level level = be.m_58904_();
        if (level instanceof ClientLevel) {
            ClientLevel cl = (ClientLevel)level;
            if (e.estagio % 3 == 0) {
                Roteiros.estalo(cl, be, e.ponto);
            }
        }
    }

    static {
        ESTADOS = new HashMap<BlockPos, Estado>();
        LINHAS = new int[]{-14552065, -53280, -12976294, -1, -16447990, -12751873, -50384, -16447990};
    }

    private static final class Sumindo {
        final BlockPos pos;
        final BlockState state;
        int espera = 10;

        Sumindo(BlockPos pos, BlockState state) {
            this.pos = pos;
            this.state = state;
        }
    }

    static final class Estado {
        final long semente;
        final Vec3 ponto;
        float u = 0.5f;
        float v = 0.5f;
        int estagio = -1;
        long mudouEm;
        float antes;
        private float larg = -1.0f;
        private float alt = -1.0f;
        private float alcance;
        private float[][] rachas;
        private float[] comeco;
        private float[] elos;
        private float[] mancha;
        private float[] linhas;

        Estado(long semente, Vec3 ponto) {
            this.semente = semente;
            this.ponto = ponto;
        }

        float quanto(long agora) {
            float para = (float)(this.estagio + 1) / 10.0f;
            return this.antes + (para - this.antes) * Mth.m_14036_((float)((float)(agora - this.mudouEm) / 60.0f), (float)0.0f, (float)1.0f);
        }

        float brilho(long agora) {
            float t = (float)(this.estagio + 1) / 10.0f;
            long passo = agora / 50L;
            float pisca = Estado.sorte(this.semente + passo * 7919L) < 0.1f + 0.35f * t ? 0.35f + 0.55f * Estado.sorte(this.semente * 31L + passo) : 1.0f;
            return pisca * (1.0f - 0.3f * t);
        }

        private static float sorte(long n) {
            n ^= n >>> 33;
            n *= -49064778989728563L;
            n ^= n >>> 33;
            return (float)(n & 0xFFFFFFL) / 1.6777216E7f;
        }

        private static float cresce(float t, float ini) {
            float x = Mth.m_14036_((float)((t - ini) / Math.max(0.2f, 0.92f - ini)), (float)0.0f, (float)1.0f);
            return 1.0f - (1.0f - x) * (1.0f - x);
        }

        private static float chega(float ini, float f) {
            return ini + (1.0f - Mth.m_14116_((float)Math.max(0.0f, 1.0f - f))) * Math.max(0.2f, 0.92f - ini);
        }

        private void montar(float w, float h) {
            int i;
            this.larg = w;
            this.alt = h;
            Random r = new Random(this.semente);
            float ix = this.u * w;
            float iy = (1.0f - this.v) * h;
            this.alcance = 0.0f;
            for (int c = 0; c < 4; ++c) {
                float dx = (c % 2 == 0 ? 0.0f : w) - ix;
                float dy = (c < 2 ? 0.0f : h) - iy;
                this.alcance = Math.max(this.alcance, Mth.m_14116_((float)(dx * dx + dy * dy)));
            }
            float passo = this.alcance / 7.0f;
            int n = 9 + r.nextInt(4);
            float a0 = r.nextFloat() * ((float)Math.PI * 2);
            ArrayList<float[]> todas = new ArrayList<float[]>();
            FloatArrayList comecos = new FloatArrayList();
            float[][] troncos = new float[n][];
            float[] inis = new float[n];
            for (int i2 = 0; i2 < n; ++i2) {
                float rumo = a0 + (float)Math.PI * 2 * ((float)i2 + (r.nextFloat() - 0.5f) * 0.5f) / (float)n;
                float ate = this.alcance * (i2 % 3 == 0 ? 1.05f : 0.45f + 0.6f * r.nextFloat());
                float ini = i2 < 3 ? 0.0f : r.nextFloat() * 0.45f;
                int passos = Math.max(2, Math.round(ate / passo));
                float[] pts = new float[(passos + 1) * 2];
                float x = ix;
                float y = iy;
                float a = rumo;
                pts[0] = x;
                pts[1] = y;
                for (int s = 1; s <= passos; ++s) {
                    a += (r.nextFloat() - 0.5f) * 0.42f;
                    a += (rumo - a) * 0.3f;
                    float d = passo * (0.75f + 0.5f * r.nextFloat());
                    pts[s * 2] = x += Mth.m_14089_((float)a) * d;
                    pts[s * 2 + 1] = y += Mth.m_14031_((float)a) * d;
                }
                troncos[i2] = pts;
                inis[i2] = ini;
                todas.add(pts);
                comecos.add(ini);
                if (passos < 3 || !(r.nextFloat() < 0.65f)) continue;
                int k = 1 + r.nextInt(passos - 1);
                float ga = rumo + (r.nextBoolean() ? 1.0f : -1.0f) * (0.45f + 0.45f * r.nextFloat());
                int gp = 2 + r.nextInt(2);
                float[] g = new float[(gp + 1) * 2];
                float gx = pts[k * 2];
                float gy = pts[k * 2 + 1];
                g[0] = gx;
                g[1] = gy;
                for (int s = 1; s <= gp; ++s) {
                    float d = passo * (0.5f + 0.4f * r.nextFloat());
                    g[s * 2] = gx += Mth.m_14089_((float)(ga += (r.nextFloat() - 0.5f) * 0.5f)) * d;
                    g[s * 2 + 1] = gy += Mth.m_14031_((float)ga) * d;
                }
                todas.add(g);
                comecos.add(Math.min(0.85f, Estado.chega(ini, (float)k / (float)passos) + 0.03f));
            }
            this.rachas = (float[][])todas.toArray((T[])new float[0][]);
            this.comeco = comecos.toFloatArray();
            int[] volta = new int[]{1, 2, 4};
            float[] quando = new float[]{0.18f, 0.42f, 0.68f};
            FloatArrayList el = new FloatArrayList();
            for (int k = 0; k < volta.length; ++k) {
                int idx = volta[k];
                for (int i3 = 0; i3 < n; ++i3) {
                    float[] a = troncos[i3];
                    float[] b = troncos[(i3 + 1) % n];
                    if (idx * 2 + 1 >= a.length || idx * 2 + 1 >= b.length || r.nextFloat() < 0.3f) continue;
                    float ta = Estado.chega(inis[i3], (float)idx / (float)(a.length / 2 - 1));
                    float tb = Estado.chega(inis[(i3 + 1) % n], (float)idx / (float)(b.length / 2 - 1));
                    el.add(a[idx * 2]);
                    el.add(a[idx * 2 + 1]);
                    el.add(b[idx * 2]);
                    el.add(b[idx * 2 + 1]);
                    el.add(Math.max(quando[k] + r.nextFloat() * 0.1f, Math.max(ta, tb) + 0.02f));
                }
            }
            this.elos = el.toFloatArray();
            this.mancha = new float[14];
            for (i = 0; i < this.mancha.length; ++i) {
                this.mancha[i] = 0.55f + 0.75f * r.nextFloat();
            }
            this.linhas = new float[LINHAS.length * 3];
            for (i = 0; i < LINHAS.length; ++i) {
                boolean apagada = (LINHAS[i] & 0xFFFFFF) == 329226;
                this.linhas[i * 3] = Mth.m_14036_((float)(ix + (r.nextFloat() - 0.5f) * w * 0.7f), (float)(0.02f * w), (float)(0.98f * w));
                this.linhas[i * 3 + 1] = (apagada ? 0.012f + 0.02f * r.nextFloat() : 0.003f + 0.005f * r.nextFloat()) * Mth.m_14116_((float)Math.max(0.3f, h));
                this.linhas[i * 3 + 2] = 0.14f + 0.1f * (float)i;
            }
        }

        void vidro(MultiBufferSource buffers, Matrix4f m, Vector3f up, boolean fromBack, float x0, float y0, float x1, float y1, float z, float passo, boolean emissive, boolean ligada, boolean cristal, float esc, int luzDoLugar, long agora) {
            float w = x1 - x0;
            float h = y1 - y0;
            if (w < 0.05f || h < 0.05f) {
                return;
            }
            if (this.rachas == null || Math.abs(w - this.larg) > 0.001f || Math.abs(h - this.alt) > 0.001f) {
                this.montar(w, h);
            }
            float t = this.quanto(agora);
            int luz = ligada ? 0xF000F0 : luzDoLugar;
            Pincel p = new Pincel(buffers.m_6299_(CBRenderTypes.screen(ScreenRenderer.WHITE, false, emissive)), m, up, fromBack ? x0 : x1, fromBack ? 1.0f : -1.0f, y0, w, h, luz);
            float ix = this.u * w;
            float iy = (1.0f - this.v) * h;
            if (ligada && cristal) {
                for (int i = 0; i < LINHAS.length; ++i) {
                    float quando = this.linhas[i * 3 + 2];
                    if (t < quando) continue;
                    float x = this.linhas[i * 3];
                    float meia = this.linhas[i * 3 + 1];
                    p.caixa(Math.max(0.0f, x - meia), 0.0f, Math.min(w, x + meia), h, z, LINHAS[i]);
                }
                float raio = this.alcance * (0.03f + 0.2f * (float)Math.pow(t, 1.6));
                p.leque(ix, iy, raio * 1.14f, this.mancha, z + passo, -768994202);
                p.leque(ix, iy, raio, this.mancha, z + 2.0f * passo, -184286200);
            }
            float meia = 0.0038f / (float)Math.pow(Math.max(1.0f, esc), 0.75);
            int sombra = ligada ? 1711671312 : 0x50000000;
            int fio = ligada ? -253037832 : -658059046;
            for (int camada = 0; camada < 2; ++camada) {
                int i;
                float zc = z + (float)(3 + camada) * passo;
                float larga = camada == 0 ? meia * 2.8f : meia;
                int cor = camada == 0 ? sombra : fio;
                for (i = 0; i < this.rachas.length; ++i) {
                    float d;
                    float[] pts = this.rachas[i];
                    float total = 0.0f;
                    for (int s = 2; s < pts.length; s += 2) {
                        total += Estado.dist(pts, s);
                    }
                    float ate = total * Estado.cresce(t, this.comeco[i]);
                    float andado = 0.0f;
                    boolean galho = pts[0] != ix || pts[1] != iy;
                    for (int s = 2; s < pts.length && andado < ate; andado += d, s += 2) {
                        d = Estado.dist(pts, s);
                        float k = Math.min(1.0f, (ate - andado) / d);
                        float ax = pts[s - 2];
                        float ay = pts[s - 1];
                        float bx = ax + (pts[s] - ax) * k;
                        float by = ay + (pts[s + 1] - ay) * k;
                        float g0 = (galho ? 0.75f : 1.5f) - 0.9f * (galho ? 0.4f : 1.0f) * andado / total;
                        float g1 = (galho ? 0.75f : 1.5f) - 0.9f * (galho ? 0.4f : 1.0f) * (andado + d * k) / total;
                        p.risco(ax, ay, bx, by, larga * g0, larga * g1, zc, cor);
                    }
                }
                i = 0;
                while (i + 4 < this.elos.length) {
                    float k = Mth.m_14036_((float)((t - this.elos[i + 4]) / 0.08f), (float)0.0f, (float)1.0f);
                    if (!(k <= 0.0f)) {
                        p.risco(this.elos[i], this.elos[i + 1], this.elos[i] + (this.elos[i + 2] - this.elos[i]) * k, this.elos[i + 1] + (this.elos[i + 3] - this.elos[i + 1]) * k, larga * 0.7f, larga * 0.7f, zc, cor);
                    }
                    i += 5;
                }
            }
        }

        private static float dist(float[] pts, int s) {
            float dx = pts[s] - pts[s - 2];
            float dy = pts[s + 1] - pts[s - 1];
            return Math.max(1.0E-5f, Mth.m_14116_((float)(dx * dx + dy * dy)));
        }
    }

    private static final class Pincel {
        private final VertexConsumer vc;
        private final Matrix4f m;
        private final Vector3f n;
        private final float xEsq;
        private final float sx;
        private final float y0;
        private final float w;
        private final float h;
        private final int luz;

        Pincel(VertexConsumer vc, Matrix4f m, Vector3f n, float xEsq, float sx, float y0, float w, float h, int luz) {
            this.vc = vc;
            this.m = m;
            this.n = n;
            this.xEsq = xEsq;
            this.sx = sx;
            this.y0 = y0;
            this.w = w;
            this.h = h;
            this.luz = luz;
        }

        private void ponto(float x, float y, float z, int argb) {
            this.vc.m_252986_(this.m, this.xEsq + this.sx * Mth.m_14036_((float)x, (float)0.0f, (float)this.w), this.y0 + Mth.m_14036_((float)y, (float)0.0f, (float)this.h), z).m_6122_(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24).m_7421_(0.5f, 0.5f).m_86008_(OverlayTexture.f_118083_).m_85969_(this.luz).m_5601_(this.n.x(), this.n.y(), this.n.z()).m_5752_();
        }

        void caixa(float ax, float ay, float bx, float by, float z, int argb) {
            if (bx <= ax || by <= ay) {
                return;
            }
            this.ponto(ax, by, z, argb);
            this.ponto(ax, ay, z, argb);
            this.ponto(bx, ay, z, argb);
            this.ponto(bx, by, z, argb);
        }

        void risco(float ax, float ay, float bx, float by, float meiaA, float meiaB, float z, int argb) {
            float dx = bx - ax;
            float dy = by - ay;
            float t0 = 0.0f;
            float t1 = 1.0f;
            float[] p = new float[]{-dx, dx, -dy, dy};
            float[] q = new float[]{ax, this.w - ax, ay, this.h - ay};
            for (int i = 0; i < 4; ++i) {
                if (Math.abs(p[i]) < 1.0E-9f) {
                    if (!(q[i] < 0.0f)) continue;
                    return;
                }
                float r = q[i] / p[i];
                if (p[i] < 0.0f) {
                    t0 = Math.max(t0, r);
                    continue;
                }
                t1 = Math.min(t1, r);
            }
            if (t0 >= t1) {
                return;
            }
            float x0 = ax + dx * t0;
            float y0s = ay + dy * t0;
            float x1 = ax + dx * t1;
            float y1s = ay + dy * t1;
            float len = Mth.m_14116_((float)(dx * dx + dy * dy));
            if (len < 1.0E-6f) {
                return;
            }
            float nx = -dy / len;
            float ny = dx / len;
            float ma = meiaA + (meiaB - meiaA) * t0;
            float mb = meiaA + (meiaB - meiaA) * t1;
            this.ponto(x0 + nx * ma, y0s + ny * ma, z, argb);
            this.ponto(x0 - nx * ma, y0s - ny * ma, z, argb);
            this.ponto(x1 - nx * mb, y1s - ny * mb, z, argb);
            this.ponto(x1 + nx * mb, y1s + ny * mb, z, argb);
        }

        void leque(float cx, float cy, float raio, float[] pontas, float z, int argb) {
            int quantas = pontas.length;
            for (int i = 0; i < quantas; ++i) {
                int j = (i + 1) % quantas;
                float a = (float)Math.PI * 2 * (float)i / (float)quantas;
                float b = (float)Math.PI * 2 * (float)j / (float)quantas;
                float ax = cx + Mth.m_14089_((float)a) * raio * pontas[i];
                float ay = cy + Mth.m_14031_((float)a) * raio * pontas[i];
                float bx = cx + Mth.m_14089_((float)b) * raio * pontas[j];
                float by = cy + Mth.m_14031_((float)b) * raio * pontas[j];
                this.ponto(cx, cy, z, argb);
                this.ponto(ax, ay, z, argb);
                this.ponto(bx, by, z, argb);
                this.ponto(bx, by, z, argb);
            }
        }
    }
}

