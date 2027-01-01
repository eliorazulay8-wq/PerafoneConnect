/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class FileUtil {
    private FileUtil() {
    }

    public static void writeWithRetry(Path out, byte[] data) throws IOException {
        int attempt = 0;
        while (true) {
            try {
                Files.write(out, data, new OpenOption[0]);
                return;
            }
            catch (IOException e) {
                if (attempt >= 30) {
                    throw e;
                }
                try {
                    Thread.sleep(100L);
                }
                catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
                ++attempt;
                continue;
            }
            break;
        }
    }

    public static long sizeOrMinus(Path p) {
        try {
            return Files.isRegularFile(p, new LinkOption[0]) ? Files.size(p) : -1L;
        }
        catch (IOException e) {
            return -1L;
        }
    }

    public static String manifestLine(Path root, Path file, long size) {
        return size + " " + root.relativize(file).toString().replace('\\', '/');
    }

    public static List<String> readManifest(Path okFile) {
        try {
            return Files.readAllLines(okFile, StandardCharsets.UTF_8);
        }
        catch (IOException e) {
            return List.of();
        }
    }

    public static List<String> missing(Path root, List<String> manifest) {
        ArrayList<String> out = new ArrayList<String>();
        Path base = root.toAbsolutePath().normalize();
        for (String line : manifest) {
            long size;
            int sp = line.indexOf(32);
            if (sp <= 0) continue;
            try {
                size = Long.parseLong(line.substring(0, sp));
            }
            catch (NumberFormatException e) {
                continue;
            }
            String rel = line.substring(sp + 1);
            Path p = base.resolve(rel).normalize();
            if (!p.startsWith(base) || FileUtil.sizeOrMinus(p) == size) continue;
            out.add(rel);
        }
        return out;
    }

    public static void sleepQuietly(long ms) {
        try {
            Thread.sleep(ms);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

