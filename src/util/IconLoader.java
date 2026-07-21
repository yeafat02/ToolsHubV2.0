package util;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.Image;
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
                    images.add(ImageIO.read(in));
                    continue;
                }
            } catch (Exception ignore) {}

            try {
                File file = new File("icons", baseName + "-" + size + ".png");
                if (file.isFile()) {
                    ImageIcon icon = new ImageIcon(file.getAbsolutePath());
                    if (icon.getIconWidth() > 0) {
                        images.add(icon.getImage());
                    }
                }
            } catch (Exception ignore) {}
        }

        return images;
    }
}
