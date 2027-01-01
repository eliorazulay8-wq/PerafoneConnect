/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.Font$DisplayMode
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.blockentity.BlockEntityRenderer
 *  net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider$Context
 *  net.minecraft.client.renderer.culling.Frustum
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.FormattedCharSequence
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemDisplayContext
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.cinebloco.CineBloco;
import dev.cinebloco.block.Controles;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.render.CBRenderTypes;
import dev.cinebloco.client.render.CaixaRenderer;
import dev.cinebloco.client.render.CrtLiga;
import dev.cinebloco.client.render.CrtOsd;
import dev.cinebloco.client.render.CrtTela;
import dev.cinebloco.client.render.FitaDesenho;
import dev.cinebloco.client.render.LedEspera;
import dev.cinebloco.client.render.NoiseTexture;
import dev.cinebloco.client.render.QuadroFrame;
import dev.cinebloco.client.render.Quebra;
import dev.cinebloco.client.render.RadioRenderer;
import dev.cinebloco.client.render.ShaderCompat;
import dev.cinebloco.client.render.TuboRenderer;
import dev.cinebloco.client.render.TvCorpo;
import dev.cinebloco.client.render.UsbMenu;
import dev.cinebloco.client.render.UsbPort;
import dev.cinebloco.client.render.VidaPera;
import dev.cinebloco.client.render.VidaQuadro;
import dev.cinebloco.client.render.quebra.Imagem;
import dev.cinebloco.client.vlc.VlcEngine;
import dev.cinebloco.item.TapeItem;
import dev.cinebloco.screen.FitMode;
import dev.cinebloco.screen.ScreenGeometry;
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.screen.WallInfo;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class ScreenRenderer
implements BlockEntityRenderer<ScreenBlockEntity> {
    static final ResourceLocation WHITE = CineBloco.id("textures/misc/branco.png");
    static final float EPS = 0.0015f;
    @Nullable
    private static volatile Frustum frustum;
    private static volatile long frustumNanos;
    private final Font font;
    private static final long TRACKING_MS = 700L;
    private static final long OSD_MS = 2600L;

    public static void setFrustum(@Nullable Frustum f) {
        frustum = f;
        frustumNanos = System.nanoTime();
    }

    @Nullable
    private static Frustum currentFrustum() {
        Frustum f = frustum;
        return f != null && System.nanoTime() - frustumNanos < 100000000L ? f : null;
    }

    public ScreenRenderer(BlockEntityRendererProvider.Context ctx) {
        this.font = ctx.m_173586_();
    }

    public boolean shouldRenderOffScreen(ScreenBlockEntity be) {
        return true;
    }

    public int m_142163_() {
        return 512;
    }

    public boolean shouldRender(ScreenBlockEntity be, Vec3 camera) {
        if (be.type() == ScreenType.TV && Vec3.m_82512_((Vec3i)be.m_58899_()).m_82509_((Position)camera, (double)Minecraft.m_91087_().f_91066_.m_193772_() * 16.0)) {
            return true;
        }
        return ScreenRenderer.midiaPerto(be, camera);
    }

    private static boolean midiaPerto(ScreenBlockEntity be, Vec3 camera) {
        ScreenRuntime rt = MediaManager.runtime(be);
        ScreenSettings s = rt.settings();
        double extra = Math.max(s.width, s.height) + (be.type().projects() ? s.projectionDistance : 0.0f) + 2.0f;
        WallInfo w = be.wall();
        if (w != null) {
            extra += (double)Math.max(w.cols(), w.rows());
        }
        return Vec3.m_82512_((Vec3i)be.m_58899_()).m_82509_((Position)camera, (double)rt.lookSettings().renderDistance + extra);
    }

    public void render(ScreenBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        Component msg;
        long dialMs;
        boolean fitaEntrando;
        if (be.m_58901_()) {
            return;
        }
        ScreenType type = be.type();
        if (type == ScreenType.TV) {
            TvCorpo.render(be, pose, buffers);
            if (!ScreenRenderer.midiaPerto(be, Minecraft.m_91087_().f_91063_.m_109153_().m_90583_())) {
                return;
            }
        }
        if (ShaderCompat.renderingShadowPass()) {
            return;
        }
        Frustum f = ScreenRenderer.currentFrustum();
        if (type.acceptsPendrive() && (f == null || f.m_113029_(new AABB(be.m_58899_()).m_82400_(1.0)))) {
            UsbPort.render(be, pose, buffers, packedLight, ShaderCompat.emissive());
        }
        if (type == ScreenType.RADIO && (f == null || f.m_113029_(new AABB(be.m_58899_()).m_82400_(0.5)))) {
            RadioRenderer.render(be, pose, buffers, packedLight);
        }
        if (type == ScreenType.TV_CRT && (f == null || f.m_113029_(new AABB(be.m_58899_()).m_82400_(0.5)))) {
            TuboRenderer.render(be, pose, buffers, packedLight);
        }
        if (type == ScreenType.CAIXA_SOM && (f == null || f.m_113029_(new AABB(be.m_58899_()).m_82400_(0.5)))) {
            CaixaRenderer.render(be, pose, buffers, packedLight);
        }
        if (!type.hasScreen()) {
            return;
        }
        if (f != null && !f.m_113029_(be.getRenderBoundingBox())) {
            return;
        }
        if (type == ScreenType.SUPORTE) {
            ScreenBlockEntity holder;
            ScreenBlockEntity screenBlockEntity = holder = be.controller() != null ? be.controller() : be;
            if (!holder.hasTablet()) {
                return;
            }
            ScreenRenderer.renderTablet(be, holder.tape(), pose, buffers, packedLight);
        }
        ScreenRuntime rt = MediaManager.runtime(be);
        rt.markRendered();
        ScreenSettings own = rt.settings();
        ScreenSettings look = rt.lookSettings();
        ScreenType.Rect r = ScreenGeometry.drawRect(type, own);
        if (r == null) {
            return;
        }
        WallInfo wall = be.controller() != null ? be.wall() : null;
        int col = wall != null ? wall.col() : 0;
        int row = wall != null ? wall.row() : 0;
        int cols = wall != null ? wall.cols() : 1;
        int rows = wall != null ? wall.rows() : 1;
        boolean fromBack = type.projects();
        boolean emissive = ShaderCompat.emissive();
        Vector3f up = pose.m_85850_().m_252943_().transform(new Vector3f(0.0f, 1.0f, 0.0f)).normalize();
        pose.m_85836_();
        ScreenRenderer.orient(pose, be.facing());
        float esc = ScreenGeometry.escala(type, own);
        if (Math.abs(esc - 1.0f) > 1.0E-4f) {
            pose.m_85837_(0.5, 0.0, 0.5);
            pose.m_85841_(esc, esc, esc);
            pose.m_85837_(-0.5, 0.0, -0.5);
        }
        if (type.isTv()) {
            LedEspera.render(be, pose, buffers, up, emissive);
        }
        float x0 = r.x0() / 16.0f;
        float x1 = r.x1() / 16.0f;
        float y0 = r.y0() / 16.0f;
        float y1 = r.y1() / 16.0f;
        float z = r.z() / 16.0f + (fromBack ? 0.01f : 0.0f);
        float cx = (x0 + x1) / 2.0f;
        float cy = (y0 + y1) / 2.0f;
        if (own.rotation != 0.0f && wall == null) {
            pose.m_252880_(cx, cy, z);
            pose.m_252781_(Axis.f_252403_.m_252977_(fromBack ? -own.rotation : own.rotation));
            pose.m_252880_(-cx, -cy, -z);
        }
        ScreenRenderer.tilt(pose, type);
        Matrix4f m = pose.m_85850_().m_252922_();
        float dir = fromBack ? 1.0f : -1.0f;
        boolean tv = type.kind == ScreenType.Kind.FIXED;
        boolean framed = type == ScreenType.QUADRO && look.showFrame;
        ScreenRuntime.Status st = rt.status();
        int alpha = Math.round(look.opacity * 255.0f);
        VidaQuadro.Estado vq = type == ScreenType.QUADRO ? VidaQuadro.update(be) : null;
        long agora = System.currentTimeMillis();
        VidaPera.Estado vp = type.peraScreen() ? VidaPera.update(be, agora) : null;
        Quebra.Estado quebra = Quebra.de(be, agora);
        if (framed) {
            QuadroFrame.render(be, pose, buffers, packedLight, r, wall, !look.bothSides, vq != null ? VidaQuadro.brilho(vq, agora) : 0.0f, emissive);
        }
        if (tv && st != ScreenRuntime.Status.OFF || framed) {
            ScreenRenderer.quad(buffers.m_6299_(CBRenderTypes.screen(WHITE, false, emissive)), m, up, fromBack, x0, y0, x1, y1, z + dir * 0.0015f, 0.0f, 0.0f, 1.0f, 1.0f, 9, 10, 13, 255);
        } else if (vp != null && VidaPera.vidro(vp, agora) > 0) {
            ScreenRenderer.quad(buffers.m_6299_(CBRenderTypes.screen(WHITE, false, emissive)), m, up, fromBack, x0, y0, x1, y1, z + dir * 0.0015f, 0.0f, 0.0f, 1.0f, 1.0f, 9, 10, 13, VidaPera.vidro(vp, agora));
        }
        View v = new View(fromBack, col, row);
        float ax0 = v.x(x1, 0);
        float ax1 = v.x(x0, cols - 1);
        float ay0 = v.y(y1, 0);
        float ay1 = v.y(y0, rows - 1);
        float tx0 = v.x(x1, col);
        float tx1 = v.x(x0, col);
        float ty0 = v.y(y1, row);
        float ty1 = v.y(y0, row);
        if (fromBack) {
            ax0 = v.x(x0, 0);
            ax1 = v.x(x1, 0);
            tx0 = ax0;
            tx1 = ax1;
        }
        ScreenRuntime.Content content = st == ScreenRuntime.Status.OFF ? null : rt.content();
        long fitaT = type == ScreenType.TV_CRT ? ScreenRenderer.fitaTempo(be) : Long.MIN_VALUE;
        boolean bl = fitaEntrando = fitaT != Long.MIN_VALUE && fitaT < 0L;
        if (fitaEntrando) {
            content = null;
        }
        float tracking = fitaT >= 0L && fitaT < 700L && st != ScreenRuntime.Status.OFF ? 1.0f - (float)fitaT / 700.0f : 0.0f;
        float apaga = 1.0f;
        if (vp != null) {
            if (st != ScreenRuntime.Status.OFF) {
                VidaPera.lembra(vp, content);
            } else {
                content = VidaPera.apagando(vp, agora);
                if (content != null) {
                    apaga = VidaPera.brilho(vp, agora);
                }
            }
        }
        if (content != null) {
            float[] q = ScreenRenderer.place(look.fit, ax0, ay0, ax1, ay1, tx0, ty0, tx1, ty1, content.width(), content.height());
            if (q != null) {
                float qx1;
                float u0 = look.flipX ? 1.0f - q[4] : q[4];
                float u1 = look.flipX ? 1.0f - q[6] : q[6];
                float v0 = look.flipY ? 1.0f - q[5] : q[5];
                float v1 = look.flipY ? 1.0f - q[7] : q[7];
                int b = Math.round(look.brightness * 255.0f * apaga * (quebra != null ? quebra.brilho(agora) : 1.0f));
                VertexConsumer vc = buffers.m_6299_(CBRenderTypes.screen(content.texture(), look.smooth, emissive));
                float mxL = v.mx(q[0]);
                float mxR = v.mx(q[2]);
                float myT = v.my(q[1]);
                float myB = v.my(q[3]);
                float qx0 = fromBack ? mxL : mxR;
                float f2 = qx1 = fromBack ? mxR : mxL;
                if (!fromBack) {
                    Imagem.vista(be, content.texture(), qx1, qx0, myB, myT, u0, v0, u1, v1, look.brightness * apaga, (x0 + x1) / 2.0f, (y0 + y1) / 2.0f);
                }
                if (type == ScreenType.TV_CRT) {
                    CrtTela.imagem(vc, m, up, fromBack, x0, y0, x1, y1, qx0, myB, qx1, myT, z + dir * 2.0f * 0.0015f, u0, v0, u1, v1, b, b, b, alpha, ScreenRenderer.distancia(be), tracking, agora);
                    if (tracking > 0.0f) {
                        CrtTela.faixa(buffers.m_6299_(CBRenderTypes.screen(NoiseTexture.get(), false, emissive)), m, up, fromBack, x0, y0, x1, y1, z + dir * 2.5f * 0.0015f, 1.0f - tracking, ScreenRenderer.distancia(be));
                    }
                } else {
                    ScreenRenderer.quad(vc, m, up, fromBack, qx0, myB, qx1, myT, z + dir * 2.0f * 0.0015f, u0, v0, u1, v1, b, b, b, alpha);
                }
                if (look.bothSides) {
                    ScreenRenderer.quad(vc, m, up, !fromBack, qx0, myB, qx1, myT, z - dir * 2.0f * 0.0015f, 1.0f - u1, v0, 1.0f - u0, v1, b, b, b, alpha);
                }
            }
        } else if (type == ScreenType.TV_CRT && st != ScreenRuntime.Status.OFF && (st == ScreenRuntime.Status.IDLE || st == ScreenRuntime.Status.OFF_AIR || fitaEntrando)) {
            CrtTela.imagem(buffers.m_6299_(CBRenderTypes.screen(NoiseTexture.get(), false, emissive)), m, up, fromBack, x0, y0, x1, y1, x0, y0, x1, y1, z + dir * 2.0f * 0.0015f, 0.0f, 0.0f, 1.0f, 1.0f, 150, 150, 150, 255, ScreenRenderer.distancia(be), 0.0f, agora);
        }
        ScreenBlockEntity crt = type == ScreenType.TV_CRT ? (be.controller() != null ? be.controller() : be) : null;
        long l = dialMs = crt != null ? CrtOsd.desde(crt, Controles.Part.SINTONIA, agora) : Long.MAX_VALUE;
        if (st != ScreenRuntime.Status.OFF && CrtOsd.chiado(dialMs) > 0) {
            CrtTela.imagem(buffers.m_6299_(CBRenderTypes.screen(NoiseTexture.get(), false, emissive)), m, up, fromBack, x0, y0, x1, y1, x0, y0, x1, y1, z + dir * 2.5f * 0.0015f, 0.0f, 0.0f, 1.0f, 1.0f, 150, 150, 150, CrtOsd.chiado(dialMs), ScreenRenderer.distancia(be), 0.0f, agora);
        }
        if (vq != null) {
            float cobre = st == ScreenRuntime.Status.OFF ? 0.0f : VidaQuadro.cobre(vq, agora);
            float clarao = VidaQuadro.clarao(vq, agora);
            if (cobre > 0.01f) {
                ScreenRenderer.quad(buffers.m_6299_(CBRenderTypes.screen(WHITE, false, emissive)), m, up, fromBack, x0, y0, x1, y1, z + dir * 2.5f * 0.0015f, 0.0f, 0.0f, 1.0f, 1.0f, 9, 10, 13, Math.round(cobre * 255.0f));
            }
            if (clarao > 0.01f) {
                ScreenRenderer.quad(buffers.m_6299_(CBRenderTypes.screen(WHITE, false, emissive)), m, up, fromBack, x0, y0, x1, y1, z + dir * 3.5f * 0.0015f, 0.0f, 0.0f, 1.0f, 1.0f, 255, 255, 255, Math.round(clarao * 255.0f));
            }
        }
        if (type == ScreenType.TV_CRT && st != ScreenRuntime.Status.OFF) {
            CrtTela.cantos(buffers.m_6299_(CBRenderTypes.screen(WHITE, false, emissive)), m, up, fromBack, x0, y0, x1, y1, z + dir * 3.0f * 0.0015f);
        }
        if (type == ScreenType.TV_CRT) {
            CrtLiga.render(be, buffers, m, up, fromBack, x0, y0, x1, y1, z, dir, 0.0015f, emissive);
        }
        boolean writes = wall == null || wall.isMaster(be.m_58899_());
        boolean usb = UsbMenu.showing(be.controller());
        if (usb && writes) {
            float k = (ay1 - ay0) / 100.0f;
            UsbMenu.render(be.controller(), pose, buffers, up, v.mx(ax0), v.my(ay0), k, 100.0f * (ax1 - ax0) / (ay1 - ay0), fromBack, z + dir * 0.0015f, dir * 0.0015f, emissive);
        }
        Component component = writes && !usb && !fitaEntrando ? ScreenRenderer.statusText(rt, type, content != null) : (msg = null);
        if (fitaT >= 0L && fitaT < 2600L && st == ScreenRuntime.Status.PLAYING) {
            CrtOsd.play(pose, buffers, x0, y0, x1, y1, z + dir * 4.0f * 0.0015f, fromBack);
        }
        if (crt != null && st != ScreenRuntime.Status.OFF) {
            if (CrtOsd.desde(crt, Controles.Part.VOLUME, agora) < 2600L) {
                CrtOsd.volume(pose, buffers, m, up, look.muted ? 0.0f : look.volume, x0, y0, x1, y1, z + dir * 4.0f * 0.0015f, z + dir * 3.5f * 0.0015f, fromBack, emissive);
            } else if (dialMs < 2600L) {
                CrtOsd.canal(pose, buffers, rt.program(), x0, y0, x1, y1, z + dir * 4.0f * 0.0015f, fromBack);
            }
        }
        if (msg != null) {
            int color = switch (st) {
                case ScreenRuntime.Status.ERROR, ScreenRuntime.Status.BLOCKED, ScreenRuntime.Status.NO_VLC -> -38037;
                case ScreenRuntime.Status.IDLE, ScreenRuntime.Status.OFF_AIR -> -1711276033;
                default -> -1;
            };
            float tcx = cx;
            float tcy = cy;
            float tw = x1 - x0;
            float th = y1 - y0;
            if (wall != null) {
                tcx = v.mx((ax0 + ax1) / 2.0f);
                tcy = v.my((ay0 + ay1) / 2.0f);
                tw = ax1 - ax0;
                th = ay1 - ay0;
            }
            if (st == ScreenRuntime.Status.LOADING) {
                float sr = Math.min(tw, th) * 0.11f;
                ScreenRenderer.drawSpinner(pose, buffers, up, tcx, tcy + sr * 1.1f, z + dir * 4.0f * 0.0015f, sr, emissive);
                tcy -= sr * 0.9f;
            }
            this.drawText(pose, buffers, msg, tcx, tcy, z + dir * 4.0f * 0.0015f, tw, th, color, fromBack);
        }
        if (type.peraScreen()) {
            float pcx = wall != null ? v.mx((ax0 + ax1) / 2.0f) : cx;
            float pcy = wall != null ? v.my((ay0 + ay1) / 2.0f) : cy;
            float ph = wall != null ? ay1 - ay0 : y1 - y0;
            VidaPera.render(vp, be, rt, pose, buffers, up, packedLight, x0, y0, x1, y1, z, dir, 0.0015f, writes, pcx, pcy, ph, emissive, agora);
        }
        if (quebra != null && !fromBack) {
            quebra.vidro(buffers, m, up, false, x0, y0, x1, y1, z + dir * 5.0f * 0.0015f, dir * 0.5f * 0.0015f, emissive, st != ScreenRuntime.Status.OFF, type != ScreenType.TV_CRT, esc, packedLight, agora);
        }
        pose.m_85849_();
    }

    private static long fitaTempo(ScreenBlockEntity be) {
        ScreenBlockEntity ctl;
        block3: {
            block2: {
                Item item;
                ScreenBlockEntity screenBlockEntity = ctl = be.controller() != null ? be.controller() : be;
                if (ctl.fitaEntrou() <= 0L || !((item = ctl.tape().m_41720_()) instanceof TapeItem)) break block2;
                TapeItem fita = (TapeItem)item;
                if (fita.kind == TapeItem.Kind.VHS) break block3;
            }
            return Long.MIN_VALUE;
        }
        long t = FitaDesenho.desde(ctl, ctl.fitaEntrou(), false) - 1500L;
        return t > 2600L ? Long.MIN_VALUE : t;
    }

    private static double distancia(ScreenBlockEntity be) {
        return Math.sqrt(Minecraft.m_91087_().f_91063_.m_109153_().m_90583_().m_82557_(Vec3.m_82512_((Vec3i)be.m_58899_())));
    }

    static void tilt(PoseStack pose, ScreenType type) {
        if (type.tilt == 0.0f) {
            return;
        }
        pose.m_252880_(0.0f, type.tiltY / 16.0f, type.tiltZ / 16.0f);
        pose.m_252781_(Axis.f_252529_.m_252977_(type.tilt));
        pose.m_252880_(0.0f, -type.tiltY / 16.0f, -type.tiltZ / 16.0f);
    }

    private static void renderTablet(ScreenBlockEntity be, ItemStack tab, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.m_85836_();
        ScreenRenderer.orient(pose, be.facing());
        ScreenRenderer.tilt(pose, be.type());
        pose.m_252880_(0.0f, -0.15625f, -0.171875f);
        pose.m_252880_(0.5f, 0.5f, 0.5f);
        Minecraft.m_91087_().m_91291_().m_269128_(tab, ItemDisplayContext.NONE, light, OverlayTexture.f_118083_, pose, buffers, be.m_58904_(), (int)be.m_58899_().m_121878_());
        pose.m_85849_();
    }

    @Nullable
    private static Component statusText(ScreenRuntime rt, ScreenType type, boolean hasContent) {
        return switch (rt.status()) {
            case ScreenRuntime.Status.LOADING -> {
                if (rt.downloadProgress() >= 0.0f) {
                    yield Component.m_237110_((String)"cinebloco.screen.downloading", (Object[])new Object[]{Math.round(rt.downloadProgress() * 100.0f) + "%"});
                }
                yield Component.m_237110_((String)"cinebloco.screen.loading", (Object[])new Object[]{""});
            }
            case ScreenRuntime.Status.ERROR -> Component.m_237110_((String)"cinebloco.screen.error", (Object[])new Object[]{ScreenRenderer.shorten(rt.message())});
            case ScreenRuntime.Status.BLOCKED -> Component.m_237110_((String)"cinebloco.screen.blocked", (Object[])new Object[]{Component.m_237115_((String)rt.message())});
            case ScreenRuntime.Status.NO_VLC -> Component.m_237115_((String)VlcEngine.hintKey());
            case ScreenRuntime.Status.OFF_AIR -> Component.m_237115_((String)"cinebloco.screen.off_air");
            case ScreenRuntime.Status.IDLE -> {
                if (type == ScreenType.TV_CRT) {
                    yield Component.m_237115_((String)"cinebloco.screen.no_signal");
                }
                if (type.kind == ScreenType.Kind.FIXED) {
                    yield Component.m_237113_((String)"CineBloco");
                }
                yield null;
            }
            case ScreenRuntime.Status.STANDBY -> {
                if (hasContent || type.kind != ScreenType.Kind.FIXED) {
                    yield null;
                }
                yield Component.m_237115_((String)"cinebloco.screen.standby");
            }
            default -> null;
        };
    }

    private static void drawSpinner(PoseStack pose, MultiBufferSource buffers, Vector3f up, float cx, float cy, float z, float r, boolean emissive) {
        VertexConsumer vc = buffers.m_6299_(CBRenderTypes.screen(WHITE, true, emissive));
        Matrix4f m = pose.m_85850_().m_252922_();
        float r0 = r * 0.78f;
        long t = System.currentTimeMillis();
        float tau = (float)Math.PI * 2;
        long k = t / 1400L;
        float cycle = (float)(t % 1400L) / 1400.0f;
        float base = (float)(k % 64L) * 0.78f * tau + (float)(t % 2600L) / 2600.0f * tau + 1.5707964f;
        float head = ScreenRenderer.ease(Math.min(1.0f, cycle * 1.7f));
        float tail = ScreenRenderer.ease(Math.max(0.0f, (cycle - 0.4f) / 0.6f));
        ScreenRenderer.ring(vc, m, up, cx, cy, z, r0, r, 0.0f, tau, 70, 48);
        ScreenRenderer.ring(vc, m, up, cx, cy, z, r0, r, base - tail * 0.78f * tau, base - head * 0.78f * tau - 0.12f, 235, 24);
    }

    private static void ring(VertexConsumer vc, Matrix4f m, Vector3f up, float cx, float cy, float z, float r0, float r1, float a0, float a1, int alpha, int segments) {
        for (int i = 0; i < segments; ++i) {
            float t0 = a0 + (a1 - a0) * (float)i / (float)segments;
            float t1 = a0 + (a1 - a0) * (float)(i + 1) / (float)segments;
            float c0 = (float)Math.cos(t0);
            float s0 = (float)Math.sin(t0);
            float c1 = (float)Math.cos(t1);
            float s1 = (float)Math.sin(t1);
            float ox0 = cx + c0 * r1;
            float oy0 = cy + s0 * r1;
            float ix0 = cx + c0 * r0;
            float iy0 = cy + s0 * r0;
            float ox1 = cx + c1 * r1;
            float oy1 = cy + s1 * r1;
            float ix1 = cx + c1 * r0;
            float iy1 = cy + s1 * r0;
            ScreenRenderer.vertex(vc, m, up, ox0, oy0, z, 0.0f, 0.0f, 255, 255, 255, alpha);
            ScreenRenderer.vertex(vc, m, up, ix0, iy0, z, 0.0f, 1.0f, 255, 255, 255, alpha);
            ScreenRenderer.vertex(vc, m, up, ix1, iy1, z, 1.0f, 1.0f, 255, 255, 255, alpha);
            ScreenRenderer.vertex(vc, m, up, ox1, oy1, z, 1.0f, 0.0f, 255, 255, 255, alpha);
            ScreenRenderer.vertex(vc, m, up, ox1, oy1, z, 1.0f, 0.0f, 255, 255, 255, alpha);
            ScreenRenderer.vertex(vc, m, up, ix1, iy1, z, 1.0f, 1.0f, 255, 255, 255, alpha);
            ScreenRenderer.vertex(vc, m, up, ix0, iy0, z, 0.0f, 1.0f, 255, 255, 255, alpha);
            ScreenRenderer.vertex(vc, m, up, ox0, oy0, z, 0.0f, 0.0f, 255, 255, 255, alpha);
        }
    }

    private static float ease(float t) {
        return t < 0.5f ? 4.0f * t * t * t : 1.0f - (float)Math.pow(-2.0f * t + 2.0f, 3.0) / 2.0f;
    }

    private static String shorten(String s) {
        if (s == null || s.isBlank()) {
            return "";
        }
        return s.length() > 60 ? s.substring(0, 57) + "..." : s;
    }

    static void orient(PoseStack pose, Direction facing) {
        pose.m_85837_(0.5, 0.5, 0.5);
        switch (facing) {
            case SOUTH: {
                pose.m_252781_(Axis.f_252436_.m_252977_(180.0f));
                break;
            }
            case EAST: {
                pose.m_252781_(Axis.f_252436_.m_252977_(-90.0f));
                break;
            }
            case WEST: {
                pose.m_252781_(Axis.f_252436_.m_252977_(90.0f));
                break;
            }
            case UP: {
                pose.m_252781_(Axis.f_252529_.m_252977_(90.0f));
                break;
            }
            case DOWN: {
                pose.m_252781_(Axis.f_252529_.m_252977_(-90.0f));
                break;
            }
        }
        pose.m_85837_(-0.5, -0.5, -0.5);
    }

    @Nullable
    static float[] place(FitMode mode, float ax0, float ay0, float ax1, float ay1, float tx0, float ty0, float tx1, float ty1, int mw, int mh) {
        float vx0 = ax0;
        float vy0 = ay0;
        float vx1 = ax1;
        float vy1 = ay1;
        float cu0 = 0.0f;
        float cv0 = 0.0f;
        float cu1 = 1.0f;
        float cv1 = 1.0f;
        if (mw > 0 && mh > 0 && mode != FitMode.ESTICAR) {
            float w = ax1 - ax0;
            float h = ay1 - ay0;
            float ma = (float)mw / (float)mh;
            float sa = w / h;
            if (mode == FitMode.AJUSTAR) {
                if (ma > sa) {
                    float nh = w / ma;
                    c = (ay0 + ay1) / 2.0f;
                    vy0 = c - nh / 2.0f;
                    vy1 = c + nh / 2.0f;
                } else {
                    float nw = h * ma;
                    c = (ax0 + ax1) / 2.0f;
                    vx0 = c - nw / 2.0f;
                    vx1 = c + nw / 2.0f;
                }
            } else if (ma > sa) {
                f = sa / ma;
                cu0 = (1.0f - f) / 2.0f;
                cu1 = 1.0f - cu0;
            } else {
                f = ma / sa;
                cv0 = (1.0f - f) / 2.0f;
                cv1 = 1.0f - cv0;
            }
        }
        float ix0 = Math.max(tx0, vx0);
        float ix1 = Math.min(tx1, vx1);
        float iy0 = Math.max(ty0, vy0);
        float iy1 = Math.min(ty1, vy1);
        if (ix1 <= ix0 || iy1 <= iy0) {
            return null;
        }
        float su = (cu1 - cu0) / (vx1 - vx0);
        float sv = (cv1 - cv0) / (vy1 - vy0);
        return new float[]{ix0, iy0, ix1, iy1, cu0 + (ix0 - vx0) * su, cv0 + (iy0 - vy0) * sv, cu0 + (ix1 - vx0) * su, cv0 + (iy1 - vy0) * sv};
    }

    static void quad(VertexConsumer vc, Matrix4f m, Vector3f n, boolean viewFromBack, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, int r, int g, int b, int a) {
        float left = viewFromBack ? x0 : x1;
        float right = viewFromBack ? x1 : x0;
        ScreenRenderer.vertex(vc, m, n, left, y1, z, u0, v0, r, g, b, a);
        ScreenRenderer.vertex(vc, m, n, left, y0, z, u0, v1, r, g, b, a);
        ScreenRenderer.vertex(vc, m, n, right, y0, z, u1, v1, r, g, b, a);
        ScreenRenderer.vertex(vc, m, n, right, y1, z, u1, v0, r, g, b, a);
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, Vector3f n, float x, float y, float z, float u, float v, int r, int g, int b, int a) {
        vc.m_252986_(m, x, y, z).m_6122_(r, g, b, a).m_7421_(u, v).m_86008_(OverlayTexture.f_118083_).m_85969_(0xF000F0).m_5601_(n.x(), n.y(), n.z()).m_5752_();
    }

    private void drawText(PoseStack pose, MultiBufferSource buffers, Component text, float cx, float cy, float z, float screenW, float screenH, int color, boolean fromBack) {
        pose.m_85836_();
        pose.m_252880_(cx, cy, z);
        if (!fromBack) {
            pose.m_252781_(Axis.f_252436_.m_252977_(180.0f));
        }
        float scale = Math.max(0.0015f, Math.min(screenH, screenW * 0.75f) * 0.085f / 9.0f);
        pose.m_85841_(scale, -scale, scale);
        int maxWidth = Math.max(40, (int)(screenW * 0.9f / scale));
        List lines = this.font.m_92923_((FormattedText)text, maxWidth);
        if (lines.size() > 3) {
            lines = lines.subList(0, 3);
        }
        float y = (float)(-lines.size()) * 10.0f / 2.0f;
        for (FormattedCharSequence line : lines) {
            float w = this.font.m_92724_(line);
            this.font.m_272191_(line, -w / 2.0f, y, color, false, pose.m_85850_().m_252922_(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, 0xF000F0);
            y += 10.0f;
        }
        pose.m_85849_();
    }

    private record View(boolean fromBack, int col, int row) {
        float x(float modelX, int c) {
            return this.fromBack ? modelX : (float)(c + 1) - modelX;
        }

        float y(float modelY, int r) {
            return (float)(r + 1) - modelY;
        }

        float mx(float viewX) {
            return this.fromBack ? viewX : (float)(this.col + 1) - viewX;
        }

        float my(float viewY) {
            return (float)(this.row + 1) - viewY;
        }
    }
}

