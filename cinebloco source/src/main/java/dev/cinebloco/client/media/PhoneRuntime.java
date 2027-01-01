/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.google.gson.JsonPrimitive
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.client.media;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import dev.cinebloco.CineBloco;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.media.MediaDevice;
import dev.cinebloco.client.media.ScreenRuntime;
import dev.cinebloco.client.media.SourceRef;
import dev.cinebloco.client.media.VideoSession;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.item.PhoneItem;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.MediaItem;
import dev.cinebloco.screen.MediaProgram;
import dev.cinebloco.screen.RepeatMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.phys.Vec3;

public final class PhoneRuntime
extends MediaDevice {
    public static final int MAX_ITEMS = 100;
    private static final PhoneRuntime INSTANCE = new PhoneRuntime();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final MediaProgram program = new MediaProgram();
    private float volume = 0.8f;
    private boolean muted;
    private boolean autoPaused;
    private boolean bolso;
    private static boolean watching;
    private boolean loaded;
    private boolean dirty;
    private long dirtyAt;
    @Nullable
    public static BiFunction<MediaItem, Boolean, MediaItem> automatico;
    private boolean tocavaAntes;
    private int serialAntes = -1;
    private long automaticoAte;

    private PhoneRuntime() {
        this.program.setRepeat(RepeatMode.NENHUM);
    }

    public static PhoneRuntime get() {
        INSTANCE.load();
        return INSTANCE;
    }

    public static void setWatching(boolean w) {
        watching = w;
    }

    public static boolean watching() {
        return watching;
    }

    @Override
    public MediaProgram program() {
        return this.program;
    }

    public float volume() {
        return this.volume;
    }

    public boolean isMuted() {
        return this.muted;
    }

    public boolean playing() {
        return this.program.hasMedia() && this.program.clock().playing();
    }

    public List<MediaItem> items() {
        return this.program.items();
    }

    private static long now() {
        return ClientClock.serverNow();
    }

    public void add(MediaItem it, boolean play) {
        ArrayList<MediaItem> list = new ArrayList<MediaItem>(this.program.items());
        int at = -1;
        for (int i = 0; i < list.size(); ++i) {
            if (!((MediaItem)list.get(i)).url().equals(it.url())) continue;
            at = i;
        }
        if (at < 0) {
            if (list.size() >= 100) {
                list.remove(0);
            }
            list.add(it);
            at = list.size() - 1;
        }
        boolean empty = !this.program.hasMedia();
        long n = PhoneRuntime.now();
        this.program.setItems(list, n);
        if (play || empty) {
            this.program.jump(at, n);
        }
        if (empty && !play) {
            this.program.pause(n);
        }
        if (play) {
            this.program.control(ControlAction.PLAY, 0L, n);
        }
        this.autoPaused = false;
        this.changed();
    }

    public void addNext(MediaItem it, boolean play) {
        MediaItem atual;
        ArrayList<MediaItem> list = new ArrayList<MediaItem>(this.program.items());
        long n = PhoneRuntime.now();
        int cur = this.program.hasMedia() ? this.program.index() : -1;
        MediaItem mediaItem = atual = cur >= 0 && cur < list.size() ? (MediaItem)list.get(cur) : null;
        if (atual != null && atual.url().equals(it.url())) {
            if (play) {
                this.program.control(ControlAction.PLAY, 0L, n);
            }
            this.autoPaused = false;
            this.changed();
            return;
        }
        list.removeIf(x -> x != atual && x.url().equals(it.url()));
        int at = atual == null ? list.size() : list.indexOf(atual) + 1;
        list.add(at, it);
        while (list.size() > 100 && list.get(0) != atual && list.get(0) != it) {
            list.remove(0);
            --at;
        }
        boolean empty = !this.program.hasMedia();
        this.program.setItems(list, n);
        if (play || empty) {
            this.program.jump(Math.max(0, at), n);
        }
        if (empty && !play) {
            this.program.pause(n);
        }
        if (play) {
            this.program.control(ControlAction.PLAY, 0L, n);
        }
        this.autoPaused = false;
        this.changed();
    }

    public void playList(List<MediaItem> lista, int inicio, boolean aleatorio) {
        ArrayList<MediaItem> l = new ArrayList<MediaItem>(lista.subList(0, Math.min(100, lista.size())));
        if (l.isEmpty()) {
            return;
        }
        long n = PhoneRuntime.now();
        this.program.setShuffle(aleatorio);
        this.program.setItems(l, n);
        int i = aleatorio && inicio < 0 ? new Random().nextInt(l.size()) : Math.max(0, Math.min(inicio, l.size() - 1));
        this.program.jump(i, n);
        this.program.control(ControlAction.PLAY, 0L, n);
        this.autoPaused = false;
        this.changed();
    }

    public void setPocket(boolean on) {
        if (this.bolso != on) {
            this.bolso = on;
            this.changed();
        }
    }

    public boolean pocket() {
        return this.bolso;
    }

    public boolean repeating() {
        return this.program.repeat() == RepeatMode.UM;
    }

    public void setRepeating(boolean on) {
        this.program.setRepeat(on ? RepeatMode.UM : RepeatMode.NENHUM);
        this.changed();
    }

    public void remove(int i) {
        ArrayList<MediaItem> list = new ArrayList<MediaItem>(this.program.items());
        if (i < 0 || i >= list.size()) {
            return;
        }
        boolean wasCurrent = i == this.program.index();
        boolean wasPlaying = this.playing();
        list.remove(i);
        long n = PhoneRuntime.now();
        this.program.setItems(list, n);
        if (wasCurrent && !list.isEmpty()) {
            this.program.jump(Math.min(i, list.size() - 1), n);
            if (!wasPlaying) {
                this.program.pause(n);
            }
        }
        this.changed();
    }

    public void control(ControlAction a, long value) {
        long n = PhoneRuntime.now();
        switch (a) {
            case VOLUME: {
                this.volume = Math.max(0.0f, Math.min(1.0f, (float)value / 100.0f));
                this.muted = false;
                break;
            }
            case MUTE: {
                this.muted = !this.muted;
                break;
            }
            default: {
                this.autoPaused = false;
                this.program.control(a, value, n);
            }
        }
        this.changed();
    }

    void tickLocal(Minecraft mc) {
        boolean inHand;
        long n = PhoneRuntime.now();
        if (this.program.tick(n)) {
            this.changed();
        }
        if (automatico != null) {
            boolean quer;
            boolean fim;
            MediaItem cur = this.program.hasMedia() ? this.program.currentItem() : null;
            boolean bl = fim = cur != null && !this.playing() && this.program.finished(n);
            if (fim && this.tocavaAntes && this.program.serial() == this.serialAntes) {
                this.automaticoAte = System.currentTimeMillis() + 30000L;
            }
            boolean bl2 = quer = fim && System.currentTimeMillis() < this.automaticoAte;
            if (!fim) {
                this.automaticoAte = 0L;
            }
            MediaItem prox = automatico.apply(cur, quer);
            if (quer && prox != null) {
                this.automaticoAte = 0L;
                this.addNext(prox, true);
            }
        }
        this.tocavaAntes = this.playing();
        this.serialAntes = this.program.serial();
        boolean bl = inHand = mc.f_91074_ != null && (PhoneItem.is(mc.f_91074_.m_21120_(InteractionHand.MAIN_HAND)) || PhoneItem.is(mc.f_91074_.m_21120_(InteractionHand.OFF_HAND)) || this.bolso && PhoneRuntime.noInventario(mc));
        if (!inHand && this.playing()) {
            this.program.pause(n);
            this.autoPaused = true;
            this.changed();
        } else if (inHand && this.autoPaused && this.program.hasMedia()) {
            this.autoPaused = false;
            this.program.control(ControlAction.PLAY, 0L, n);
            this.changed();
        }
        if (this.dirty && System.currentTimeMillis() - this.dirtyAt > 1500L) {
            this.save();
        }
    }

    private static boolean noInventario(Minecraft mc) {
        Inventory inv = mc.f_91074_.m_150109_();
        for (int i = 0; i < inv.m_6643_(); ++i) {
            if (!PhoneItem.is(inv.m_8020_(i))) continue;
            return true;
        }
        return false;
    }

    private void changed() {
        this.dirty = true;
        this.dirtyAt = System.currentTimeMillis();
    }

    public void onLogout() {
        if (this.playing()) {
            this.program.pause(PhoneRuntime.now());
            this.autoPaused = false;
        }
        this.dispose();
        this.save();
    }

    private static Path file() {
        return Minecraft.m_91087_().f_91069_.toPath().resolve("cinebloco").resolve("celular.json");
    }

    private void load() {
        if (this.loaded) {
            return;
        }
        this.loaded = true;
        try {
            long pos;
            int idx;
            Path f = PhoneRuntime.file();
            if (!Files.isRegularFile(f, new LinkOption[0])) {
                return;
            }
            JsonObject o = JsonParser.parseString((String)Files.readString(f, StandardCharsets.UTF_8)).getAsJsonObject();
            ArrayList<MediaItem> list = new ArrayList<MediaItem>();
            JsonArray arr = o.has("itens") ? o.getAsJsonArray("itens") : new JsonArray();
            for (JsonElement e : arr) {
                JsonObject it = e.getAsJsonObject();
                list.add(new MediaItem(PhoneRuntime.str(it, "url"), PhoneRuntime.str(it, "titulo"), it.has("ms") ? it.get("ms").getAsLong() : 0L, PhoneRuntime.str(it, "capa"), PhoneRuntime.str(it, "fonte")));
                if (list.size() < 100) continue;
                break;
            }
            long n = PhoneRuntime.now();
            this.program.setItems(list, n);
            int n2 = idx = o.has("indice") ? o.get("indice").getAsInt() : 0;
            if (idx > 0 && idx < list.size()) {
                this.program.jump(idx, n);
            }
            this.program.pause(n);
            long l = pos = o.has("pos") ? o.get("pos").getAsLong() : 0L;
            if (pos > 0L) {
                this.program.control(ControlAction.SEEK, pos, n);
            }
            float f2 = this.volume = o.has("volume") ? Math.max(0.0f, Math.min(1.0f, o.get("volume").getAsFloat())) : 0.8f;
            if (o.has("repetir")) {
                JsonPrimitive r = o.get("repetir").getAsJsonPrimitive();
                if (r.isBoolean()) {
                    this.program.setRepeat(r.getAsBoolean() ? RepeatMode.UM : RepeatMode.NENHUM);
                } else {
                    this.program.setRepeat(RepeatMode.byIndex(r.getAsInt()));
                }
            }
            if (o.has("aleatorio")) {
                this.program.setShuffle(o.get("aleatorio").getAsBoolean());
            }
            this.bolso = o.has("bolso") && o.get("bolso").getAsBoolean();
        }
        catch (Exception e) {
            CineBloco.LOG.warn("[CineBloco/celular] n\u00e3o deu para ler a fila do celular: {}", (Object)e.toString());
        }
    }

    private static String str(JsonObject o, String k) {
        return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsString() : "";
    }

    private void save() {
        this.dirty = false;
        try {
            JsonObject o = new JsonObject();
            JsonArray arr = new JsonArray();
            for (MediaItem it : this.program.items()) {
                JsonObject j = new JsonObject();
                j.addProperty("url", it.url());
                if (!it.title().isEmpty()) {
                    j.addProperty("titulo", it.title());
                }
                if (it.hintMs() > 0L) {
                    j.addProperty("ms", (Number)it.hintMs());
                }
                if (!it.thumb().isEmpty()) {
                    j.addProperty("capa", it.thumb());
                }
                if (!it.source().isEmpty()) {
                    j.addProperty("fonte", it.source());
                }
                arr.add((JsonElement)j);
            }
            o.add("itens", (JsonElement)arr);
            o.addProperty("indice", (Number)this.program.index());
            o.addProperty("pos", (Number)(this.program.hasMedia() ? this.program.position(PhoneRuntime.now()) : 0L));
            o.addProperty("volume", (Number)Float.valueOf(this.volume));
            if (this.program.repeat() != RepeatMode.NENHUM) {
                o.addProperty("repetir", (Number)this.program.repeat().ordinal());
            }
            if (this.program.shuffle()) {
                o.addProperty("aleatorio", Boolean.valueOf(true));
            }
            if (this.bolso) {
                o.addProperty("bolso", Boolean.valueOf(true));
            }
            Path f = PhoneRuntime.file();
            Files.createDirectories(f.getParent(), new FileAttribute[0]);
            Files.writeString(f, (CharSequence)GSON.toJson((JsonElement)o), StandardCharsets.UTF_8, new OpenOption[0]);
        }
        catch (Exception e) {
            CineBloco.LOG.warn("[CineBloco/celular] n\u00e3o deu para gravar a fila do celular: {}", (Object)e.toString());
        }
    }

    @Override
    boolean alive() {
        return true;
    }

    @Override
    void measure(Vec3 camera) {
        this.distance = 0.0;
        this.visible = watching;
        this.audible = this.playing();
        this.inRange = true;
    }

    @Override
    double score() {
        return watching ? 9500.0 : 9000.0;
    }

    @Override
    int wantedHeight() {
        return 480;
    }

    @Override
    @Nullable
    SourceRef resolveSource() {
        if (!this.program.hasMedia()) {
            this.ownStatus = ScreenRuntime.Status.IDLE;
            return null;
        }
        return new SourceRef("phone|", "phone", this.program, (serial, ms, image) -> {
            if (this.program.reportDuration(serial, ms, image)) {
                this.changed();
            }
        }, null);
    }

    @Override
    boolean hasScreen() {
        return true;
    }

    @Override
    boolean muted() {
        return this.muted;
    }

    @Override
    boolean spatialSound() {
        return false;
    }

    @Override
    int audioRange() {
        return 16;
    }

    @Override
    Vec3 soundPosition() {
        Minecraft mc = Minecraft.m_91087_();
        return mc.f_91074_ == null ? Vec3.f_82478_ : mc.f_91074_.m_146892_();
    }

    @Override
    float soundVolume(VideoSession owner) {
        if (this.muted) {
            return 0.0f;
        }
        float v = this.volume * ((float)CBConfig.safe(CBConfig.PERSONAL_VOLUME, 100).intValue() / 100.0f) * owner.fade();
        if (CBConfig.safe(CBConfig.MUTE_UNFOCUSED, true).booleanValue() && !Minecraft.m_91087_().m_91302_()) {
            v = 0.0f;
        }
        return v;
    }

    @Override
    String debugName() {
        return "celular";
    }
}

