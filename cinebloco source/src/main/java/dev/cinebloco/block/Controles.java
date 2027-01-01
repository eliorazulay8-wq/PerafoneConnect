/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.block;

import dev.cinebloco.CBSons;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.block.TapeActions;
import dev.cinebloco.item.TapeItem;
import dev.cinebloco.net.C2SControl;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.screen.ScreenType;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class Controles {
    public static final int CLIQUE = 10;
    public static final int RODINHA = 5;
    private static final float Y1 = 8.75f;
    private static final float PZ = 5.25f;
    private static final float TECLA_X0 = 1.75f;
    private static final float TECLA_X1 = 6.25f;
    private static final float TECLA_Z0 = 6.0f;
    private static final float TECLA_Z1 = 7.25f;
    private static final float[][] KNOBS = new float[][]{{5.25f, 4.4f}, {2.75f, 4.4f}};
    private static final float[] TUBO_DIAL = new float[]{3.25f, 11.75f, 1.05f};
    private static final float[] TUBO_VOLUME = new float[]{3.25f, 9.25f, 0.8f};
    private static final float[][] TUBO_TECLAS = new float[][]{{6.15f, 6.75f}, {5.4f, 6.0f}, {4.65f, 5.25f}, {3.9f, 4.5f}, {3.15f, 3.75f}};
    private static final Part[] TUBO_TECLA_PART = new Part[]{Part.EJETAR, Part.VOLTAR, Part.TOCAR, Part.AVANCAR, Part.PARAR};
    private static final float[] TUBO_FENDA = new float[]{7.75f, 13.25f, 0.55f, 1.35f};

    private Controles() {
    }

    public static boolean temControles(ScreenType t) {
        return t == ScreenType.RADIO || t == ScreenType.TV_CRT;
    }

    @Nullable
    public static Part hit(ScreenType type, Direction facing, BlockPos pos, Vec3 loc) {
        double mx;
        double wx = (loc.f_82479_ - (double)pos.m_123341_()) * 16.0;
        double wy = (loc.f_82480_ - (double)pos.m_123342_()) * 16.0;
        double wz = (loc.f_82481_ - (double)pos.m_123343_()) * 16.0;
        double mz = switch (facing) {
            case Direction.SOUTH -> {
                mx = 16.0 - wx;
                yield 16.0 - wz;
            }
            case Direction.EAST -> {
                mx = wz;
                yield 16.0 - wx;
            }
            case Direction.WEST -> {
                mx = 16.0 - wz;
                yield wx;
            }
            default -> {
                mx = wx;
                yield wz;
            }
        };
        return type == ScreenType.TV_CRT ? Controles.tubo(mx, wy, mz) : Controles.radio(mx, wy, mz);
    }

    @Nullable
    private static Part radio(double mx, double my, double mz) {
        if (my > 8.55 && mx >= 1.75 && mx <= 6.25 && mz >= 5.75 && mz <= 7.5) {
            int i = Mth.m_14045_((int)((int)Math.floor((6.25 - mx) / 0.9)), (int)0, (int)4);
            return Part.values()[i];
        }
        if (mz < 5.35) {
            if (Math.hypot(mx - (double)KNOBS[0][0], my - (double)KNOBS[0][1]) < 0.8) {
                return Part.VOLUME;
            }
            if (Math.hypot(mx - (double)KNOBS[1][0], my - (double)KNOBS[1][1]) < 0.8) {
                return Part.SINTONIA;
            }
        }
        return null;
    }

    @Nullable
    private static Part tubo(double mx, double my, double mz) {
        if (mz > 3.4) {
            return null;
        }
        if (Math.hypot(mx - (double)TUBO_DIAL[0], my - (double)TUBO_DIAL[1]) < (double)TUBO_DIAL[2]) {
            return Part.SINTONIA;
        }
        if (Math.hypot(mx - (double)TUBO_VOLUME[0], my - (double)TUBO_VOLUME[1]) < (double)TUBO_VOLUME[2]) {
            return Part.VOLUME;
        }
        if (my >= 0.45 && my <= 1.05) {
            for (int i = 0; i < TUBO_TECLAS.length; ++i) {
                if (!(mx >= (double)TUBO_TECLAS[i][0] - 0.05) || !(mx <= (double)TUBO_TECLAS[i][1] + 0.05)) continue;
                return TUBO_TECLA_PART[i];
            }
        }
        if (mx >= (double)TUBO_FENDA[0] && mx <= (double)TUBO_FENDA[1] && my >= (double)TUBO_FENDA[2] && my <= (double)TUBO_FENDA[3]) {
            return Part.EJETAR;
        }
        return null;
    }

    public static boolean press(ServerPlayer p, ScreenBlockEntity be, @Nullable Part part, int giro) {
        if (part == null) {
            return false;
        }
        boolean fita = be.tape().m_41720_() instanceof TapeItem;
        switch (part) {
            case VOLTAR: {
                C2SControl.apply(p, be, ControlAction.PREV, 0L);
                break;
            }
            case TOCAR: {
                C2SControl.apply(p, be, ControlAction.TOGGLE, 0L);
                break;
            }
            case AVANCAR: {
                C2SControl.apply(p, be, ControlAction.NEXT, 0L);
                break;
            }
            case PARAR: {
                C2SControl.apply(p, be, ControlAction.STOP, 0L);
                break;
            }
            case EJETAR: {
                TapeActions.eject(p, be);
                break;
            }
            case VOLUME: {
                int v = Math.round(be.settings().volume * 100.0f) + giro;
                C2SControl.apply(p, be, ControlAction.VOLUME, Mth.m_14045_((int)v, (int)0, (int)100));
                break;
            }
            case SINTONIA: {
                C2SControl.apply(p, be, giro < 0 ? ControlAction.PREV : ControlAction.NEXT, 0L);
            }
        }
        be.pressKey(part.ordinal());
        if (part != Part.EJETAR || !fita || !be.tape().m_41619_()) {
            p.m_9236_().m_5594_(null, be.m_58899_(), Controles.som(be.type(), part), SoundSource.BLOCKS, 1.0f, 1.0f);
        }
        return true;
    }

    private static SoundEvent som(ScreenType type, Part part) {
        if (type == ScreenType.TV_CRT) {
            return switch (part) {
                case Part.SINTONIA -> (SoundEvent)CBSons.TV_DIAL.get();
                case Part.VOLUME -> (SoundEvent)CBSons.TV_VOLUME.get();
                default -> (SoundEvent)CBSons.VCR_TECLA.get();
            };
        }
        return switch (part) {
            default -> throw new IncompatibleClassChangeError();
            case Part.VOLTAR -> (SoundEvent)CBSons.RADIO_VOLTAR.get();
            case Part.TOCAR -> (SoundEvent)CBSons.RADIO_TOCAR.get();
            case Part.AVANCAR -> (SoundEvent)CBSons.RADIO_AVANCAR.get();
            case Part.PARAR -> (SoundEvent)CBSons.RADIO_PARAR.get();
            case Part.EJETAR -> (SoundEvent)CBSons.RADIO_EJETAR.get();
            case Part.VOLUME -> (SoundEvent)CBSons.RADIO_VOLUME.get();
            case Part.SINTONIA -> (SoundEvent)CBSons.RADIO_SINTONIA.get();
        };
    }

    public static enum Part {
        VOLTAR,
        TOCAR,
        AVANCAR,
        PARAR,
        EJETAR,
        VOLUME,
        SINTONIA;


        public boolean gira() {
            return this == VOLUME || this == SINTONIA;
        }
    }
}

