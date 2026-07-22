package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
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
import enums.PriceItemType;
import enums.ReservationStatus;
import enums.VehicleCategoryType;
import model.AdditionalService;
import model.Client;
import model.PriceListItem;
import model.Reservation;
import model.Subscription;
import model.User;
import model.Vehicle;
import model.VehicleModel;
import service.ReservationService;
import service.SubscriptionService;

public class ClientPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private DataStore dataStore;
    private Client client;
    private ReservationService reservationService;
    private SubscriptionService subscriptionService;
    private EntityFinder entityFinder;
    private JComboBox<String> categoryCombo;
    private JTextField modelNameField;
    private JTextField manufacturerField;
    private JTextField maxPriceField;
    private JTextField startDateField;
    private JTextField endDateField;
    private JTable modelTable;
    private JTable reservationTable;
    private DefaultTableModel modelTableModel;
    private DefaultTableModel reservationTableModel;

    public ClientPanel(DataStore dataStore, User user, ReservationService reservationService,
                       SubscriptionService subscriptionService,
                       EntityFinder entityFinder) {
        this.dataStore = dataStore;
        this.client = (Client) user;
        this.reservationService = reservationService;
        this.subscriptionService = subscriptionService;
        this.entityFinder = entityFinder;

        setLayout(new BorderLayout());
        add(createFilterPanel(), BorderLayout.NORTH);
        add(createContentPanel(), BorderLayout.CENTER);
        refreshAll();
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 8));
        panel.setBackground(GuiTheme.SURFACE_ALT);
        panel.setBorder(new EmptyBorder(8, 10, 8, 10));

        JLabel title = new JLabel("Rezervacije");

        categoryCombo = new JComboBox<>();
        categoryCombo.addItem("Sve kategorije");
        for (VehicleCategoryType type : VehicleCategoryType.values()) {
            categoryCombo.addItem(type.name());
        }

        modelNameField = new JTextField(10);
        manufacturerField = new JTextField(12);
        maxPriceField = new JTextField(7);
        startDateField = new JTextField(LocalDate.now().plusDays(1).toString(), 10);
        endDateField = new JTextField(LocalDate.now().plusDays(dataStore.getDefaultRentalDays()).toString(), 10);
        categoryCombo.setPreferredSize(new Dimension(150, 32));
        modelNameField.setPreferredSize(new Dimension(120, 32));
        manufacturerField.setPreferredSize(new Dimension(150, 32));
        maxPriceField.setPreferredSize(new Dimension(100, 32));
        startDateField.setPreferredSize(new Dimension(120, 32));
        endDateField.setPreferredSize(new Dimension(120, 32));

        JButton filterButton = new JButton("Filtriraj");
        JButton reserveButton = new JButton("Rezervisi");
        JButton cancelButton = new JButton("Otkazi rezervaciju");
        JButton subscriptionButton = new JButton("Pretplata");
        JButton renewalButton = new JButton("Zahtev za obnovu");
        JButton refreshButton = new JButton("Osvezi");

        filterButton.addActionListener(e -> refreshModelTable());
        reserveButton.addActionListener(e -> createReservation());
        cancelButton.addActionListener(e -> cancelSelectedReservation());
        subscriptionButton.addActionListener(e -> showSubscription());
        renewalButton.addActionListener(e -> requestSubscriptionRenewal());
        refreshButton.addActionListener(e -> refreshAll());

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setBackground(GuiTheme.SURFACE_ALT);
        filters.add(title);
        filters.add(createFilterLabel("Kategorija:"));
        filters.add(categoryCombo);
        filters.add(createFilterLabel("Model:"));
        filters.add(modelNameField);
        filters.add(createFilterLabel("Proizvodjac:"));
        filters.add(manufacturerField);
        filters.add(createFilterLabel("Max cena:"));
        filters.add(maxPriceField);
        filters.add(createFilterLabel("Od:"));
        filters.add(startDateField);
        filters.add(createFilterLabel("Do:"));
        filters.add(endDateField);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(GuiTheme.SURFACE_ALT);
        actions.add(filterButton);
        actions.add(reserveButton);
        actions.add(cancelButton);
        actions.add(subscriptionButton);
        actions.add(renewalButton);
        actions.add(refreshButton);

        panel.add(filters, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private JLabel createFilterLabel(String text) {
        JLabel label = new JLabel(text);
        return label;
    }

    private JTabbedPane createContentPanel() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Modeli vozila", createModelsPanel());
        tabs.addTab("Moje rezervacije", createReservationsPanel());
        return tabs;
    }

    private JPanel createModelsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        modelTableModel = new DefaultTableModel(
                new Object[]{"Model ID", "Model", "Kategorija", "Dnevna cena", "Dostupnih vozila"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        modelTable = new JTable(modelTableModel);
        modelTable.setAutoCreateRowSorter(true);
        panel.add(new JScrollPane(modelTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createReservationsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        reservationTableModel = new DefaultTableModel(
                new Object[]{"ID", "Model", "Od", "Do", "Status", "Rezervacija", "Kazne", "Ukupno", "Usluge"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reservationTable = new JTable(reservationTableModel);
        reservationTable.setAutoCreateRowSorter(true);
        panel.add(new JScrollPane(reservationTable), BorderLayout.CENTER);
        return panel;
    }

    private void refreshAll() {
        refreshModelTable();
        refreshReservationTable();
    }

    private void refreshModelTable() {
        modelTableModel.setRowCount(0);

        LocalDate startDate = parseDate(startDateField.getText());
        LocalDate endDate = parseDate(endDateField.getText());

        for (VehicleModel model : dataStore.getVehicleModels()) {
            if (matchesFilters(model) && isAvailableForDates(model, startDate, endDate)) {
                modelTableModel.addRow(new Object[]{
                        model.getId(),
                        model.getFullName(),
                        model.getCategory().getType(),
                        getRentalPricePerDay(model),
                        countAvailableVehicles(model)
                });
            }
        }
    }

    private void refreshReservationTable() {
        reservationTableModel.setRowCount(0);

        for (Reservation reservation : dataStore.getReservations()) {
            if (reservation.getClient().equals(client)) {
                double penalties = calculatePenalties(reservation);
                reservationTableModel.addRow(new Object[]{
                        reservation.getId(),
                        reservation.getVehicleModel().getFullName(),
                        reservation.getStartDate(),
                        reservation.getEndDate(),
                        reservation.getStatus(),
                        reservation.getTotalPrice(),
                        penalties,
                        reservation.getTotalPrice() + penalties,
                        buildServiceNames(reservation)
                });
            }
        }
    }

    private void createReservation() {
        int row = modelTable.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Izaberite model iz tabele.");
            return;
        }

        LocalDate startDate = parseDate(startDateField.getText());
        LocalDate endDate = parseDate(endDateField.getText());

        if (startDate == null || endDate == null) {
            JOptionPane.showMessageDialog(this, "Datumi moraju biti u formatu yyyy-mm-dd.");
            return;
        }

        int modelRow = modelTable.convertRowIndexToModel(row);
        String modelId = modelTableModel.getValueAt(modelRow, 0).toString();
        VehicleModel model = entityFinder.findVehicleModelById(modelId);
        List<AdditionalService> selectedServices = chooseAdditionalServices();
        String reservationId = "r" + (dataStore.getReservations().size() + 1);

        Reservation reservation = reservationService.createReservation(
                reservationId,
                client,
                model,
                startDate,
                endDate,
                selectedServices,
                dataStore.getVehicles(),
                dataStore.getReservations(),
                dataStore.getSubscriptions(),
                dataStore.getPriceItems(),
                dataStore.getDefaultRentalDays()
        );

        if (reservation == null) {
            JOptionPane.showMessageDialog(this, "Rezervacija nije kreirana. Proverite uslove i podatke.");
            return;
        }

        JOptionPane.showMessageDialog(this, "Rezervacija je kreirana. Cena: " + reservation.getTotalPrice());
        refreshAll();
    }

    private List<AdditionalService> chooseAdditionalServices() {
        List<AdditionalService> selectedServices = new ArrayList<>();

        if (dataStore.getAdditionalServices().isEmpty()) {
            return selectedServices;
        }

        JPanel panel = new JPanel(new GridLayout(0, 1));
        List<JCheckBox> checkBoxes = new ArrayList<>();

        for (AdditionalService service : dataStore.getAdditionalServices()) {
            JCheckBox checkBox = new JCheckBox(service.getName());
            checkBoxes.add(checkBox);
            panel.add(checkBox);
        }

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Dodatne usluge",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return selectedServices;
        }

        for (int i = 0; i < checkBoxes.size(); i++) {
            if (checkBoxes.get(i).isSelected()) {
                selectedServices.add(dataStore.getAdditionalServices().get(i));
            }
        }

        return selectedServices;
    }

    private void cancelSelectedReservation() {
        Reservation reservation = getSelectedReservation();

        if (reservation == null) {
            return;
        }

        if (reservation.getStatus() == ReservationStatus.OTKAZANA) {
            JOptionPane.showMessageDialog(this, "Rezervacija je vec otkazana.");
            return;
        }

        if (reservation.getStatus() != ReservationStatus.NA_CEKANJU
                && reservation.getStatus() != ReservationStatus.POTVRDJENA) {
            JOptionPane.showMessageDialog(this, "Ova rezervacija ne moze da se otkaze.");
            return;
        }

        reservationService.cancelReservation(reservation);
        JOptionPane.showMessageDialog(this, "Rezervacija je otkazana.");
        refreshAll();
    }

    private void showSubscription() {
        Subscription subscription = entityFinder.findSubscriptionByClient(client);

        if (subscription == null) {
            JOptionPane.showMessageDialog(this, "Nemate pretplatu.");
            return;
        }

        subscription.markExpiredIfNeeded();
        String requestDate = subscription.getRequestDate() == null ? "-" : subscription.getRequestDate().toString();

        JOptionPane.showMessageDialog(
                this,
                "Status: " + subscription.getStatus() +
                        "\nVazi od: " + subscription.getStartDate() +
                        "\nVazi do: " + subscription.getEndDate() +
                        "\nCena: " + subscription.getPrice() +
                        "\nDatum zahteva: " + requestDate,
                "Pretplata",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void requestSubscriptionRenewal() {
        Subscription subscription = entityFinder.findSubscriptionByClient(client);

        if (subscription == null) {
            JOptionPane.showMessageDialog(this, "Nemate postojecu pretplatu.");
            return;
        }

        if (subscription.getStatus() == enums.SubscriptionStatus.ZAHTEV_NA_CEKANJU) {
            JOptionPane.showMessageDialog(this, "Zahtev za obnovu je vec poslat.");
            return;
        }

        subscriptionService.createRenewalRequest(client, dataStore.getSubscriptions());
        JOptionPane.showMessageDialog(this, "Zahtev za obnovu pretplate je poslat.");
        refreshAll();
    }

    private Reservation getSelectedReservation() {
        int row = reservationTable.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Izaberite rezervaciju iz donje tabele.");
            return null;
        }

        int modelRow = reservationTable.convertRowIndexToModel(row);
        String id = reservationTableModel.getValueAt(modelRow, 0).toString();
        Reservation reservation = entityFinder.findReservationById(id);

        if (reservation == null || !reservation.getClient().equals(client)) {
            JOptionPane.showMessageDialog(this, "Rezervacija nije pronadjena.");
            return null;
        }

        return reservation;
    }

    private boolean matchesFilters(VehicleModel model) {
        String category = categoryCombo.getSelectedItem().toString();
        String modelName = modelNameField.getText().trim().toLowerCase();
        String manufacturer = manufacturerField.getText().trim().toLowerCase();
        Double maxPrice = parseOptionalDouble(maxPriceField.getText());

        if (!category.equals("Sve kategorije") && !model.getCategory().getType().name().equals(category)) {
            return false;
        }

        if (!manufacturer.isEmpty() && !model.getManufacturer().toLowerCase().contains(manufacturer)) {
            return false;
        }

        if (!modelName.isEmpty() && !model.getName().toLowerCase().contains(modelName)) {
            return false;
        }

        return maxPrice == null || getRentalPricePerDay(model) <= maxPrice;
    }

    private boolean isAvailableForDates(VehicleModel model, LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return countAvailableVehicles(model) > 0;
        }

        return reservationService.isVehicleModelAvailable(
                model,
                startDate,
                endDate,
                dataStore.getVehicles(),
                dataStore.getReservations()
        );
    }

    private int countAvailableVehicles(VehicleModel model) {
        int count = 0;

        for (Vehicle vehicle : dataStore.getVehicles()) {
            if (vehicle.isAvailable() && vehicle.getModel().equals(model)) {
                count++;
            }
        }

        return count;
    }

    private double getRentalPricePerDay(VehicleModel model) {
        for (PriceListItem item : dataStore.getPriceItems()) {
            if (item.getType() == PriceItemType.RENTAL
                    && item.getCode().equals(model.getCategory().getType().name())
                    && item.isValidOn(LocalDate.now())) {
                return item.getPrice();
            }
        }

        return 0;
    }

    private String buildServiceNames(Reservation reservation) {
        String result = "";

        for (AdditionalService service : reservation.getAdditionalServices()) {
            if (!result.isEmpty()) {
                result += ", ";
            }

            result += service.getName();
        }

        return result.isEmpty() ? "-" : result;
    }

    private double calculatePenalties(Reservation reservation) {
        double total = 0;

        for (model.Rental rental : dataStore.getRentals()) {
            if (rental.getReservation().equals(reservation)) {
                total += rental.getLatePenalty();
            }
        }

        return total;
    }

    private LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private Double parseOptionalDouble(String text) {
        String value = text.trim();

        if (value.isEmpty()) {
            return null;
        }

        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

