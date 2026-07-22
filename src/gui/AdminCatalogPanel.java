package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import app.DataStore;
import enums.VehicleCategoryType;
import model.Reservation;
import model.Vehicle;
import model.VehicleCategory;
import model.VehicleModel;

public class AdminCatalogPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private DataStore dataStore;
    private DefaultTableModel categoriesModel;
    private DefaultTableModel modelsModel;
    private JTable categoriesTable;
    private JTable modelsTable;

    public AdminCatalogPanel(DataStore dataStore) {
        this.dataStore = dataStore;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(14, 14, 14, 14));
        add(createContentPanel(), BorderLayout.CENTER);
        refreshAll();
    }

    private JTabbedPane createContentPanel() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Kategorije", createCategoriesPanel());
        tabs.addTab("Modeli", createModelsPanel());
        return tabs;
    }

    private JPanel createCategoriesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel buttons = AdminUi.actionBar("Kategorije", "Grupe vozila");
        JButton add = new JButton("Dodaj kategoriju");
        JButton edit = new JButton("Izmeni");
        JButton delete = new JButton("Obrisi kategoriju");
        add.addActionListener(e -> addCategory());
        edit.addActionListener(e -> editSelectedCategory());
        delete.addActionListener(e -> deleteSelectedCategory());
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);

        categoriesModel = new DefaultTableModel(new Object[]{"ID", "Tip", "Opis"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        categoriesTable = new JTable(categoriesModel);
        panel.add(buttons, BorderLayout.NORTH);
        panel.add(new JScrollPane(categoriesTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createModelsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel buttons = AdminUi.actionBar("Modeli", "Marka, naziv i kategorija");
        JButton add = new JButton("Dodaj model");
        JButton edit = new JButton("Izmeni");
        JButton delete = new JButton("Obrisi model");
        add.addActionListener(e -> addModel());
        edit.addActionListener(e -> editSelectedModel());
        delete.addActionListener(e -> deleteSelectedModel());
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);

        modelsModel = new DefaultTableModel(new Object[]{"ID", "Proizvodjac", "Model", "Kategorija"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modelsTable = new JTable(modelsModel);
        panel.add(buttons, BorderLayout.NORTH);
        panel.add(new JScrollPane(modelsTable), BorderLayout.CENTER);
        return panel;
    }

    private void refreshAll() {
        categoriesModel.setRowCount(0);
        for (VehicleCategory category : dataStore.getVehicleCategories()) {
            categoriesModel.addRow(new Object[]{category.getId(), category.getType(), category.getDescription()});
        }
        modelsModel.setRowCount(0);
        for (VehicleModel model : dataStore.getVehicleModels()) {
            modelsModel.addRow(new Object[]{model.getId(), model.getManufacturer(), model.getName(), model.getCategory().getType()});
        }
    }

    private void addCategory() {
        JComboBox<VehicleCategoryType> type = new JComboBox<>(VehicleCategoryType.values());
        JTextField description = new JTextField();
        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Tip"));
        panel.add(type);
        panel.add(new JLabel("Opis"));
        panel.add(description);
        if (confirm(panel, "Dodavanje kategorije")) {
            dataStore.getVehicleCategories().add(new VehicleCategory("vc" + (dataStore.getVehicleCategories().size() + 1),
                    (VehicleCategoryType) type.getSelectedItem(), description.getText()));
            refreshAll();
        }
    }

    private void editSelectedCategory() {
        VehicleCategory category = getSelectedCategory();
        if (category == null) {
            return;
        }
        JComboBox<VehicleCategoryType> type = new JComboBox<>(VehicleCategoryType.values());
        type.setSelectedItem(category.getType());
        JTextField description = new JTextField(category.getDescription());
        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Tip"));
        panel.add(type);
        panel.add(new JLabel("Opis"));
        panel.add(description);
        if (confirm(panel, "Izmena kategorije")) {
            category.setType((VehicleCategoryType) type.getSelectedItem());
            category.setDescription(description.getText());
            refreshAll();
        }
    }

    private void deleteSelectedCategory() {
        VehicleCategory category = getSelectedCategory();
        if (category == null) {
            return;
        }
        if (categoryInModels(category)) {
            show("Kategorija ne moze da se obrise jer ima modele.");
            return;
        }
        dataStore.getVehicleCategories().remove(category);
        refreshAll();
    }

    private void addModel() {
        if (dataStore.getVehicleCategories().isEmpty()) {
            show("Prvo dodajte kategoriju.");
            return;
        }
        JTextField manufacturer = new JTextField();
        JTextField name = new JTextField();
        JComboBox<VehicleCategory> category = new JComboBox<>(dataStore.getVehicleCategories().toArray(new VehicleCategory[0]));
        JPanel panel = formPanel(new String[]{"Proizvodjac", "Naziv"}, new JTextField[]{manufacturer, name});
        panel.add(new JLabel("Kategorija"));
        panel.add(category);
        if (confirm(panel, "Dodavanje modela")) {
            dataStore.getVehicleModels().add(new VehicleModel("vm" + (dataStore.getVehicleModels().size() + 1),
                    manufacturer.getText(), name.getText(), (VehicleCategory) category.getSelectedItem()));
            refreshAll();
        }
    }

    private void editSelectedModel() {
        VehicleModel model = getSelectedModel();
        if (model == null) {
            return;
        }
        JTextField manufacturer = new JTextField(model.getManufacturer());
        JTextField name = new JTextField(model.getName());
        JComboBox<VehicleCategory> category = new JComboBox<>(dataStore.getVehicleCategories().toArray(new VehicleCategory[0]));
        category.setSelectedItem(model.getCategory());
        JPanel panel = formPanel(new String[]{"Proizvodjac", "Naziv"}, new JTextField[]{manufacturer, name});
        panel.add(new JLabel("Kategorija"));
        panel.add(category);
        if (confirm(panel, "Izmena modela")) {
            model.setManufacturer(manufacturer.getText());
            model.setName(name.getText());
            model.setCategory((VehicleCategory) category.getSelectedItem());
            refreshAll();
        }
    }

    private void deleteSelectedModel() {
        VehicleModel model = getSelectedModel();
        if (model == null) {
            return;
        }
        if (modelInUse(model)) {
            show("Model ne moze da se obrise jer se koristi.");
            return;
        }
        dataStore.getVehicleModels().remove(model);
        refreshAll();
    }

    private VehicleCategory getSelectedCategory() {
        int row = categoriesTable.getSelectedRow();
        if (row < 0) {
            show("Izaberite kategoriju.");
            return null;
        }
        String id = categoriesModel.getValueAt(categoriesTable.convertRowIndexToModel(row), 0).toString();
        for (VehicleCategory category : dataStore.getVehicleCategories()) {
            if (category.getId().equals(id)) {
                return category;
            }
        }
        return null;
    }

    private VehicleModel getSelectedModel() {
        int row = modelsTable.getSelectedRow();
        if (row < 0) {
            show("Izaberite model.");
            return null;
        }
        String id = modelsModel.getValueAt(modelsTable.convertRowIndexToModel(row), 0).toString();
        for (VehicleModel model : dataStore.getVehicleModels()) {
            if (model.getId().equals(id)) {
                return model;
            }
        }
        return null;
    }

    private boolean categoryInModels(VehicleCategory category) {
        for (VehicleModel model : dataStore.getVehicleModels()) {
            if (model.getCategory().equals(category)) {
                return true;
            }
        }
        return false;
    }

    private boolean modelInUse(VehicleModel model) {
        for (Vehicle vehicle : dataStore.getVehicles()) {
            if (vehicle.getModel().equals(model)) {
                return true;
            }
        }
        for (Reservation reservation : dataStore.getReservations()) {
            if (reservation.getVehicleModel().equals(model)) {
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
}

