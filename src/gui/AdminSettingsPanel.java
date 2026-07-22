package gui;

import java.awt.BorderLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import app.DataStore;

public class AdminSettingsPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private DataStore dataStore;

    public AdminSettingsPanel(DataStore dataStore) {
        this.dataStore = dataStore;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(14, 14, 14, 14));
        add(createHeader(), BorderLayout.NORTH);
    }

    private JPanel createHeader() {
        JPanel header = AdminUi.actionBar("Podesavanja", "Parametri poslovnih pravila");
        JTextField defaultDays = new JTextField(String.valueOf(dataStore.getDefaultRentalDays()), 6);
        JButton save = new JButton("Sacuvaj");

        save.addActionListener(e -> {
            Integer days = parsePositiveInt(defaultDays.getText());
            if (days == null) {
                JOptionPane.showMessageDialog(this, "Trajanje najma mora biti pozitivan ceo broj.");
                return;
            }
            dataStore.setDefaultRentalDays(days);
            JOptionPane.showMessageDialog(this, "Podrazumevano trajanje najma je sacuvano.");
        });

        header.add(new JLabel("Default dana najma:"));
        header.add(defaultDays);
        header.add(save);
        return header;
    }

    private Integer parsePositiveInt(String text) {
        try {
            int value = Integer.parseInt(text.trim());
            return value > 0 ? value : null;
        } catch (Exception e) {
            return null;
        }
    }
}

