package controller;

import model.PDFConverterModel;
import util.FXPickers;
import view.ConverterView;

import javax.swing.*;
import java.io.File;

public class ConverterController {
    private final PDFConverterModel model;
    private final ConverterView view;

    private int customWidth = 491;
    private int customHeight = 319;
    private String lastNonCustomSize = "N910Pro";
    private boolean updatingSizeSelection = false;

    public ConverterController(PDFConverterModel model, ConverterView view) {
        this.model = model;
        this.view = view;

        updateCustomSizeLabel();

        view.getInputButton().addActionListener(e -> chooseInput());
        view.getOutputButton().addActionListener(e -> chooseOutput());
        view.getConvertButton().addActionListener(e -> startConversion());
        view.getSizeCombo().addActionListener(e -> handleSizeSelection());
    }

    private void chooseInput() {
        File home = defaultDirectory(view.getInputField().getText().trim());
        File chosen = FXPickers.chooseDirectory("Select Input Folder", home);
        if (chosen != null) {
            view.getInputField().setText(chosen.getAbsolutePath());
        }
    }

    private void chooseOutput() {
        File home = defaultDirectory(view.getOutputField().getText().trim());
        File chosen = FXPickers.chooseDirectory("Select Output Folder", home);
        if (chosen != null) {
            view.getOutputField().setText(chosen.getAbsolutePath());
        }
    }

    private void handleSizeSelection() {
        if (updatingSizeSelection) {
            return;
        }

        Object selected = view.getSizeCombo().getSelectedItem();
        if ("Custom".equals(selected)) {
            int[] customSize = askCustomSize();
            if (customSize == null) {
                updatingSizeSelection = true;
                view.getSizeCombo().setSelectedItem(lastNonCustomSize);
                updatingSizeSelection = false;
                return;
            }
            customWidth = customSize[0];
            customHeight = customSize[1];
            updateCustomSizeLabel();
            return;
        }

        if (selected instanceof String) {
            lastNonCustomSize = (String) selected;
        }
        updateCustomSizeLabel();
    }

    private void startConversion() {
        File inputDir = parseDirectory(view.getInputField().getText().trim(), true);
        File outputDir = parseDirectory(view.getOutputField().getText().trim(), false);

        if (inputDir == null || outputDir == null) {
            return;
        }

        int[] targetSize = resolveTargetSize();
        File[] pdfs = model.listPdfFiles(inputDir);
        if (pdfs.length == 0) {
            JOptionPane.showMessageDialog(view, "No PDF files found in input folder.");
            return;
        }

        view.getConvertButton().setEnabled(false);
        view.getInputButton().setEnabled(false);
        view.getOutputButton().setEnabled(false);
        view.getInputField().setEnabled(false);
        view.getOutputField().setEnabled(false);
        view.getSizeCombo().setEnabled(false);
        view.getProgressBar().setValue(0);
        view.appendLog("Found " + pdfs.length + " PDF(s). Starting with size " +
                targetSize[0] + "*" + targetSize[1] + "...");

        SwingWorker<Void, String> worker = new SwingWorker<>() {
            int ok = 0;

            @Override
            protected Void doInBackground() {
                for (int i = 0; i < pdfs.length; i++) {
                    File pdf = pdfs[i];
                    File saved = model.convertOne(pdf, outputDir, targetSize[0], targetSize[1]);
                    if (saved != null) {
                        ok++;
                        publish("[OK] Saved: " + saved.getAbsolutePath());
                    } else {
                        publish("[FAIL] Failed: " + pdf.getName());
                    }
                    int pct = (int) Math.round(((i + 1) * 100.0) / pdfs.length);
                    setProgress(pct);
                }
                return null;
            }

            @Override
            protected void process(java.util.List<String> chunks) {
                for (String line : chunks) {
                    view.appendLog(line);
                }
                view.getProgressBar().setValue(getProgress());
            }

            @Override
            protected void done() {
                view.getConvertButton().setEnabled(true);
                view.getInputButton().setEnabled(true);
                view.getOutputButton().setEnabled(true);
                view.getInputField().setEnabled(true);
                view.getOutputField().setEnabled(true);
                view.getSizeCombo().setEnabled(true);
                view.getProgressBar().setValue(100);
                JOptionPane.showMessageDialog(view,
                        String.format("Finished. %d/%d files saved.", ok, pdfs.length));
            }
        };
        worker.execute();
    }

    private int[] resolveTargetSize() {
        Object selected = view.getSizeCombo().getSelectedItem();
        if ("N950s".equals(selected)) {
            return new int[] {410, 319};
        }
        if ("Custom".equals(selected)) {
            return new int[] {customWidth, customHeight};
        }
        return new int[] {491, 319};
    }

    private int[] askCustomSize() {
        String widthValue = JOptionPane.showInputDialog(view, "Enter custom width", customWidth);
        if (widthValue == null) {
            return null;
        }

        String heightValue = JOptionPane.showInputDialog(view, "Enter custom height", customHeight);
        if (heightValue == null) {
            return null;
        }

        try {
            int width = Integer.parseInt(widthValue.trim());
            int height = Integer.parseInt(heightValue.trim());
            if (width <= 0 || height <= 0) {
                JOptionPane.showMessageDialog(view, "Width and height must be greater than 0.");
                return null;
            }
            return new int[] {width, height};
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "Please enter valid numeric width and height.");
            return null;
        }
    }

    private void updateCustomSizeLabel() {
        Object selected = view.getSizeCombo().getSelectedItem();
        if ("N950s".equals(selected)) {
            view.getCustomSizeLabel().setText("410*319");
            return;
        }
        if ("Custom".equals(selected)) {
            view.getCustomSizeLabel().setText(customWidth + "*" + customHeight);
            return;
        }
        view.getCustomSizeLabel().setText("491*319");
    }

    private File parseDirectory(String path, boolean mustExist) {
        if (path.isBlank()) {
            JOptionPane.showMessageDialog(view, "Please enter both input and output folders.");
            return null;
        }

        File dir = new File(path);
        if (mustExist) {
            if (!dir.isDirectory()) {
                JOptionPane.showMessageDialog(view, "Input folder not found:\n" + dir.getAbsolutePath());
                return null;
            }
            return dir;
        }

        if (dir.exists() && !dir.isDirectory()) {
            JOptionPane.showMessageDialog(view, "Output path is not a folder:\n" + dir.getAbsolutePath());
            return null;
        }

        if (!dir.exists() && !dir.mkdirs()) {
            JOptionPane.showMessageDialog(view, "Cannot create output folder:\n" + dir.getAbsolutePath());
            return null;
        }

        return dir;
    }

    private File defaultDirectory(String currentPath) {
        if (!currentPath.isBlank()) {
            File current = new File(currentPath);
            if (current.isDirectory()) {
                return current;
            }
            File parent = current.getParentFile();
            if (parent != null && parent.isDirectory()) {
                return parent;
            }
        }
        return new File(System.getProperty("user.home"));
    }
}
