package com.perafone.calls;
import net.minecraft.client.gui.GuiGraphics;
interface BrowserEngine {
    String url(); boolean loading(); boolean ready();
    void load(String url); void back(); void forward(); void reload(); void close();
    void resize(int w,int h); void draw(GuiGraphics g,int x,int y,int w,int h);
    void focus(boolean focused);void move(int x,int y);void press(int x,int y);void release(int x,int y);
    void wheel(int x,int y,double delta);void key(int key,int scan,int mods);void typed(char c,int mods);
}
