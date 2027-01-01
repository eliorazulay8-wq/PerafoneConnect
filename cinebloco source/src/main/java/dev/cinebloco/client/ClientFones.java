/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 */
package dev.cinebloco.client;

import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;

public final class ClientFones {
    private static final Map<Integer, Fone> FONES = new HashMap<Integer, Fone>();

    private ClientFones() {
    }

    public static void set(int entityId, boolean usando, boolean preto, int estilo) {
        if (usando) {
            FONES.put(entityId, new Fone(preto, estilo));
        } else {
            FONES.remove(entityId);
        }
    }

    @Nullable
    public static Fone de(int entityId) {
        return FONES.get(entityId);
    }

    public static void limpar() {
        FONES.clear();
    }

    public record Fone(boolean preto, int estilo) {
    }
}

