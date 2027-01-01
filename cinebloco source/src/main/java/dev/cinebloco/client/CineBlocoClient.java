/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.renderer.item.ItemProperties
 *  net.minecraft.core.GlobalPos
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ClientPlayerNetworkEvent$LoggingOut
 *  net.minecraftforge.client.event.CustomizeGuiOverlayEvent$DebugText
 *  net.minecraftforge.client.event.EntityRenderersEvent$RegisterRenderers
 *  net.minecraftforge.client.event.InputEvent$InteractionKeyMappingTriggered
 *  net.minecraftforge.client.event.MovementInputUpdateEvent
 *  net.minecraftforge.client.event.RegisterColorHandlersEvent$Block
 *  net.minecraftforge.client.event.RegisterColorHandlersEvent$Item
 *  net.minecraftforge.client.event.RegisterGuiOverlaysEvent
 *  net.minecraftforge.client.event.RenderLevelStageEvent
 *  net.minecraftforge.client.event.RenderLevelStageEvent$Stage
 *  net.minecraftforge.client.gui.overlay.VanillaGuiOverlay
 *  net.minecraftforge.event.GameShuttingDownEvent
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$RenderTickEvent
 *  net.minecraftforge.event.level.LevelEvent$Unload
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
 */
package dev.cinebloco.client;

import dev.cinebloco.CBRegistry;
import dev.cinebloco.CineBloco;
import dev.cinebloco.block.Pintura;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.AimTarget;
import dev.cinebloco.client.ClientChannels;
import dev.cinebloco.client.ClientClock;
import dev.cinebloco.client.ClientFones;
import dev.cinebloco.client.ClientMp3s;
import dev.cinebloco.client.ClientPolicy;
import dev.cinebloco.client.Mp3Keys;
import dev.cinebloco.client.ScreenButtons;
import dev.cinebloco.client.files.ClientFiles;
import dev.cinebloco.client.gui.AimHud;
import dev.cinebloco.client.gui.player.Mp3Hud;
import dev.cinebloco.client.gui.player.RadialScreen;
import dev.cinebloco.client.gui.player.SettingsScreen;
import dev.cinebloco.client.gui.player.ZoneEditorScreen;
import dev.cinebloco.client.mao.Celular3D;
import dev.cinebloco.client.mao.MaoEstado;
import dev.cinebloco.client.mao.MaoPrimeiraPessoa;
import dev.cinebloco.client.mao.MaoTerceiraPessoa;
import dev.cinebloco.client.mao.Pod3D;
import dev.cinebloco.client.mao.SonsDaMao;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.client.media.PhoneRuntime;
import dev.cinebloco.client.perapod.PodRoda;
import dev.cinebloco.client.render.OndasNoChao;
import dev.cinebloco.client.render.ScreenRenderer;
import dev.cinebloco.client.render.ShaderCompat;
import dev.cinebloco.client.render.UsbMenu;
import dev.cinebloco.client.render.WorldProjector;
import dev.cinebloco.client.render.ZoneRenderer;
import dev.cinebloco.client.vlc.VlcEngine;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.item.Mp3Item;
import dev.cinebloco.item.PendriveItem;
import dev.cinebloco.item.PhoneItem;
import dev.cinebloco.item.RemoteItem;
import dev.cinebloco.item.TapeItem;
import dev.cinebloco.net.C2SOpenPlayer;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.screen.ScreenType;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.GameShuttingDownEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class CineBlocoClient {
    private CineBlocoClient() {
    }

    @Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ForgeEvents {
        @SubscribeEvent
        public static void onRenderTick(TickEvent.RenderTickEvent e) {
            if (e.phase != TickEvent.Phase.START) {
                return;
            }
            ZoneEditorScreen.renderTick();
            SonsDaMao.quadro(Minecraft.m_91087_());
        }

        @SubscribeEvent
        public static void onRenderStage(RenderLevelStageEvent e) {
            if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                if (!ShaderCompat.renderingShadowPass()) {
                    ZoneRenderer.render(e);
                    OndasNoChao.render(e);
                }
                return;
            }
            if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) {
                return;
            }
            ScreenRenderer.setFrustum(e.getFrustum());
            if (!ShaderCompat.renderingShadowPass()) {
                WorldProjector.capture(e.getProjectionMatrix(), e.getPoseStack().m_85850_().m_252922_(), e.getCamera().m_90583_());
                ScreenButtons.frame(Minecraft.m_91087_(), e.getPartialTick());
            }
        }

        @SubscribeEvent
        public static void onMovementInput(MovementInputUpdateEvent e) {
            SettingsScreen.andar(e.getInput());
            Celular3D.andar(e.getInput());
            Pod3D.andar(e.getInput());
        }

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent e) {
            if (e.phase == TickEvent.Phase.END) {
                MediaManager.clientTick();
                AimHud.tick();
                Mp3Keys.tick(Minecraft.m_91087_());
                MaoEstado.tick(Minecraft.m_91087_());
                Mp3Hud.tick();
                ClientFiles.tick();
                UsbMenu.tick();
            }
        }

        @SubscribeEvent
        public static void onUse(InputEvent.InteractionKeyMappingTriggered e) {
            boolean sneaking;
            if (!e.isUseItem() || e.getHand() != InteractionHand.MAIN_HAND) {
                return;
            }
            Minecraft mc = Minecraft.m_91087_();
            if (mc.f_91074_ == null || mc.f_91073_ == null || mc.f_91080_ != null) {
                return;
            }
            ItemStack held = mc.f_91074_.m_21205_();
            boolean remote = held.m_41720_() instanceof RemoteItem;
            if (Mp3Item.is(held) && (mc.f_91074_.m_6144_() || mc.f_91066_.f_92090_.m_90857_()) && CBConfig.safe(CBConfig.WHEEL_SHIFT_CLICK, true).booleanValue()) {
                e.setCanceled(true);
                e.setSwingHand(false);
                if (ClientMp3s.mine() == null) {
                    mc.f_91074_.m_5661_((Component)Component.m_237115_((String)"cinebloco.mp3.starting"), true);
                } else if (RadialScreen.useHeld()) {
                    mc.m_91152_((Screen)new PodRoda(mc.f_91066_.f_92095_.getKey()));
                }
                return;
            }
            if (!held.m_41619_() && !remote) {
                return;
            }
            AimTarget.Hit hit = AimTarget.find(mc);
            boolean bl = sneaking = mc.f_91074_.m_6144_() || mc.f_91066_.f_92090_.m_90857_();
            if (sneaking && CBConfig.safe(CBConfig.WHEEL_SHIFT_CLICK, true).booleanValue()) {
                BlockEntity blockEntity;
                Optional<GlobalPos> t;
                ScreenBlockEntity target = hit != null ? hit.device() : null;
                boolean viaRemote = false;
                if (target == null && remote && (t = RemoteItem.boundTarget(held)).isPresent() && t.get().m_122640_().equals((Object)mc.f_91073_.m_46472_()) && mc.f_91073_.m_46749_(t.get().m_122646_()) && (blockEntity = mc.f_91073_.m_7702_(t.get().m_122646_())) instanceof ScreenBlockEntity) {
                    ScreenBlockEntity be = (ScreenBlockEntity)blockEntity;
                    target = be.controller() != null ? be.controller() : be;
                    viaRemote = true;
                }
                if (target != null) {
                    e.setCanceled(true);
                    e.setSwingHand(false);
                    if (RadialScreen.useHeld()) {
                        mc.m_91152_((Screen)new RadialScreen(target, viaRemote));
                    }
                }
                return;
            }
            if (!remote && hit != null && hit.onImageOnly()) {
                e.setCanceled(true);
                e.setSwingHand(true);
                CBNetwork.sendToServer(new C2SOpenPlayer(hit.device().m_58899_()));
            }
        }

        @SubscribeEvent
        public static void onLogout(ClientPlayerNetworkEvent.LoggingOut e) {
            ZoneEditorScreen.forceRelease();
            MaoEstado.limpar();
            PhoneRuntime.get().onLogout();
            MediaManager.releaseAll();
            ClientFones.limpar();
            ClientClock.reset();
            ClientPolicy.reset();
            ClientFiles.reset();
            UsbMenu.reset();
            ClientChannels.reset();
            ClientMp3s.reset();
            Mp3Hud.reset();
            ScreenRenderer.setFrustum(null);
            WorldProjector.reset();
        }

        @SubscribeEvent
        public static void onLevelUnload(LevelEvent.Unload e) {
            if (e.getLevel().m_5776_()) {
                MediaManager.releaseAll();
            }
        }

        @SubscribeEvent
        public static void onShutdown(GameShuttingDownEvent e) {
            MediaManager.releaseAll();
            VlcEngine.shutdown();
        }

        @SubscribeEvent
        public static void onDebugText(CustomizeGuiOverlayEvent.DebugText e) {
            if (!Minecraft.m_91087_().f_91066_.f_92063_ || !CBConfig.safe(CBConfig.SHOW_DEBUG, false).booleanValue()) {
                return;
            }
            Object vlc = switch (VlcEngine.state()) {
                case VlcEngine.State.READY -> "VLC " + VlcEngine.version() + " (" + VlcEngine.source() + ")";
                case VlcEngine.State.FAILED -> "VLC: falhou (" + VlcEngine.failure() + ")";
                case VlcEngine.State.STARTING -> "VLC: iniciando...";
                default -> "VLC: parado";
            };
            e.getRight().add("");
            e.getRight().add("CineBloco: " + MediaManager.loadedScreens() + " aparelhos, " + MediaManager.sessions() + " fontes, v\u00eddeos " + MediaManager.activeVideos() + "/" + CBConfig.safe(CBConfig.MAX_ACTIVE_VIDEOS, 6));
            e.getRight().add(vlc);
        }
    }

    @Mod.EventBusSubscriber(modid="cinebloco", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerBlockEntityRenderer((BlockEntityType)CBRegistry.SCREEN_BE.get(), ScreenRenderer::new);
        }

        @SubscribeEvent
        public static void registerOverlays(RegisterGuiOverlaysEvent e) {
            e.registerBelow(VanillaGuiOverlay.CROSSHAIR.id(), "botoes_tela", (gui, g, pt, w, h) -> ScreenButtons.render(g, pt, w, h));
            e.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), "mira", (gui, g, pt, w, h) -> AimHud.render(g, pt, w, h));
            e.registerAboveAll("mp3", (gui, g, pt, w, h) -> Mp3Hud.render(g, pt, w, h));
        }

        @SubscribeEvent
        public static void itemColors(RegisterColorHandlersEvent.Item e) {
            e.register((stack, tint) -> {
                int n;
                Item patt3125$temp;
                if (tint == 0 && (patt3125$temp = stack.m_41720_()) instanceof PendriveItem) {
                    PendriveItem p = (PendriveItem)patt3125$temp;
                    n = 0xFF000000 | p.m_41121_(stack);
                } else {
                    n = -1;
                }
                return n;
            }, new ItemLike[]{(ItemLike)CBRegistry.PENDRIVE.get()});
            e.register((stack, tint) -> {
                int n;
                Item patt3418$temp;
                if (tint == 0 && (patt3418$temp = stack.m_41720_()) instanceof PhoneItem) {
                    PhoneItem p = (PhoneItem)patt3418$temp;
                    n = 0xFF000000 | p.m_41121_(stack);
                } else {
                    n = -1;
                }
                return n;
            }, new ItemLike[]{(ItemLike)CBRegistry.PERAFONE.get(), (ItemLike)CBRegistry.TABLET.get()});
            e.register((stack, tint) -> tint < 0 || tint == 2 ? -1 : 0xFF000000 | Pintura.tinta(Pintura.doItem(stack), tint), (ItemLike[])Pintura.blocos());
        }

        @SubscribeEvent
        public static void blockColors(RegisterColorHandlersEvent.Block e) {
            e.register((state, level, pos, tint) -> {
                int n;
                BlockEntity blockEntity;
                if (tint < 0) {
                    return -1;
                }
                if (level != null && pos != null && (blockEntity = level.m_7702_(pos)) instanceof ScreenBlockEntity) {
                    ScreenBlockEntity be = (ScreenBlockEntity)blockEntity;
                    n = be.cor();
                } else {
                    n = -1;
                }
                int cor = n;
                return Pintura.tinta(cor, tint);
            }, Pintura.blocos());
        }

        @SubscribeEvent
        public static void clientSetup(FMLClientSetupEvent e) {
            ClientChannels.init();
            e.enqueueWork(() -> {
                for (Item item : new Item[]{(Item)CBRegistry.TAPE_VHS.get(), (Item)CBRegistry.TAPE_CASSETTE.get()}) {
                    ItemProperties.register((Item)item, (ResourceLocation)CineBloco.id("gravada"), (stack, level, entity, seed) -> TapeItem.isRecorded(stack) ? 1.0f : 0.0f);
                    ItemProperties.register((Item)item, (ResourceLocation)CineBloco.id("nomeada"), (stack, level, entity, seed) -> TapeItem.title(stack).isBlank() ? 0.0f : 1.0f);
                }
                ItemProperties.register((Item)((Item)CBRegistry.MP3.get()), (ResourceLocation)CineBloco.id("tocando"), (stack, level, entity, seed) -> ClientMp3s.playing(stack) ? 1.0f : 0.0f);
                ItemProperties.register((Item)((Item)CBRegistry.MP3.get()), (ResourceLocation)CineBloco.id("preto"), (stack, level, entity, seed) -> Mp3Item.preto(stack) ? 1.0f : 0.0f);
                for (Item item : new Item[]{(Item)CBRegistry.PERAFONE.get(), (Item)CBRegistry.TABLET.get()}) {
                    ItemProperties.register((Item)item, (ResourceLocation)CineBloco.id("tela"), (stack, level, entity, seed) -> PhoneItem.screenOn(stack, entity) ? 1.0f : 0.0f);
                }
                for (ScreenType screenType : new ScreenType[]{ScreenType.PROJETOR, ScreenType.CAIXA_SOM, ScreenType.RADIO, ScreenType.TV_CRT}) {
                    ItemProperties.register((Item)CBRegistry.block(screenType).m_5456_(), (ResourceLocation)CineBloco.id("aceso"), (stack, level, entity, seed) -> {
                        float f;
                        if (entity == null) {
                            f = 0.0f;
                        } else {
                            switch (MaoPrimeiraPessoa.acendendo()) {
                                case 1: {
                                    f = 1.0f;
                                    break;
                                }
                                case 2: {
                                    f = 0.5f;
                                    break;
                                }
                                default: {
                                    f = 0.0f;
                                }
                            }
                        }
                        return f;
                    });
                }
                MaoTerceiraPessoa.pose();
            });
        }
    }
}

