package util;

import javax.swing.*;

public final class FXAlerts {
    private FXAlerts() {}

    public static void info(String title, String message) {
        JOptionPane.showMessageDialog(
                null,
                message,
                titleOr(title, "Info"),
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    public static void error(String title, String message) {
        JOptionPane.showMessageDialog(
                null,
                message,
                titleOr(title, "Error"),
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static boolean confirm(String title, String message) {
        int result = JOptionPane.showConfirmDialog(
                null,
                message,
                titleOr(title, "Confirm"),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        return result == JOptionPane.OK_OPTION;
    }

    private static String titleOr(String title, String defaultTitle) {
        return (title == null || title.isBlank()) ? defaultTitle : title;
    }
}
