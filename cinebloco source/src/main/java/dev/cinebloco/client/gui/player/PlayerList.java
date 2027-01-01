/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.util.FormattedCharSequence
 */
package dev.cinebloco.client.gui.player;

import dev.cinebloco.client.gui.Anim;
import dev.cinebloco.client.gui.Draw;
import dev.cinebloco.client.gui.UiTheme;
import dev.cinebloco.client.gui.player.Covers;
import dev.cinebloco.client.gui.player.Pele;
import dev.cinebloco.client.gui.player.PlayerScreen;
import dev.cinebloco.client.library.MediaLibrary;
import dev.cinebloco.client.media.MediaUrls;
import dev.cinebloco.client.media.YtDlp;
import dev.cinebloco.client.media.imports.ImportResult;
import dev.cinebloco.client.media.imports.MusicSource;
import dev.cinebloco.screen.MediaItem;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

final class PlayerList {
    private static final int TABS_H = 20;
    private final int ROW;
    private final PlayerScreen s;
    private Tab tab = Tab.QUEUE;
    private boolean searchTab;
    private float scrollTarget;
    private final Anim scroll = new Anim(16.0f, 0.0f);
    private final Anim tabX = new Anim(14.0f);
    private final Anim tabW = new Anim(14.0f);
    private int x;
    private int y;
    private int w;
    private int h;
    private int rowsY;
    private int rowsH;
    private int pressIndex = -1;
    private double pressY;
    private double dragY;
    private boolean dragging;
    private int dropIndex = -1;
    private long clearArmedUntil;
    private int libVersion = -1;
    private List<MediaLibrary.Entry> history = List.of();
    private List<MediaLibrary.Entry> favorites = List.of();
    private float cardX;
    private float cardY;
    private float cardW;
    private float cardH;
    private boolean cardShown;

    PlayerList(PlayerScreen s) {
        this.s = s;
        this.ROW = s.pele != null ? s.pele.alturaDaLinha() : 26;
    }

    void layout() {
        this.x = this.s.listX;
        this.y = this.s.listY;
        this.w = this.s.listW;
        this.h = this.s.listH;
        this.rowsY = this.y + 20 + 4;
        this.rowsH = this.y + this.h - this.rowsY;
    }

    void showQueue() {
        if (this.tab != Tab.QUEUE) {
            this.switchTo(Tab.QUEUE);
        }
    }

    void showSearch() {
        this.searchTab = true;
        this.switchTo(Tab.SEARCH);
    }

    void switchTo(Tab t) {
        int cur;
        this.tab = t;
        this.scrollTarget = 0.0f;
        this.scroll.snap(0.0f);
        if (t == Tab.QUEUE && (cur = this.s.currentIndex()) > 2) {
            this.scrollTarget = (cur - 1) * this.ROW;
        }
    }

    void nextTabTo(Tab t) {
        this.switchTo(t);
    }

    void nextTab(int dir) {
        List<Tab> tabs = this.tabs();
        int i = tabs.indexOf((Object)this.tab);
        this.switchTo(tabs.get(Math.floorMod(i + dir, tabs.size())));
    }

    List<Tab> tabs() {
        ArrayList<Tab> l = new ArrayList<Tab>();
        if (this.searchTab) {
            l.add(Tab.SEARCH);
        }
        l.add(Tab.QUEUE);
        l.add(Tab.HISTORY);
        l.add(Tab.FAVORITES);
        return l;
    }

    void tick() {
        if (this.libVersion != MediaLibrary.version()) {
            this.libVersion = MediaLibrary.version();
            this.history = MediaLibrary.history();
            this.favorites = MediaLibrary.favorites();
        }
    }

    int count() {
        return switch (this.tab) {
            default -> throw new IncompatibleClassChangeError();
            case Tab.QUEUE -> {
                if (this.s.fita()) {
                    if (this.s.currentItem() != null) {
                        yield 1;
                    }
                    yield 0;
                }
                yield this.s.queue.size();
            }
            case Tab.HISTORY -> this.history.size();
            case Tab.FAVORITES -> this.favorites.size();
            case Tab.SEARCH -> this.s.searchHits == null ? 0 : this.s.searchHits.size();
        };
    }

    private float maxScroll() {
        return Math.max(0, (this.count() + (this.rodape() ? 1 : 0)) * this.ROW - this.rowsH + 4);
    }

    private boolean rodape() {
        return this.s.pele != null && this.podeLimpar();
    }

    boolean podeLimpar() {
        return this.tab == Tab.QUEUE && !this.s.queue.isEmpty() && this.s.canEditQueue() && !this.s.fita() || this.tab == Tab.HISTORY && !this.history.isEmpty();
    }

    boolean limparArmado() {
        return System.currentTimeMillis() < this.clearArmedUntil;
    }

    void limpar() {
        if (System.currentTimeMillis() < this.clearArmedUntil) {
            this.clearArmedUntil = 0L;
            if (this.tab == Tab.QUEUE) {
                this.s.clearQueue();
            } else {
                MediaLibrary.clearHistory();
            }
        } else {
            this.clearArmedUntil = System.currentTimeMillis() + 3000L;
            this.s.showToast(false, (Component)Component.m_237115_((String)"cinebloco.player.clear_confirm"));
        }
    }

    String nomeDaAba(Tab t) {
        return Component.m_237115_((String)(switch (t) {
            default -> throw new IncompatibleClassChangeError();
            case Tab.SEARCH -> "cinebloco.player.tab_search";
            case Tab.QUEUE -> "cinebloco.player.tab_queue";
            case Tab.HISTORY -> "cinebloco.player.tab_history";
            case Tab.FAVORITES -> "cinebloco.player.tab_favorites";
        })).getString();
    }

    void render(GuiGraphics g) {
        float ry;
        Font font = this.s.getMinecraft().f_91062_;
        Pele pele = this.s.pele;
        if (pele != null) {
            this.rowsY = pele.abas(g, this, this.x, this.y, this.w);
            this.rowsH = this.y + this.h - this.rowsY;
        } else {
            this.drawTabs(g, font);
        }
        this.scrollTarget = Math.max(0.0f, Math.min(this.maxScroll(), this.scrollTarget));
        float sc = this.scroll.to(this.scrollTarget);
        if (pele != null) {
            pele.recortar(g, this.x - 6, this.rowsY, this.x + this.w + 2, this.rowsY + this.rowsH);
        } else {
            g.m_280588_(this.x - 2, this.rowsY, this.x + this.w + 2, this.rowsY + this.rowsH);
        }
        int n = this.count();
        if (n == 0) {
            if (pele != null) {
                pele.listaVazia(g, this, this.x, this.rowsY, this.w, this.rowsH);
            } else {
                this.drawEmpty(g, font);
            }
        }
        int first = Math.max(0, (int)(sc / (float)this.ROW));
        int last = Math.min(n - 1, (int)((sc + (float)this.rowsH) / (float)this.ROW) + 1);
        int cur = this.tab == Tab.QUEUE ? (this.s.fita() ? 0 : this.s.currentIndex()) : -1;
        for (int i = first; i <= last; ++i) {
            if (this.dragging && i == this.pressIndex) continue;
            float ry2 = (float)(this.rowsY + i * this.ROW) - sc + this.shiftFor(i);
            if (pele != null) {
                this.linhaDaPele(g, pele, i, ry2, i == cur, false);
                continue;
            }
            this.drawRow(g, font, i, ry2, i == cur, false);
        }
        if (this.rodape() && !this.dragging && (ry = (float)(this.rowsY + n * this.ROW) - sc) < (float)(this.rowsY + this.rowsH)) {
            pele.limpar(g, this, this.x, ry, this.w);
        }
        if (this.dragging && this.pressIndex >= 0 && this.pressIndex < n) {
            float ry3 = (float)Math.max((double)((float)this.rowsY - (float)this.ROW / 2.0f), Math.min((double)((float)(this.rowsY + this.rowsH) - (float)this.ROW / 2.0f), this.dragY - (double)((float)this.ROW / 2.0f)));
            if (pele != null) {
                this.linhaDaPele(g, pele, this.pressIndex, ry3, this.pressIndex == cur, true);
            } else {
                Draw.shadow(g, this.x, ry3, this.w, this.ROW - 2, 6.0f, 5, 24);
                Draw.round(g, this.x, ry3, this.w, this.ROW - 2, 6.0f, -14275789);
                this.drawRow(g, font, this.pressIndex, ry3, this.pressIndex == cur, true);
            }
        }
        g.m_280618_();
        if (pele != null) {
            float total = (float)(n + (this.rodape() ? 1 : 0)) * (float)this.ROW;
            if (this.maxScroll() > 0.0f) {
                pele.rolagem(g, this.x, this.rowsY, this.w, this.rowsH, (float)this.rowsH / total, sc / this.maxScroll());
            }
            return;
        }
        if (this.maxScroll() > 0.0f) {
            float trackH = this.rowsH - 4;
            float barH = Math.max(14.0f, trackH * (float)this.rowsH / ((float)n * (float)this.ROW));
            float barY = (float)(this.rowsY + 2) + (trackH - barH) * (sc / this.maxScroll());
            Draw.round(g, this.x + this.w + 3, barY, 2.5f, barH, 1.25f, 0x40FFFFFF);
        }
        if (sc > 1.0f) {
            g.m_280024_(this.x, this.rowsY, this.x + this.w, this.rowsY + 8, 0x50000000, 0);
        }
    }

    private void drawTabs(GuiGraphics g, Font font) {
        boolean canClear;
        int tx = this.x;
        float activeX = 0.0f;
        float activeW = 0.0f;
        for (Tab t : this.tabs()) {
            String label = switch (t) {
                default -> throw new IncompatibleClassChangeError();
                case Tab.SEARCH -> Component.m_237115_((String)"cinebloco.player.tab_search").getString();
                case Tab.QUEUE -> Component.m_237115_((String)"cinebloco.player.tab_queue").getString();
                case Tab.HISTORY -> Component.m_237115_((String)"cinebloco.player.tab_history").getString();
                case Tab.FAVORITES -> Component.m_237115_((String)"cinebloco.player.tab_favorites").getString();
            };
            UiTheme.Icon icon = switch (t) {
                default -> throw new IncompatibleClassChangeError();
                case Tab.SEARCH -> UiTheme.Icon.SEARCH;
                case Tab.QUEUE -> UiTheme.Icon.QUEUE;
                case Tab.HISTORY -> UiTheme.Icon.HISTORY;
                case Tab.FAVORITES -> UiTheme.Icon.HEART;
            };
            boolean active = t == this.tab;
            String badge = t == Tab.QUEUE && !this.s.queue.isEmpty() && !this.s.fita() ? String.valueOf(this.s.queue.size()) : "";
            int bw = badge.isEmpty() ? 0 : font.m_92895_(badge) + 8;
            boolean compact = this.w < 250 && !active;
            int tw = 12 + (compact ? 0 : 4 + font.m_92895_(label)) + (bw > 0 ? bw + 3 : 0) + 12;
            boolean hv = this.s.mouseX >= tx && this.s.mouseX < tx + tw && this.s.mouseY >= this.y && this.s.mouseY < this.y + 20;
            float a = this.s.hover("tab_" + t).to(hv ? 1.0f : 0.0f);
            if (a > 0.01f && !active) {
                Draw.round(g, tx, this.y + 1, tw, 18.0f, 6.0f, Draw.alpha(0x14FFFFFF, a));
            }
            int color = active ? -920587 : Draw.mix(-10196107, -6051406, a);
            UiTheme.icon(g, icon, tx + 6, this.y + 4, 12.0f, active ? UiTheme.accent : color);
            int lx = tx + 21;
            if (!compact) {
                g.m_280056_(font, label, lx, this.y + 6, color, false);
                lx += font.m_92895_(label) + 3;
            }
            if (bw > 0) {
                Draw.round(g, lx, (float)this.y + 4.5f, bw, 11.0f, 5.5f, active ? Draw.alpha(UiTheme.accent, 0.3f) : 0x1FFFFFFF);
                g.m_280056_(font, badge, lx + 4, this.y + 6, active ? -920587 : -6051406, false);
            }
            Tab target = t;
            this.s.zone("tab_" + t, tx, this.y, tw, 20.0f, () -> this.switchTo(target), (Component)(compact ? Component.m_237113_((String)label) : null), true);
            if (active) {
                activeX = tx;
                activeW = tw;
            }
            tx += tw + 2;
        }
        float ax = this.tabX.to(activeX);
        float aw = this.tabW.to(activeW);
        Draw.round(g, ax + 8.0f, this.y + 20 - 2, Math.max(0.0f, aw - 16.0f), 2.0f, 1.0f, UiTheme.accent);
        g.m_280509_(this.x, this.y + 20, this.x + this.w, this.y + 20 + 1, 0x22FFFFFF);
        boolean bl = canClear = this.tab == Tab.QUEUE && !this.s.queue.isEmpty() && this.s.canEditQueue() || this.tab == Tab.HISTORY && !this.history.isEmpty();
        if (canClear && tx < this.x + this.w - 20) {
            boolean armed = System.currentTimeMillis() < this.clearArmedUntil;
            this.s.iconButton(g, "l_clear", this.x + this.w - 18, this.y + 1, 18.0f, 18.0f, UiTheme.Icon.TRASH, 11.0f, this::limpar, (Component)Component.m_237115_((String)(this.tab == Tab.QUEUE ? "cinebloco.player.clear_queue" : "cinebloco.player.clear_history")), true, armed);
        }
    }

    private float shiftFor(int i) {
        if (!this.dragging || this.dropIndex < 0) {
            return 0.0f;
        }
        if (this.pressIndex < this.dropIndex && i > this.pressIndex && i <= this.dropIndex) {
            return -this.ROW;
        }
        if (this.pressIndex > this.dropIndex && i >= this.dropIndex && i < this.pressIndex) {
            return this.ROW;
        }
        return 0.0f;
    }

    @Nullable
    Linha linha(int i) {
        switch (this.tab) {
            case QUEUE: {
                MediaItem item;
                MediaItem mediaItem = this.s.fita() ? this.s.currentItem() : (item = i >= 0 && i < this.s.queue.size() ? this.s.queue.get(i) : null);
                if (item == null) {
                    return null;
                }
                String url = item.url();
                String[] p = this.s.splitTitle(item);
                return new Linha(item, null, null, url, Covers.thumbOf(item), p[0], p[1], item.hintMs(), item.source().isEmpty() ? MusicSource.detect(url) : MusicSource.byId(item.source()), MediaLibrary.isFavorite(url), false, 0);
            }
            case HISTORY: 
            case FAVORITES: {
                List<MediaLibrary.Entry> de;
                List<MediaLibrary.Entry> list = de = this.tab == Tab.HISTORY ? this.history : this.favorites;
                if (i < 0 || i >= de.size()) {
                    return null;
                }
                MediaLibrary.Entry entry = de.get(i);
                boolean collection = entry.kind == MediaLibrary.Kind.COLLECTION;
                String[] p = this.s.splitTitle(entry.toItem());
                return new Linha(null, entry, null, entry.url, entry.thumb.isEmpty() ? YtDlp.knownThumb(entry.url) : entry.thumb, p[0], collection ? entry.subtitle : p[1], entry.durationMs, entry.musicSource(), MediaLibrary.isFavorite(entry.url), collection, entry.count);
            }
        }
        if (this.s.searchHits == null || i < 0 || i >= this.s.searchHits.size()) {
            return null;
        }
        YtDlp.SearchHit hit = this.s.searchHits.get(i);
        return new Linha(null, null, hit, hit.url(), YtDlp.knownThumb(hit.url()), hit.title(), hit.channel(), hit.durationMs(), MusicSource.YOUTUBE, MediaLibrary.isFavorite(hit.url()), false, 0);
    }

    List<Acao> acoes(Linha l, int i, boolean todas) {
        ArrayList<Acao> out = new ArrayList<Acao>(3);
        if (todas) {
            switch (this.tab) {
                case QUEUE: {
                    if (this.s.tape()) break;
                    out.add(new Acao("q_rm_" + i, Acao.Tipo.REMOVER, () -> this.s.removeAt(i), (Component)Component.m_237115_((String)"cinebloco.gui.remove"), this.s.canEditQueue(), false));
                    break;
                }
                case HISTORY: {
                    out.add(new Acao("l_forget_" + i, Acao.Tipo.ESQUECER, () -> MediaLibrary.forget(l.entry()), (Component)Component.m_237115_((String)"cinebloco.player.forget"), true, false));
                    out.add(new Acao("q_add_" + i, Acao.Tipo.GUARDAR, () -> this.s.openEntry(l.entry(), 2), (Component)Component.m_237115_((String)"cinebloco.player.queue_add_tip"), this.s.canEditQueue(), false));
                    break;
                }
                case FAVORITES: {
                    out.add(new Acao("q_add_" + i, Acao.Tipo.GUARDAR, () -> this.s.openEntry(l.entry(), 2), (Component)Component.m_237115_((String)"cinebloco.player.queue_add_tip"), this.s.canEditQueue(), false));
                    break;
                }
                case SEARCH: {
                    out.add(new Acao("q_add_" + i, Acao.Tipo.GUARDAR, () -> this.s.enqueue(List.of(new MediaItem(l.hit().url(), l.hit().title(), l.hit().durationMs(), YtDlp.knownThumb(l.hit().url()), "youtube"))), (Component)Component.m_237115_((String)"cinebloco.player.queue_add_tip"), this.s.canEditQueue(), false));
                }
            }
        }
        if (!(this.s.fita() && this.tab == Tab.QUEUE || !l.fav() && !todas)) {
            MediaItem favItem = l.item() != null ? l.item() : (l.entry() != null ? l.entry().toItem() : new MediaItem(l.url(), l.title(), l.dur(), l.thumb(), l.src().id));
            out.add(new Acao("l_fav_" + i, Acao.Tipo.FAVORITO, () -> this.s.toggleFavorite(favItem), (Component)Component.m_237115_((String)(l.fav() ? "cinebloco.player.unfav" : "cinebloco.player.fav")), true, l.fav()));
        }
        return out;
    }

    private boolean mouseNaLinha(float ry) {
        return !this.dragging && this.s.mouseX >= this.x && this.s.mouseX < this.x + this.w && (float)this.s.mouseY >= ry && (float)this.s.mouseY < ry + (float)this.ROW - 1.0f && this.s.mouseY >= this.rowsY && this.s.mouseY < this.rowsY + this.rowsH && !this.overCard(this.s.mouseX, this.s.mouseY);
    }

    private void linhaDaPele(GuiGraphics g, Pele pele, int i, float ry, boolean current, boolean lifted) {
        Linha l = this.linha(i);
        if (l != null) {
            pele.linha(g, this, l, i, this.x, ry, this.w, current, lifted, !lifted && this.mouseNaLinha(ry));
        }
    }

    private void drawRow(GuiGraphics g, Font font, int i, float ry, boolean current, boolean lifted) {
        int tc;
        boolean hv = !this.dragging && this.s.mouseX >= this.x && this.s.mouseX < this.x + this.w && (float)this.s.mouseY >= ry && (float)this.s.mouseY < ry + (float)this.ROW - 2.0f && this.s.mouseY >= this.rowsY && this.s.mouseY < this.rowsY + this.rowsH && !this.overCard(this.s.mouseX, this.s.mouseY);
        String rid = this.tab + ":" + i;
        float a = this.s.hover("row_" + rid).to(hv ? 1.0f : 0.0f);
        if (current) {
            Draw.round(g, this.x, ry, this.w, this.ROW - 2, 6.0f, Draw.alpha(UiTheme.accent, 0.16f));
            Draw.round(g, this.x, ry + 5.0f, 2.5f, this.ROW - 12, 1.25f, UiTheme.accent);
        } else if (a > 0.01f && !lifted) {
            Draw.round(g, this.x, ry, this.w, this.ROW - 2, 6.0f, Draw.alpha(0x12FFFFFF, a));
        }
        Linha l = this.linha(i);
        if (l == null) {
            return;
        }
        String url = l.url();
        String thumb = l.thumb();
        String title = l.title();
        String sub = l.sub();
        long dur = l.dur();
        MusicSource src = l.src();
        boolean collection = l.collection();
        int count = l.count();
        int cx = this.x + 4;
        if (this.tab == Tab.QUEUE) {
            if (current) {
                Draw.bars(g, cx + 1, ry + 17.0f, 10.0f, 10.0f, 3, 1.5f, UiTheme.accent, null, this.s.playing());
            } else if (hv && this.s.canEditQueue() && !this.s.tape()) {
                UiTheme.icon(g, UiTheme.Icon.DRAG, cx - 1, ry + 6.0f, 12.0f, -10196107);
            } else {
                String n = String.valueOf(i + 1);
                g.m_280056_(font, n, cx + 6 - font.m_92895_(n) / 2, (int)ry + 9, -10196107, false);
            }
            cx += 16;
        }
        int cover = this.ROW - 6;
        this.s.covers.draw(g, thumb, cx, ry + 2.0f, cover, cover, 4.0f, 96, 255, collection ? UiTheme.Icon.PLAYLIST : (MediaUrls.guess(url) == MediaUrls.Kind.IMAGE ? UiTheme.Icon.IMAGE : UiTheme.Icon.MUSIC), -14473426);
        if (collection) {
            Draw.round(g, cx + cover - 7, ry + (float)cover - 5.0f, 8.0f, 8.0f, 2.0f, -535817707);
        }
        if (collection) {
            UiTheme.icon(g, UiTheme.Icon.PLAYLIST, (float)(cx + cover) - 6.5f, ry + (float)cover - 4.5f, 7.0f, -1);
        }
        int tx = cx + cover + 6;
        int right = this.x + this.w - 4;
        boolean showActs = hv && !lifted;
        int ax = right;
        for (Acao ac : this.acoes(l, i, showActs)) {
            ax -= 16;
            UiTheme.Icon ic = switch (ac.tipo()) {
                default -> throw new IncompatibleClassChangeError();
                case Acao.Tipo.REMOVER, Acao.Tipo.ESQUECER -> UiTheme.Icon.CLOSE;
                case Acao.Tipo.GUARDAR -> UiTheme.Icon.PLUS;
                case Acao.Tipo.FAVORITO -> ac.ligada() ? UiTheme.Icon.HEART_FULL : UiTheme.Icon.HEART;
            };
            this.s.iconButton(g, ac.id(), ax, ry + 4.0f, 16.0f, 16.0f, ic, ac.tipo() == Acao.Tipo.GUARDAR ? 11.0f : 10.0f, ac.acao(), ac.dica(), ac.pode(), false);
            if (ac.tipo() != Acao.Tipo.FAVORITO || !ac.ligada()) continue;
            UiTheme.icon(g, UiTheme.Icon.HEART_FULL, ax + 3, ry + 7.0f, 10.0f, -45715);
        }
        String meta = l.meta();
        if (!showActs && !meta.isEmpty()) {
            int mw = font.m_92895_(meta) + (collection ? 10 : 0);
            int mx0 = ax - 4 - mw;
            g.m_280056_(font, meta, mx0, (int)ry + 9, -10196107, false);
            if (collection) {
                UiTheme.icon(g, UiTheme.Icon.MUSIC, mx0 + font.m_92895_(meta) + 1, ry + 8.0f, 9.0f, -10196107);
            }
            ax -= mw + 6;
        }
        if (collection && this.s.importBusy() && url.equals(this.s.cardUrlPending())) {
            Draw.spinner(g, ax - 8, ry + 12.0f, 5.0f, 1.6f, UiTheme.accent);
            ax -= 16;
        }
        int maxT = ax - tx - 4;
        int n = tc = current ? -920587 : Draw.mix(-2499360, -920587, a);
        if (hv && font.m_92895_(title) > maxT) {
            Draw.marquee(g, font, title, tx, (int)ry + 3, maxT, tc, 1.0f);
        } else {
            g.m_280056_(font, Draw.ellipsize(font, title, maxT), tx, (int)ry + 3, tc, false);
        }
        int sx = tx;
        UiTheme.icon(g, UiTheme.brand(src), sx, ry + 13.0f, 8.0f, -788529153);
        g.m_280056_(font, Draw.ellipsize(font, sub, ax - (sx += 10) - 4), sx, (int)ry + 14, -6051406, false);
    }

    private void drawEmpty(GuiGraphics g, Font font) {
        String b;
        String a;
        UiTheme.Icon icon;
        switch (this.tab) {
            case QUEUE: {
                icon = UiTheme.Icon.QUEUE;
                a = Component.m_237115_((String)"cinebloco.player.queue_empty").getString();
                b = Component.m_237115_((String)(this.s.canEditQueue() ? "cinebloco.player.queue_empty_hint" : "cinebloco.player.empty_ro")).getString();
                break;
            }
            case HISTORY: {
                icon = UiTheme.Icon.HISTORY;
                a = Component.m_237115_((String)"cinebloco.player.history_empty").getString();
                b = Component.m_237115_((String)"cinebloco.player.history_empty_hint").getString();
                break;
            }
            case FAVORITES: {
                icon = UiTheme.Icon.HEART;
                a = Component.m_237115_((String)"cinebloco.player.fav_empty").getString();
                b = Component.m_237115_((String)"cinebloco.player.fav_empty_hint").getString();
                break;
            }
            default: {
                if (this.s.searchBusy()) {
                    float cx = (float)this.x + (float)this.w / 2.0f;
                    float cy = (float)this.rowsY + (float)this.rowsH / 2.0f - 10.0f;
                    Draw.spinner(g, cx, cy, 11.0f, 2.5f, UiTheme.accent);
                    String t = Component.m_237110_((String)"cinebloco.player.searching", (Object[])new Object[]{this.s.searchQuery}).getString();
                    t = Draw.ellipsize(font, t, this.w - 10);
                    g.m_280056_(font, t, (int)(cx - (float)font.m_92895_(t) / 2.0f), (int)cy + 18, -6051406, false);
                    return;
                }
                icon = UiTheme.Icon.SEARCH;
                a = this.s.searchError != null ? this.s.searchError : Component.m_237115_((String)"cinebloco.player.search_empty").getString();
                b = Component.m_237115_((String)"cinebloco.player.search_hint").getString();
            }
        }
        float cx = (float)this.x + (float)this.w / 2.0f;
        float cy = (float)this.rowsY + (float)this.rowsH / 2.0f - 16.0f;
        Draw.disc(g, cx, cy, 18.0f, 0x14FFFFFF);
        UiTheme.icon(g, icon, cx - 10.0f, cy - 10.0f, 20.0f, -6051406);
        String at = Draw.ellipsize(font, a, this.w - 8);
        g.m_280056_(font, at, (int)(cx - (float)font.m_92895_(at) / 2.0f), (int)cy + 24, -920587, false);
        int ly = (int)cy + 36;
        for (FormattedCharSequence line : font.m_92923_((FormattedText)Component.m_237113_((String)b), this.w - 16)) {
            g.m_280649_(font, line, (int)(cx - (float)font.m_92724_(line) / 2.0f), ly, -10196107, false);
            ly += 10;
        }
    }

    boolean overCard(double mx, double my) {
        return this.cardShown && mx >= (double)this.cardX && mx < (double)(this.cardX + this.cardW) && my >= (double)this.cardY && my < (double)(this.cardY + this.cardH);
    }

    void areaDoCartao(boolean mostra, float cx, float cy, float cw, float ch) {
        this.cardShown = mostra;
        this.cardX = cx;
        this.cardY = cy;
        this.cardW = cw;
        this.cardH = ch;
    }

    void renderCard(GuiGraphics g) {
        if (this.s.pele != null) {
            return;
        }
        Font font = this.s.getMinecraft().f_91062_;
        boolean loading = this.s.importBusy();
        ImportResult r = this.s.card;
        String err = this.s.cardError;
        boolean bl = this.cardShown = !(!loading && r == null && err == null || this.s.field.m_94155_().isBlank() && !loading);
        if (!this.cardShown) {
            return;
        }
        this.cardW = this.s.W - 20;
        this.cardH = 44.0f;
        this.cardX = this.s.left + 10;
        this.cardY = (float)this.s.barY - this.cardH - 4.0f;
        this.s.zone("card_bg", this.cardX, this.cardY, this.cardW, this.cardH, () -> {}, null, true);
        Draw.shadow(g, this.cardX, this.cardY, this.cardW, this.cardH, 8.0f, 6, 22);
        Draw.round(g, this.cardX, this.cardY, this.cardW, this.cardH, 8.0f, -98951644);
        Draw.outline(g, this.cardX, this.cardY, this.cardW, this.cardH, 8.0f, 1.0f, 0x1FFFFFFF);
        float px = this.cardX + 7.0f;
        float py = this.cardY + 7.0f;
        if (loading) {
            MusicSource src = MusicSource.detect(this.s.cardUrlPending());
            Draw.spinner(g, px + 16.0f, py + 16.0f, 10.0f, 2.5f, UiTheme.brandColor(src));
            UiTheme.icon(g, UiTheme.brand(src), px + 11.0f, py + 11.0f, 10.0f, -1);
            String t = Component.m_237110_((String)"cinebloco.player.reading", (Object[])new Object[]{src.label}).getString();
            g.m_280056_(font, Draw.ellipsize(font, t, (int)(this.cardW - 50.0f)), (int)px + 40, (int)py + 6, -920587, false);
            Draw.dots(g, px + 41.0f, py + 24.0f, 1.6f, -6051406);
            return;
        }
        if (err != null) {
            UiTheme.icon(g, UiTheme.Icon.WARNING, px + 6.0f, py + 7.0f, 18.0f, -19129);
            int ly = (int)py + 4;
            for (FormattedCharSequence line : font.m_92923_((FormattedText)Component.m_237110_((String)"cinebloco.player.import_failed", (Object[])new Object[]{err}), (int)this.cardW - 60)) {
                if ((float)ly > this.cardY + this.cardH - 10.0f) break;
                g.m_280649_(font, line, (int)px + 32, ly, -920587, false);
                ly += 10;
            }
            this.s.iconButton(g, "card_close", this.cardX + this.cardW - 20.0f, this.cardY + 4.0f, 16.0f, 16.0f, UiTheme.Icon.CLOSE, 10.0f, () -> this.s.field.m_94144_(""), null, true, false);
            return;
        }
        int cs = 32;
        this.s.covers.draw(g, r.thumb(), px, py, cs, cs, 5.0f, 160, 255, r.collection() ? UiTheme.Icon.PLAYLIST : UiTheme.Icon.MUSIC, -14473426);
        UiTheme.icon(g, UiTheme.brand(r.source()), px + (float)cs - 9.0f, py + (float)cs - 9.0f, 11.0f, -1);
        float tx = px + (float)cs + 7.0f;
        boolean narrow = this.cardW < 300.0f;
        int btnW = narrow ? 44 : 124;
        int maxT = (int)(this.cardX + this.cardW - (float)btnW - 10.0f - tx);
        g.m_280056_(font, Draw.ellipsize(font, r.title(), maxT), (int)tx, (int)py + 4, -920587, false);
        Object sub = r.subtitle();
        if (r.collection()) {
            String n = Component.m_237110_((String)"cinebloco.player.tracks", (Object[])new Object[]{Math.max(r.total(), r.items().size())}).getString();
            Object object = sub = ((String)sub).isEmpty() ? n : (String)sub + " \u00b7 " + n;
            if (r.total() > r.items().size()) {
                sub = (String)sub + " " + Component.m_237110_((String)"cinebloco.player.first_n", (Object[])new Object[]{r.items().size()}).getString();
            }
        } else if (!r.items().isEmpty() && r.items().get(0).hintMs() > 0L) {
            sub = (String)sub + " \u00b7 " + PlayerScreen.fmt(r.items().get(0).hintMs());
        }
        g.m_280056_(font, Draw.ellipsize(font, (String)sub, maxT), (int)tx, (int)py + 16, -6051406, false);
        float bx = this.cardX + this.cardW - (float)btnW - 6.0f;
        if (narrow) {
            this.s.playDisc(g, "card_play", bx + 2.0f, py + 7.0f, 18.0f, () -> this.s.submitCard(1), (Component)Component.m_237115_((String)"cinebloco.player.play_now"), this.s.canEditQueue());
            this.s.iconButton(g, "card_queue", bx + 23.0f, py + 7.0f, 18.0f, 18.0f, UiTheme.Icon.PLUS, 12.0f, () -> this.s.submitCard(2), (Component)Component.m_237115_((String)"cinebloco.player.queue_add_tip"), this.s.canEditQueue(), false);
            return;
        }
        this.s.pillButton(g, "card_play", bx, py + 7.0f, 62.0f, 18.0f, UiTheme.Icon.PLAY, (Component)Component.m_237115_((String)"cinebloco.player.play_short"), true, () -> this.s.submitCard(1), this.s.canEditQueue());
        this.s.pillButton(g, "card_queue", bx + 66.0f, py + 7.0f, 56.0f, 18.0f, UiTheme.Icon.PLUS, (Component)Component.m_237115_((String)"cinebloco.player.queue_add"), false, () -> this.s.submitCard(2), this.s.canEditQueue());
    }

    private int rowAt(double my) {
        if (my < (double)this.rowsY || my >= (double)(this.rowsY + this.rowsH)) {
            return -1;
        }
        int i = (int)((my - (double)this.rowsY + (double)this.scroll.get()) / (double)this.ROW);
        return i >= 0 && i < this.count() ? i : -1;
    }

    boolean mouseClicked(double mx, double my, int button) {
        if (this.s.zoneAt(mx, my) != null || this.overCard(mx, my)) {
            return false;
        }
        if (mx < (double)this.x || mx >= (double)(this.x + this.w) || my < (double)this.rowsY || my >= (double)(this.rowsY + this.rowsH)) {
            return false;
        }
        int i = this.rowAt(my);
        if (i < 0) {
            return true;
        }
        if (button == 1) {
            return true;
        }
        this.pressIndex = i;
        this.pressY = my;
        this.dragY = my;
        this.dragging = false;
        this.dropIndex = i;
        return true;
    }

    boolean mouseDragged(double mx, double my, int button) {
        boolean canDrag;
        if (this.pressIndex < 0) {
            return false;
        }
        this.dragY = my;
        boolean bl = canDrag = this.tab == Tab.QUEUE && this.s.canEditQueue() && !this.s.tape();
        if (!this.dragging && canDrag && Math.abs(my - this.pressY) > 4.0) {
            this.dragging = true;
        }
        if (this.dragging) {
            int n = this.count();
            int to = (int)Math.floor((my - (double)this.rowsY + (double)this.scroll.get()) / (double)this.ROW);
            this.dropIndex = Math.max(0, Math.min(n - 1, to));
            if (my < (double)(this.rowsY + 12)) {
                this.scrollTarget -= 6.0f;
            } else if (my > (double)(this.rowsY + this.rowsH - 12)) {
                this.scrollTarget += 6.0f;
            }
        }
        return true;
    }

    boolean mouseReleased(double mx, double my, int button) {
        if (this.pressIndex < 0) {
            return false;
        }
        int i = this.pressIndex;
        this.pressIndex = -1;
        if (this.dragging) {
            this.dragging = false;
            if (this.dropIndex >= 0 && this.dropIndex != i) {
                this.s.move(i, this.dropIndex);
                this.s.click();
            }
            this.dropIndex = -1;
            return true;
        }
        if (this.rowAt(my) != i) {
            return true;
        }
        this.s.click();
        this.activate(i, 1);
        return true;
    }

    private void activate(int i, int intent) {
        switch (this.tab) {
            case QUEUE: {
                if (this.s.fita() || !this.s.canControlPlayback() && !this.s.canEditQueue()) break;
                this.s.playAt(i);
                break;
            }
            case HISTORY: {
                this.s.openEntry(this.history.get(i), intent);
                break;
            }
            case FAVORITES: {
                this.s.openEntry(this.favorites.get(i), intent);
                break;
            }
            case SEARCH: {
                YtDlp.SearchHit h = this.s.searchHits.get(i);
                MediaItem it = new MediaItem(h.url(), h.title(), h.durationMs(), YtDlp.knownThumb(h.url()), "youtube");
                if (intent == 2) {
                    this.s.enqueue(List.of(it));
                    break;
                }
                this.s.playNow(List.of(it), false);
            }
        }
    }

    boolean mouseScrolled(double mx, double my, double delta) {
        if (mx < (double)this.x || mx >= (double)(this.x + this.w + 6) || my < (double)this.y || my >= (double)(this.y + this.h)) {
            return false;
        }
        this.scrollTarget -= (float)delta * (float)this.ROW * 2.0f;
        return true;
    }

    boolean keyPressed(int key) {
        if (key == 267) {
            this.scrollTarget += (float)this.rowsH;
            return true;
        }
        if (key == 266) {
            this.scrollTarget -= (float)this.rowsH;
            return true;
        }
        return false;
    }

    @Nullable
    Tab tab() {
        return this.tab;
    }

    static enum Tab {
        SEARCH,
        QUEUE,
        HISTORY,
        FAVORITES;

    }

    record Linha(@Nullable MediaItem item, @Nullable MediaLibrary.Entry entry, @Nullable YtDlp.SearchHit hit, String url, String thumb, String title, String sub, long dur, MusicSource src, boolean fav, boolean collection, int count) {
        String meta() {
            return this.collection ? String.valueOf(this.count) : (this.dur > 0L ? PlayerScreen.fmt(this.dur) : "");
        }
    }

    record Acao(String id, Tipo tipo, Runnable acao, Component dica, boolean pode, boolean ligada) {

        static enum Tipo {
            REMOVER,
            ESQUECER,
            GUARDAR,
            FAVORITO;

        }
    }
}

