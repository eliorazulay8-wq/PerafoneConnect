package com.perafone.calls;

import de.keksuccino.rinku.Rinku;
import de.keksuccino.rinku.RinkuBrowser;
import de.keksuccino.rinku.RinkuBrowserTextureBlitter;
import net.minecraft.client.gui.GuiGraphics;

/** Optional client-only adapter; only loaded after the user launches the browser. */
final class RinkuBrowserEngine implements BrowserEngine {
    private final RinkuBrowser browser;
    private int w,h;
    RinkuBrowserEngine(String url,int width,int height) {
        if(!Rinku.isInitialized())throw new IllegalStateException("Rinku is not initialized");
        w=width;h=height;browser=Rinku.createBrowser(url,false,width,height);
    }
    static boolean available(){return Rinku.isInitialized();}
    public String url(){return browser.getURL();}
    public boolean loading(){return browser.isLoading();}
    public boolean ready(){return browser.isTextureReady();}
    public void load(String url){browser.loadURL(url);}
    public void back(){if(browser.canGoBack())browser.goBack();}
    public void forward(){if(browser.canGoForward())browser.goForward();}
    public void reload(){browser.reload();}
    public void close(){browser.close();}
    public void resize(int w,int h){if(this.w!=w||this.h!=h){this.w=w;this.h=h;browser.resize(w,h);}}
    public void draw(GuiGraphics g,int x,int y,int w,int h){RinkuBrowserTextureBlitter.blit(g,browser,x,y,w,h);}
    public void focus(boolean focus){browser.setFocus(focus);}
    public void move(int x,int y){browser.sendMouseMove(x,y);}
    public void press(int x,int y){browser.sendMousePress(x,y,0);}
    public void release(int x,int y){browser.sendMouseRelease(x,y,0);}
    public void wheel(int x,int y,double delta){browser.sendMouseWheel(x,y,delta,0);}
    public void key(int key,int scan,int mods){browser.sendKeyPress(key,scan,mods);browser.sendKeyRelease(key,scan,mods);}
    public void typed(char c,int mods){browser.sendKeyTyped(c,mods);}
}
