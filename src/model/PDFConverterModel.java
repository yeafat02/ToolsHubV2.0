package model;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class PDFConverterModel {

    private static final int FRAME_PADDING = 8;
    private static final int CROP_WHITE_THRESHOLD = 250;
    private static final int CROP_MARGIN = 12;
    private static final int RENDER_DPI = 600; // 300-800 typical
    private static final String OUTPUT_NAME = "idlebelowelogo2.png";

    public File[] listPdfFiles(File inputDir) {
        File[] files = inputDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".pdf"));
        return files == null ? new File[0] : files;
    }

    public File convertOne(File pdfFile, File outBaseDir, int targetWidth, int targetHeight) {
        try {
            String baseName = pdfFile.getName().replaceFirst("(?i)\\.pdf$", "");
            File outDir = new File(outBaseDir, baseName);
            if (!outDir.exists() && !outDir.mkdirs()) {
                throw new RuntimeException("Cannot create output dir: " + outDir.getAbsolutePath());
            }

            try (PDDocument doc = Loader.loadPDF(pdfFile)) {
                PDFRenderer renderer = new PDFRenderer(doc);
                BufferedImage page = renderer.renderImageWithDPI(0, RENDER_DPI);

                BufferedImage cropped = autoCropToContent(page, CROP_WHITE_THRESHOLD, CROP_MARGIN);
                BufferedImage finalImg = resizeWithPadding(cropped, targetWidth, targetHeight, FRAME_PADDING);

                File outFile = new File(outDir, OUTPUT_NAME);
                ImageIO.write(finalImg, "png", outFile);
                return outFile;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    private BufferedImage resizeWithPadding(BufferedImage src, int width, int height, int padding) {
        int contentW = Math.max(1, width - 2 * padding);
        int contentH = Math.max(1, height - 2 * padding);
        double scale = Math.min(contentW / (double) src.getWidth(), contentH / (double) src.getHeight());
        int w = Math.max(1, (int) Math.round(src.getWidth() * scale));
        int h = Math.max(1, (int) Math.round(src.getHeight() * scale));

        BufferedImage canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = canvas.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        int x = padding + (contentW - w) / 2;
        int y = padding + (contentH - h) / 2;
        g.drawImage(src, x, y, w, h, null);
        g.dispose();
        return canvas;
    }

    private BufferedImage autoCropToContent(BufferedImage img, int whiteThreshold, int margin) {
        int w = img.getWidth();
        int h = img.getHeight();
        int minX = w;
        int minY = h;
        int maxX = -1;
        int maxY = -1;

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >>> 16) & 0xff;
                int g = (rgb >>> 8) & 0xff;
                int b = rgb & 0xff;
                boolean isWhite = (r >= whiteThreshold && g >= whiteThreshold && b >= whiteThreshold);
                if (!isWhite) {
                    if (x < minX) minX = x;
                    if (y < minY) minY = y;
                    if (x > maxX) maxX = x;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (maxX < minX || maxY < minY) {
            return img;
        }

        minX = Math.max(0, minX - margin);
        minY = Math.max(0, minY - margin);
        maxX = Math.min(w - 1, maxX + margin);
        maxY = Math.min(h - 1, maxY + margin);

        int cw = maxX - minX + 1;
        int ch = maxY - minY + 1;
        BufferedImage sub = img.getSubimage(minX, minY, cw, ch);

        BufferedImage out = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = out.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, cw, ch);
        g2.drawImage(sub, 0, 0, null);
        g2.dispose();
        return out;
    }
}
