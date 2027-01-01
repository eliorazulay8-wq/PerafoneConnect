package com.perafone.api;

import java.nio.file.Path;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Local, trusted Java application for the in-game Pera runtime.
 * Runs in the Minecraft client JVM, NOT an isolated security sandbox.
 * Use Java 21 and the matching Minecraft/NeoForge client API.
 */
public interface PeraJavaApp {
    default void open(Path dataDirectory) throws Exception {}
    default void tick() {}
    void render(GuiGraphics graphics,int width,int height,int mouseX,int mouseY,float partialTick);
    default boolean mouseClicked(double x,double y,int button){return false;}
    default boolean mouseReleased(double x,double y,int button){return false;}
    default boolean mouseDragged(double x,double y,int button,double dx,double dy){return false;}
    default boolean keyPressed(int key,int scan,int mods){return false;}
    default boolean keyReleased(int key,int scan,int mods){return false;}
    default boolean charTyped(char c,int mods){return false;}
    default boolean mouseScrolled(double x,double y,double horizontal,double vertical){return false;}
    default void close() throws Exception {}
}
