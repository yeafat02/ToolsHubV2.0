package util;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public final class IconLoader {
    private static final int[] SIZES = {16, 32, 48, 64, 128, 256};

    private IconLoader() {}

    public static List<Image> loadSwing(String baseName) {
        List<Image> images = new ArrayList<>();
        ClassLoader classLoader = IconLoader.class.getClassLoader();

        for (int size : SIZES) {
            String resourcePath = "icons/" + baseName + "-" + size + ".png";
            try (InputStream in = classLoader.getResourceAsStream(resourcePath)) {
                if (in != null) {
                    BufferedImage source = ImageIO.read(in);
                    if (source != null) images.add(scale(source, size));
                    continue;
                }
            } catch (Exception ignore) {}

            try {
                File file = new File("icons", baseName + "-" + size + ".png");
                if (file.isFile()) {
                    BufferedImage source = ImageIO.read(file);
                    if (source != null) images.add(scale(source, size));
                }
            } catch (Exception ignore) {}
        }

        return images;
    }

    private static BufferedImage scale(BufferedImage source, int size) {
        BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        var graphics = scaled.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.drawImage(source, 0, 0, size, size, null);
        } finally {
            graphics.dispose();
        }
        return scaled;
    }
}
