/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.DefaultVertexFormat
 *  com.mojang.blaze3d.vertex.VertexFormat
 *  com.mojang.blaze3d.vertex.VertexFormat$Mode
 *  net.minecraft.client.renderer.RenderStateShard$EmptyTextureStateShard
 *  net.minecraft.client.renderer.RenderStateShard$LineStateShard
 *  net.minecraft.client.renderer.RenderStateShard$TextureStateShard
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.RenderType$CompositeState
 *  net.minecraft.resources.ResourceLocation
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public final class CBRenderTypes
extends RenderType {
    private static final Map<Key, RenderType> CACHE = new HashMap<Key, RenderType>();
    public static final RenderType ZONE_FILL = CBRenderTypes.zoneFill("cinebloco_zone_fill", true);
    public static final RenderType ZONE_FILL_XRAY = CBRenderTypes.zoneFill("cinebloco_zone_fill_xray", false);
    public static final RenderType ZONE_LINES = CBRenderTypes.zoneLines("cinebloco_zone_lines", true, 2.5);
    public static final RenderType ZONE_LINES_XRAY = CBRenderTypes.zoneLines("cinebloco_zone_lines_xray", false, 1.5);
    public static final RenderType ZONE_LINES_BOLD = CBRenderTypes.zoneLines("cinebloco_zone_lines_bold", true, 5.0);

    private CBRenderTypes(String n, VertexFormat f, VertexFormat.Mode m, int b, boolean c, boolean s, Runnable a, Runnable r) {
        super(n, f, m, b, c, s, a, r);
    }

    public static RenderType screen(ResourceLocation texture, boolean smooth, boolean emissive) {
        return CACHE.computeIfAbsent(new Key(texture, smooth, emissive), k -> CBRenderTypes.m_173215_((String)"cinebloco_screen", (VertexFormat)DefaultVertexFormat.f_85812_, (VertexFormat.Mode)VertexFormat.Mode.QUADS, (int)256, (boolean)false, (boolean)true, (RenderType.CompositeState)RenderType.CompositeState.m_110628_().m_173292_(k.emissive ? f_234323_ : f_173065_).m_173290_((RenderStateShard.EmptyTextureStateShard)new RenderStateShard.TextureStateShard(k.texture, k.smooth, false)).m_110685_(f_110139_).m_110661_(f_110158_).m_110671_(f_110152_).m_110677_(f_110154_).m_110687_(f_110114_).m_110691_(false)));
    }

    private static RenderType zoneFill(String name, boolean depth) {
        return CBRenderTypes.m_173215_((String)name, (VertexFormat)DefaultVertexFormat.f_85815_, (VertexFormat.Mode)VertexFormat.Mode.QUADS, (int)16384, (boolean)false, (boolean)true, (RenderType.CompositeState)RenderType.CompositeState.m_110628_().m_173292_(f_173104_).m_110685_(f_110139_).m_110661_(f_110110_).m_110687_(f_110115_).m_110663_(depth ? f_110113_ : f_110111_).m_110691_(false));
    }

    private static RenderType zoneLines(String name, boolean depth, double width) {
        return CBRenderTypes.m_173215_((String)name, (VertexFormat)DefaultVertexFormat.f_166851_, (VertexFormat.Mode)VertexFormat.Mode.LINES, (int)8192, (boolean)false, (boolean)false, (RenderType.CompositeState)RenderType.CompositeState.m_110628_().m_173292_(f_173095_).m_110673_(new RenderStateShard.LineStateShard(OptionalDouble.of(width))).m_110669_(f_110119_).m_110685_(f_110139_).m_110675_(f_110129_).m_110687_(f_110115_).m_110661_(f_110110_).m_110663_(depth ? f_110113_ : f_110111_).m_110691_(false));
    }

    public static void forget(ResourceLocation texture) {
        CACHE.keySet().removeIf(k -> k.texture.equals((Object)texture));
    }

    private record Key(ResourceLocation texture, boolean smooth, boolean emissive) {
    }
}

