package com.keycombiner.controller;

import com.keycombiner.model.KeyCombinerModel;
import com.keycombiner.view.KeyCombinerView;
import util.FXPickers; // JavaFX-based native pickers with Swing fallback

import javax.swing.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class KeyCombinerController {
    private static final DateTimeFormatter OUTPUT_TIMESTAMP =
            DateTimeFormatter.ofPattern("ddMMyyyy_HHmmss");

    private final KeyCombinerView view;
    private final KeyCombinerModel model;

    public KeyCombinerController(KeyCombinerView view, KeyCombinerModel model) {
        this.view = view;
        this.model = model;

        view.browseInput.addActionListener(e -> chooseInputFile());
        view.browseOutput.addActionListener(e -> chooseOutputFolder());
        view.runButton.addActionListener(e -> processBatch());
    }

    // ---------- UI actions ----------

    private void chooseInputFile() {
        File home = defaultDirectory(view.inputPathField.getText().trim());
        File chosen = FXPickers.chooseFile("Select Input File", home, "*.*"); // add "*.txt" if you like
        if (chosen != null) {
            view.inputPathField.setText(chosen.getAbsolutePath());
        }
    }

    private void chooseOutputFolder() {
        File home = defaultDirectory(view.outputPathField.getText().trim());
        File chosen = FXPickers.chooseDirectory("Select Output Folder", home);
        if (chosen != null) {
            view.outputPathField.setText(chosen.getAbsolutePath());
        }
    }

    private void processBatch() {
        String inputPath  = view.inputPathField.getText().trim();
        String outputPath = view.outputPathField.getText().trim();
        String kek2       = view.kek2Field.getText().trim();

        if (inputPath.isEmpty())  { alertError("Please select an input file."); return; }
        if (outputPath.isEmpty()) { alertError("Please select an output folder."); return; }
        if (!kek2.matches("[0-9A-Fa-f]{32}")) {
            alertError("KEK2 must be exactly 32 hex digits (0-9, A-F).");
            return;
        }
        if (!confirm("Start batch processing?")) return;

        File inFile = new File(inputPath);
        File outDir = new File(outputPath);
        if (!inFile.isFile()) { alertError("Input file not found."); return; }
        if (!outDir.exists() && !outDir.mkdirs()) {
            alertError("Cannot create output folder.");
            return;
        }

        String kek2Upper = kek2.toUpperCase();
        String timestamp = LocalDateTime.now().format(OUTPUT_TIMESTAMP);
        File outFile = new File(outDir, "combined_output_" + timestamp + ".txt");

        int written = 0, skipped = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(inFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(outFile))) {

            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) { skipped++; continue; }

                String[] parts = line.split("\\s+|\\t+");
                if (parts.length < 4) { skipped++; continue; }

                String mid  = parts[0];
                String tid  = parts[1];
                String kek1 = parts[2].toUpperCase();
                String kcv1 = parts[3].toUpperCase();

                if (!kek1.matches("[0-9A-F]{32}")) { skipped++; continue; }

                String kek3 = model.xorHexStrings(kek1, kek2Upper);

                String formatted = String.format("\"%s\",\"%s\",\"1\",\"%s\",\"%s\",\"%s\",\"\"",
                        mid, tid, kek3, kek2Upper, kcv1);

                writer.write(formatted);
                writer.newLine();
                written++;
            }

        } catch (IOException ex) {
            alertError("Processing failed:\n" + ex.getMessage());
            return;
        }

        alertInfo("Done! Wrote " + written + " line(s). Skipped " + skipped +
                  ".\nOutput: " + outFile.getAbsolutePath());
    }

    // ---------- JOptionPane helpers ----------

    private void alertError(String msg) {
        JOptionPane.showMessageDialog(view, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void alertInfo(String msg) {
        JOptionPane.showMessageDialog(view, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(
                view, msg, "Confirm",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE
        ) == JOptionPane.OK_OPTION;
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
