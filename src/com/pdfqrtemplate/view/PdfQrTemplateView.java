package com.pdfqrtemplate.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * JavaFX view for selecting source files and running PDF QR template batches.
 * This class owns layout and control state only; processing is delegated to
 * {@code PdfQrTemplateController}.
 */
public final class PdfQrTemplateView extends BorderPane {

    private static final String ACCENT = "#0b6840";
    private static final String TEXT = "#17342a";
    private static final String MUTED = "#60756d";
    private static final String BORDER = "#d6e3dd";
    private static final String SURFACE = "#ffffff";
    private static final DateTimeFormatter LOG_TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private final TextField inputFolderField = new TextField();
    private final TextField outputFolderField = new TextField();
    private final TextField templatePngField = new TextField();
    private final Button inputBrowseButton = new Button("Browse");
    private final Button outputBrowseButton = new Button("Browse");
    private final Button templateBrowseButton = new Button("Browse");
    private final ProgressBar progressBar = new ProgressBar(0.0);
    private final TextArea logArea = new TextArea();
    private final Button processButton = new Button("PROCESS");
    private final Label statusLabel = new Label("Ready");

    /**
     * Creates the complete module view.
     */
    public PdfQrTemplateView() {
        buildView();
    }

    public TextField getInputFolderField() {
        return inputFolderField;
    }

    public TextField getOutputFolderField() {
        return outputFolderField;
    }

    public TextField getTemplatePngField() {
        return templatePngField;
    }

    public Button getInputBrowseButton() {
        return inputBrowseButton;
    }

    public Button getOutputBrowseButton() {
        return outputBrowseButton;
    }

    public Button getTemplateBrowseButton() {
        return templateBrowseButton;
    }

    public ProgressBar getProgressBar() {
        return progressBar;
    }

    public TextArea getLogArea() {
        return logArea;
    }

    public Button getProcessButton() {
        return processButton;
    }

    /**
     * Appends a timestamped message and keeps the newest entry visible.
     *
     * @param message log message
     */
    public void appendLog(String message) {
        if (message == null || message.isBlank()) {
            return;
        }
        String timestamped = "[" + LocalTime.now().format(LOG_TIME_FORMAT) + "] "
                + message.trim();
        if (!logArea.getText().isEmpty()) {
            logArea.appendText(System.lineSeparator());
        }
        logArea.appendText(timestamped);
        logArea.positionCaret(logArea.getLength());
    }

    /**
     * Removes all existing log messages.
     */
    public void clearLog() {
        logArea.clear();
    }

    /**
     * Updates the progress indicator and status text.
     *
     * @param progress value in the inclusive range 0..1
     * @param status short status message
     */
    public void updateProgress(double progress, String status) {
        progressBar.setProgress(Math.max(0.0, Math.min(1.0, progress)));
        if (status != null && !status.isBlank()) {
            statusLabel.setText(status.trim());
        }
    }

    /**
     * Enables or disables controls that would invalidate a running batch.
     *
     * @param busy true while processing is active
     */
    public void setBusy(boolean busy) {
        inputFolderField.setDisable(busy);
        outputFolderField.setDisable(busy);
        templatePngField.setDisable(busy);
        inputBrowseButton.setDisable(busy);
        outputBrowseButton.setDisable(busy);
        templateBrowseButton.setDisable(busy);
        processButton.setDisable(busy);
    }

    private void buildView() {
        setPadding(new Insets(16));
        setStyle("-fx-background-color: #f3f8f5;");

        VBox content = new VBox(12);
        content.setFillWidth(true);

        VBox heading = buildHeading();
        GridPane pathGrid = buildPathGrid();
        VBox progressCard = buildProgressCard();
        VBox logCard = buildLogCard();
        HBox actionBar = buildActionBar();

        content.getChildren().addAll(heading, pathGrid, progressCard, logCard, actionBar);
        VBox.setVgrow(logCard, Priority.ALWAYS);
        setCenter(content);
    }

    private VBox buildHeading() {
        Label title = new Label("PDF QR Template Generator");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        Label subtitle = new Label(
                "Place a fixed-position QR and PDF address text into a reusable PNG template.");
        subtitle.setWrapText(true);
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: " + MUTED + ";");

        VBox heading = new VBox(5, title, subtitle);
        heading.setPadding(new Insets(0, 0, 4, 0));
        return heading;
    }

    private GridPane buildPathGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(12));
        grid.setStyle(cardStyle());

        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(112);
        ColumnConstraints fieldColumn = new ColumnConstraints();
        fieldColumn.setHgrow(Priority.ALWAYS);
        ColumnConstraints buttonColumn = new ColumnConstraints();
        buttonColumn.setMinWidth(82);
        grid.getColumnConstraints().addAll(labelColumn, fieldColumn, buttonColumn);

        configurePathField(inputFolderField, "Folder containing PDF files");
        configurePathField(outputFolderField, "Folder for generated PNG files");
        configurePathField(templatePngField, "Raw PNG template");

        addPathRow(grid, 0, "Input Folder", inputFolderField, inputBrowseButton);
        addPathRow(grid, 1, "Output Folder", outputFolderField, outputBrowseButton);
        addPathRow(grid, 2, "Template PNG", templatePngField, templateBrowseButton);
        return grid;
    }

    private void addPathRow(
            GridPane grid, int row, String labelText, TextField field, Button browseButton) {
        Label label = new Label(labelText);
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        styleBrowseButton(browseButton);
        GridPane.setHgrow(field, Priority.ALWAYS);
        grid.add(label, 0, row);
        grid.add(field, 1, row);
        grid.add(browseButton, 2, row);
    }

    private VBox buildProgressCard() {
        progressBar.setMaxWidth(Double.MAX_VALUE);
        progressBar.setPrefHeight(12);
        progressBar.setStyle("-fx-accent: " + ACCENT + ";");
        statusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");

        VBox card = new VBox(8, progressBar, statusLabel);
        card.setPadding(new Insets(14, 16, 14, 16));
        card.setStyle(cardStyle());
        return card;
    }

    private VBox buildLogCard() {
        Label label = new Label("Processing Log");
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        logArea.setEditable(false);
        logArea.setWrapText(true);
        logArea.setPrefRowCount(5);
        logArea.setStyle(
                "-fx-control-inner-background: " + SURFACE + ";"
                        + "-fx-font-family: 'Consolas';"
                        + "-fx-font-size: 12px;"
                        + "-fx-border-color: " + BORDER + ";"
                        + "-fx-border-radius: 5px;"
                        + "-fx-background-radius: 5px;"
        );
        VBox.setVgrow(logArea, Priority.ALWAYS);

        VBox card = new VBox(8, label, logArea);
        card.setPadding(new Insets(14, 16, 14, 16));
        card.setStyle(cardStyle());
        return card;
    }

    private HBox buildActionBar() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        processButton.setDefaultButton(true);
        processButton.setMinWidth(130);
        processButton.setPrefHeight(36);
        processButton.setStyle(
                "-fx-background-color: " + ACCENT + ";"
                        + "-fx-text-fill: white;"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 5px;"
        );

        HBox bar = new HBox(10, spacer, processButton);
        bar.setAlignment(Pos.CENTER_RIGHT);
        return bar;
    }

    private void configurePathField(TextField field, String prompt) {
        field.setPromptText(prompt);
        field.setMaxWidth(Double.MAX_VALUE);
        field.setStyle(
                "-fx-background-color: " + SURFACE + ";"
                        + "-fx-border-color: " + BORDER + ";"
                        + "-fx-border-radius: 5px;"
                        + "-fx-background-radius: 5px;"
        );
    }

    private void styleBrowseButton(Button button) {
        button.setMinWidth(76);
        button.setStyle(
                "-fx-background-color: #e4f0e9;"
                        + "-fx-text-fill: " + ACCENT + ";"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 5px;"
        );
    }

    private String cardStyle() {
        return "-fx-background-color: " + SURFACE + ";"
                + "-fx-border-color: " + BORDER + ";"
                + "-fx-border-radius: 7px;"
                + "-fx-background-radius: 7px;";
    }
}
