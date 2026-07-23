package com.pdfqrtemplate.model;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Performs PDF text extraction, QR cropping, template composition, and PNG
 * output for the PDF QR Template Generator.
 */
public final class PdfQrTemplateModel {

    private static final String PDF_EXTENSION = ".pdf";
    private static final String PNG_FORMAT = "png";
    private static final int FIRST_PAGE_INDEX = 0;

    private final PdfQrTemplateConfig config;

    /**
     * Creates a model with the sample-calibrated default configuration.
     */
    public PdfQrTemplateModel() {
        this(new PdfQrTemplateConfig());
    }

    /**
     * Creates a model with the supplied rendering configuration.
     *
     * @param config immutable rendering configuration
     */
    public PdfQrTemplateModel(PdfQrTemplateConfig config) {
        this.config = Objects.requireNonNull(config, "config");
    }

    /**
     * Returns the configuration used by this model.
     *
     * @return immutable configuration
     */
    public PdfQrTemplateConfig getConfig() {
        return config;
    }

    /**
     * Lists top-level PDF files in deterministic, case-insensitive filename
     * order.
     *
     * @param inputDirectory directory to inspect
     * @return sorted PDF paths, or an empty list when no PDFs exist
     * @throws IOException if the directory cannot be inspected
     */
    public List<Path> listPdfFiles(Path inputDirectory) throws IOException {
        Path directory = requireDirectory(inputDirectory, "Input directory");
        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, this::isPdfFile)) {
            List<Path> pdfFiles = new ArrayList<>();
            for (Path file : files) {
                pdfFiles.add(file.toAbsolutePath().normalize());
            }
            pdfFiles.sort(Comparator.comparing(
                    (Path path) -> path.getFileName().toString().toLowerCase(Locale.ROOT)
            ).thenComparing((Path path) -> path.getFileName().toString()));
            return List.copyOf(pdfFiles);
        }
    }

    /**
     * Resolves and creates the effective output directory. If the requested
     * output directory is the same directory as the input directory, the
     * configured shared output folder is used.
     *
     * @param inputDirectory validated input directory
     * @param requestedOutputDirectory user-selected output directory
     * @return effective output directory
     * @throws IOException if a directory cannot be resolved or created
     */
    public Path resolveOutputDirectory(
            Path inputDirectory, Path requestedOutputDirectory) throws IOException {
        Path input = requireDirectory(inputDirectory, "Input directory");
        Objects.requireNonNull(requestedOutputDirectory, "requestedOutputDirectory");

        Path requested = requestedOutputDirectory.toAbsolutePath().normalize();
        if (Files.exists(requested) && !Files.isDirectory(requested)) {
            throw new IOException("Output path is not a directory: " + requested);
        }

        Path inputCanonical = input.toRealPath();
        Path requestedCanonical = Files.exists(requested)
                ? requested.toRealPath()
                : requested;

        Path effective = inputCanonical.equals(requestedCanonical)
                ? requested.resolve(config.getSameDirectoryOutputFolder())
                : requested;
        Files.createDirectories(effective);
        if (!Files.isDirectory(effective)) {
            throw new IOException("Cannot use output directory: " + effective);
        }
        return effective.toAbsolutePath().normalize();
    }

    /**
     * Processes one PDF and writes its PNG result into the supplied output
     * directory. A failure is returned as a result and does not escape this
     * method, allowing a caller to continue a batch.
     *
     * @param pdfFile source PDF
     * @param outputDirectory effective output directory
     * @param templatePng raw template PNG
     * @return success or failure result
     */
    public PdfQrTemplateResult process(
            Path pdfFile, Path outputDirectory, Path templatePng) {
        Path normalizedPdf = normalize(pdfFile, "pdfFile");
        try {
            validatePdfFile(normalizedPdf);
            Path destination = requireDirectory(outputDirectory, "Output directory");
            Path template = normalize(templatePng, "templatePng");
            validateTemplateFile(template);

            BufferedImage templateImage = readTemplate(template);
            List<String> textLines;
            BufferedImage renderedPage;
            try (PDDocument document = Loader.loadPDF(normalizedPdf.toFile())) {
                if (document.getNumberOfPages() <= FIRST_PAGE_INDEX) {
                    throw new IOException("PDF has no pages");
                }
                textLines = extractTextLines(document);
                renderedPage = renderFirstPage(document);
            }

            if (textLines.isEmpty()) {
                throw new IOException("No usable text was extracted from the first page");
            }

            BufferedImage qrImage = cropQr(renderedPage);
            BufferedImage composed = compose(templateImage, qrImage, textLines);
            Path outputFile = destination.resolve(toPngName(normalizedPdf));
            writePngAtomically(composed, outputFile);
            return PdfQrTemplateResult.success(normalizedPdf, outputFile);
        } catch (Exception exception) {
            return PdfQrTemplateResult.failure(
                    normalizedPdf,
                    buildFailureMessage(normalizedPdf, exception),
                    exception
            );
        }
    }

    private boolean isPdfFile(Path path) {
        return Files.isRegularFile(path)
                && path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(PDF_EXTENSION);
    }

    private List<String> extractTextLines(PDDocument document) throws IOException {
        PDFTextStripper stripper = new PDFTextStripper();
        stripper.setStartPage(1);
        stripper.setEndPage(1);
        stripper.setSortByPosition(true);
        stripper.setLineSeparator("\n");

        String extracted = stripper.getText(document);
        return extracted.lines()
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .collect(Collectors.toUnmodifiableList());
    }

    private BufferedImage renderFirstPage(PDDocument document) throws IOException {
        PDFRenderer renderer = new PDFRenderer(document);
        return renderer.renderImageWithDPI(
                FIRST_PAGE_INDEX,
                config.getRenderDpi(),
                ImageType.RGB
        );
    }

    private BufferedImage cropQr(BufferedImage renderedPage) throws IOException {
        Rectangle sourceRegion = config.getSourceQrRegion()
                .toPixels(renderedPage.getWidth(), renderedPage.getHeight());
        if (sourceRegion.width <= 0 || sourceRegion.height <= 0) {
            throw new IOException("Configured QR crop region is empty");
        }

        BufferedImage qr = new BufferedImage(
                sourceRegion.width,
                sourceRegion.height,
                BufferedImage.TYPE_INT_RGB
        );
        Graphics2D graphics = qr.createGraphics();
        try {
            graphics.drawImage(
                    renderedPage,
                    0,
                    0,
                    sourceRegion.width,
                    sourceRegion.height,
                    sourceRegion.x,
                    sourceRegion.y,
                    sourceRegion.x + sourceRegion.width,
                    sourceRegion.y + sourceRegion.height,
                    null
            );
        } finally {
            graphics.dispose();
        }
        return qr;
    }

    private BufferedImage compose(
            BufferedImage template,
            BufferedImage qrImage,
            List<String> textLines
    ) throws IOException {
        BufferedImage result = new BufferedImage(
                template.getWidth(),
                template.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );
        Graphics2D graphics = result.createGraphics();
        try {
            configureGraphics(graphics);
            graphics.drawImage(template, 0, 0, null);
            drawQr(graphics, qrImage, template.getWidth(), template.getHeight());
            drawText(graphics, textLines, template.getWidth(), template.getHeight());
        } finally {
            graphics.dispose();
        }
        return result;
    }

    private void drawQr(
            Graphics2D graphics, BufferedImage qrImage, int templateWidth, int templateHeight) {
        Rectangle destination = config.scaleTemplateRectangle(
                config.getDestinationQrRegion(), templateWidth, templateHeight);
        double scale = Math.min(
                destination.getWidth() / qrImage.getWidth(),
                destination.getHeight() / qrImage.getHeight()
        );
        int width = Math.max(1, (int) Math.round(qrImage.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(qrImage.getHeight() * scale));
        int x = destination.x + (destination.width - width) / 2;
        int y = destination.y + (destination.height - height) / 2;

        Object previousInterpolation = graphics.getRenderingHint(
                RenderingHints.KEY_INTERPOLATION);
        graphics.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION, config.getQrInterpolationHint());
        graphics.drawImage(qrImage, x, y, width, height, null);
        if (previousInterpolation != null) {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, previousInterpolation);
        }
    }

    private void drawText(
            Graphics2D graphics, List<String> sourceLines, int templateWidth, int templateHeight)
            throws IOException {
        Rectangle textRegion = config.scaleTemplateRectangle(
                config.getTextRegion(), templateWidth, templateHeight);
        TextLayout layout = chooseTextLayout(graphics, sourceLines, textRegion);
        int totalHeight = layout.totalHeight();
        int baseline = textRegion.y + Math.max(0, (textRegion.height - totalHeight) / 2);

        graphics.setColor(config.getTextColor());
        boolean detailsStarted = false;
        for (TextLine line : layout.lines()) {
            FontMetrics metrics = graphics.getFontMetrics(line.font());
            if (line.merchant() == false && !detailsStarted) {
                baseline += config.getMerchantDetailsSpacing();
                detailsStarted = true;
            }
            baseline += metrics.getAscent();
            int x = textRegion.x + (textRegion.width - metrics.stringWidth(line.value())) / 2;
            graphics.setFont(line.font());
            graphics.drawString(line.value(), x, baseline);
            baseline += metrics.getDescent() + metrics.getLeading()
                    + config.getLineSpacing();
        }
    }

    private TextLayout chooseTextLayout(
            Graphics2D graphics, List<String> sourceLines, Rectangle textRegion) throws IOException {
        String merchant = sourceLines.get(0);
        List<String> details = sourceLines.subList(1, sourceLines.size());

        for (int merchantSize = config.getMerchantFontSize();
             merchantSize >= config.getMinimumMerchantFontSize();
             merchantSize--) {
            for (int detailSize = config.getDetailFontSize();
                 detailSize >= config.getMinimumDetailFontSize();
                 detailSize--) {
                Font merchantFont = new Font(
                        config.getMerchantFontFamily(), config.getMerchantFontStyle(), merchantSize);
                Font detailFont = new Font(
                        config.getDetailFontFamily(), config.getDetailFontStyle(), detailSize);
                List<TextLine> lines = new ArrayList<>();
                lines.addAll(wrapLine(graphics, merchant, merchantFont, textRegion.width, true));
                for (String detail : details) {
                    lines.addAll(wrapLine(graphics, detail, detailFont, textRegion.width, false));
                }
                TextLayout candidate = new TextLayout(lines, calculateHeight(graphics, lines));
                if (candidate.totalHeight() <= textRegion.height) {
                    return candidate;
                }
            }
        }
        throw new IOException("Extracted text does not fit the template text area");
    }

    private List<TextLine> wrapLine(
            Graphics2D graphics, String value, Font font, int maxWidth, boolean merchant) {
        String[] words = value.trim().split("\\s+");
        List<TextLine> wrapped = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (String word : words) {
            String candidate = current.length() == 0
                    ? word
                    : current + " " + word;
            if (graphics.getFontMetrics(font).stringWidth(candidate) <= maxWidth) {
                current.setLength(0);
                current.append(candidate);
                continue;
            }

            if (current.length() > 0) {
                wrapped.add(new TextLine(current.toString(), font, merchant));
                current.setLength(0);
            }
            appendLongWord(wrapped, graphics, word, font, maxWidth, merchant);
        }
        if (current.length() > 0) {
            wrapped.add(new TextLine(current.toString(), font, merchant));
        }
        return wrapped;
    }

    private void appendLongWord(
            List<TextLine> lines,
            Graphics2D graphics,
            String word,
            Font font,
            int maxWidth,
            boolean merchant
    ) {
        StringBuilder part = new StringBuilder();
        FontMetrics metrics = graphics.getFontMetrics(font);
        for (int index = 0; index < word.length(); index++) {
            String candidate = part + String.valueOf(word.charAt(index));
            if (part.length() > 0 && metrics.stringWidth(candidate) > maxWidth) {
                lines.add(new TextLine(part.toString(), font, merchant));
                part.setLength(0);
            }
            part.append(word.charAt(index));
        }
        if (part.length() > 0) {
            lines.add(new TextLine(part.toString(), font, merchant));
        }
    }

    private int calculateHeight(Graphics2D graphics, List<TextLine> lines) {
        int height = 0;
        boolean detailsStarted = false;
        for (TextLine line : lines) {
            FontMetrics metrics = graphics.getFontMetrics(line.font());
            if (!line.merchant() && !detailsStarted) {
                height += config.getMerchantDetailsSpacing();
                detailsStarted = true;
            }
            height += metrics.getHeight() + config.getLineSpacing();
        }
        return Math.max(0, height - config.getLineSpacing());
    }

    private void configureGraphics(Graphics2D graphics) {
        graphics.setRenderingHint(
                RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(
                RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    private BufferedImage readTemplate(Path template) throws IOException {
        BufferedImage image = ImageIO.read(template.toFile());
        if (image == null) {
            throw new IOException("Template is not a readable PNG image");
        }
        return image;
    }

    private void writePngAtomically(BufferedImage image, Path outputFile) throws IOException {
        Files.createDirectories(outputFile.getParent());
        Path temporary = Files.createTempFile(
                outputFile.getParent(), outputFile.getFileName().toString(), ".tmp");
        try {
            if (!ImageIO.write(image, PNG_FORMAT, temporary.toFile())) {
                throw new IOException("No PNG writer is available");
            }
            try {
                Files.move(
                        temporary,
                        outputFile,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(
                        temporary,
                        outputFile,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private void validatePdfFile(Path pdfFile) throws IOException {
        if (!Files.isRegularFile(pdfFile)) {
            throw new IOException("PDF file not found: " + pdfFile);
        }
        if (!isPdfFile(pdfFile)) {
            throw new IOException("File does not have a .pdf extension: " + pdfFile.getFileName());
        }
    }

    private void validateTemplateFile(Path template) throws IOException {
        if (!Files.isRegularFile(template)) {
            throw new IOException("Template PNG not found: " + template);
        }
        String name = template.getFileName().toString().toLowerCase(Locale.ROOT);
        if (!name.endsWith(".png")) {
            throw new IOException("Template must be a PNG file: " + template.getFileName());
        }
    }

    private Path requireDirectory(Path path, String label) throws IOException {
        Path directory = normalize(path, label);
        if (!Files.isDirectory(directory)) {
            throw new IOException(label + " not found: " + directory);
        }
        return directory;
    }

    private Path normalize(Path path, String label) {
        return Objects.requireNonNull(path, label).toAbsolutePath().normalize();
    }

    private String toPngName(Path pdfFile) {
        String name = pdfFile.getFileName().toString();
        return name.substring(0, name.length() - PDF_EXTENSION.length()) + ".png";
    }

    private String buildFailureMessage(Path pdfFile, Exception exception) {
        String detail = exception.getMessage();
        if (detail == null || detail.isBlank()) {
            detail = exception.getClass().getSimpleName();
        }
        return "Failed " + pdfFile.getFileName() + ": " + detail.trim();
    }

    private record TextLine(String value, Font font, boolean merchant) {
    }

    private record TextLayout(List<TextLine> lines, int totalHeight) {
        private TextLayout {
            lines = List.copyOf(lines);
        }
    }
}
