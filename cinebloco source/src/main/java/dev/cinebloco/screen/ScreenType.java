/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Direction
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.phys.shapes.Shapes
 *  net.minecraft.world.phys.shapes.VoxelShape
 */
package dev.cinebloco.screen;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public enum ScreenType {
    QUADRO("quadro", Line.MODERN, Mount.ALL, Kind.RESIZABLE, ScreenType.box(0.0f, 0.0f, 15.0f, 16.0f, 16.0f, 16.0f), null, 1.0f, 1.0f),
    TV("tv", Line.MODERN, Mount.HORIZONTAL, Kind.FIXED, ScreenType.box(0.0f, 0.0f, 6.75f, 16.0f, 9.85f, 9.5f), new Rect(0.25f, 1.0f, 15.75f, 9.71875f, 7.5f), 0.0f, 0.0f),
    MONITOR("monitor", Line.MODERN, Mount.HORIZONTAL, Kind.FIXED, ScreenType.box(0.75f, 0.0f, 1.0f, 15.25f, 12.875f, 10.75f), new Rect(1.0f, 4.75f, 15.0f, 12.625f, 6.5f), 0.0f, 0.0f),
    MONITOR_PRETO("monitor_preto", Line.MODERN, Mount.HORIZONTAL, Kind.FIXED, ScreenType.box(0.75f, 0.0f, 1.0f, 15.25f, 12.875f, 10.75f), new Rect(1.0f, 4.75f, 15.0f, 12.625f, 6.5f), 0.0f, 0.0f),
    TELAO("telao", Line.MODERN, Mount.HORIZONTAL, Kind.FIXED, ScreenType.box(0.0f, 0.5f, 15.0f, 16.0f, 16.0f, 16.0f), new Rect(-15.75f, 1.0f, 31.75f, 27.71875f, 15.0f), 0.0f, 0.0f),
    PROJETOR("projetor", Line.MODERN, Mount.ALL, Kind.PROJECTOR, ScreenType.box(3.5f, 0.0f, 2.5f, 12.5f, 5.6f, 13.5f), null, 4.0f, 2.25f),
    TV_CRT("tv_crt", Line.RETRO, Mount.HORIZONTAL, Kind.FIXED, ScreenType.box(0.75f, 0.0f, 2.5f, 15.25f, 15.75f, 15.0f), new Rect(5.25f, 5.96875f, 13.0f, 11.78125f, 3.85f), 0.0f, 0.0f),
    RADIO("radio", Line.RETRO, Mount.HORIZONTAL, Kind.AUDIO, ScreenType.box(1.0f, 0.0f, 4.75f, 15.0f, 9.05f, 11.0f), null, 0.0f, 0.0f),
    CAIXA_SOM("caixa_som", Line.MODERN, Mount.ALL, Kind.AUDIO, ScreenType.box(3.5f, 0.0f, 10.2f, 12.5f, 14.0f, 16.0f), null, 0.0f, 0.0f),
    SUPORTE("suporte", Line.MODERN, Mount.HORIZONTAL, Kind.FIXED, ScreenType.box(1.5f, 0.0f, 3.5f, 14.5f, 9.75f, 10.0f), new Rect(1.625f, 0.875f, 14.375f, 10.125f, 4.98f), 0.0f, 0.0f, 22.5f, 0.75f, 5.25f);

    public final String id;
    public final Line line;
    public final Mount mount;
    public final Kind kind;
    public final Rect fixedRect;
    public final float defaultWidth;
    public final float defaultHeight;
    public final float tilt;
    public final float tiltY;
    public final float tiltZ;
    private final Map<Direction, VoxelShape> shapes = new EnumMap<Direction, VoxelShape>(Direction.class);
    private static final float[] CAIXA_DEITADA;
    private static final Map<Direction, VoxelShape> CAIXA_DEITADA_SHAPES;
    private static final float[] PROJETOR_PENDURADO;
    private static final Map<Direction, VoxelShape> PROJETOR_PENDURADO_SHAPES;

    private ScreenType(String id, Line line, Mount mount, Kind kind, float[] northBox, Rect fixedRect, float defaultWidth, float defaultHeight) {
        this(id, line, mount, kind, northBox, fixedRect, defaultWidth, defaultHeight, 0.0f, 0.0f, 0.0f);
    }

    private ScreenType(String id, Line line, Mount mount, Kind kind, float[] northBox, Rect fixedRect, float defaultWidth, float defaultHeight, float tilt, float tiltY, float tiltZ) {
        this.tilt = tilt;
        this.tiltY = tiltY;
        this.tiltZ = tiltZ;
        this.id = id;
        this.line = line;
        this.mount = mount;
        this.kind = kind;
        this.fixedRect = fixedRect;
        this.defaultWidth = defaultWidth;
        this.defaultHeight = defaultHeight;
        for (Direction d : Direction.values()) {
            this.shapes.put(d, ScreenType.rotateBox(northBox, d));
        }
    }

    public boolean resizable() {
        return this.kind == Kind.RESIZABLE || this.kind == Kind.PROJECTOR;
    }

    public boolean projects() {
        return this.kind == Kind.PROJECTOR;
    }

    public boolean audioOnly() {
        return this.kind == Kind.AUDIO;
    }

    public boolean hasScreen() {
        return this.kind != Kind.AUDIO;
    }

    public boolean joinsByTouch() {
        return this == QUADRO;
    }

    public boolean wallable() {
        return this == QUADRO || this == TV || this == TV_CRT || this.isMonitor();
    }

    public boolean isTv() {
        return this == TV || this == TELAO || this == TV_CRT || this.isMonitor();
    }

    public boolean peraScreen() {
        return this == TV || this == TELAO || this.isMonitor();
    }

    public boolean isMonitor() {
        return this == MONITOR || this == MONITOR_PRETO;
    }

    public boolean acceptsTape(boolean vhs) {
        return vhs ? this == TV_CRT : this == RADIO;
    }

    public boolean acceptsPendrive() {
        return this.line == Line.MODERN && this != SUPORTE;
    }

    public VoxelShape shape(Direction facing) {
        return this.shapes.get(facing);
    }

    public VoxelShape shapePendurado(Direction facing) {
        return PROJETOR_PENDURADO_SHAPES.get(facing);
    }

    public VoxelShape shape(Direction facing, boolean deitada) {
        return deitada && this == CAIXA_SOM ? CAIXA_DEITADA_SHAPES.get(facing) : this.shapes.get(facing);
    }

    private static float[] box(float x0, float y0, float z0, float x1, float y1, float z1) {
        return new float[]{x0, y0, z0, x1, y1, z1};
    }

    static VoxelShape rotateBox(float[] b, Direction facing) {
        float[] fArray;
        float x0 = b[0];
        float y0 = b[1];
        float z0 = b[2];
        float x1 = b[3];
        float y1 = b[4];
        float z1 = b[5];
        switch (facing) {
            default: {
                throw new IncompatibleClassChangeError();
            }
            case NORTH: {
                float[] fArray2 = new float[6];
                fArray2[0] = x0;
                fArray2[1] = y0;
                fArray2[2] = z0;
                fArray2[3] = x1;
                fArray2[4] = y1;
                fArray = fArray2;
                fArray2[5] = z1;
                break;
            }
            case SOUTH: {
                float[] fArray3 = new float[6];
                fArray3[0] = 16.0f - x1;
                fArray3[1] = y0;
                fArray3[2] = 16.0f - z1;
                fArray3[3] = 16.0f - x0;
                fArray3[4] = y1;
                fArray = fArray3;
                fArray3[5] = 16.0f - z0;
                break;
            }
            case WEST: {
                float[] fArray4 = new float[6];
                fArray4[0] = z0;
                fArray4[1] = y0;
                fArray4[2] = 16.0f - x1;
                fArray4[3] = z1;
                fArray4[4] = y1;
                fArray = fArray4;
                fArray4[5] = 16.0f - x0;
                break;
            }
            case EAST: {
                float[] fArray5 = new float[6];
                fArray5[0] = 16.0f - z1;
                fArray5[1] = y0;
                fArray5[2] = x0;
                fArray5[3] = 16.0f - z0;
                fArray5[4] = y1;
                fArray = fArray5;
                fArray5[5] = x1;
                break;
            }
            case UP: {
                float[] fArray6 = new float[6];
                fArray6[0] = x0;
                fArray6[1] = 16.0f - z1;
                fArray6[2] = y0;
                fArray6[3] = x1;
                fArray6[4] = 16.0f - z0;
                fArray = fArray6;
                fArray6[5] = y1;
                break;
            }
            case DOWN: {
                float[] fArray7 = new float[6];
                fArray7[0] = x0;
                fArray7[1] = z0;
                fArray7[2] = 16.0f - y1;
                fArray7[3] = x1;
                fArray7[4] = z1;
                fArray = fArray7;
                fArray7[5] = 16.0f - y0;
            }
        }
        float[] r = fArray;
        return Shapes.m_83124_((VoxelShape)Block.m_49796_((double)Math.min(r[0], r[3]), (double)Math.min(r[1], r[4]), (double)Math.min(r[2], r[5]), (double)Math.max(r[0], r[3]), (double)Math.max(r[1], r[4]), (double)Math.max(r[2], r[5])), (VoxelShape[])new VoxelShape[0]);
    }

    static {
        CAIXA_DEITADA = new float[]{1.0f, 0.0f, 10.2f, 15.0f, 9.0f, 16.0f};
        CAIXA_DEITADA_SHAPES = new EnumMap<Direction, VoxelShape>(Direction.class);
        PROJETOR_PENDURADO = new float[]{3.5f, 10.4f, 2.5f, 12.5f, 16.0f, 13.5f};
        PROJETOR_PENDURADO_SHAPES = new EnumMap<Direction, VoxelShape>(Direction.class);
        for (Direction d : Direction.values()) {
            CAIXA_DEITADA_SHAPES.put(d, ScreenType.rotateBox(CAIXA_DEITADA, d));
            PROJETOR_PENDURADO_SHAPES.put(d, ScreenType.rotateBox(PROJETOR_PENDURADO, d));
        }
    }

    public static enum Line {
        MODERN,
        RETRO;

    }

    public static enum Mount {
        ALL,
        HORIZONTAL;

    }

    public static enum Kind {
        RESIZABLE,
        FIXED,
        PROJECTOR,
        AUDIO;

    }

    public record Rect(float x0, float y0, float x1, float y1, float z) {
        public float width() {
            return this.x1 - this.x0;
        }

        public float height() {
            return this.y1 - this.y0;
        }
    }
}

