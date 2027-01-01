package com.perafone.calls;
import net.minecraft.client.Minecraft;
final class DeviceFormClient {
    static void open(String type){Minecraft.getInstance().setScreen(new PhoneLockScreen(new PeraWorkspaceScreen(type)));}
}
