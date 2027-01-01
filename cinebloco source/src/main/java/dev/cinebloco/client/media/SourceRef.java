/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 */
package dev.cinebloco.client.media;

import dev.cinebloco.screen.MediaProgram;
import javax.annotation.Nullable;

record SourceRef(String key, String base, MediaProgram program, Reporter reporter, @Nullable String filter) {

    static interface Reporter {
        public void report(int var1, long var2, boolean var4);
    }
}

