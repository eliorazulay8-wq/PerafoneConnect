package com.perafone.calls;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@net.neoforged.fml.common.EventBusSubscriber(modid = PerafoneCalls.MOD_ID, bus = net.neoforged.fml.common.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class PhonePlacementKeybind {
    private static final KeyMapping PLACE_PHONE = new KeyMapping(
            "key.perafone_calls.place_phone", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_P, "key.categories.perafone_calls");

    private PhonePlacementKeybind() { }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(PLACE_PHONE);
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = PerafoneCalls.MOD_ID, value = Dist.CLIENT)
    public static final class ClientEvents {
        private ClientEvents() { }

        @SubscribeEvent
        public static void onClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
            if (!PLACE_PHONE.consumeClick()) return;
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null && minecraft.level != null && minecraft.screen == null) {
                PerafoneCalls.sendAction(10, null, "");
            }
        }
    }
}
