package com.perafone.calls;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.cinebloco.client.peraos.App;
import dev.cinebloco.client.peraos.Tela;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import java.io.Reader;
import java.io.Writer;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** A locally saved short-video link feed inside PeraOS. */
public final class PerafoneClipsApp extends App {
    private static final int WHITE = 0xFFFFFFFF;
    private static final int MUTED = 0xFF9EB0C2;
    private static final int BLUE = 0xFF347DB5;
    private static final int PINK = 0xFFFE2C55;
    private static final int PANEL = 0xFF172330;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private enum Screen { FEED, COMPOSE, COMMENTS, COMMENT_INPUT }

    private static Store store = new Store();
    private static boolean loaded;

    private Screen screen = Screen.FEED;
    private boolean followingTab;
    private int postIndex;
    private int commentScroll;
    private int viewX, viewY, viewW, viewH;
    private float swipeY;
    private String draft = "";
    private String notice = "";

    @Override public String id() { return "perafone_clips"; }
    @Override public String nome() { return "Clips"; }
    @Override public ResourceLocation icone() {
        return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID, "textures/app/icons/clips.png");
    }
    @Override public int fundo() { return 0xFF0D141C; }
    @Override public boolean barraEscura() { return true; }

    @Override public void abriu() { loadStore(); }

    @Override
    public void desenhar(Tela t, int x, int y, int w, int h, int mouseX, int mouseY, float partialTick) {
        loadStore();
        viewX = x;
        viewY = y;
        viewW = w;
        viewH = h;
        int pad = Math.max(4, w / 22);

        t.texto("Clips", x + pad, y + 8, WHITE, 1.0F);
        t.texto("Saved on this computer", x + pad, y + 20, MUTED, 0.68F);
        if (screen == Screen.FEED) {
            t.arred(x + w - pad - 27, y + 5, 27, 23, 5, PINK);
            t.meioDe("+", x + w - pad - 27, y + 11, 27, WHITE, 1.0F, false);
        }
        t.ret(x + pad, y + 31, Math.max(1, w - pad * 2), 1, 0xFF344657);

        if (screen == Screen.COMPOSE) {
            drawCompose(t, x, y, w, h, pad);
        } else if (screen == Screen.COMMENTS || screen == Screen.COMMENT_INPUT) {
            drawComments(t, x, y, w, h, pad);
        } else {
            drawFeed(t, x, y, w, h, pad);
        }
    }

    private void drawFeed(Tela t, int x, int y, int w, int h, int pad) {
        int tabY = y + 37;
        int tabW = Math.max(1, (w - pad * 2 - 4) / 2);
        tab(t, x + pad, tabY, tabW, 21, "For You", !followingTab);
        tab(t, x + pad + tabW + 4, tabY, tabW, 21, "Following", followingTab);

        List<Post> posts = visiblePosts();
        postIndex = posts.isEmpty() ? 0 : Math.min(postIndex, posts.size() - 1);
        int cardX = x + pad;
        int cardY = y + 64;
        int cardW = Math.max(1, w - pad * 2);
        int cardH = Math.max(62, h - 111);
        t.arred(cardX, cardY, cardW, cardH, 6, 0xFF111B25);

        if (posts.isEmpty()) {
            t.meioDe(followingTab ? "No followed clips yet" : "Your feed is empty",
                    cardX, cardY + cardH * 0.37F, cardW, WHITE, 0.82F, false);
            t.meioDe("Tap + to add a video link", cardX, cardY + cardH * 0.53F,
                    cardW, 0xFF9FC8FF, 0.72F, false);
            t.meioDe("Links open in your browser", cardX, cardY + cardH * 0.68F,
                    cardW, MUTED, 0.66F, false);
        } else {
            Post post = posts.get(postIndex);
            drawPost(t, post, cardX, cardY, cardW, cardH);
        }

        int footerY = y + h - 31;
        t.arred(x + pad, footerY, 24, 22, 4, 0xFF263746);
        t.meioDe("‹", x + pad, footerY + 7, 24, WHITE, 0.9F, false);
        String counter = posts.isEmpty() ? "0 clips" : (postIndex + 1) + "/" + posts.size();
        t.meioDe(counter, x + pad + 24, footerY + 7, Math.max(1, w - pad * 2 - 48),
                MUTED, 0.7F, false);
        t.arred(x + w - pad - 24, footerY, 24, 22, 4, 0xFF263746);
        t.meioDe("›", x + w - pad - 24, footerY + 7, 24, WHITE, 0.9F, false);
        if (!notice.isBlank()) t.texto(shortText(notice, Math.max(8, (w - pad * 2) / 5)),
                x + pad, footerY - 10, 0xFFFFD78A, 0.65F);
    }

    private void drawPost(Tela t, Post post, int x, int y, int w, int h) {
        t.arred(x + 3, y + 3, w - 6, h - 6, 5, 0xFF20243A);
        t.ret(x + 5, y + 7, Math.max(2, w / 6), 3, 0xFF25F4EE);
        t.ret(x + w - Math.max(7, w / 6) - 5, y + 7, Math.max(2, w / 6), 3, PINK);
        t.meioDe("▶", x + 3, y + h * 0.35F, w - 6, WHITE,
                Math.min(2.2F, w / 48.0F), false);
        t.meioDe("SHORT VIDEO", x + 3, y + h * 0.48F, w - 6, 0xFFCFD8E3, 0.65F, false);

        int actionsX = x + w - 29;
        int actionTop = y + 12;
        smallAction(t, actionsX, actionTop, "♥", liked(post) ? PINK : 0xFF394B5D);
        t.meioDe(shortText(String.valueOf(post.likes), 4), actionsX, actionTop + 20, 24,
                WHITE, 0.56F, false);
        smallAction(t, actionsX, actionTop + 29, following(post.creator) ? "✓" : "+", BLUE);
        smallAction(t, actionsX, actionTop + 55, "…", 0xFF485A6C);

        int textX = x + 8;
        int textW = Math.max(8, w - 43);
        int base = y + h - 56;
        t.texto("@" + shortText(post.creator, Math.max(6, textW / 5)), textX, base,
                WHITE, 0.76F);
        t.texto(shortText(post.caption, Math.max(9, textW / 5)), textX, base + 13,
                0xFFE7EDF4, 0.68F);
        t.texto("#Minecraft  ·  " + (post.comments == null ? 0 : post.comments.size()) + " comments",
                textX, base + 25, 0xFFB7C6D5, 0.58F);

        int openW = Math.max(38, Math.min(54, w - 40));
        t.arred(x + 6, y + h - 16, openW, 13, 3, PINK);
        t.meioDe("Watch", x + 6, y + h - 13, openW, WHITE, 0.62F, false);
        if (post.url == null || post.url.isBlank()) {
            t.texto("No link", x + openW + 11, y + h - 13, MUTED, 0.55F);
        }
    }

    private void drawCompose(Tela t, int x, int y, int w, int h, int pad) {
        t.texto("Add a clip", x + pad, y + 42, 0xFF9FC8FF, 0.85F);
        t.texto("Paste a link to a short video", x + pad, y + 61, MUTED, 0.68F);
        t.arred(x + pad, y + 76, w - pad * 2, 43, 5, PANEL);
        String shown = draft.isEmpty() ? "creator | caption | https://..." : draft;
        t.texto(shortText(shown, Math.max(8, (w - pad * 2 - 10) / 5)),
                x + pad + 5, y + 88, draft.isEmpty() ? MUTED : WHITE, 0.68F);
        t.texto("Example: Alex | parkour! | https://...", x + pad, y + 130,
                0xFFB7C6D5, 0.62F);
        t.texto("Press Enter to save", x + pad, y + 147, MUTED, 0.68F);
        t.texto("The video opens in your browser.", x + pad, y + 164, MUTED, 0.62F);
        if (!notice.isBlank()) t.texto(shortText(notice, Math.max(8, (w - pad * 2) / 5)),
                x + pad, y + h - 26, 0xFFFFD78A, 0.64F);
    }

    private void drawComments(Tela t, int x, int y, int w, int h, int pad) {
        Post post = currentPost();
        t.texto("‹  Comments", x + pad, y + 42, 0xFF9FC8FF, 0.85F);
        if (post == null) {
            t.texto("Add a clip first", x + pad, y + 70, MUTED, 0.72F);
            return;
        }
        if (screen == Screen.COMMENT_INPUT) {
            t.texto("Write a comment", x + pad, y + 70, MUTED, 0.72F);
            t.arred(x + pad, y + 85, w - pad * 2, 38, 5, PANEL);
            t.texto(shortText(draft.isEmpty() ? "Type here..." : draft,
                    Math.max(8, (w - pad * 2 - 10) / 5)), x + pad + 5, y + 98,
                    draft.isEmpty() ? MUTED : WHITE, 0.68F);
            t.texto("Enter to post  ·  Esc to cancel", x + pad, y + 132, MUTED, 0.62F);
            return;
        }

        List<String> comments = post.comments == null ? List.of() : post.comments;
        int top = y + 61;
        int rowH = 17;
        int capacity = Math.max(1, (h - 116) / rowH);
        commentScroll = Math.min(commentScroll, Math.max(0, comments.size() - capacity));
        if (comments.isEmpty()) {
            t.texto("No comments yet", x + pad, top, MUTED, 0.72F);
        } else {
            for (int i = commentScroll; i < Math.min(comments.size(), commentScroll + capacity); i++) {
                t.texto(shortText(comments.get(i), Math.max(8, (w - pad * 2) / 5)),
                        x + pad, top + (i - commentScroll) * rowH, WHITE, 0.63F);
            }
        }
        int buttonY = y + h - 32;
        t.arred(x + pad, buttonY, w - pad * 2, 23, 4, BLUE);
        t.meioDe("Add comment", x + pad, buttonY + 7, w - pad * 2, WHITE, 0.7F, false);
    }

    private void tab(Tela t, int x, int y, int w, int h, String label, boolean selected) {
        t.arred(x, y, w, h, 4, selected ? BLUE : 0xFF253442);
        t.meioDe(label, x, y + 7, w, WHITE, 0.66F, false);
    }

    private void smallAction(Tela t, int x, int y, String label, int color) {
        t.arred(x, y, 24, 18, 4, color);
        t.meioDe(label, x, y + 5, 24, WHITE, 0.7F, false);
    }

    @Override
    public boolean toque(int tx, int ty) {
        int pad = Math.max(4, viewW / 22);
        if (screen == Screen.FEED && hit(tx, ty, viewX + viewW - pad - 30, viewY + 4, 30, 25)) {
            screen = Screen.COMPOSE;
            draft = "";
            notice = "";
            return true;
        }

        if (screen == Screen.COMPOSE) return false;
        if (screen == Screen.COMMENT_INPUT) return false;
        if (screen == Screen.COMMENTS) {
            if (hit(tx, ty, viewX + pad, viewY + 37, viewW - pad * 2, 24)) {
                screen = Screen.FEED;
                return true;
            }
            if (hit(tx, ty, viewX + pad, viewY + viewH - 34, viewW - pad * 2, 27)) {
                screen = Screen.COMMENT_INPUT;
                draft = "";
                return true;
            }
            return false;
        }

        int tabY = viewY + 37;
        int tabW = Math.max(1, (viewW - pad * 2 - 4) / 2);
        if (hit(tx, ty, viewX + pad, tabY, tabW, 21)) {
            followingTab = false;
            postIndex = 0;
            return true;
        }
        if (hit(tx, ty, viewX + pad + tabW + 4, tabY, tabW, 21)) {
            followingTab = true;
            postIndex = 0;
            return true;
        }

        int footerY = viewY + viewH - 31;
        if (hit(tx, ty, viewX + pad, footerY, 24, 22)) {
            movePost(-1);
            return true;
        }
        if (hit(tx, ty, viewX + viewW - pad - 24, footerY, 24, 22)) {
            movePost(1);
            return true;
        }

        Post post = currentPost();
        if (post == null) return false;
        int cardX = viewX + pad;
        int cardY = viewY + 64;
        int cardW = viewW - pad * 2;
        int cardH = Math.max(62, viewH - 111);
        int actionX = cardX + cardW - 29;
        int actionTop = cardY + 12;
        if (hit(tx, ty, actionX, actionTop, 24, 28)) {
            toggleLike(post);
            return true;
        }
        if (hit(tx, ty, actionX, actionTop + 29, 24, 22)) {
            toggleFollow(post.creator);
            return true;
        }
        if (hit(tx, ty, actionX, actionTop + 55, 24, 22)) {
            screen = Screen.COMMENTS;
            commentScroll = 0;
            return true;
        }
        int openW = Math.max(38, Math.min(54, cardW - 40));
        if (hit(tx, ty, cardX + 6, cardY + cardH - 18, openW, 17)) {
            openPost(post);
            return true;
        }
        return false;
    }

    @Override
    public boolean arrastou(int mouseX, int mouseY, float deltaX, float deltaY) {
        if (screen == Screen.FEED) {
            swipeY += deltaY;
            return true;
        }
        return false;
    }

    @Override
    public boolean soltou(int mouseX, int mouseY, float delta) {
        if (screen == Screen.FEED && Math.abs(swipeY) > 12) {
            movePost(swipeY < 0 ? 1 : -1);
            swipeY = 0;
            return true;
        }
        swipeY = 0;
        return false;
    }

    @Override
    public boolean rolou(int mouseX, int mouseY, double delta) {
        if (screen == Screen.FEED && delta != 0) {
            movePost(delta < 0 ? 1 : -1);
            return true;
        }
        if (screen == Screen.COMMENTS && delta != 0) {
            commentScroll = Math.max(0, commentScroll + (delta < 0 ? 1 : -1));
            return true;
        }
        return false;
    }

    @Override
    public boolean tecla(int key, int scanCode, int modifiers) {
        if (screen == Screen.COMPOSE || screen == Screen.COMMENT_INPUT) {
            if (key == 257) {
                if (screen == Screen.COMPOSE) savePost();
                else saveComment();
                return true;
            }
            if (key == 259 && !draft.isEmpty()) {
                draft = draft.substring(0, draft.length() - 1);
                return true;
            }
            if (key == 256) {
                screen = screen == Screen.COMPOSE ? Screen.FEED : Screen.COMMENTS;
                draft = "";
                return true;
            }
            return false;
        }
        if (key == 256 && screen == Screen.COMMENTS) {
            screen = Screen.FEED;
            return true;
        }
        if (screen == Screen.FEED && (key == 264 || key == 265)) {
            movePost(key == 264 ? 1 : -1);
            return true;
        }
        return false;
    }

    @Override
    public boolean caractere(char character, int modifiers) {
        if (screen != Screen.COMPOSE && screen != Screen.COMMENT_INPUT) return false;
        int limit = screen == Screen.COMPOSE ? 420 : 180;
        if (!Character.isISOControl(character) && draft.length() < limit) draft += character;
        return true;
    }

    @Override public boolean digitando() {
        return screen == Screen.COMPOSE || screen == Screen.COMMENT_INPUT;
    }

    @Override
    public boolean voltar() {
        if (screen == Screen.COMPOSE) {
            screen = Screen.FEED;
            draft = "";
            return true;
        }
        if (screen == Screen.COMMENT_INPUT) {
            screen = Screen.COMMENTS;
            draft = "";
            return true;
        }
        if (screen == Screen.COMMENTS) {
            screen = Screen.FEED;
            return true;
        }
        return false;
    }

    private void savePost() {
        String[] parts = draft.split("\\|", 3);
        String creator;
        String caption;
        String url;
        if (parts.length >= 3) {
            creator = parts[0].strip();
            caption = parts[1].strip();
            url = parts[2].strip();
        } else if (parts.length == 2) {
            creator = currentPlayerName();
            caption = parts[0].strip();
            url = parts[1].strip();
        } else {
            notice = "Use: creator | caption | video URL";
            return;
        }
        if (creator.isBlank()) creator = currentPlayerName();
        if (caption.isBlank() || !isWebUrl(url)) {
            notice = "Add a caption and a valid http(s) link";
            return;
        }

        Post post = new Post();
        post.id = Long.toString(System.currentTimeMillis());
        post.creator = creator;
        post.caption = caption;
        post.url = url;
        store.posts.add(0, post);
        saveStore();
        followingTab = false;
        postIndex = 0;
        screen = Screen.FEED;
        draft = "";
        notice = "Clip link saved";
    }

    private void saveComment() {
        Post post = currentPost();
        String text = draft.strip();
        if (post == null || text.isEmpty()) {
            notice = "Write a comment first";
            return;
        }
        if (post.comments == null) post.comments = new ArrayList<>();
        post.comments.add(currentPlayerName() + ": " + text);
        saveStore();
        screen = Screen.COMMENTS;
        draft = "";
        commentScroll = Math.max(0, post.comments.size() - 1);
    }

    private void toggleLike(Post post) {
        if (post.likedBy == null) post.likedBy = new HashSet<>();
        String player = currentPlayerName().toLowerCase(Locale.ROOT);
        if (!post.likedBy.add(player)) post.likedBy.remove(player);
        post.likes = post.likedBy.size();
        saveStore();
    }

    private void toggleFollow(String creator) {
        String key = creator.toLowerCase(Locale.ROOT);
        if (!store.following.add(key)) store.following.remove(key);
        saveStore();
    }

    private void openPost(Post post) {
        if (!isWebUrl(post.url)) {
            notice = "This post has no video link";
            return;
        }
        try {
            Util.getPlatform().openUri(URI.create(post.url));
            notice = "Opened video link in your browser";
        } catch (RuntimeException exception) {
            notice = "Could not open that video link";
        }
    }

    private void movePost(int direction) {
        List<Post> posts = visiblePosts();
        if (posts.isEmpty()) return;
        postIndex = Math.floorMod(postIndex + direction, posts.size());
        notice = "";
    }

    private List<Post> visiblePosts() {
        loadStore();
        if (!followingTab) return store.posts;
        String me = currentPlayerName().toLowerCase(Locale.ROOT);
        return store.posts.stream().filter(post -> post.creator != null &&
                (store.following.contains(post.creator.toLowerCase(Locale.ROOT)) ||
                        post.creator.equalsIgnoreCase(me))).toList();
    }

    private Post currentPost() {
        List<Post> posts = visiblePosts();
        return posts.isEmpty() || postIndex >= posts.size() ? null : posts.get(Math.max(0, postIndex));
    }

    private boolean liked(Post post) {
        return post.likedBy != null && post.likedBy.contains(currentPlayerName().toLowerCase(Locale.ROOT));
    }

    private boolean following(String creator) {
        return creator != null && store.following.contains(creator.toLowerCase(Locale.ROOT));
    }

    private static String currentPlayerName() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player == null ? "Player" : mc.player.getGameProfile().getName();
    }

    private static boolean isWebUrl(String value) {
        try {
            URI uri = URI.create(value);
            return uri.getHost() != null && ("http".equalsIgnoreCase(uri.getScheme()) ||
                    "https".equalsIgnoreCase(uri.getScheme()));
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private static Path storeFile() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config")
                .resolve("perafone_connect").resolve("clips.json");
    }

    private static void loadStore() {
        if (loaded) return;
        loaded = true;
        Path path = storeFile();
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                Store saved = GSON.fromJson(reader, Store.class);
                if (saved != null) store = saved;
            } catch (Exception ignored) {
                store = new Store();
            }
        }
        if (store.posts == null) store.posts = new ArrayList<>();
        if (store.following == null) store.following = new HashSet<>();
        for (Post post : store.posts) {
            if (post.comments == null) post.comments = new ArrayList<>();
            if (post.likedBy == null) post.likedBy = new HashSet<>();
            if (post.likes < post.likedBy.size()) post.likes = post.likedBy.size();
        }
    }

    private static void saveStore() {
        try {
            Path path = storeFile();
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(store, writer);
            }
        } catch (Exception ignored) {
            // Keep the app usable when the config folder cannot be written.
        }
    }

    private static String shortText(String value, int max) {
        if (value == null || max < 1) return "";
        return value.length() <= max ? value : (max <= 3 ? value.substring(0, max) :
                value.substring(0, max - 1) + "…");
    }

    private static boolean hit(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static final class Store {
        List<Post> posts = new ArrayList<>();
        Set<String> following = new HashSet<>();
    }

    private static final class Post {
        String id = "";
        String creator = "";
        String caption = "";
        String url = "";
        int likes;
        List<String> comments = new ArrayList<>();
        Set<String> likedBy = new HashSet<>();
    }
}
