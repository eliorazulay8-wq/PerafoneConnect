/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  org.lwjgl.glfw.GLFW
 */
package dev.cinebloco.client.gui;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class Cursors {
    private static final int RESIZE_NWSE = 221191;
    private static final int RESIZE_NESW = 221192;
    private static final int RESIZE_ALL = 221193;
    private static final Map<Shape, Long> CACHE = new EnumMap<Shape, Long>(Shape.class);
    private static Shape current = Shape.ARROW;
    private static int glfw34 = -1;

    private Cursors() {
    }

    public static void set(Shape s) {
        if (s == current) {
            return;
        }
        long handle = s == Shape.ARROW ? 0L : CACHE.computeIfAbsent(s, Cursors::create);
        GLFW.glfwSetCursor((long)Minecraft.m_91087_().m_91268_().m_85439_(), (long)handle);
        current = s;
    }

    public static void reset() {
        Cursors.set(Shape.ARROW);
    }

    private static boolean glfw34() {
        if (glfw34 < 0) {
            int[] major = new int[1];
            int[] minor = new int[1];
            int[] rev = new int[1];
            GLFW.glfwGetVersion((int[])major, (int[])minor, (int[])rev);
            glfw34 = major[0] > 3 || major[0] == 3 && minor[0] >= 4 ? 1 : 0;
        }
        return glfw34 == 1;
    }

    private static long create(Shape s) {
        int shape = switch (s) {
            case Shape.HAND -> 221188;
            case Shape.H_RESIZE -> 221189;
            case Shape.V_RESIZE -> 221190;
            case Shape.MOVE -> {
                if (Cursors.glfw34()) {
                    yield 221193;
                }
                yield 221188;
            }
            case Shape.NWSE -> {
                if (Cursors.glfw34()) {
                    yield 221191;
                }
                yield 221187;
            }
            case Shape.NESW -> {
                if (Cursors.glfw34()) {
                    yield 221192;
                }
                yield 221187;
            }
            default -> 0;
        };
        return shape == 0 ? 0L : GLFW.glfwCreateStandardCursor((int)shape);
    }

    public static enum Shape {
        ARROW,
        HAND,
        MOVE,
        H_RESIZE,
        V_RESIZE,
        NWSE,
        NESW;

    }
}

