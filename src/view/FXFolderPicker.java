package view;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class FXFolderPicker {
    private FXFolderPicker() {}

    public static File chooseFolder(String title, File initialDir) {
        File nativeChoice = chooseFolderWithWindowsShell(title, initialDir);
        if (nativeChoice != null) {
            return nativeChoice;
        }

        JFileChooser chooser = new JFileChooser(initialDir);
        chooser.setDialogTitle(title != null ? title : "Select Folder");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        return chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION
                ? chooser.getSelectedFile()
                : null;
    }

    private static File chooseFolderWithWindowsShell(String title, File initialDir) {
        if (!isWindows()) {
            return null;
        }

        try {
            String safeTitle = escapeForPowerShell(title != null ? title : "Select Folder");
            String safeInitialDir = initialDir != null ? escapeForPowerShell(initialDir.getAbsolutePath()) : "";

            String command =
                    "$shell = New-Object -ComObject Shell.Application; " +
                    "$start = '" + safeInitialDir + "'; " +
                    "$folder = $shell.BrowseForFolder(0, '" + safeTitle + "', 0, $start); " +
                    "if ($folder -ne $null) { [Console]::OutputEncoding = [System.Text.Encoding]::UTF8; " +
                    "[Console]::WriteLine($folder.Self.Path) }";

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
                if (selectedPath != null && !selectedPath.isBlank()) {
                    File selected = new File(selectedPath.trim());
                    if (selected.isDirectory()) {
                        return selected;
                    }
                }
            }
        } catch (Exception ignored) {}

        return null;
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    private static String escapeForPowerShell(String value) {
        return value.replace("'", "''");
    }
}
