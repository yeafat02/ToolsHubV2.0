package util;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class FXPickers {
    private FXPickers() {}

    public static File chooseFile(String title, File initialDir, String... wildcards) {
        File nativeChoice = chooseFileWithWindowsFileDialog(title, initialDir, wildcards);
        if (nativeChoice != null) {
            return nativeChoice;
        }

        JFileChooser chooser = new JFileChooser(initialDir);
        chooser.setDialogTitle(title != null ? title : "Select file");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setAcceptAllFileFilterUsed(true);
        return chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION
                ? chooser.getSelectedFile()
                : null;
    }

    public static File chooseDirectory(String title, File initialDir) {
        File nativeChoice = chooseDirectoryWithWindowsFileDialog(title, initialDir);
        if (nativeChoice != null) {
            return nativeChoice;
        }

        JFileChooser chooser = new JFileChooser(initialDir);
        chooser.setDialogTitle(title != null ? title : "Select folder");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        return chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION
                ? chooser.getSelectedFile()
                : null;
    }

    private static File chooseFileWithWindowsFileDialog(String title, File initialDir, String... wildcards) {
        if (!isWindows()) {
            return null;
        }

        try {
            String safeTitle = escapeForPowerShell(title != null ? title : "Select File");
            String safeInitialDir = initialDir != null ? escapeForPowerShell(initialDir.getAbsolutePath()) : "";
            String filter = buildWindowsFilter(wildcards);

            String command =
                    "Add-Type -AssemblyName System.Windows.Forms; " +
                    "$dialog = New-Object System.Windows.Forms.OpenFileDialog; " +
                    "$dialog.Title = '" + safeTitle + "'; " +
                    "$dialog.CheckFileExists = $true; " +
                    "$dialog.CheckPathExists = $true; " +
                    "$dialog.Multiselect = $false; " +
                    "$dialog.Filter = '" + escapeForPowerShell(filter) + "'; " +
                    "if ('" + safeInitialDir + "' -ne '' -and (Test-Path '" + safeInitialDir + "')) { " +
                    "$dialog.InitialDirectory = '" + safeInitialDir + "' }; " +
                    "if ($dialog.ShowDialog() -eq [System.Windows.Forms.DialogResult]::OK) { " +
                    "[Console]::OutputEncoding = [System.Text.Encoding]::UTF8; " +
                    "[Console]::WriteLine($dialog.FileName) }";

            return runDialogCommand(command, false);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static File chooseDirectoryWithWindowsFileDialog(String title, File initialDir) {
        if (!isWindows()) {
            return null;
        }

        try {
            String safeTitle = escapeForPowerShell(title != null ? title : "Select Folder");
            String safeInitialDir = initialDir != null ? escapeForPowerShell(initialDir.getAbsolutePath()) : "";

            String command =
                    "Add-Type -AssemblyName System.Windows.Forms; " +
                    "$dialog = New-Object System.Windows.Forms.OpenFileDialog; " +
                    "$dialog.Title = '" + safeTitle + "'; " +
                    "$dialog.ValidateNames = $false; " +
                    "$dialog.CheckFileExists = $false; " +
                    "$dialog.CheckPathExists = $true; " +
                    "$dialog.FileName = 'Select Folder'; " +
                    "if ('" + safeInitialDir + "' -ne '' -and (Test-Path '" + safeInitialDir + "')) { " +
                    "$dialog.InitialDirectory = '" + safeInitialDir + "' }; " +
                    "if ($dialog.ShowDialog() -eq [System.Windows.Forms.DialogResult]::OK) { " +
                    "[Console]::OutputEncoding = [System.Text.Encoding]::UTF8; " +
                    "[Console]::WriteLine((Split-Path -Parent $dialog.FileName)) }";

            return runDialogCommand(command, true);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static File runDialogCommand(String command, boolean requireDirectory) {
        try {
            Process process = new ProcessBuilder(
                    "powershell",
                    "-NoProfile",
                    "-STA",
                    "-ExecutionPolicy",
                    "Bypass",
                    "-Command",
                    command
            ).redirectErrorStream(true).start();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String selectedPath = reader.readLine();
                process.waitFor();
                if (selectedPath == null || selectedPath.isBlank()) {
                    return null;
                }

                File selected = new File(selectedPath.trim());
                if (requireDirectory) {
                    return selected.isDirectory() ? selected : null;
                }
                return selected.isFile() ? selected : null;
            }
        } catch (Exception ignored) {
            return null;
        }
    }

    private static String buildWindowsFilter(String... wildcards) {
        if (wildcards == null || wildcards.length == 0) {
            return "All Files (*.*)|*.*";
        }

        StringBuilder patterns = new StringBuilder();
        for (String wildcard : wildcards) {
            if (wildcard == null || wildcard.isBlank()) {
                continue;
            }
            if (patterns.length() > 0) {
                patterns.append(';');
            }
            patterns.append(normalizeWildcard(wildcard));
        }

        if (patterns.length() == 0) {
            return "All Files (*.*)|*.*";
        }

        return "Matching Files (" + patterns + ")|" + patterns + "|All Files (*.*)|*.*";
    }

    private static String normalizeWildcard(String wildcard) {
        String value = wildcard.trim();
        if (value.startsWith("*")) {
            return value;
        }
        if (value.startsWith(".")) {
            return "*" + value;
        }
        return "*." + value;
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    private static String escapeForPowerShell(String value) {
        return value.replace("'", "''");
    }
}
