package gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.JTableHeader;

public class GuiTheme {
    public static final Color BACKGROUND = new Color(244, 240, 232);
    public static final Color SURFACE = new Color(255, 252, 247);
    public static final Color SURFACE_ALT = new Color(235, 228, 216);
    public static final Color TEXT = new Color(40, 35, 30);
    public static final Color BORDER = new Color(190, 178, 160);
    public static final Color TABLE_ROW = SURFACE;
    public static final Color TABLE_ROW_ALT = new Color(245, 238, 226);
    public static final Color TABLE_SELECTED = new Color(205, 205, 205);
    public static final Color TABLE_HEADER = new Color(224, 215, 201);

    private GuiTheme() {
    }

    public static void install() {
        Font font = new Font("Segoe UI", Font.PLAIN, 13);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Button.font", font);
        UIManager.put("Label.font", font);
        UIManager.put("TextField.font", font);
        UIManager.put("Table.font", font);
        UIManager.put("TableHeader.font", font.deriveFont(Font.BOLD));
        UIManager.put("TabbedPane.font", font);
        UIManager.put("TabbedPane.background", BACKGROUND);
        UIManager.put("TabbedPane.foreground", TEXT);
        UIManager.put("TabbedPane.selected", SURFACE);
        UIManager.put("TabbedPane.contentAreaColor", SURFACE);
        UIManager.put("TabbedPane.focus", BORDER);
    }

    public static void applyTo(Component component) {
        if (component instanceof JPanel) {
            component.setBackground(BACKGROUND);
        }

        if (component instanceof JLabel) {
            component.setForeground(TEXT);
        }

        if (component instanceof JButton) {
            styleButton((JButton) component);
        }

        if (component instanceof JTextField) {
            JTextField textField = (JTextField) component;
            textField.setBackground(SURFACE);
            textField.setForeground(TEXT);
            textField.setCaretColor(TEXT);
        }

        if (component instanceof JTextArea) {
            JTextArea textArea = (JTextArea) component;
            textArea.setBackground(SURFACE);
            textArea.setForeground(TEXT);
            textArea.setCaretColor(TEXT);
        }

        if (component instanceof JPasswordField) {
            JPasswordField passwordField = (JPasswordField) component;
            passwordField.setBackground(SURFACE);
            passwordField.setForeground(TEXT);
            passwordField.setCaretColor(TEXT);
        }

        if (component instanceof JComboBox) {
            JComboBox<?> comboBox = (JComboBox<?>) component;
            comboBox.setBackground(SURFACE);
            comboBox.setForeground(TEXT);
        }

        if (component instanceof JTable) {
            styleTable((JTable) component);
        }

        if (component instanceof JTabbedPane) {
            JTabbedPane tabs = (JTabbedPane) component;
            tabs.setBackground(BACKGROUND);
            tabs.setForeground(TEXT);
        }

        if (component instanceof JScrollPane) {
            JScrollPane scrollPane = (JScrollPane) component;
            scrollPane.getViewport().setBackground(SURFACE);
            scrollPane.setBorder(new LineBorder(BORDER));
        }

        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                applyTo(child);
            }
        }
    }

    private static void styleButton(JButton button) {
        button.setBackground(SURFACE_ALT);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(5, 10, 5, 10));
    }

    private static void styleTable(JTable table) {
        table.setBackground(TABLE_ROW);
        table.setForeground(TEXT);
        table.setGridColor(BORDER);
        table.setRowHeight(24);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new java.awt.Dimension(1, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(TABLE_SELECTED);
        table.setSelectionForeground(TEXT);

        JTableHeader header = table.getTableHeader();
        header.setBackground(TABLE_HEADER);
        header.setForeground(Color.BLACK);
        header.setBorder(new LineBorder(BORDER));
        header.setReorderingAllowed(false);
    }
}
