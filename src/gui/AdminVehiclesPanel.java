package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.JButton;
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
import enums.VehicleStatus;
import model.Vehicle;
import model.VehicleModel;

public class AdminVehiclesPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private DataStore dataStore;
    private DefaultTableModel vehiclesModel;
    private JTable vehiclesTable;

    public AdminVehiclesPanel(DataStore dataStore) {
        this.dataStore = dataStore;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(14, 14, 14, 14));
        add(createButtons(), BorderLayout.NORTH);
        add(new JScrollPane(createTable()), BorderLayout.CENTER);
        refresh();
    }

    private JPanel createButtons() {
        JPanel buttons = AdminUi.actionBar("Vozila", "Fizicki primerci i statusi vozila");
        JButton add = new JButton("Dodaj vozilo");
        JButton edit = new JButton("Izmeni");
        JButton delete = new JButton("Obrisi vozilo");
        JButton refresh = new JButton("Osvezi");
        add.addActionListener(e -> addVehicle());
        edit.addActionListener(e -> editSelectedVehicle());
        delete.addActionListener(e -> deleteSelectedVehicle());
        refresh.addActionListener(e -> refresh());
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(refresh);
        return buttons;
    }

    private JTable createTable() {
        vehiclesModel = new DefaultTableModel(new Object[]{"ID", "Registracija", "Model", "Status", "Km"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vehiclesTable = new JTable(vehiclesModel);
        vehiclesTable.setAutoCreateRowSorter(true);
        return vehiclesTable;
    }

    private void refresh() {
        vehiclesModel.setRowCount(0);
        for (Vehicle vehicle : dataStore.getVehicles()) {
            vehiclesModel.addRow(new Object[]{
                    vehicle.getId(),
                    vehicle.getRegistrationNumber(),
                    vehicle.getModel().getFullName(),
                    vehicle.getStatus(),
                    vehicle.getMileage()
            });
        }
    }

    private void addVehicle() {
        if (dataStore.getVehicleModels().isEmpty()) {
            show("Prvo dodajte model.");
            return;
        }
        JTextField registration = new JTextField();
        JTextField mileage = new JTextField("0");
        JComboBox<VehicleModel> model = new JComboBox<>(dataStore.getVehicleModels().toArray(new VehicleModel[0]));
        JPanel panel = formPanel(new String[]{"Registracija", "Kilometraza"}, new JTextField[]{registration, mileage});
        panel.add(new JLabel("Model"));
        panel.add(model);
        if (confirm(panel, "Dodavanje vozila")) {
            Integer km = parseInt(mileage.getText());
            if (km == null || km < 0 || registrationExists(registration.getText())) {
                show("Proverite registraciju i kilometrazu.");
                return;
            }
            dataStore.getVehicles().add(new Vehicle("v" + (dataStore.getVehicles().size() + 1),
                    registration.getText(), (VehicleModel) model.getSelectedItem(), VehicleStatus.DOSTUPNO, km));
            refresh();
        }
    }

    private void editSelectedVehicle() {
        Vehicle vehicle = getSelectedVehicle();
        if (vehicle == null) {
            return;
        }
        JTextField registration = new JTextField(vehicle.getRegistrationNumber());
        JTextField mileage = new JTextField(String.valueOf(vehicle.getMileage()));
        JComboBox<VehicleStatus> status = new JComboBox<>(VehicleStatus.values());
        status.setSelectedItem(vehicle.getStatus());
        JComboBox<VehicleModel> model = new JComboBox<>(dataStore.getVehicleModels().toArray(new VehicleModel[0]));
        model.setSelectedItem(vehicle.getModel());
        JPanel panel = formPanel(new String[]{"Registracija", "Kilometraza"}, new JTextField[]{registration, mileage});
        panel.add(new JLabel("Status"));
        panel.add(status);
        panel.add(new JLabel("Model"));
        panel.add(model);
        if (confirm(panel, "Izmena vozila")) {
            Integer km = parseInt(mileage.getText());
            if (km == null || km < 0 || (!vehicle.getRegistrationNumber().equalsIgnoreCase(registration.getText())
                    && registrationExists(registration.getText()))) {
                show("Proverite registraciju i kilometrazu.");
                return;
            }
            vehicle.setRegistrationNumber(registration.getText());
            vehicle.setMileage(km);
            vehicle.setStatus((VehicleStatus) status.getSelectedItem());
            vehicle.setModel((VehicleModel) model.getSelectedItem());
            refresh();
        }
    }

    private void deleteSelectedVehicle() {
        Vehicle vehicle = getSelectedVehicle();
        if (vehicle == null) {
            return;
        }
        if (vehicleInRentals(vehicle)) {
            show("Vozilo ne moze da se obrise jer ima izdavanje.");
            return;
        }
        dataStore.getVehicles().remove(vehicle);
        refresh();
    }

    private Vehicle getSelectedVehicle() {
        int row = vehiclesTable.getSelectedRow();
        if (row < 0) {
            show("Izaberite vozilo.");
            return null;
        }
        String id = vehiclesModel.getValueAt(vehiclesTable.convertRowIndexToModel(row), 0).toString();
        for (Vehicle vehicle : dataStore.getVehicles()) {
            if (vehicle.getId().equals(id)) {
                return vehicle;
            }
        }
        return null;
    }

    private boolean vehicleInRentals(Vehicle vehicle) {
        for (model.Rental rental : dataStore.getRentals()) {
            if (rental.getVehicle().equals(vehicle)) {
                return true;
            }
        }
        return false;
    }

    private boolean registrationExists(String registration) {
        for (Vehicle vehicle : dataStore.getVehicles()) {
            if (vehicle.getRegistrationNumber().equalsIgnoreCase(registration)) {
                return true;
            }
        }
        return false;
    }

    private JPanel formPanel(String[] labels, JTextField[] fields) {
        JPanel panel = new JPanel(new GridLayout(0, 2));
        for (int i = 0; i < labels.length; i++) {
            panel.add(new JLabel(labels[i]));
            panel.add(fields[i]);
        }
        return panel;
    }

    private boolean confirm(JPanel panel, String title) {
        return JOptionPane.showConfirmDialog(this, panel, title, JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION;
    }

    private void show(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private Integer parseInt(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (Exception e) {
            return null;
        }
    }
}

