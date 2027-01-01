/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.NativeImage
 *  com.mojang.blaze3d.platform.NativeImage$Format
 */
package dev.cinebloco.client.media;

import com.mojang.blaze3d.platform.NativeImage;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

public final class ImageDecoder {
    private static final long MAX_TOTAL_PIXELS = 0x1800000L;
    private static final int MAX_FRAMES = 400;

    private ImageDecoder() {
    }

    public static ImageData decode(byte[] bytes, int maxSide) throws IOException {
        BufferedImage img;
        if (bytes.length >= 3 && bytes[0] == 71 && bytes[1] == 73 && bytes[2] == 70) {
            try {
                ImageData gif = ImageDecoder.decodeGif(bytes, maxSide);
                if (gif != null) {
                    return gif;
                }
            }
            catch (Error | Exception gif) {
                // empty catch block
            }
        }
        if ((img = ImageIO.read(new ByteArrayInputStream(bytes))) == null) {
            throw new IOException("formato de imagem n\u00e3o suportado");
        }
        img = ImageDecoder.fit(img, maxSide);
        return new ImageData(img.getWidth(), img.getHeight(), new NativeImage[]{ImageDecoder.toNative(img)}, new int[]{0}, 0);
    }

    private static ImageData decodeGif(byte[] bytes, int maxSide) throws IOException {
        try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes));){
            double scale;
            double pixels;
            Node lsd;
            Iterator<ImageReader> it = ImageIO.getImageReadersByFormatName("gif");
            if (!it.hasNext()) {
                ImageData imageData = null;
                return imageData;
            }
            ImageReader reader = it.next();
            reader.setInput(in, false);
            int count = Math.min(400, reader.getNumImages(true));
            if (count <= 1) {
                ImageData imageData = null;
                return imageData;
            }
            int sw = 0;
            int sh = 0;
            IIOMetadata stream = reader.getStreamMetadata();
            if (stream != null && (lsd = ImageDecoder.child(stream.getAsTree("javax_imageio_gif_stream_1.0"), "LogicalScreenDescriptor")) != null) {
                sw = ImageDecoder.attrInt(lsd, "logicalScreenWidth", 0);
                sh = ImageDecoder.attrInt(lsd, "logicalScreenHeight", 0);
            }
            BufferedImage first = reader.read(0);
            if (sw <= 0 || sh <= 0) {
                sw = first.getWidth();
                sh = first.getHeight();
            }
            if ((pixels = (double)sw * (double)sh * (double)count * (scale = Math.min(1.0, (double)maxSide / (double)Math.max(sw, sh))) * scale) > 2.5165824E7) {
                scale *= Math.sqrt(2.5165824E7 / pixels);
            }
            int ow = Math.max(1, (int)Math.round((double)sw * scale));
            int oh = Math.max(1, (int)Math.round((double)sh * scale));
            BufferedImage canvas = new BufferedImage(sw, sh, 2);
            ArrayList<NativeImage> frames = new ArrayList<NativeImage>();
            ArrayList<Integer> delays = new ArrayList<Integer>();
            int total = 0;
            for (int i = 0; i < count; ++i) {
                BufferedImage frame = i == 0 ? first : reader.read(i);
                Node root = reader.getImageMetadata(i).getAsTree("javax_imageio_gif_image_1.0");
                Node desc = ImageDecoder.child(root, "ImageDescriptor");
                Node gce = ImageDecoder.child(root, "GraphicControlExtension");
                int x = desc == null ? 0 : ImageDecoder.attrInt(desc, "imageLeftPosition", 0);
                int y = desc == null ? 0 : ImageDecoder.attrInt(desc, "imageTopPosition", 0);
                String disposal = gce == null ? "none" : ImageDecoder.attrStr(gce, "disposalMethod", "none");
                int delay = gce == null ? 10 : ImageDecoder.attrInt(gce, "delayTime", 10);
                int delayMs = delay <= 1 ? 100 : delay * 10;
                BufferedImage before = disposal.equals("restoreToPrevious") ? ImageDecoder.copy(canvas) : null;
                Graphics2D g = canvas.createGraphics();
                g.drawImage((Image)frame, x, y, null);
                g.dispose();
                frames.add(ImageDecoder.toNative(ImageDecoder.scaleTo(canvas, ow, oh)));
                delays.add(delayMs);
                total += delayMs;
                if (disposal.equals("restoreToBackgroundColor")) {
                    Graphics2D c = canvas.createGraphics();
                    c.setComposite(AlphaComposite.Clear);
                    c.fillRect(x, y, frame.getWidth(), frame.getHeight());
                    c.dispose();
                    continue;
                }
                if (before == null) continue;
                canvas = before;
            }
            reader.dispose();
            ImageData imageData = new ImageData(ow, oh, (NativeImage[])frames.toArray(NativeImage[]::new), delays.stream().mapToInt(Integer::intValue).toArray(), total);
            return imageData;
        }
    }

    private static BufferedImage fit(BufferedImage img, int maxSide) {
        int h;
        int w = img.getWidth();
        if (Math.max(w, h = img.getHeight()) <= maxSide) {
            return img;
        }
        double s = (double)maxSide / (double)Math.max(w, h);
        return ImageDecoder.scaleTo(img, Math.max(1, (int)((double)w * s)), Math.max(1, (int)((double)h * s)));
    }

    private static BufferedImage scaleTo(BufferedImage img, int w, int h) {
        if (img.getWidth() == w && img.getHeight() == h) {
            return img;
        }
        BufferedImage out = new BufferedImage(w, h, 2);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(img, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    private static BufferedImage copy(BufferedImage src) {
        BufferedImage c = new BufferedImage(src.getWidth(), src.getHeight(), 2);
        Graphics2D g = c.createGraphics();
        g.drawImage((Image)src, 0, 0, null);
        g.dispose();
        return c;
    }

    static NativeImage toNative(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        int[] argb = img.getRGB(0, 0, w, h, null, 0, w);
        NativeImage n = new NativeImage(NativeImage.Format.RGBA, w, h, false);
        for (int y = 0; y < h; ++y) {
            int row = y * w;
            for (int x = 0; x < w; ++x) {
                int c = argb[row + x];
                n.m_84988_(x, y, c & 0xFF00FF00 | c >> 16 & 0xFF | (c & 0xFF) << 16);
            }
        }
        return n;
    }

    private static Node child(Node parent, String name) {
        if (parent == null) {
            return null;
        }
        for (Node n = parent.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (!name.equals(n.getNodeName())) continue;
            return n;
        }
        return null;
    }

    private static int attrInt(Node n, String name, int def) {
        try {
            return Integer.parseInt(ImageDecoder.attrStr(n, name, String.valueOf(def)));
        }
        catch (NumberFormatException e) {
            return def;
        }
    }

    private static String attrStr(Node n, String name, String def) {
        NamedNodeMap attrs = n.getAttributes();
        Node a = attrs == null ? null : attrs.getNamedItem(name);
        return a == null ? def : a.getNodeValue();
    }

    public record ImageData(int width, int height, NativeImage[] frames, int[] delaysMs, int totalMs) implements AutoCloseable
    {
        public boolean animated() {
            return this.frames.length > 1 && this.totalMs > 0;
        }

        @Override
        public void close() {
            for (NativeImage f : this.frames) {
                f.close();
            }
        }
    }
}

