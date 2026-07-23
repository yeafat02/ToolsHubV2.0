package util;

import javafx.application.Platform;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;

import javax.swing.JFileChooser;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/** Native file and folder pickers shared by the Swing and JavaFX screens. */
public final class FXPickers {
    private FXPickers() {}

    public static File chooseFile(String title, File initialDir, String... wildcards) {
        PickerResult result = onJavaFxThread(() -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle(title != null ? title : "Select file");
            if (isUsableDirectory(initialDir)) chooser.setInitialDirectory(initialDir);
            List<String> patterns = normalizeWildcards(wildcards);
            if (!patterns.isEmpty()) {
                chooser.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter("Matching files", patterns));
            }
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("All files", "*.*"));
            return chooser.showOpenDialog(null);
        });
        return result.completed ? result.file : chooseFileWithSwing(title, initialDir);
    }

    public static File chooseDirectory(String title, File initialDir) {
        PickerResult result = onJavaFxThread(() -> {
            DirectoryChooser chooser = new DirectoryChooser();
            chooser.setTitle(title != null ? title : "Select folder");
            if (isUsableDirectory(initialDir)) chooser.setInitialDirectory(initialDir);
            return chooser.showDialog(null);
        });
        return result.completed ? result.file : chooseDirectoryWithSwing(title, initialDir);
    }

    private static PickerResult onJavaFxThread(Supplier<File> picker) {
        AtomicReference<File> selected = new AtomicReference<>();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Runnable action = () -> {
            try {
                selected.set(picker.get());
            } catch (Throwable throwable) {
                failure.set(throwable);
            }
        };

        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            CountDownLatch finished = new CountDownLatch(1);
            try {
                Platform.runLater(() -> {
                    try {
                        action.run();
                    } finally {
                        finished.countDown();
                    }
                });
                finished.await();
            } catch (IllegalStateException exception) {
                failure.set(exception);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                failure.set(exception);
            }
        }
        return new PickerResult(selected.get(), failure.get() == null);
    }

    private static File chooseFileWithSwing(String title, File initialDir) {
        JFileChooser chooser = new JFileChooser(initialDir);
        chooser.setDialogTitle(title != null ? title : "Select file");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        return chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION
                ? chooser.getSelectedFile() : null;
    }

    private static File chooseDirectoryWithSwing(String title, File initialDir) {
        JFileChooser chooser = new JFileChooser(initialDir);
        chooser.setDialogTitle(title != null ? title : "Select folder");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        return chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION
                ? chooser.getSelectedFile() : null;
    }

    private static boolean isUsableDirectory(File directory) {
        return directory != null && directory.isDirectory() && directory.canRead();
    }

    private static List<String> normalizeWildcards(String... wildcards) {
        List<String> patterns = new ArrayList<>();
        if (wildcards == null) return patterns;
        for (String wildcard : wildcards) {
            if (wildcard == null || wildcard.isBlank() || "*.*".equals(wildcard.trim())) continue;
            String value = wildcard.trim();
            patterns.add(value.startsWith("*") ? value
                    : value.startsWith(".") ? "*" + value : "*." + value);
        }
        return patterns;
    }

    private record PickerResult(File file, boolean completed) {}
}
