package com.perafone.calls;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Client-only reader. Existing item stacks always show the current edition. */
final class GuideBookClient {
    static void open() {
        List<Component> pages = new ArrayList<>(PeraCourse.PAGES.length);
        for (int i = 0; i < PeraCourse.PAGES.length; i++) {
            String page = PeraCourse.PAGES[i];
            if (i < 2) {
                MutableComponent chapterPage = Component.empty();
                String[] lines = page.split("\n", -1);
                for (int n = 0; n < lines.length; n++) {
                    if (n > 0) chapterPage.append("\n");
                    String line = lines[n];
                    if (line.matches("[0-9]+  .+")) {
                        String number = line.substring(0, line.indexOf(' '));
                        chapterPage.append(Component.literal(line).withStyle(style -> style.withClickEvent(
                            new ClickEvent(ClickEvent.Action.CHANGE_PAGE, number)).withUnderlined(true)));
                    } else {
                        chapterPage.append(Component.literal(line));
                    }
                }
                pages.add(chapterPage);
            } else {
                pages.add(Component.literal(page));
            }
        }
        Minecraft.getInstance().setScreen(new BookViewScreen(new BookViewScreen.BookAccess(pages)));
    }
    private GuideBookClient() {}
}
