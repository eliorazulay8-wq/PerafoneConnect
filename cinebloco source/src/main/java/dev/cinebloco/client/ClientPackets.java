/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.level.block.entity.BlockEntity
 */
package dev.cinebloco.client;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.gui.player.AjustesProprios;
import dev.cinebloco.client.gui.player.PendriveScreen;
import dev.cinebloco.client.gui.player.PlayerScreen;
import dev.cinebloco.client.gui.player.RadialScreen;
import dev.cinebloco.client.gui.player.SettingsScreen;
import dev.cinebloco.client.gui.player.TapeScreen;
import dev.cinebloco.client.gui.player.UsbScreen;
import dev.cinebloco.client.mao.Pod3D;
import dev.cinebloco.client.peraos.PeraScreen;
import dev.cinebloco.client.perapod.PodScreen;
import dev.cinebloco.net.S2CFeedback;
import dev.cinebloco.net.S2COpenEditor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class ClientPackets {
    private ClientPackets() {
    }

    public static void openEditor(S2COpenEditor m) {
        BlockEntity blockEntity;
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ != null && (blockEntity = mc.f_91073_.m_7702_(m.pos())) instanceof ScreenBlockEntity) {
            ScreenBlockEntity be = (ScreenBlockEntity)blockEntity;
            mc.m_91152_(UsbScreen.para(be, m.permissions(), m.viaRemote()));
        }
    }

    public static void openTapeRecorder(InteractionHand hand) {
        Minecraft.m_91087_().m_91152_((Screen)new TapeScreen(hand));
    }

    public static void openPhone(InteractionHand hand) {
        Minecraft.m_91087_().m_91152_((Screen)new PeraScreen(hand));
    }

    public static void openPendrive(InteractionHand hand) {
        Minecraft.m_91087_().m_91152_((Screen)new PendriveScreen(hand));
    }

    public static void useMp3(InteractionHand hand) {
        if (Pod3D.temAnimacao(hand)) {
            Minecraft.m_91087_().m_91152_((Screen)new PodScreen(hand));
        } else {
            ClientPackets.openMp3Player();
        }
    }

    public static void openMp3Player() {
        Minecraft mc = Minecraft.m_91087_();
        PlayerScreen s = PlayerScreen.mp3();
        if (s != null) {
            mc.m_91152_((Screen)s);
        } else if (mc.f_91074_ != null) {
            mc.f_91074_.m_5661_((Component)Component.m_237115_((String)"cinebloco.mp3.starting"), true);
        }
    }

    public static void feedback(S2CFeedback m) {
        Minecraft mc = Minecraft.m_91087_();
        MutableComponent msg = m.arg().isEmpty() ? Component.m_237115_((String)m.key()) : Component.m_237110_((String)m.key(), (Object[])new Object[]{m.arg()});
        Screen screen = mc.f_91080_;
        if (screen instanceof SettingsScreen) {
            SettingsScreen settings = (SettingsScreen)screen;
            settings.showFeedback(m.ok(), (Component)msg);
        } else {
            screen = mc.f_91080_;
            if (screen instanceof AjustesProprios) {
                AjustesProprios retro = (AjustesProprios)screen;
                retro.showFeedback(m.ok(), (Component)msg);
            } else {
                screen = mc.f_91080_;
                if (screen instanceof PlayerScreen) {
                    PlayerScreen player = (PlayerScreen)screen;
                    player.showFeedback(m.ok(), (Component)msg);
                } else {
                    screen = mc.f_91080_;
                    if (screen instanceof RadialScreen) {
                        RadialScreen wheel = (RadialScreen)screen;
                        wheel.showFeedback(m.ok(), (Component)msg);
                    } else if (mc.f_91074_ != null) {
                        mc.f_91074_.m_5661_((Component)msg.m_6881_().m_130940_(m.ok() ? ChatFormatting.GREEN : ChatFormatting.RED), true);
                    }
                }
            }
        }
    }
}

