/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraftforge.event.level.ChunkDataEvent$Load
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.registries.ForgeRegistries$Keys
 *  net.minecraftforge.registries.MissingMappingsEvent
 *  net.minecraftforge.registries.MissingMappingsEvent$Mapping
 */
package dev.cinebloco.compat;

import dev.cinebloco.CBRegistry;
import dev.cinebloco.CineBloco;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.PlaybackClock;
import dev.cinebloco.screen.RepeatMode;
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.screen.ScreenType;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.event.level.ChunkDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

public final class WaterFramesImport {
    private static final String NS = "waterframes";
    private static final Map<String, ScreenType> BLOCKS = Map.of("frame", ScreenType.QUADRO, "tv", ScreenType.TV, "big_tv", ScreenType.TELAO, "projector", ScreenType.PROJETOR, "golden_projector", ScreenType.PROJETOR, "tv_box", ScreenType.TV_CRT);

    private WaterFramesImport() {
    }

    @SubscribeEvent
    public static void onMissingMappings(MissingMappingsEvent event) {
        for (MissingMappingsEvent.Mapping m : event.getMappings(ForgeRegistries.Keys.BLOCKS, NS)) {
            ScreenType t = BLOCKS.get(m.getKey().m_135815_());
            if (t == null) continue;
            m.remap((Object)CBRegistry.block(t));
            CineBloco.LOG.info("[CineBloco] Migrando bloco {} -> cinebloco:{}", (Object)m.getKey(), (Object)t.id);
        }
        for (MissingMappingsEvent.Mapping m : event.getMappings(ForgeRegistries.Keys.ITEMS, NS)) {
            String path = m.getKey().m_135815_();
            ScreenType t = BLOCKS.get(path);
            if (t != null) {
                m.remap((Object)CBRegistry.block(t).m_5456_());
                continue;
            }
            if (!path.equals("remote")) continue;
            m.remap((Object)((Item)CBRegistry.REMOTE.get()));
        }
        for (MissingMappingsEvent.Mapping m : event.getMappings(ForgeRegistries.Keys.BLOCK_ENTITY_TYPES, NS)) {
            if (!BLOCKS.containsKey(m.getKey().m_135815_())) continue;
            m.remap((Object)((BlockEntityType)CBRegistry.SCREEN_BE.get()));
        }
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkDataEvent.Load event) {
        ListTag list = event.getData().m_128437_("block_entities", 10);
        int migrated = 0;
        for (int i = 0; i < list.size(); ++i) {
            CompoundTag be = list.m_128728_(i);
            ResourceLocation id = ResourceLocation.m_135820_((String)be.m_128461_("id"));
            if (id == null || !NS.equals(id.m_135827_()) || !BLOCKS.containsKey(id.m_135815_())) continue;
            be.m_128359_("id", CBRegistry.SCREEN_BE.getId().toString());
            ++migrated;
        }
        if (migrated > 0) {
            CineBloco.LOG.info("[CineBloco] {} tela(s) do WaterFrames convertida(s) no chunk {}", (Object)migrated, (Object)event.getChunk().m_7697_());
        }
    }

    public static boolean isWaterFramesTag(CompoundTag t) {
        if (t.m_128441_("cbv")) {
            return false;
        }
        return t.m_128441_("data_v") || t.m_128441_("uri_list") || t.m_128441_("maxx") || t.m_128441_("url") && t.m_128441_("volume");
    }

    public static Imported read(CompoundTag t, ScreenType type, long now) {
        UUID u;
        int range;
        short version;
        ScreenSettings s = ScreenSettings.defaultsFor(type);
        ArrayList<String> urls = new ArrayList<String>();
        int index = 0;
        String list = t.m_128461_("uri_list");
        if (!list.isBlank()) {
            int wanted = t.m_128451_("uri_index");
            for (String item : list.split("\n")) {
                if (item.isBlank()) {
                    if (urls.size() >= wanted) continue;
                    --wanted;
                    continue;
                }
                urls.add(item.strip());
            }
            index = Math.max(0, Math.min(wanted, urls.size() - 1));
        }
        String single = t.m_128461_("url").strip();
        if (urls.isEmpty() && !single.isEmpty()) {
            urls.add(single);
        }
        boolean old = (version = t.m_128448_("data_v")) == 0 && t.m_128441_("maxx");
        float minX = t.m_128457_(old ? "minx" : "min_x");
        float maxX = t.m_128457_(old ? "maxx" : "max_x");
        float minY = t.m_128457_(old ? "miny" : "min_y");
        float maxY = t.m_128457_(old ? "maxy" : "max_y");
        if (maxX > minX && maxY > minY) {
            s.width = maxX - minX;
            s.height = maxY - minY;
            s.offsetX = (minX + maxX) / 2.0f - 0.5f;
            s.offsetY = (minY + maxY) / 2.0f - 0.5f;
        }
        s.rotation = t.m_128457_("rotation");
        s.flipX = t.m_128471_(old ? "flipX" : "flip_x");
        s.flipY = t.m_128471_(old ? "flipY" : "flip_y");
        s.bothSides = t.m_128471_(old ? "bothSides" : "render_both");
        if (t.m_128441_("projection_distance")) {
            s.projectionDistance = t.m_128457_("projection_distance");
            s.autoFoco = false;
        }
        if (version == 1) {
            s.opacity = t.m_128457_("alpha");
            s.brightness = t.m_128457_("brightness");
        } else if (t.m_128441_("alpha")) {
            s.opacity = (float)t.m_128451_("alpha") / 255.0f;
            s.brightness = (float)(t.m_128441_("brightness") ? t.m_128451_("brightness") : 255) / 255.0f;
        }
        int render = t.m_128451_(old ? "render" : "render_distance");
        if (render > 0) {
            s.renderDistance = render;
        }
        if (t.m_128441_("volume")) {
            s.volume = Math.min(1.0f, (float)t.m_128451_("volume") / 100.0f);
        }
        int n = range = old ? (int)t.m_128457_("max") : t.m_128451_("volume_max_range");
        if (range > 0) {
            s.audioRange = range;
        }
        s.muted = t.m_128471_("muted");
        boolean loop = !t.m_128441_("loop") || t.m_128471_("loop");
        s.sanitize(type, ScreenSettings.Limits.SAFE_DEFAULT);
        long positionMs = Math.max(0L, t.m_128454_("tick")) * 50L;
        long tickMax = t.m_128454_("tick_max");
        boolean paused = t.m_128471_("paused");
        PlaybackClock clock = PlaybackClock.of(now, positionMs, !paused);
        UUID owner = null;
        if (t.m_128403_("player_uuid") && ((u = t.m_128342_("player_uuid")).getMostSignificantBits() != 0L || u.getLeastSignificantBits() != 0L)) {
            owner = u;
        }
        boolean on = !t.m_128441_("active") || t.m_128471_("active");
        MediaProgram program = MediaProgram.restored(urls, index, loop ? RepeatMode.TODOS : RepeatMode.NENHUM, clock, 1, tickMax > 0L ? tickMax * 50L : 0L, now);
        CineBloco.LOG.debug("[CineBloco] Tela do WaterFrames importada: {} item(ns)", (Object)urls.size());
        return new Imported(s, program, on, owner);
    }

    public static boolean isWaterFramesId(ResourceLocation id) {
        return NS.equals(id.m_135827_());
    }

    public record Imported(ScreenSettings settings, MediaProgram program, boolean on, @Nullable UUID owner) {
    }
}

