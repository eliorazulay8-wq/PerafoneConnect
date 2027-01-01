/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.core.BlockPos
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.InputEvent$MouseButton$Pre
 *  net.minecraftforge.client.event.InputEvent$MouseScrollingEvent
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package dev.cinebloco.client;

import dev.cinebloco.block.Controles;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.ScreenButtons;
import dev.cinebloco.net.C2SBotao;
import dev.cinebloco.net.CBNetwork;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT})
public final class BotoesDeGirar {
    private static final long ESPERA_MS = 380L;
    private static final long REPETE_MS = 190L;
    private static final long ENTRE_CANAIS_MS = 140L;
    private static boolean engolirSoltar;
    @Nullable
    private static Mira segurando;
    private static long proximo;
    private static long ultimoCanal;
    private static double resto;

    private BotoesDeGirar() {
    }

    @Nullable
    public static Mira mira(Minecraft mc) {
        ScreenBlockEntity alvo;
        BlockHitResult bhr;
        if (mc.f_91074_ == null || mc.f_91073_ == null || mc.f_91080_ != null) {
            return null;
        }
        if (!mc.f_91074_.m_21120_(InteractionHand.MAIN_HAND).m_41619_()) {
            return null;
        }
        HitResult hitResult = mc.f_91077_;
        if (!(hitResult instanceof BlockHitResult) || (bhr = (BlockHitResult)hitResult).m_6662_() != HitResult.Type.BLOCK) {
            return null;
        }
        BlockEntity blockEntity = mc.f_91073_.m_7702_(bhr.m_82425_());
        if (!(blockEntity instanceof ScreenBlockEntity)) {
            return null;
        }
        ScreenBlockEntity be = (ScreenBlockEntity)blockEntity;
        ScreenBlockEntity screenBlockEntity = alvo = be.controller() != null ? be.controller() : be;
        if (!Controles.temControles(alvo.type())) {
            return null;
        }
        Controles.Part peca = Controles.hit(alvo.type(), alvo.facing(), bhr.m_82425_(), bhr.m_82450_());
        return peca == null ? null : new Mira(alvo, bhr.m_82425_(), peca);
    }

    private static void girar(Mira m, int giro) {
        CBNetwork.sendToServer(new C2SBotao(m.pos(), m.peca().ordinal(), giro));
    }

    @SubscribeEvent
    public static void onMouse(InputEvent.MouseButton.Pre e) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91080_ != null || !mc.f_91066_.f_92096_.m_90830_(e.getButton())) {
            return;
        }
        if (e.getAction() == 1) {
            if (ScreenButtons.visible()) {
                return;
            }
            Mira m = BotoesDeGirar.mira(mc);
            if (m == null || !m.peca().gira()) {
                return;
            }
            BotoesDeGirar.girar(m, -10);
            mc.f_91074_.m_6674_(InteractionHand.MAIN_HAND);
            segurando = m;
            proximo = System.currentTimeMillis() + 380L;
            engolirSoltar = true;
            e.setCanceled(true);
        } else if (e.getAction() == 0 && engolirSoltar) {
            engolirSoltar = false;
            segurando = null;
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || segurando == null) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        Mira m = BotoesDeGirar.mira(mc);
        if (m == null || m.peca() != segurando.peca() || !m.pos().equals((Object)segurando.pos())) {
            segurando = null;
            return;
        }
        long agora = System.currentTimeMillis();
        if (agora >= proximo) {
            BotoesDeGirar.girar(m, -10);
            proximo = agora + 190L;
        }
    }

    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent e) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91080_ != null || ScreenButtons.visible()) {
            return;
        }
        Mira m = BotoesDeGirar.mira(mc);
        if (m == null || !m.peca().gira()) {
            return;
        }
        e.setCanceled(true);
        int passos = (int)(resto += e.getScrollDelta());
        if (passos == 0) {
            return;
        }
        resto -= (double)passos;
        if (m.peca() == Controles.Part.VOLUME) {
            BotoesDeGirar.girar(m, Math.max(-10, Math.min(10, passos * 5)));
        } else {
            long agora = System.currentTimeMillis();
            if (agora - ultimoCanal < 140L) {
                return;
            }
            ultimoCanal = agora;
            BotoesDeGirar.girar(m, passos > 0 ? 1 : -1);
        }
    }

    public record Mira(ScreenBlockEntity aparelho, BlockPos pos, Controles.Part peca) {
    }
}

