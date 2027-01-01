/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  org.lwjgl.PointerBuffer
 *  org.lwjgl.system.MemoryStack
 *  org.lwjgl.util.tinyfd.TinyFileDialogs
 */
package dev.cinebloco.client.files;

import dev.cinebloco.CineBloco;
import dev.cinebloco.files.FileRef;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

public final class FilePicker {
    private static final AtomicBoolean OPEN = new AtomicBoolean();
    @Nullable
    private static volatile Path lastDir;

    private FilePicker() {
    }

    public static boolean isOpen() {
        return OPEN.get();
    }

    public static void open(String title, String filterName, boolean images, Consumer<Path> onPick) {
        FilePicker.pick(title, filterName, images, false, ps -> onPick.accept((Path)ps.get(0)));
    }

    public static void openMany(String title, String filterName, boolean images, Consumer<List<Path>> onPick) {
        FilePicker.pick(title, filterName, images, true, onPick);
    }

    private static void pick(String title, String filterName, boolean images, boolean many, Consumer<List<Path>> onPick) {
        if (!OPEN.compareAndSet(false, true)) {
            return;
        }
        List<String> exts = FileRef.extensions(images);
        Path start = lastDir != null ? lastDir : FilePicker.defaultDir();
        Thread t = new Thread(() -> {
            String res = null;
            try (MemoryStack stack = MemoryStack.stackPush();){
                PointerBuffer filters = stack.mallocPointer(exts.size());
                for (String e : exts) {
                    filters.put(stack.UTF8((CharSequence)("*." + e)));
                }
                filters.flip();
                res = TinyFileDialogs.tinyfd_openFileDialog((CharSequence)title, (CharSequence)(start == null ? null : start + File.separator), (PointerBuffer)filters, (CharSequence)filterName, (boolean)many);
            }
            catch (Throwable e) {
                CineBloco.LOG.warn("[CineBloco/arquivos] a janela de escolher arquivo n\u00e3o abriu: {}", (Object)e.toString());
            }
            finally {
                OPEN.set(false);
            }
            if (res == null || res.isBlank()) {
                return;
            }
            ArrayList<Path> ps = new ArrayList<Path>();
            for (String s : res.split("\\|")) {
                if (!s.isBlank()) {
                    ps.add(Path.of(s, new String[0]));
                }
                if (!many) break;
            }
            if (ps.isEmpty()) {
                return;
            }
            if (((Path)ps.get(0)).getParent() != null) {
                lastDir = ((Path)ps.get(0)).getParent();
            }
            Minecraft.m_91087_().execute(() -> onPick.accept(ps));
        }, "CineBloco-escolher-arquivo");
        t.setDaemon(true);
        t.start();
    }

    @Nullable
    private static Path defaultDir() {
        try {
            Path home = Path.of(System.getProperty("user.home"), new String[0]);
            for (String sub : new String[]{"Videos", "V\u00eddeos", "Movies", "Music", "M\u00fasicas"}) {
                Path p = home.resolve(sub);
                if (!Files.isDirectory(p, new LinkOption[0])) continue;
                return p;
            }
            return home;
        }
        catch (Exception e) {
            return null;
        }
    }
}

