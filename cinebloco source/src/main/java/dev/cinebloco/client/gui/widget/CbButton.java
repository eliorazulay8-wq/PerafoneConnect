/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.AbstractWidget
 *  net.minecraft.client.gui.narration.NarrationElementOutput
 *  net.minecraft.network.chat.Component
 */
package dev.cinebloco.client.gui.widget;

import dev.cinebloco.client.gui.UiTheme;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class CbButton
extends AbstractWidget {
    private final Runnable onPress;
    @Nullable
    private UiTheme.Icon icon;
    private Style style;
    private boolean selected;

    public CbButton(int x, int y, int w, int h, Component label, @Nullable UiTheme.Icon icon, Style style, Runnable onPress) {
        super(x, y, w, h, label);
        this.icon = icon;
        this.style = style;
        this.onPress = onPress;
    }

    public CbButton icon(@Nullable UiTheme.Icon icon) {
        this.icon = icon;
        return this;
    }

    public CbButton selected(boolean s) {
        this.selected = s;
        return this;
    }

    public CbButton style(Style s) {
        this.style = s;
        return this;
    }

    protected void m_87963_(GuiGraphics g, int mouseX, int mouseY, float pt) {
        int bg;
        int x = this.m_252754_();
        int y = this.m_252907_();
        int w = this.m_5711_();
        int h = this.m_93694_();
        boolean hover = this.f_93623_ && this.m_198029_();
        switch (this.style) {
            default: {
                throw new IncompatibleClassChangeError();
            }
            case PRIMARY: {
                int n;
                if (this.f_93623_) {
                    if (hover) {
                        n = UiTheme.mix(UiTheme.accent, -1, 0.15f);
                        break;
                    }
                    n = UiTheme.accent;
                    break;
                }
                n = -14670806;
                break;
            }
            case DANGER: {
                int n;
                if (this.f_93623_) {
                    if (hover) {
                        n = -35720;
                        break;
                    }
                    n = -42401;
                    break;
                }
                n = -14670806;
                break;
            }
            case GHOST: {
                int n;
                if (hover) {
                    n = -14012617;
                    break;
                }
                if (this.selected) {
                    n = -13486012;
                    break;
                }
                n = 0;
                break;
            }
            case SECONDARY: {
                int n = hover ? -14012617 : (bg = this.selected ? -13486012 : -14670806);
            }
        }
        if (bg >>> 24 != 0) {
            UiTheme.round(g, x, y, w, h, 3, bg);
        }
        if (this.selected && this.style != Style.PRIMARY) {
            UiTheme.round(g, x + 2, y + h - 2, w - 4, 2, 1, UiTheme.accent);
        }
        int fg = !this.f_93623_ ? -10525848 : (this.style == Style.PRIMARY || this.style == Style.DANGER ? -1 : -1512723);
        Font font = Minecraft.m_91087_().f_91062_;
        String text = this.m_6035_().getString();
        if (this.icon != null && text.isEmpty()) {
            UiTheme.icon(g, this.icon, x + (w - 16) / 2, y + (h - 16) / 2, fg);
        } else if (this.icon != null) {
            int tw = font.m_92895_(text);
            int total = 14 + tw;
            int sx = x + (w - total) / 2;
            g.m_280168_().m_85836_();
            g.m_280168_().m_252880_((float)sx, (float)y + (float)(h - 12) / 2.0f, 0.0f);
            g.m_280168_().m_85841_(0.75f, 0.75f, 1.0f);
            UiTheme.icon(g, this.icon, 0, 0, fg);
            g.m_280168_().m_85849_();
            g.m_280056_(font, text, sx + 14, y + (h - 8) / 2, fg, false);
        } else {
            g.m_280056_(font, text, x + (w - font.m_92895_(text)) / 2, y + (h - 8) / 2, fg, false);
        }
    }

    public void m_5716_(double mouseX, double mouseY) {
        this.onPress.run();
    }

    protected void m_168797_(NarrationElementOutput out) {
        this.m_168802_(out);
    }

    public static enum Style {
        PRIMARY,
        SECONDARY,
        GHOST,
        DANGER;

    }
}

