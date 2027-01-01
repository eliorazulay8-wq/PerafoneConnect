package com.perafone.calls;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * Read the vanilla main render target at the pre-HUD phase rather than
 * injecting into GameRenderer.renderLevel (a common shader/optimization target).
 * No Iris/Sodium class references or GL pipeline overrides.
 */
@EventBusSubscriber(modid=PerafoneCalls.MOD_ID,value=Dist.CLIENT)
public final class CameraRenderEvents {
    private CameraRenderEvents(){}
    @SubscribeEvent public static void afterScreen(ScreenEvent.Render.Post event){CameraControls.afterScreen(event.getScreen(),event.getGuiGraphics());}
    @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true)
    public static void beforeHud(RenderGuiEvent.Pre event){
        Minecraft mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null||mc.getConnection()==null)return;
        if(CameraRecording.running())CameraRecording.afterWorld();
        else if(mc.screen instanceof LiveVideoScreen screen&&screen.canCapture())LiveVideoClient.afterWorld();
    }
}
