package gui;

import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class AdminUi {
    private AdminUi() {
    }

    public static JPanel actionBar(String titleText, String subtitleText) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        styleActionBar(panel, titleText, subtitleText);
        return panel;
    }

    public static void styleActionBar(JPanel panel, String titleText, String subtitleText) {
        panel.setBackground(GuiTheme.SURFACE_ALT);
        panel.setBorder(new EmptyBorder(6, 8, 6, 8));

        JLabel title = new JLabel(titleText);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));

        JLabel subtitle = new JLabel(subtitleText);
        subtitle.setBorder(new EmptyBorder(0, 8, 0, 18));

        panel.add(title);
        panel.add(subtitle);
        panel.setBorder(new LineBorder(GuiTheme.BORDER));
    }
}
