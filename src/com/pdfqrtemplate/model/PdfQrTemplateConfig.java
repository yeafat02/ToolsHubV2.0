package com.pdfqrtemplate.model;

import java.awt.Color;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.Objects;

/**
 * Immutable rendering and output configuration for the PDF QR template module.
 *
 * <p>Template-space rectangles use pixels measured against the reference
 * 629 x 1118 template. The model must scale these rectangles when a selected
 * template has a different resolution. The source QR rectangle is normalized
 * to the rendered first-page image, so its values are independent of the PDF
 * rendering DPI.</p>
 */
public final class PdfQrTemplateConfig {

    /** Width of the supplied reference template in pixels. */
    public static final int REFERENCE_TEMPLATE_WIDTH = 629;

    /** Height of the supplied reference template in pixels. */
    public static final int REFERENCE_TEMPLATE_HEIGHT = 1118;

    /** Default name used when input and output resolve to the same directory. */
    public static final String DEFAULT_SAME_DIRECTORY_OUTPUT_FOLDER = "output";

    private static final int DEFAULT_RENDER_DPI = 300;
    private static final NormalizedRectangle DEFAULT_SOURCE_QR_REGION =
            new NormalizedRectangle(0.318, 0.201, 0.365, 0.247);
    private static final Rectangle DEFAULT_DESTINATION_QR_REGION =
            new Rectangle(111, 505, 393, 393);
    private static final Rectangle DEFAULT_TEXT_REGION =
            new Rectangle(38, 916, 553, 174);
    private static final String DEFAULT_FONT_FAMILY = Font.SERIF;
    private static final int DEFAULT_MERCHANT_FONT_SIZE = 21;
    private static final int DEFAULT_DETAIL_FONT_SIZE = 17;
    private static final int DEFAULT_MINIMUM_MERCHANT_FONT_SIZE = 16;
    private static final int DEFAULT_MINIMUM_DETAIL_FONT_SIZE = 12;
    private static final int DEFAULT_LINE_SPACING = 4;
    private static final int DEFAULT_MERCHANT_DETAILS_SPACING = 1;

    private final int renderDpi;
    private final NormalizedRectangle sourceQrRegion;
    private final Rectangle destinationQrRegion;
    private final Rectangle textRegion;
    private final String merchantFontFamily;
    private final int merchantFontStyle;
    private final int merchantFontSize;
    private final int minimumMerchantFontSize;
    private final String detailFontFamily;
    private final int detailFontStyle;
    private final int detailFontSize;
    private final int minimumDetailFontSize;
    private final int lineSpacing;
    private final int merchantDetailsSpacing;
    private final Color textColor;
    private final Object qrInterpolationHint;
    private final String sameDirectoryOutputFolder;

    /**
     * Creates the sample-calibrated Version 1 configuration.
     */
    public PdfQrTemplateConfig() {
        this(
                DEFAULT_RENDER_DPI,
                DEFAULT_SOURCE_QR_REGION,
                DEFAULT_DESTINATION_QR_REGION,
                DEFAULT_TEXT_REGION,
                DEFAULT_FONT_FAMILY,
                Font.BOLD,
                DEFAULT_MERCHANT_FONT_SIZE,
                DEFAULT_MINIMUM_MERCHANT_FONT_SIZE,
                DEFAULT_FONT_FAMILY,
                Font.PLAIN,
                DEFAULT_DETAIL_FONT_SIZE,
                DEFAULT_MINIMUM_DETAIL_FONT_SIZE,
                DEFAULT_LINE_SPACING,
                DEFAULT_MERCHANT_DETAILS_SPACING,
                Color.BLACK,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR,
                DEFAULT_SAME_DIRECTORY_OUTPUT_FOLDER
        );
    }

    /**
     * Creates a fully specified rendering configuration.
     *
     * @param renderDpi PDF rendering resolution
     * @param sourceQrRegion normalized QR crop rectangle on the rendered page
     * @param destinationQrRegion QR destination rectangle in reference-template pixels
     * @param textRegion text rectangle in reference-template pixels
     * @param merchantFontFamily merchant-name font family
     * @param merchantFontStyle merchant-name {@link Font} style
     * @param merchantFontSize preferred merchant-name font size
     * @param minimumMerchantFontSize minimum permitted merchant-name font size
     * @param detailFontFamily details font family
     * @param detailFontStyle details {@link Font} style
     * @param detailFontSize preferred details font size
     * @param minimumDetailFontSize minimum permitted details font size
     * @param lineSpacing additional pixels between detail lines
     * @param merchantDetailsSpacing additional pixels after the merchant line
     * @param textColor rendered text color
     * @param qrInterpolationHint Java2D interpolation hint for QR scaling
     * @param sameDirectoryOutputFolder folder used when input and output match
     */
    public PdfQrTemplateConfig(
            int renderDpi,
            NormalizedRectangle sourceQrRegion,
            Rectangle destinationQrRegion,
            Rectangle textRegion,
            String merchantFontFamily,
            int merchantFontStyle,
            int merchantFontSize,
            int minimumMerchantFontSize,
            String detailFontFamily,
            int detailFontStyle,
            int detailFontSize,
            int minimumDetailFontSize,
            int lineSpacing,
            int merchantDetailsSpacing,
            Color textColor,
            Object qrInterpolationHint,
            String sameDirectoryOutputFolder
    ) {
        this.renderDpi = requirePositive(renderDpi, "renderDpi");
        this.sourceQrRegion = Objects.requireNonNull(sourceQrRegion, "sourceQrRegion");
        this.destinationQrRegion = copyPositiveRectangle(destinationQrRegion, "destinationQrRegion");
        this.textRegion = copyPositiveRectangle(textRegion, "textRegion");
        this.merchantFontFamily = requireText(merchantFontFamily, "merchantFontFamily");
        this.merchantFontStyle = requireFontStyle(merchantFontStyle, "merchantFontStyle");
        this.merchantFontSize = requirePositive(merchantFontSize, "merchantFontSize");
        this.minimumMerchantFontSize = requirePositive(
                minimumMerchantFontSize, "minimumMerchantFontSize");
        this.detailFontFamily = requireText(detailFontFamily, "detailFontFamily");
        this.detailFontStyle = requireFontStyle(detailFontStyle, "detailFontStyle");
        this.detailFontSize = requirePositive(detailFontSize, "detailFontSize");
        this.minimumDetailFontSize = requirePositive(
                minimumDetailFontSize, "minimumDetailFontSize");
        this.lineSpacing = requireNonNegative(lineSpacing, "lineSpacing");
        this.merchantDetailsSpacing = requireNonNegative(
                merchantDetailsSpacing, "merchantDetailsSpacing");
        this.textColor = Objects.requireNonNull(textColor, "textColor");
        this.qrInterpolationHint = Objects.requireNonNull(
                qrInterpolationHint, "qrInterpolationHint");
        this.sameDirectoryOutputFolder = requireSimpleFolderName(
                sameDirectoryOutputFolder, "sameDirectoryOutputFolder");

        if (minimumMerchantFontSize > merchantFontSize) {
            throw new IllegalArgumentException(
                    "minimumMerchantFontSize cannot exceed merchantFontSize");
        }
        if (minimumDetailFontSize > detailFontSize) {
            throw new IllegalArgumentException(
                    "minimumDetailFontSize cannot exceed detailFontSize");
        }
        ensureInsideReferenceTemplate(this.destinationQrRegion, "destinationQrRegion");
        ensureInsideReferenceTemplate(this.textRegion, "textRegion");
    }

    public int getRenderDpi() {
        return renderDpi;
    }

    public NormalizedRectangle getSourceQrRegion() {
        return sourceQrRegion;
    }

    public Rectangle getDestinationQrRegion() {
        return new Rectangle(destinationQrRegion);
    }

    public Rectangle getTextRegion() {
        return new Rectangle(textRegion);
    }

    public String getMerchantFontFamily() {
        return merchantFontFamily;
    }

    public int getMerchantFontStyle() {
        return merchantFontStyle;
    }

    public int getMerchantFontSize() {
        return merchantFontSize;
    }

    public int getMinimumMerchantFontSize() {
        return minimumMerchantFontSize;
    }

    public String getDetailFontFamily() {
        return detailFontFamily;
    }

    public int getDetailFontStyle() {
        return detailFontStyle;
    }

    public int getDetailFontSize() {
        return detailFontSize;
    }

    public int getMinimumDetailFontSize() {
        return minimumDetailFontSize;
    }

    public int getLineSpacing() {
        return lineSpacing;
    }

    public int getMerchantDetailsSpacing() {
        return merchantDetailsSpacing;
    }

    public Color getTextColor() {
        return textColor;
    }

    public Object getQrInterpolationHint() {
        return qrInterpolationHint;
    }

    public String getSameDirectoryOutputFolder() {
        return sameDirectoryOutputFolder;
    }

    /**
     * Converts a reference-template rectangle to the selected template size.
     *
     * @param referenceRectangle rectangle measured against 629 x 1118
     * @param actualWidth selected template width
     * @param actualHeight selected template height
     * @return a new scaled rectangle
     */
    public Rectangle scaleTemplateRectangle(
            Rectangle referenceRectangle, int actualWidth, int actualHeight) {
        Objects.requireNonNull(referenceRectangle, "referenceRectangle");
        requirePositive(actualWidth, "actualWidth");
        requirePositive(actualHeight, "actualHeight");

        double scaleX = actualWidth / (double) REFERENCE_TEMPLATE_WIDTH;
        double scaleY = actualHeight / (double) REFERENCE_TEMPLATE_HEIGHT;
        return new Rectangle(
                (int) Math.round(referenceRectangle.x * scaleX),
                (int) Math.round(referenceRectangle.y * scaleY),
                Math.max(1, (int) Math.round(referenceRectangle.width * scaleX)),
                Math.max(1, (int) Math.round(referenceRectangle.height * scaleY))
        );
    }

    private static Rectangle copyPositiveRectangle(Rectangle rectangle, String name) {
        Objects.requireNonNull(rectangle, name);
        if (rectangle.x < 0 || rectangle.y < 0
                || rectangle.width <= 0 || rectangle.height <= 0) {
            throw new IllegalArgumentException(
                    name + " must have a non-negative origin and positive dimensions");
        }
        return new Rectangle(rectangle);
    }

    private static void ensureInsideReferenceTemplate(Rectangle rectangle, String name) {
        if (rectangle.x + rectangle.width > REFERENCE_TEMPLATE_WIDTH
                || rectangle.y + rectangle.height > REFERENCE_TEMPLATE_HEIGHT) {
            throw new IllegalArgumentException(name + " exceeds the reference template bounds");
        }
    }

    private static int requirePositive(int value, String name) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be greater than zero");
        }
        return value;
    }

    private static int requireNonNegative(int value, String name) {
        if (value < 0) {
            throw new IllegalArgumentException(name + " cannot be negative");
        }
        return value;
    }

    private static int requireFontStyle(int value, String name) {
        if (value != Font.PLAIN && value != Font.BOLD
                && value != Font.ITALIC && value != (Font.BOLD | Font.ITALIC)) {
            throw new IllegalArgumentException(name + " is not a supported Font style");
        }
        return value;
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " cannot be blank");
        }
        return value;
    }

    private static String requireSimpleFolderName(String value, String name) {
        String folderName = requireText(value, name).trim();
        if (folderName.equals(".") || folderName.equals("..")
                || folderName.contains("/") || folderName.contains("\\")) {
            throw new IllegalArgumentException(name + " must be a simple folder name");
        }
        return folderName;
    }

    /**
     * A rectangle expressed as fractions of an image's width and height.
     * All values must be between 0 and 1, and the rectangle must remain inside
     * the normalized image bounds.
     *
     * @param x horizontal origin as a fraction of image width
     * @param y vertical origin as a fraction of image height
     * @param width width as a fraction of image width
     * @param height height as a fraction of image height
     */
    public record NormalizedRectangle(double x, double y, double width, double height) {

        public NormalizedRectangle {
            requireFinite(x, "x");
            requireFinite(y, "y");
            requireFinite(width, "width");
            requireFinite(height, "height");
            if (x < 0.0 || y < 0.0 || width <= 0.0 || height <= 0.0
                    || x + width > 1.0 || y + height > 1.0) {
                throw new IllegalArgumentException(
                        "Normalized rectangle must have positive dimensions and fit inside 0..1");
            }
        }

        /**
         * Converts this normalized rectangle to image pixels.
         *
         * @param imageWidth rendered image width
         * @param imageHeight rendered image height
         * @return a new pixel rectangle clamped inside the image
         */
        public Rectangle toPixels(int imageWidth, int imageHeight) {
            requirePositive(imageWidth, "imageWidth");
            requirePositive(imageHeight, "imageHeight");

            int left = (int) Math.round(x * imageWidth);
            int top = (int) Math.round(y * imageHeight);
            int right = Math.min(imageWidth, (int) Math.round((x + width) * imageWidth));
            int bottom = Math.min(imageHeight, (int) Math.round((y + height) * imageHeight));
            return new Rectangle(
                    Math.min(left, imageWidth - 1),
                    Math.min(top, imageHeight - 1),
                    Math.max(1, right - left),
                    Math.max(1, bottom - top)
            );
        }

        private static void requireFinite(double value, String name) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(name + " must be finite");
            }
        }
    }
}
