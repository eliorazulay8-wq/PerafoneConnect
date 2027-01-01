/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.render;

import dev.cinebloco.config.CBConfig;
import java.lang.reflect.Method;

public final class ShaderCompat {
    private static boolean initialized;
    private static Object api;
    private static Method inUse;
    private static Method shadowPass;

    private ShaderCompat() {
    }

    private static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        try {
            Class<?> c = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            api = c.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            inUse = c.getMethod("isShaderPackInUse", new Class[0]);
            shadowPass = c.getMethod("isRenderingShadowPass", new Class[0]);
        }
        catch (Throwable ignored) {
            api = null;
        }
    }

    public static boolean shaderPackInUse() {
        ShaderCompat.init();
        try {
            return api != null && (Boolean)inUse.invoke(api, new Object[0]) != false;
        }
        catch (Throwable t) {
            return false;
        }
    }

    public static boolean renderingShadowPass() {
        ShaderCompat.init();
        try {
            return api != null && (Boolean)shadowPass.invoke(api, new Object[0]) != false;
        }
        catch (Throwable t) {
            return false;
        }
    }

    public static boolean emissive() {
        return switch (CBConfig.safe(CBConfig.RENDER_MODE, CBConfig.RenderMode.AUTO)) {
            default -> throw new IncompatibleClassChangeError();
            case CBConfig.RenderMode.EMISSIVO -> true;
            case CBConfig.RenderMode.NORMAL -> false;
            case CBConfig.RenderMode.AUTO -> ShaderCompat.shaderPackInUse();
        };
    }
}

