/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.GlStateManager
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.sun.jna.Pointer
 *  net.minecraft.client.renderer.texture.AbstractTexture
 *  net.minecraft.server.packs.resources.ResourceManager
 *  org.lwjgl.opengl.GL
 *  org.lwjgl.opengl.GL11
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.sun.jna.Pointer;
import dev.cinebloco.client.vlc.VideoFrames;
import dev.cinebloco.client.vlc.VlcPlayer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;

public final class VideoTexture
extends AbstractTexture {
    private int width;
    private int height;
    private long lastSeq = -1L;
    private boolean allocated;
    public int uploads;

    public boolean hasFrame() {
        return this.allocated;
    }

    public int width() {
        return this.width;
    }

    public int height() {
        return this.height;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void upload(VlcPlayer player) {
        RenderSystem.assertOnRenderThreadOrInit();
        VideoFrames.Frame f = player.beginRead(this.lastSeq);
        if (f == null) {
            return;
        }
        try {
            int tex = this.m_117963_();
            GlStateManager._bindTexture((int)tex);
            if (!this.allocated || f.width() != this.width || f.height() != this.height) {
                this.width = f.width();
                this.height = f.height();
                GlStateManager._texParameter((int)3553, (int)10242, (int)33071);
                GlStateManager._texParameter((int)3553, (int)10243, (int)33071);
                GlStateManager._texParameter((int)3553, (int)10241, (int)9729);
                GlStateManager._texParameter((int)3553, (int)10240, (int)9729);
                if (GL.getCapabilities().OpenGL33) {
                    GL11.glTexParameteri((int)3553, (int)36421, (int)1);
                }
                GlStateManager._texImage2D((int)3553, (int)0, (int)32856, (int)this.width, (int)this.height, (int)0, (int)6408, (int)5121, null);
                this.allocated = true;
            }
            GlStateManager._pixelStore((int)3314, (int)0);
            GlStateManager._pixelStore((int)3316, (int)0);
            GlStateManager._pixelStore((int)3315, (int)0);
            GlStateManager._pixelStore((int)3317, (int)4);
            GlStateManager._texSubImage2D((int)3553, (int)0, (int)0, (int)0, (int)this.width, (int)this.height, (int)6408, (int)5121, (long)Pointer.nativeValue((Pointer)f.memory()));
            this.lastSeq = f.seq();
            ++this.uploads;
        }
        finally {
            player.endRead();
        }
    }

    public void m_6704_(ResourceManager manager) {
    }
}

