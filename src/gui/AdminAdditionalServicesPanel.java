package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import app.DataStore;
import enums.AdditionalServiceType;
import model.AdditionalService;
import model.Reservation;

public class AdminAdditionalServicesPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private DataStore dataStore;
    private DefaultTableModel servicesModel;
    private JTable servicesTable;

    public AdminAdditionalServicesPanel(DataStore dataStore) {
        this.dataStore = dataStore;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(14, 14, 14, 14));
        add(createButtonPanel(), BorderLayout.NORTH);
        add(new JScrollPane(createTable()), BorderLayout.CENTER);
        refresh();
    }

    private JPanel createButtonPanel() {
        JPanel buttons = AdminUi.actionBar("Dodatne usluge", "GPS, sediste, osiguranje i produzenje");
        JButton add = new JButton("Dodaj uslugu");
        JButton edit = new JButton("Izmeni");
        JButton delete = new JButton("Obrisi uslugu");
        JButton refresh = new JButton("Osvezi");

        add.addActionListener(e -> addService());
        edit.addActionListener(e -> editSelectedService());
        delete.addActionListener(e -> deleteSelectedService());
        refresh.addActionListener(e -> refresh());

        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(refresh);
        return buttons;
    }

    private JTable createTable() {
        servicesModel = new DefaultTableModel(new Object[]{"ID", "Tip", "Naziv", "Po danu"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        servicesTable = new JTable(servicesModel);
        servicesTable.setAutoCreateRowSorter(true);
        return servicesTable;
    }

    private void refresh() {
        servicesModel.setRowCount(0);
        for (AdditionalService service : dataStore.getAdditionalServices()) {
            servicesModel.addRow(new Object[]{
                    service.getId(),
                    service.getType(),
                    service.getName(),
                    service.isChargedPerDay() ? "Da" : "Ne"
            });
        }
    }

    private void addService() {
        JComboBox<AdditionalServiceType> type = new JComboBox<>(AdditionalServiceType.values());
        JTextField name = new JTextField();
        JCheckBox chargedPerDay = new JCheckBox("Naplatiti po danu");
        JPanel panel = createForm(type, name, chargedPerDay);

        if (confirm(panel, "Dodavanje dodatne usluge")) {
            if (name.getText().trim().isEmpty()) {
                show("Naziv usluge je obavezan.");
                return;
            }
            dataStore.getAdditionalServices().add(new AdditionalService(
                    "as" + (dataStore.getAdditionalServices().size() + 1),
                    (AdditionalServiceType) type.getSelectedItem(),
                    name.getText().trim(),
                    chargedPerDay.isSelected()
            ));
            refresh();
        }
    }

    private void editSelectedService() {
        AdditionalService service = getSelectedService();
        if (service == null) {
            return;
        }

        JComboBox<AdditionalServiceType> type = new JComboBox<>(AdditionalServiceType.values());
        type.setSelectedItem(service.getType());
        JTextField name = new JTextField(service.getName());
        JCheckBox chargedPerDay = new JCheckBox("Naplatiti po danu", service.isChargedPerDay());

        if (confirm(createForm(type, name, chargedPerDay), "Izmena dodatne usluge")) {
            service.setType((AdditionalServiceType) type.getSelectedItem());
            service.setName(name.getText());
            service.setChargedPerDay(chargedPerDay.isSelected());
            refresh();
        }
    }

    private JPanel createForm(JComboBox<AdditionalServiceType> type, JTextField name, JCheckBox chargedPerDay) {
        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Tip"));
        panel.add(type);
        panel.add(new JLabel("Naziv"));
        panel.add(name);
        panel.add(new JLabel("Obracun"));
        panel.add(chargedPerDay);
        return panel;
    }

    private void deleteSelectedService() {
        AdditionalService service = getSelectedService();
        if (service == null) {
            return;
        }
        if (isServiceInUse(service)) {
            show("Usluga ne moze da se obrise jer se koristi u rezervacijama.");
            return;
        }
        dataStore.getAdditionalServices().remove(service);
        refresh();
    }

    private AdditionalService getSelectedService() {
        int row = servicesTable.getSelectedRow();
        if (row < 0) {
            show("Izaberite dodatnu uslugu.");
            return null;
        }
        String id = servicesModel.getValueAt(servicesTable.convertRowIndexToModel(row), 0).toString();
        for (AdditionalService service : dataStore.getAdditionalServices()) {
            if (service.getId().equals(id)) {
                return service;
            }
        }
        return null;
    }

    private boolean isServiceInUse(AdditionalService service) {
        for (Reservation reservation : dataStore.getReservations()) {
            if (reservation.getAdditionalServices().contains(service)) {
                return true;
            }
        }
        return false;
    }

    private boolean confirm(JPanel panel, String title) {
        return JOptionPane.showConfirmDialog(this, panel, title, JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION;
    }

    private void show(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}

