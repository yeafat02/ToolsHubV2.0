package com.pdfqrtemplate.controller;

import com.pdfqrtemplate.model.PdfQrTemplateModel;
import com.pdfqrtemplate.model.PdfQrTemplateResult;
import com.pdfqrtemplate.view.PdfQrTemplateView;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.control.Alert;
import util.FXPickers;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;

/**
 * Coordinates the PDF QR template view, file pickers, validation, and the
 * background batch task.
 */
public final class PdfQrTemplateController {

    private final PdfQrTemplateModel model;
    private final PdfQrTemplateView view;

    private Task<BatchSummary> activeTask;

    /**
     * Binds the supplied model and view and installs all UI actions.
     *
     * @param model PDF processing model
     * @param view JavaFX module view
     */
    public PdfQrTemplateController(PdfQrTemplateModel model, PdfQrTemplateView view) {
        this.model = Objects.requireNonNull(model, "model");
        this.view = Objects.requireNonNull(view, "view");
        bindActions();
    }

    private void bindActions() {
        view.getInputBrowseButton().setOnAction(event -> chooseInputFolder());
        view.getOutputBrowseButton().setOnAction(event -> chooseOutputFolder());
        view.getTemplateBrowseButton().setOnAction(event -> chooseTemplateFile());
        view.getProcessButton().setOnAction(event -> startProcessing());
    }

    private void chooseInputFolder() {
        File selected = chooseDirectory("Select Input Folder", initialDirectory(
                view.getInputFolderField().getText()));
        if (selected != null) {
            view.getInputFolderField().setText(selected.getAbsolutePath());
        }
    }

    private void chooseOutputFolder() {
        File selected = chooseDirectory("Select Output Folder", initialDirectory(
                view.getOutputFolderField().getText()));
        if (selected != null) {
            view.getOutputFolderField().setText(selected.getAbsolutePath());
        }
    }

    private void chooseTemplateFile() {
        File selected = chooseFile("Select PNG Template", initialDirectory(
                view.getTemplatePngField().getText()), "png");
        if (selected != null) {
            view.getTemplatePngField().setText(selected.getAbsolutePath());
        }
    }

    private void startProcessing() {
        if (activeTask != null && activeTask.isRunning()) {
            return;
        }

        Path input = parsePath(view.getInputFolderField().getText(), "Input folder");
        Path output = parsePath(view.getOutputFolderField().getText(), "Output folder");
        Path template = parsePath(view.getTemplatePngField().getText(), "Template PNG");
        if (input == null || output == null || template == null) {
            return;
        }
        if (!Files.isDirectory(input)) {
            showError("Input folder was not found", input.toString());
            return;
        }
        if (Files.exists(output) && !Files.isDirectory(output)) {
            showError("Output path is not a folder", output.toString());
            return;
        }
        if (!Files.isRegularFile(template)
                || !template.getFileName().toString().toLowerCase().endsWith(".png")) {
            showError("Invalid template", "Choose a readable PNG template file.");
            return;
        }

        view.clearLog();
        view.updateProgress(0.0, "Preparing batch...");
        view.appendLog("Starting PDF QR template processing.");
        view.setBusy(true);

        Task<BatchSummary> task = new Task<>() {
            @Override
            protected BatchSummary call() throws Exception {
                Path effectiveOutput = model.resolveOutputDirectory(input, output);
                List<Path> pdfFiles = model.listPdfFiles(input);
                if (pdfFiles.isEmpty()) {
                    throw new IOException("No PDF files found in the input folder");
                }

                logFromWorker("Found " + pdfFiles.size() + " PDF file(s).");
                logFromWorker("Effective output: " + effectiveOutput);
                int successful = 0;
                int failed = 0;

                for (int index = 0; index < pdfFiles.size(); index++) {
                    if (isCancelled()) {
                        break;
                    }
                    Path pdfFile = pdfFiles.get(index);
                    logFromWorker("Processing " + pdfFile.getFileName() + "...");
                    PdfQrTemplateResult result = model.process(pdfFile, effectiveOutput, template);
                    if (result.isSuccessful()) {
                        successful++;
                        logFromWorker("[OK] " + result.getOutputPng().orElseThrow());
                    } else {
                        failed++;
                        logFromWorker("[FAIL] " + result.getMessage());
                    }
                    updateProgress(index + 1, pdfFiles.size());
                }
                return new BatchSummary(pdfFiles.size(), successful, failed, effectiveOutput);
            }
        };
        activeTask = task;
        task.setOnFailed(event -> finishFailed(task));
        task.setOnCancelled(event -> finishCancelled());
        task.setOnSucceeded(event -> finishSucceeded(task));
        task.progressProperty().addListener((observable, oldValue, newValue) ->
                view.updateProgress(newValue.doubleValue(),
                        String.format("Processed %d%%", Math.round(newValue.doubleValue() * 100))));

        Thread worker = new Thread(task, "pdf-qr-template-worker");
        worker.setDaemon(true);
        worker.start();
    }

    private void finishSucceeded(Task<BatchSummary> task) {
        BatchSummary summary = task.getValue();
        view.setBusy(false);
        view.updateProgress(1.0, "Finished");
        view.appendLog(String.format(
                "Finished: %d total, %d successful, %d failed.",
                summary.total(), summary.successful(), summary.failed()));
        showInformation(
                "PDF QR processing finished",
                String.format("%d/%d file(s) saved.%nOutput: %s",
                        summary.successful(), summary.total(), summary.outputDirectory())
        );
        activeTask = null;
    }

    private void finishFailed(Task<BatchSummary> task) {
        view.setBusy(false);
        view.updateProgress(0.0, "Failed");
        Throwable exception = task.getException();
        String message = exception == null || exception.getMessage() == null
                ? "The batch could not be completed."
                : exception.getMessage();
        view.appendLog("[ERROR] " + message);
        showError("PDF QR processing failed", message);
        activeTask = null;
    }

    private void finishCancelled() {
        view.setBusy(false);
        view.updateProgress(0.0, "Cancelled");
        view.appendLog("Processing was cancelled.");
        activeTask = null;
    }

    private void logFromWorker(String message) {
        Platform.runLater(() -> view.appendLog(message));
    }

    private File chooseDirectory(String title, File initialDirectory) {
        return FXPickers.chooseDirectory(title, initialDirectory);
    }

    private File chooseFile(String title, File initialDirectory, String extension) {
        return FXPickers.chooseFile(title, initialDirectory, extension);
    }

    private File initialDirectory(String rawPath) {
        if (rawPath != null && !rawPath.isBlank()) {
            try {
                Path path = Paths.get(rawPath.trim());
                if (Files.isDirectory(path)) {
                    return path.toFile();
                }
                Path parent = path.toAbsolutePath().getParent();
                if (parent != null && Files.isDirectory(parent)) {
                    return parent.toFile();
                }
            } catch (InvalidPathException ignored) {
                // Fall back to the user's home directory below.
            }
        }
        return new File(System.getProperty("user.home"));
    }

    private Path parsePath(String rawPath, String label) {
        if (rawPath == null || rawPath.isBlank()) {
            showError("Missing " + label, "Please choose or enter a path.");
            return null;
        }
        try {
            return Paths.get(rawPath.trim()).toAbsolutePath().normalize();
        } catch (InvalidPathException exception) {
            showError("Invalid " + label, exception.getMessage());
            return null;
        }
    }

    private void showInformation(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("PDF QR Template Generator");
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.show();
    }

    private void showError(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("PDF QR Template Generator");
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.show();
    }

    private record BatchSummary(
            int total,
            int successful,
            int failed,
            Path outputDirectory
    ) {
    }
}
