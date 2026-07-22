package gui;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import app.DataStore;

public class AdminDashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    public AdminDashboardPanel(DataStore dataStore) {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("Pregled sistema");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setBorder(new EmptyBorder(0, 0, 8, 0));

        DefaultTableModel model = new DefaultTableModel(new Object[]{"Podatak", "Ukupno"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        model.addRow(new Object[]{"Korisnici", dataStore.getUsers().size()});
        model.addRow(new Object[]{"Vozila", dataStore.getVehicles().size()});
        model.addRow(new Object[]{"Modeli", dataStore.getVehicleModels().size()});
        model.addRow(new Object[]{"Rezervacije", dataStore.getReservations().size()});
        model.addRow(new Object[]{"Izdavanja", dataStore.getRentals().size()});
        model.addRow(new Object[]{"Pretplate", dataStore.getSubscriptions().size()});

        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);

        JScrollPane tableScroll = new JScrollPane(table);

        JPanel content = new JPanel(new BorderLayout());
        content.add(tableScroll, BorderLayout.CENTER);

        add(title, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
    }
}
