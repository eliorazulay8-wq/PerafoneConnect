/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.core.BlockPos
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package dev.cinebloco.client.render.quebra;

import dev.cinebloco.CineBloco;
import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.render.quebra.Cena;
import dev.cinebloco.client.render.quebra.QuebraCaixa;
import dev.cinebloco.client.render.quebra.QuebraMonitor;
import dev.cinebloco.client.render.quebra.QuebraProjetor;
import dev.cinebloco.client.render.quebra.QuebraQuadro;
import dev.cinebloco.client.render.quebra.QuebraRadio;
import dev.cinebloco.client.render.quebra.QuebraSuporte;
import dev.cinebloco.client.render.quebra.QuebraTelao;
import dev.cinebloco.client.render.quebra.QuebraTubo;
import dev.cinebloco.client.render.quebra.QuebraTv;
import dev.cinebloco.client.render.quebra.Solido;
import dev.cinebloco.screen.ScreenType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class Roteiros {
    private static final Map<ScreenType, Roteiro> POR_TIPO = new EnumMap<ScreenType, Roteiro>(ScreenType.class);

    private Roteiros() {
    }

    static void miuda(Cena c, Solido s) {
        c.solta(s).para(c.frente, 0.04f, 0.11f).sobe(0.05f, 0.13f).espalha(0.04f).gira(0.6f).quica(2, 0.4f).vida(14, 22);
    }

    public static void quebrar(ClientLevel level, BlockPos pos, BlockState state) {
        Block block = state.m_60734_();
        if (!(block instanceof ScreenBlock)) {
            return;
        }
        ScreenBlock bloco = (ScreenBlock)block;
        Roteiro r = POR_TIPO.get((Object)bloco.type);
        if (r == null) {
            return;
        }
        try {
            Cena c = new Cena(level, pos, state);
            c.fotografar();
            r.quebrar(c);
            c.acabou();
        }
        catch (RuntimeException e) {
            CineBloco.LOG.warn("CineBloco: a quebra de {} falhou: {}", (Object)bloco.type, (Object)e.toString());
        }
    }

    public static void bater(ClientLevel level, BlockHitResult alvo, BlockPos meio, BlockState estadoDoMeio) {
        Block block = estadoDoMeio.m_60734_();
        if (!(block instanceof ScreenBlock)) {
            return;
        }
        ScreenBlock bloco = (ScreenBlock)block;
        Roteiro r = POR_TIPO.get((Object)bloco.type);
        if (r == null) {
            return;
        }
        try {
            Cena c = new Cena(level, meio, estadoDoMeio);
            if (c.r.m_188501_() > c.menos) {
                return;
            }
            Vector3f n = new Vector3f((float)alvo.m_82434_().m_122429_(), (float)alvo.m_82434_().m_122430_(), (float)alvo.m_82434_().m_122431_());
            Vec3 p = alvo.m_82450_();
            c.lasca(p, n, r.pecas(c));
            if (c.ligado && bloco.type != ScreenType.SUPORTE && c.r.m_188501_() < 0.3f) {
                c.faiscas(p.m_82520_((double)n.x * 0.04, (double)n.y * 0.04, (double)n.z * 0.04), 2, 0.1f);
            }
        }
        catch (RuntimeException e) {
            CineBloco.LOG.warn("CineBloco: a lasca de {} falhou: {}", (Object)bloco.type, (Object)e.toString());
        }
    }

    public static void estalo(ClientLevel level, ScreenBlockEntity be, Vec3 ponto) {
        BlockState state = be.m_58900_();
        Block block = state.m_60734_();
        if (!(block instanceof ScreenBlock)) {
            return;
        }
        ScreenBlock bloco = (ScreenBlock)block;
        Roteiro r = POR_TIPO.get((Object)bloco.type);
        if (r == null) {
            return;
        }
        try {
            Cena c = new Cena(level, be.m_58899_(), state);
            c.lasca(ponto, new Vector3f((Vector3fc)c.frente), r.pecas(c));
            if (c.ligado && bloco.type != ScreenType.SUPORTE) {
                c.faiscas(ponto.m_82520_((double)c.frente.x * 0.05, (double)c.frente.y * 0.05, (double)c.frente.z * 0.05), 2, 0.1f);
            }
        }
        catch (RuntimeException e) {
            CineBloco.LOG.warn("CineBloco: o estalo de {} falhou: {}", (Object)bloco.type, (Object)e.toString());
        }
    }

    static {
        POR_TIPO.put(ScreenType.TV, new QuebraTv());
        POR_TIPO.put(ScreenType.TELAO, new QuebraTelao());
        POR_TIPO.put(ScreenType.QUADRO, new QuebraQuadro());
        POR_TIPO.put(ScreenType.MONITOR, new QuebraMonitor());
        POR_TIPO.put(ScreenType.MONITOR_PRETO, new QuebraMonitor());
        POR_TIPO.put(ScreenType.PROJETOR, new QuebraProjetor());
        POR_TIPO.put(ScreenType.TV_CRT, new QuebraTubo());
        POR_TIPO.put(ScreenType.RADIO, new QuebraRadio());
        POR_TIPO.put(ScreenType.CAIXA_SOM, new QuebraCaixa());
        POR_TIPO.put(ScreenType.SUPORTE, new QuebraSuporte());
    }

    static interface Roteiro {
        public void quebrar(Cena var1);

        default public List<Solido> pecas(Cena c) {
            return c.modelo.pecas();
        }
    }
}

