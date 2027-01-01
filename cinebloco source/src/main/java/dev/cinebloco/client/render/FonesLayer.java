/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.model.PlayerModel
 *  net.minecraft.client.player.AbstractClientPlayer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.packs.resources.PreparableReloadListener
 *  net.minecraft.server.packs.resources.ResourceManager
 *  net.minecraft.server.packs.resources.ResourceManagerReloadListener
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.EntityRenderersEvent$AddLayers
 *  net.minecraftforge.client.event.RegisterClientReloadListenersEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  org.joml.Matrix3f
 *  org.joml.Matrix4f
 */
package dev.cinebloco.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.ClientFones;
import java.io.BufferedReader;
import java.io.Reader;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.MOD)
public final class FonesLayer
extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public static final boolean LIGADO = false;
    private static final String[] MODELOS = new String[]{"fone", "fone_compacto", "fone_buds"};
    private static final Malha[] MALHAS = new Malha[MODELOS.length];

    public FonesLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> pai) {
        super(pai);
    }

    @SubscribeEvent
    public static void camadas(EntityRenderersEvent.AddLayers e) {
    }

    @SubscribeEvent
    public static void recarregar(RegisterClientReloadListenersEvent e) {
        e.registerReloadListener((PreparableReloadListener)((ResourceManagerReloadListener)FonesLayer::ler));
    }

    private static void ler(ResourceManager rm) {
        for (int i = 0; i < MODELOS.length; ++i) {
            FonesLayer.MALHAS[i] = FonesLayer.ler(rm, MODELOS[i]);
        }
    }

    private static Malha ler(ResourceManager rm, String nome) {
        Malha malha;
        block10: {
            ResourceLocation onde = CineBloco.id("models/fone/" + nome + ".json");
            BufferedReader r = rm.m_215597_(onde);
            try {
                JsonObject o = JsonParser.parseReader((Reader)r).getAsJsonObject();
                JsonArray a = o.getAsJsonArray("tris");
                float[] t = new float[a.size() - a.size() % 15];
                for (int i = 0; i < t.length; ++i) {
                    t[i] = a.get(i).getAsFloat();
                }
                float[] n = new float[t.length / 15 * 3];
                for (int k = 0; k < t.length / 15; ++k) {
                    int b = k * 15;
                    float ay = t[b + 6] - t[b + 1];
                    float bz = t[b + 12] - t[b + 2];
                    float az = t[b + 7] - t[b + 2];
                    float by = t[b + 11] - t[b + 1];
                    float nx = ay * bz - az * by;
                    float bx = t[b + 10] - t[b];
                    float ax = t[b + 5] - t[b];
                    float ny = az * bx - ax * bz;
                    float nz = ax * by - ay * bx;
                    float len = (float)Math.sqrt(nx * nx + ny * ny + nz * nz);
                    if (!(len > 1.0E-8f)) continue;
                    n[k * 3] = nx / len;
                    n[k * 3 + 1] = ny / len;
                    n[k * 3 + 2] = nz / len;
                }
                String tex = o.has("textura") ? o.get("textura").getAsString() : "fone";
                malha = new Malha(t, n, CineBloco.id("textures/entity/" + tex + "_prata.png"), CineBloco.id("textures/entity/" + tex + "_preto.png"));
                if (r == null) break block10;
            }
            catch (Throwable throwable) {
                try {
                    if (r != null) {
                        try {
                            ((Reader)r).close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (Exception ex) {
                    CineBloco.LOG.warn("[CineBloco] o fone ({}) n\u00e3o carregou: {}", (Object)onde, (Object)ex.toString());
                    return null;
                }
            }
            ((Reader)r).close();
        }
        return malha;
    }

    public void render(PoseStack ps, MultiBufferSource buf, int luz, AbstractClientPlayer p, float limb, float limbAmt, float pt, float age, float headYaw, float headPitch) {
        ClientFones.Fone fone = ClientFones.de(p.m_19879_());
        if (fone == null || p.m_20145_() || !p.m_6844_(EquipmentSlot.HEAD).m_41619_()) {
            return;
        }
        Malha m = MALHAS[Math.max(0, Math.min(MALHAS.length - 1, fone.estilo()))];
        if (m == null) {
            m = MALHAS[0];
        }
        if (m == null || m.tris().length == 0) {
            return;
        }
        float[] t = m.tris();
        float[] n = m.normais();
        ps.m_85836_();
        ((PlayerModel)this.m_117386_()).f_102808_.m_104299_(ps);
        ps.m_252880_(0.0f, -0.25f, 0.0f);
        ps.m_252781_(Axis.f_252529_.m_252977_(180.0f));
        ps.m_252880_(-0.5f, -0.5f, -0.5f);
        ps.m_85841_(0.0625f, 0.0625f, 0.0625f);
        VertexConsumer vc = buf.m_6299_(RenderType.m_110458_((ResourceLocation)(fone.preto() ? m.preto() : m.prata())));
        Matrix4f pose = ps.m_85850_().m_252922_();
        Matrix3f nm = ps.m_85850_().m_252943_();
        for (int k = 0; k < t.length / 15; ++k) {
            int b = k * 15;
            float nx = n[k * 3];
            float ny = n[k * 3 + 1];
            float nz = n[k * 3 + 2];
            for (int c = 0; c < 4; ++c) {
                int v = b + Math.min(c, 2) * 5;
                vc.m_252986_(pose, t[v], t[v + 1], t[v + 2]).m_85950_(1.0f, 1.0f, 1.0f, 1.0f).m_7421_(t[v + 3], t[v + 4]).m_86008_(OverlayTexture.f_118083_).m_85969_(luz).m_252939_(nm, nx, ny, nz).m_5752_();
            }
        }
        ps.m_85849_();
    }

    private record Malha(float[] tris, float[] normais, ResourceLocation prata, ResourceLocation preto) {
    }
}

