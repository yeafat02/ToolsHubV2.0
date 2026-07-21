package view;

import util.IconLoader;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class ConverterView extends JFrame {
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

    private final JButton inputButton = new JButton("Browse...");
    private final JButton outputButton = new JButton("Browse...");
    private final JButton convertButton = new JButton("Convert All PDFs");

    private final JTextField inputField = new JTextField();
    private final JTextField outputField = new JTextField();
    private final JComboBox<String> sizeCombo =
            new JComboBox<>(new String[] {"N910Pro", "N950s", "Custom"});
    private final JLabel customSizeLabel = new JLabel("491*319");

    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JTextArea logArea = new JTextArea(10, 60);

    @SuppressWarnings("this-escape")
    public ConverterView() {
        super("PDF To PNG Converter");
        setIconImages(IconLoader.loadSwing("app"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBackground(PAGE_BG);
        root.setBorder(new EmptyBorder(18, 18, 18, 18));
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildContent(), BorderLayout.CENTER);

        styleTextField(inputField, "Type or paste the input folder path");
        styleTextField(outputField, "Type or paste the output folder path");
        styleComboBox(sizeCombo);
        styleButton(inputButton, false);
        styleButton(outputButton, false);
        styleButton(convertButton, true);
        styleProgressBar();
        styleLogArea();

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setOpaque(false);

        JLabel title = new JLabel("PDF to PNG Generator");
        title.setFont(TITLE_FONT);
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("Select folders, choose a target device size, and convert all PDFs in one run.");
        subtitle.setFont(SUBTITLE_FONT);
        subtitle.setForeground(MUTED);

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(18, 18));
        content.setOpaque(false);

        JPanel topCards = new JPanel(new GridLayout(1, 2, 18, 0));
        topCards.setOpaque(false);
        topCards.add(buildSourceCard());
        topCards.add(buildOptionsCard());

        content.add(topCards, BorderLayout.NORTH);
        content.add(buildActivityCard(), BorderLayout.CENTER);
        return content;
    }

    private JPanel buildSourceCard() {
        JPanel card = createCard();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        card.add(sectionTitle("Folders"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(14, 0, 6, 0);
        card.add(fieldLabel("Input Folder"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(fieldRow(inputField, inputButton), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(fieldLabel("Output Folder"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(fieldRow(outputField, outputButton), gbc);

        return card;
    }

    private JPanel buildOptionsCard() {
        JPanel card = createCard();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        card.add(sectionTitle("Output Settings"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(14, 0, 6, 0);
        card.add(fieldLabel("Target Profile"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(sizeRow(), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(4, 0, 0, 0);
        JLabel helper = new JLabel("Custom asks for width and height immediately when selected.");
        helper.setFont(SUBTITLE_FONT);
        helper.setForeground(MUTED);
        card.add(helper, gbc);

        return card;
    }

    private JPanel buildActivityCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 14));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(sectionTitle("Activity"), BorderLayout.WEST);
        top.add(convertButton, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(new JScrollPane(logArea), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(progressBar, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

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

    private JPanel sizeRow() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(2, 0, 6, 0));
        panel.add(sizeCombo);
        panel.add(Box.createHorizontalStrut(12));
        customSizeLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        customSizeLabel.setForeground(ACCENT);
        panel.add(customSizeLabel);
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

    private void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setFont(UI_FONT);
        comboBox.setPreferredSize(new Dimension(145, 34));
        comboBox.setBackground(Color.WHITE);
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

    private void styleProgressBar() {
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        progressBar.setForeground(ACCENT);
        progressBar.setBackground(new Color(225, 237, 243));
        progressBar.setBorder(new LineBorder(BORDER, 1, true));
    }

    private void styleLogArea() {
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        logArea.setBackground(new Color(246, 251, 253));
        logArea.setForeground(TEXT);
        logArea.setBorder(new EmptyBorder(10, 10, 10, 10));
    }

    public JButton getInputButton() { return inputButton; }
    public JButton getOutputButton() { return outputButton; }
    public JButton getConvertButton() { return convertButton; }
    public JTextField getInputField() { return inputField; }
    public JTextField getOutputField() { return outputField; }
    public JComboBox<String> getSizeCombo() { return sizeCombo; }
    public JLabel getCustomSizeLabel() { return customSizeLabel; }
    public JProgressBar getProgressBar() { return progressBar; }
    public JTextArea getLogArea() { return logArea; }

    public void appendLog(String line) {
        logArea.append(line + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }
}
