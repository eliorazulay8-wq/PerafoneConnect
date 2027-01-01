package com.perafone.calls;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ComputerScreen extends Screen {
    private enum Page { DESKTOP, BROWSER, STUDIO, APPS, PREVIEW, SETTINGS }

    private final BlockPos computerPos;
    private final boolean gaming;
    private boolean powered;
    private boolean internet;
    private boolean monitor;
    private Page page = Page.DESKTOP;
    private String selectedApp = "";
    private String previewText = "";
    private String savedNotice = "";
    private final StringBuilder source = new StringBuilder("<!doctype html>\n<html>\n<head><title>My App</title></head>\n<body>\n<h1>Hello!</h1>\n<p>Made on my Perafone PC.</p>\n<button>Play</button>\n</body>\n</html>");
    private int refreshTicks;
    private static final int BLUE = 0xFF2677E8;
    private static final int WHITE = 0xFFF3F5F7;
    private static final int MUTED = 0xFFB8C2D0;

    public ComputerScreen(BlockPos computerPos, boolean gaming, boolean powered, boolean internet, boolean monitor) {
        super(Component.literal(gaming ? "Gaming PC" : "Office PC"));
        this.computerPos = computerPos;
        this.gaming = gaming;
        this.powered = powered;
        this.internet = internet;
        this.monitor = monitor;
    }

    public void updateStatus(boolean powered, boolean internet, boolean monitor) {
        this.powered = powered;
        this.internet = internet;
        this.monitor = monitor;
    }

    @Override
    public void tick() {
        if (++refreshTicks >= 40) {
            refreshTicks = 0;
            PerafoneCalls.sendAction(9, null, computerPos.getX() + "," + computerPos.getY() + "," + computerPos.getZ());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(0, 0, width, height, 0xFF111827);
        int left = Math.max(16, (width - 520) / 2);
        int top = Math.max(16, (height - 330) / 2);
        int right = Math.min(width - 16, left + 520);
        int bottom = Math.min(height - 16, top + 330);

        graphics.fill(left, top, right, bottom, 0xFF202B3B);
        graphics.fill(left, top, right, top + 28, 0xFF121923);
        graphics.drawString(font, gaming ? "Perafone Gaming" : "Perafone Desktop", left + 12, top + 10, WHITE, false);
        graphics.drawString(font, "_   □   ×", right - 62, top + 10, MUTED, false);
        graphics.fill(left, bottom - 30, right, bottom, 0xEE101722);
        graphics.fill(left, bottom - 31, right, bottom - 30, 0xFF334155);
        String status = !powered ? "Power disconnected" : (!monitor ? "Monitor disconnected" : (internet ? "Wi-Fi connected" : "Offline"));
        graphics.drawString(font, status, left + 12, bottom - 19, powered && monitor ? (internet ? 0xFF77D69B : MUTED) : 0xFFFF8D8D, false);
        graphics.drawString(font, "Perafone PC  |  Minecraft simulation", right - 220, bottom - 19, MUTED, false);

        if (!powered || !monitor) {
            graphics.fill(left + 1, top + 28, right - 1, bottom - 31, 0xFF000000);
            graphics.drawCenteredString(font, !powered ? "NO POWER" : "NO SIGNAL", left + 260, top + 145, WHITE);
            graphics.drawCenteredString(font, !powered ? "Connect the PC to a powered outlet." : "Connect a powered monitor next to the PC.", left + 260, top + 166, MUTED);
            super.render(graphics, mouseX, mouseY, partialTick);
            return;
        }

        switch (page) {
            case DESKTOP -> drawDesktop(graphics, left, top, right);
            case BROWSER -> drawBrowser(graphics, left, top, right);
            case STUDIO -> drawStudio(graphics, left, top, right);
            case APPS -> drawApps(graphics, left, top, right);
            case PREVIEW -> drawPreview(graphics, left, top, right);
            case SETTINGS -> drawSettings(graphics, left, top, right);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawDesktop(GuiGraphics g, int left, int top, int right) {
        g.drawString(font, "Welcome", left + 20, top + 48, WHITE, false);
        g.drawString(font, gaming ? "Gaming workstation" : "Office workstation", left + 20, top + 66, MUTED, false);
        drawTile(g, left + 20, top + 105, "Browser", "Simulated home network");
        drawTile(g, left + 190, top + 105, "App Studio", "Write a simple HTML page");
        drawTile(g, left + 360, top + 105, "My Apps", "Open saved creations");
        drawTile(g, left + 20, top + 185, "Settings", "Power and connection");
        g.drawString(font, "Click an app tile to open it.", left + 22, top + 280, MUTED, false);
    }

    private void drawTile(GuiGraphics g, int x, int y, String name, String detail) {
        g.fill(x, y, x + 150, y + 62, 0xFF2A394B);
        g.fill(x, y, x + 3, y + 62, BLUE);
        g.drawString(font, name, x + 12, y + 13, WHITE, false);
        g.drawString(font, detail, x + 12, y + 34, MUTED, false);
    }

    private void drawBrowser(GuiGraphics g, int left, int top, int right) {
        drawBack(g, left, top);
        g.fill(left + 20, top + 78, right - 20, top + 110, 0xFF101722);
        g.drawString(font, "http://home", left + 34, top + 89, MUTED, false);
        g.drawString(font, "Home Network", left + 24, top + 132, WHITE, false);
        g.drawString(font, internet ? "Connected to the powered router over Wi-Fi." : "No powered wireless route to the provider node.", left + 24, top + 158,
                internet ? 0xFF77D69B : 0xFFFF8D8D, false);
        g.drawString(font, "This in-game browser is a network demo; it does not load real websites.", left + 24, top + 190, MUTED, false);
    }

    private void drawStudio(GuiGraphics g, int left, int top, int right) {
        drawBack(g, left, top);
        g.drawString(font, "HTML App Studio", left + 108, top + 48, WHITE, false);
        g.drawString(font, "Type HTML below. Text input is active while this page is open.", left + 20, top + 67, MUTED, false);
        g.fill(left + 20, top + 89, right - 20, top + 260, 0xFF0D131C);
        List<String> lines = wrapSource(42);
        for (int i = 0; i < Math.min(lines.size(), 10); i++) {
            g.drawString(font, lines.get(i), left + 28, top + 98 + i * 14, 0xFFBED5F2, false);
        }
        drawButton(g, left + 20, top + 275, 132, "Build and save");
        drawButton(g, left + 164, top + 275, 116, "Preview");
        if (!savedNotice.isBlank()) g.drawString(font, savedNotice, left + 294, top + 285, 0xFF77D69B, false);
    }

    private void drawApps(GuiGraphics g, int left, int top, int right) {
        drawBack(g, left, top);
        g.drawString(font, "Saved apps on this computer", left + 108, top + 48, WHITE, false);
        Map<String, String> apps = ComputerApps.load();
        if (apps.isEmpty()) {
            g.drawString(font, "No saved apps yet. Open App Studio to make one.", left + 20, top + 83, MUTED, false);
            return;
        }
        int row = 0;
        for (String name : apps.keySet()) {
            if (row >= 12) break;
            int y = top + 75 + row * 19;
            g.fill(left + 20, y - 3, right - 20, y + 13, row % 2 == 0 ? 0xFF2A394B : 0xFF253344);
            g.drawString(font, name, left + 28, y, WHITE, false);
            row++;
        }
        g.drawString(font, "Click a row to preview it.", left + 20, top + 310, MUTED, false);
    }

    private void drawPreview(GuiGraphics g, int left, int top, int right) {
        drawBack(g, left, top);
        g.drawString(font, selectedApp, left + 108, top + 48, WHITE, false);
        g.fill(left + 20, top + 74, right - 20, top + 285, 0xFFF4F4F4);
        String[] lines = previewText.split("\\n");
        for (int i = 0; i < Math.min(lines.length, 12); i++) {
            g.drawString(font, lines[i], left + 32, top + 90 + i * 17, 0xFF202020, false);
        }
        g.drawString(font, "HTML preview only. JavaScript is saved as text and is not executed.", left + 20, top + 302, MUTED, false);
    }

    private void drawSettings(GuiGraphics g, int left, int top, int right) {
        drawBack(g, left, top);
        g.drawString(font, "System settings", left + 108, top + 48, WHITE, false);
        g.drawString(font, "Power: " + (powered ? "Connected" : "No power"), left + 20, top + 86, powered ? 0xFF77D69B : 0xFFFF8D8D, false);
        g.drawString(font, "Monitor: " + (monitor ? "Connected and powered" : "Not connected or unpowered"), left + 20, top + 112, monitor ? 0xFF77D69B : 0xFFFF8D8D, false);
        g.drawString(font, "Network: " + (internet ? "Connected" : "Offline"), left + 20, top + 138, internet ? 0xFF77D69B : MUTED, false);
        g.drawString(font, "Connect a powered generator, outlet, router, and provider node.", left + 20, top + 182, MUTED, false);
    }

    private void drawBack(GuiGraphics g, int left, int top) {
        drawButton(g, left + 16, top + 38, 70, "Back");
    }

    private void drawButton(GuiGraphics g, int x, int y, int w, String text) {
        g.fill(x, y, x + w, y + 22, 0xFF31445B);
        g.fill(x, y + 20, x + w, y + 22, BLUE);
        g.drawCenteredString(font, text, x + w / 2, y + 7, WHITE);
    }

    private List<String> wrapSource(int maxChars) {
        List<String> result = new ArrayList<>();
        String[] raw = source.toString().split("\\n", -1);
        for (String line : raw) {
            for (int i = 0; i < line.length(); i += maxChars) {
                result.add(line.substring(i, Math.min(line.length(), i + maxChars)));
            }
            if (line.isEmpty()) result.add("");
        }
        return result;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int left = Math.max(16, (width - 520) / 2);
        int top = Math.max(16, (height - 330) / 2);
        if (mouseX >= left && mouseX < left + 520 && mouseY >= top && mouseY < top + 28) {
            onClose();
            return true;
        }
        if (page == Page.DESKTOP) {
            if (hit(mouseX, mouseY, left + 20, top + 105, 150, 62)) page = Page.BROWSER;
            else if (hit(mouseX, mouseY, left + 190, top + 105, 150, 62)) { page = Page.STUDIO; savedNotice = ""; }
            else if (hit(mouseX, mouseY, left + 360, top + 105, 150, 62)) page = Page.APPS;
            else if (hit(mouseX, mouseY, left + 20, top + 185, 150, 62)) page = Page.SETTINGS;
            return true;
        }
        if (hit(mouseX, mouseY, left + 16, top + 38, 80, 24)) { page = Page.DESKTOP; return true; }
        if (page == Page.STUDIO) {
            if (hit(mouseX, mouseY, left + 20, top + 275, 132, 24)) {
                savedNotice = "Saved: " + ComputerApps.save(source.toString());
                page = Page.PREVIEW;
                selectedApp = ComputerApps.load().keySet().stream().reduce((a, b) -> b).orElse("My App");
                previewText = ComputerApps.plainText(source.toString());
            } else if (hit(mouseX, mouseY, left + 164, top + 275, 116, 24)) {
                selectedApp = "Preview";
                previewText = ComputerApps.plainText(source.toString());
                page = Page.PREVIEW;
            }
        } else if (page == Page.APPS) {
            Map<String, String> apps = ComputerApps.load();
            int row = 0;
            for (Map.Entry<String, String> app : apps.entrySet()) {
                int y = top + 72 + row * 19;
                if (mouseX >= left + 20 && mouseX <= left + 500 && mouseY >= y && mouseY <= y + 17) {
                    selectedApp = app.getKey();
                    previewText = ComputerApps.plainText(app.getValue());
                    page = Page.PREVIEW;
                    return true;
                }
                row++;
            }
        }
        return true;
    }

    private static boolean hit(double x, double y, int left, int top, int width, int height) {
        return x >= left && x <= left + width && y >= top && y <= top + height;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) { onClose(); return true; }
        if (page == Page.STUDIO) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !source.isEmpty()) source.deleteCharAt(source.length() - 1);
            else if (keyCode == GLFW.GLFW_KEY_ENTER && source.length() < 4000) source.append('\n');
            else if (keyCode == GLFW.GLFW_KEY_TAB && source.length() < 3998) source.append("  ");
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (page == Page.STUDIO && !Character.isISOControl(codePoint) && source.length() < 4000) {
            source.append(codePoint);
            return true;
        }
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public void onClose() {
        if (minecraft != null && minecraft.player != null) PerafoneCalls.sendAction(11, null, "");
        minecraft.setScreen(null);
    }
}
