package app;

import com.keycombiner.controller.KeyCombinerController;
import com.keycombiner.model.KeyCombinerModel;
import com.keycombiner.view.KeyCombinerView;
import com.pdfqrtemplate.controller.PdfQrTemplateController;
import com.pdfqrtemplate.model.PdfQrTemplateModel;
import com.pdfqrtemplate.view.PdfQrTemplateView;
import controller.ConverterController;
import model.PDFConverterModel;
import util.IconLoader;
import view.ConverterView;

import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class Launcher {
    private static final Color PAGE_BG = new Color(239, 247, 250);
    private static final Color CARD_BG = new Color(252, 254, 255);
    private static final Color BORDER = new Color(202, 223, 232);
    private static final Color TEXT = new Color(25, 54, 66);
    private static final Color MUTED = new Color(92, 119, 132);
    private static final Color ACCENT = new Color(16, 144, 198);

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            KeyCombinerView kcView = new KeyCombinerView();
            kcView.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
            KeyCombinerModel kcModel = new KeyCombinerModel();
            new KeyCombinerController(kcView, kcModel);

            Container kcPanel = kcView.getContentPane();
            kcView.setContentPane(new JPanel());

            ConverterView pdfView = new ConverterView();
            pdfView.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
            PDFConverterModel pdfModel = new PDFConverterModel();
            new ConverterController(pdfModel, pdfView);

            Container pdfPanel = pdfView.getContentPane();
            pdfView.setContentPane(new JPanel());

            JTabbedPane tabs = new JTabbedPane();
            tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
            tabs.setBackground(CARD_BG);
            tabs.setForeground(TEXT);
            tabs.addTab("Key Combiner", kcPanel);
            tabs.addTab("PDF -> PNG", pdfPanel);
            addPdfQrTemplateTab(tabs);
            tabs.addTab("About", buildAboutPanel());

            JFrame frame = new JFrame("ZZTL Tools Hub");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setContentPane(tabs);
            Rectangle usableScreen = GraphicsEnvironment
                    .getLocalGraphicsEnvironment().getMaximumWindowBounds();
            int width = Math.min(900, (int) (usableScreen.width * 0.94));
            int height = Math.min(520, (int) (usableScreen.height * 0.90));
            frame.setSize(width, height);
            frame.setMinimumSize(new Dimension(
                    Math.min(760, width), Math.min(460, height)));
            frame.setLocationRelativeTo(null);

            try {
                java.util.List<Image> appIcons = IconLoader.loadSwing("app");
                frame.setIconImages(appIcons);
                if (!appIcons.isEmpty()
                        && Taskbar.isTaskbarSupported()
                        && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
                    Taskbar.getTaskbar().setIconImage(appIcons.get(appIcons.size() - 1));
                }
            } catch (Throwable ignored) {}

            frame.setVisible(true);
        });
    }

    private static void addPdfQrTemplateTab(JTabbedPane tabs) {
        JFXPanel javaFxPanel = new JFXPanel();
        tabs.addTab("PDF QR Template", javaFxPanel);

        Platform.runLater(() -> {
            PdfQrTemplateView view = new PdfQrTemplateView();
            PdfQrTemplateModel model = new PdfQrTemplateModel();
            new PdfQrTemplateController(model, view);
            javaFxPanel.setScene(new Scene(view));
        });
    }

    private static JPanel buildAboutPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(PAGE_BG);
        wrapper.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(28, 36, 28, 36)
        ));

        JLabel title = new JLabel("ZZTL Tools Hub");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("Desktop utility collection for key processing and PDF image generation");
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        JPanel badge = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        badge.setOpaque(false);
        JLabel accent = new JLabel("Built by Yeafat Hossain");
        accent.setOpaque(true);
        accent.setBackground(new Color(226, 242, 248));
        accent.setForeground(ACCENT);
        accent.setBorder(new EmptyBorder(6, 10, 6, 10));
        badge.add(accent);

        JLabel contact = new JLabel("Phone: 01987477615");
        contact.setAlignmentX(Component.CENTER_ALIGNMENT);
        contact.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        contact.setForeground(TEXT);

        JLabel mail = new JLabel("Email: yeafathossain@gmail.com");
        mail.setAlignmentX(Component.CENTER_ALIGNMENT);
        mail.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        mail.setForeground(TEXT);

        card.add(title);
        card.add(Box.createVerticalStrut(10));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(18));
        card.add(badge);
        card.add(Box.createVerticalStrut(18));
        card.add(contact);
        card.add(Box.createVerticalStrut(8));
        card.add(mail);

        wrapper.add(card);
        return wrapper;
    }
}
