package com.pdfqrtemplate.model;

import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable outcome of processing one PDF file.
 */
public final class PdfQrTemplateResult {

    private final Path inputPdf;
    private final Path outputPng;
    private final boolean successful;
    private final String message;
    private final Throwable cause;

    private PdfQrTemplateResult(
            Path inputPdf,
            Path outputPng,
            boolean successful,
            String message,
            Throwable cause
    ) {
        this.inputPdf = normalize(Objects.requireNonNull(inputPdf, "inputPdf"));
        this.outputPng = outputPng == null ? null : normalize(outputPng);
        this.successful = successful;
        this.message = requireMessage(message);
        this.cause = cause;
    }

    /**
     * Creates a successful processing result.
     *
     * @param inputPdf processed source PDF
     * @param outputPng generated PNG
     * @return successful result
     */
    public static PdfQrTemplateResult success(Path inputPdf, Path outputPng) {
        return new PdfQrTemplateResult(
                inputPdf,
                Objects.requireNonNull(outputPng, "outputPng"),
                true,
                "Saved " + outputPng.getFileName(),
                null
        );
    }

    /**
     * Creates a failed processing result.
     *
     * @param inputPdf source PDF that could not be processed
     * @param message concise user-facing failure message
     * @param cause original exception, when available
     * @return failed result
     */
    public static PdfQrTemplateResult failure(Path inputPdf, String message, Throwable cause) {
        return new PdfQrTemplateResult(inputPdf, null, false, message, cause);
    }

    public Path getInputPdf() {
        return inputPdf;
    }

    public Optional<Path> getOutputPng() {
        return Optional.ofNullable(outputPng);
    }

    public boolean isSuccessful() {
        return successful;
    }

    public String getMessage() {
        return message;
    }

    /**
     * Returns the underlying exception for diagnostics without exposing it in
     * the normal user-facing log message.
     *
     * @return optional original cause
     */
    public Optional<Throwable> getCause() {
        return Optional.ofNullable(cause);
    }

    private static Path normalize(Path path) {
        return path.toAbsolutePath().normalize();
    }

    private static String requireMessage(String message) {
        Objects.requireNonNull(message, "message");
        if (message.isBlank()) {
            throw new IllegalArgumentException("message cannot be blank");
        }
        return message.trim();
    }
}
