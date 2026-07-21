package com.keycombiner.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.text.*;
import java.awt.*;

public class KeyCombinerView extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final Color PAGE_BG = new Color(239, 247, 250);
    private static final Color CARD_BG = new Color(252, 254, 255);
    private static final Color BORDER = new Color(202, 223, 232);
    private static final Color TEXT = new Color(25, 54, 66);
    private static final Color MUTED = new Color(92, 119, 132);
    private static final Color ACCENT = new Color(27, 135, 84);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 21);
    private static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font UI_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font MONO_FONT = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    public final JTextField inputPathField = new JTextField();
    public final JTextField outputPathField = new JTextField();
    public final JTextField kek2Field = new JTextField();

    public final JButton browseInput = new JButton("Browse...");
    public final JButton browseOutput = new JButton("Select...");
    public final JButton runButton = new JButton("Run Batch Processing");

    @SuppressWarnings("this-escape")
    public KeyCombinerView() {
        super("Key Combiner");

        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBackground(PAGE_BG);
        root.setBorder(new EmptyBorder(18, 18, 18, 18));
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildContent(), BorderLayout.CENTER);

        styleTextField(inputPathField, "Select the input text file");
        styleTextField(outputPathField, "Select the output folder");
        styleTextField(kek2Field, "Enter 32 hex digits");
        ((AbstractDocument) kek2Field.getDocument()).setDocumentFilter(new Hex32DocumentFilter());

        styleButton(browseInput, false);
        styleButton(browseOutput, false);
        styleButton(runButton, true);

        pack();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setOpaque(false);

        JLabel title = new JLabel("Key Combiner");
        title.setFont(TITLE_FONT);
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("Merge source keys into export-ready output with a single secure batch run.");
        subtitle.setFont(SUBTITLE_FONT);
        subtitle.setForeground(MUTED);

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new GridLayout(1, 2, 18, 0));
        content.setOpaque(false);
        content.add(buildFilesCard());
        content.add(buildSecurityCard());
        return content;
    }

    private JPanel buildFilesCard() {
        JPanel card = createCard();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        card.add(sectionTitle("File Setup"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(14, 0, 6, 0);
        card.add(fieldLabel("Input File"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(fieldRow(inputPathField, browseInput), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(fieldLabel("Output Folder"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(fieldRow(outputPathField, browseOutput), gbc);

        return card;
    }

    private JPanel buildSecurityCard() {
        JPanel card = createCard();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        card.add(sectionTitle("Processing"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(14, 0, 6, 0);
        card.add(fieldLabel("KEK2 (32 hex digits)"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(kek2Field, gbc);

        gbc.gridy++;
        JLabel helper = new JLabel("Only hexadecimal characters are accepted. Invalid characters are removed automatically.");
        helper.setFont(SUBTITLE_FONT);
        helper.setForeground(MUTED);
        card.add(helper, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(22, 0, 0, 0);
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        card.add(runButton, gbc);

        return card;
    }

    private JPanel createCard() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(18, 18, 18, 18)
        ));
        return panel;
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(TEXT);
        return label;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT);
        return label;
    }

    private JPanel fieldRow(JTextField field, JButton button) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setOpaque(false);
        panel.add(field, BorderLayout.CENTER);
        panel.add(button, BorderLayout.EAST);
        return panel;
    }

    private void styleTextField(JTextField field, String tooltip) {
        field.setFont(MONO_FONT);
        field.setColumns(48);
        field.setToolTipText(tooltip);
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(9, 12, 9, 12)
        ));
    }

    private void styleButton(JButton button, boolean primary) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 18, 10, 18));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        if (primary) {
            button.setBackground(ACCENT);
            button.setForeground(new Color(18, 45, 32));
        } else {
            button.setBackground(new Color(227, 241, 247));
            button.setForeground(TEXT);
        }
    }

    private static class Hex32DocumentFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {
            replace(fb, offset, 0, string, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            String existing = fb.getDocument().getText(0, fb.getDocument().getLength());
            String before = existing.substring(0, offset);
            String after = existing.substring(Math.min(existing.length(), offset + length));
            String incoming = text == null ? "" : text;

            String candidate = (before + incoming + after)
                    .replaceAll("\\s+", "")
                    .toUpperCase()
                    .replaceAll("[^0-9A-F]", "");

            if (candidate.length() > 32) {
                candidate = candidate.substring(0, 32);
            }

            fb.replace(0, existing.length(), candidate, attrs);
        }

        @Override
        public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
            replace(fb, offset, length, "", null);
        }
    }
}
