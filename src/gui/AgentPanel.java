package gui;

import java.awt.BorderLayout;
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
import enums.ReservationStatus;
import model.AdditionalService;
import model.Agent;
import model.Rental;
import model.Reservation;
import model.Vehicle;
import service.PriceService;
import service.RentalService;
import service.ReservationService;
import service.SubscriptionService;

public class AgentPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private DataStore dataStore;
    private Agent agent;
    private ReservationService reservationService;
    private RentalService rentalService;
    private PriceService priceService;
    private SubscriptionService subscriptionService;
    private EntityFinder entityFinder;
    private JTable reservationTable;
    private JTable rentalTable;
    private JTable vehicleTable;
    private DefaultTableModel reservationTableModel;
    private DefaultTableModel rentalTableModel;
    private DefaultTableModel vehicleTableModel;
    private JTextField dailyRentalsDateField;

    public AgentPanel(DataStore dataStore, Agent agent, ReservationService reservationService,
                      RentalService rentalService, PriceService priceService,
                      SubscriptionService subscriptionService, EntityFinder entityFinder) {
        this.dataStore = dataStore;
        this.agent = agent;
        this.reservationService = reservationService;
        this.rentalService = rentalService;
        this.priceService = priceService;
        this.subscriptionService = subscriptionService;
        this.entityFinder = entityFinder;

        setLayout(new BorderLayout());
        add(createContentPanel(), BorderLayout.CENTER);
        refreshTables();
    }

    private JTabbedPane createContentPanel() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Rezervacije", createReservationPanel());
        tabs.addTab("Izdavanja", createRentalPanel());
        tabs.addTab("Vozila", createVehiclePanel());
        return tabs;
    }

    private JPanel createReservationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(createReservationButtons(), BorderLayout.NORTH);

        reservationTableModel = new DefaultTableModel(
                new Object[]{"ID", "Klijent", "Model", "Od", "Do", "Status", "Cena"},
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

    private JPanel createReservationButtons() {
        JPanel panel = actionPanel();
        JButton approveButton = new JButton("Potvrdi");
        JButton rejectButton = new JButton("Odbij");
        JButton noShowButton = new JButton("Nije se pojavio");
        JButton issueButton = new JButton("Izdaj vozilo");
        JButton addClientButton = new JButton("Dodaj klijenta");
        JButton approveSubscriptionButton = new JButton("Odobri pretplatu");
        JButton rejectSubscriptionButton = new JButton("Odbij pretplatu");
        JButton refreshButton = new JButton("Osvezi");

        approveButton.addActionListener(e -> approveSelectedReservation());
        rejectButton.addActionListener(e -> rejectSelectedReservation());
        noShowButton.addActionListener(e -> markSelectedReservationNoShow());
        issueButton.addActionListener(e -> issueVehicleForSelectedReservation());
        addClientButton.addActionListener(e -> AgentClientRegistration.showDialog(this, dataStore));
        approveSubscriptionButton.addActionListener(e ->
                AgentSubscriptionActions.approveRenewal(this, dataStore, priceService, subscriptionService));
        rejectSubscriptionButton.addActionListener(e ->
                AgentSubscriptionActions.rejectRenewal(this, dataStore, subscriptionService));
        refreshButton.addActionListener(e -> refreshTables());

        panel.add(approveButton);
        panel.add(rejectButton);
        panel.add(noShowButton);
        panel.add(issueButton);
        panel.add(addClientButton);
        panel.add(approveSubscriptionButton);
        panel.add(rejectSubscriptionButton);
        panel.add(refreshButton);
        return panel;
    }

    private JPanel createRentalPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(createRentalButtons(), BorderLayout.NORTH);

        rentalTableModel = new DefaultTableModel(
                new Object[]{"ID", "Rezervacija", "Vozilo", "Agent", "Preuzimanje", "Vracanje", "Km", "Kazna"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        rentalTable = new JTable(rentalTableModel);
        rentalTable.setAutoCreateRowSorter(true);
        panel.add(new JScrollPane(rentalTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRentalButtons() {
        JPanel panel = actionPanel();
        JButton returnButton = new JButton("Vrati vozilo");
        JButton dailyButton = new JButton("Dnevna izdavanja");
        JButton refreshButton = new JButton("Osvezi");
        dailyRentalsDateField = new JTextField(LocalDate.now().toString(), 10);

        returnButton.addActionListener(e -> returnSelectedRental());
        dailyButton.addActionListener(e -> showDailyRentals());
        refreshButton.addActionListener(e -> refreshTables());

        panel.add(returnButton);
        panel.add(new JLabel("Datum:"));
        panel.add(dailyRentalsDateField);
        panel.add(dailyButton);
        panel.add(refreshButton);
        return panel;
    }

    private JPanel createVehiclePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel buttons = actionPanel();
        JButton refreshButton = new JButton("Osvezi");
        refreshButton.addActionListener(e -> refreshVehicleTable());
        buttons.add(refreshButton);
        panel.add(buttons, BorderLayout.NORTH);

        vehicleTableModel = new DefaultTableModel(
                new Object[]{"ID", "Registracija", "Model", "Status", "Km"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vehicleTable = new JTable(vehicleTableModel);
        vehicleTable.setAutoCreateRowSorter(true);
        panel.add(new JScrollPane(vehicleTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel actionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(GuiTheme.SURFACE_ALT);
        panel.setBorder(new EmptyBorder(6, 8, 6, 8));
        return panel;
    }

    private void refreshTables() {
        refreshReservationTable();
        refreshRentalTable(null);
        refreshVehicleTable();
    }

    private void refreshReservationTable() {
        reservationTableModel.setRowCount(0);

        for (Reservation reservation : dataStore.getReservations()) {
            reservationTableModel.addRow(new Object[]{
                    reservation.getId(),
                    reservation.getClient().getFullName(),
                    reservation.getVehicleModel().getFullName(),
                    reservation.getStartDate(),
                    reservation.getEndDate(),
                    reservation.getStatus(),
                    reservation.getTotalPrice()
            });
        }
    }

    private void refreshRentalTable(LocalDate dateFilter) {
        rentalTableModel.setRowCount(0);

        for (Rental rental : dataStore.getRentals()) {
            if (dateFilter == null || rental.getPickupDate().equals(dateFilter)) {
                String returnDate = rental.getReturnDate() == null ? "-" : rental.getReturnDate().toString();
                rentalTableModel.addRow(new Object[]{
                        rental.getId(),
                        rental.getReservation().getId(),
                        rental.getVehicle().getRegistrationNumber(),
                        rental.getAgent().getFullName(),
                        rental.getPickupDate(),
                        returnDate,
                        rental.getMileageAtPickup() + "/" + rental.getMileageAtReturn(),
                        rental.getLatePenalty()
                });
            }
        }
    }

    private void refreshVehicleTable() {
        vehicleTableModel.setRowCount(0);
        for (Vehicle vehicle : dataStore.getVehicles()) {
            vehicleTableModel.addRow(new Object[]{
                    vehicle.getId(),
                    vehicle.getRegistrationNumber(),
                    vehicle.getModel().getFullName(),
                    vehicle.getStatus(),
                    vehicle.getMileage()
            });
        }
    }

    private void approveSelectedReservation() {
        Reservation reservation = getSelectedReservation();

        if (reservation == null) {
            return;
        }

        if (reservation.getStatus() != ReservationStatus.NA_CEKANJU) {
            JOptionPane.showMessageDialog(this, "Samo rezervacije na cekanju mogu da se potvrde.");
            return;
        }

        boolean approved = reservationService.approveReservation(
                reservation,
                dataStore.getVehicles(),
                dataStore.getReservations()
        );

        if (approved) {
            JOptionPane.showMessageDialog(this, "Rezervacija je potvrdjena.");
            refreshTables();
        } else {
            JOptionPane.showMessageDialog(this, "Rezervacija ne moze biti potvrdjena.");
        }
    }

    private void rejectSelectedReservation() {
        Reservation reservation = getSelectedReservation();

        if (reservation == null) {
            return;
        }

        if (reservation.getStatus() != ReservationStatus.NA_CEKANJU) {
            JOptionPane.showMessageDialog(this, "Samo rezervacije na cekanju mogu da se odbiju.");
            return;
        }

        reservationService.rejectReservation(reservation);
        JOptionPane.showMessageDialog(this, "Rezervacija je odbijena.");
        refreshTables();
    }

    private void issueVehicleForSelectedReservation() {
        Reservation reservation = getSelectedReservation();

        if (reservation == null) {
            return;
        }

        if (reservation.getStatus() != ReservationStatus.POTVRDJENA) {
            JOptionPane.showMessageDialog(this, "Vozilo se izdaje samo za potvrdjenu rezervaciju.");
            return;
        }

        if (hasActiveRentalForReservation(reservation)) {
            JOptionPane.showMessageDialog(this, "Za ovu rezervaciju vec postoji aktivno izdavanje.");
            return;
        }

        JComboBox<Vehicle> vehicleCombo = new JComboBox<>();

        for (Vehicle vehicle : dataStore.getVehicles()) {
            if (vehicle.isAvailable() && vehicle.getModel().equals(reservation.getVehicleModel())) {
                vehicleCombo.addItem(vehicle);
            }
        }

        if (vehicleCombo.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "Nema dostupnih vozila za ovaj model.");
            return;
        }

        JTextField mileageField = new JTextField(10);
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("Vozilo:"));
        panel.add(vehicleCombo);
        panel.add(new JLabel("Kilometraza:"));
        panel.add(mileageField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Izdavanje vozila",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        Integer mileage = parsePositiveInt(mileageField.getText(), "Kilometraza mora biti ceo nenegativan broj.");

        if (mileage == null) {
            return;
        }

        Vehicle vehicle = (Vehicle) vehicleCombo.getSelectedItem();
        List<AdditionalService> services = chooseAdditionalServicesForIssue(reservation);
        double addedPrice = priceService.calculateAdditionalServicesPrice(
                reservation.getStartDate(),
                reservation.getEndDate(),
                services,
                dataStore.getPriceItems(),
                dataStore.getDefaultRentalDays()
        );
        for (AdditionalService service : services) {
            reservation.addAdditionalService(service);
        }
        reservation.addToTotalPrice(addedPrice);

        String rentalId = "rent" + (dataStore.getRentals().size() + 1);
        Rental rental = rentalService.issueVehicle(
                rentalId,
                reservation,
                vehicle,
                agent,
                mileage,
                dataStore.getRentals()
        );

        if (rental == null) {
            JOptionPane.showMessageDialog(this, "Vozilo nije izdato. Proverite kilometrazu i status vozila.");
            return;
        }

        JOptionPane.showMessageDialog(this, "Vozilo je izdato. ID izdavanja: " + rental.getId()
                + "\nDodate usluge: " + services.size()
                + "\nDodatno naplaceno: " + addedPrice);
        refreshTables();
    }

    private void markSelectedReservationNoShow() {
        Reservation reservation = getSelectedReservation();
        if (reservation == null) {
            return;
        }
        if (reservation.getStatus() != ReservationStatus.POTVRDJENA
                && reservation.getStatus() != ReservationStatus.NA_CEKANJU) {
            JOptionPane.showMessageDialog(this, "Samo aktivna rezervacija moze da se oznaci kao nedolazak.");
            return;
        }
        reservationService.cancelReservation(reservation);
        JOptionPane.showMessageDialog(this, "Rezervacija je otkazana zbog nedolaska klijenta.");
        refreshTables();
    }

    private List<AdditionalService> chooseAdditionalServicesForIssue(Reservation reservation) {
        List<AdditionalService> selected = new ArrayList<>();
        List<JCheckBox> checkBoxes = new ArrayList<>();
        JPanel panel = new JPanel(new GridLayout(0, 1));

        for (AdditionalService service : dataStore.getAdditionalServices()) {
            if (!reservation.getAdditionalServices().contains(service)) {
                JCheckBox checkBox = new JCheckBox(service.getName());
                checkBoxes.add(checkBox);
                panel.add(checkBox);
            }
        }

        if (checkBoxes.isEmpty()) {
            return selected;
        }

        int result = JOptionPane.showConfirmDialog(this, panel, "Dodatne usluge pri izdavanju", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return selected;
        }

        int index = 0;
        for (AdditionalService service : dataStore.getAdditionalServices()) {
            if (!reservation.getAdditionalServices().contains(service)) {
                if (checkBoxes.get(index).isSelected()) {
                    selected.add(service);
                }
                index++;
            }
        }
        return selected;
    }

    private void returnSelectedRental() {
        Rental rental = getSelectedRental();

        if (rental == null) {
            return;
        }

        if (rental.isReturned()) {
            JOptionPane.showMessageDialog(this, "Ovo vozilo je vec vraceno.");
            return;
        }

        JTextField returnDateField = new JTextField(LocalDate.now().toString(), 10);
        JTextField mileageField = new JTextField(10);
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("Datum vracanja:"));
        panel.add(returnDateField);
        panel.add(new JLabel("Kilometraza:"));
        panel.add(mileageField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Vracanje vozila",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        LocalDate returnDate = parseDate(returnDateField.getText());
        Integer mileage = parsePositiveInt(mileageField.getText(), "Kilometraza mora biti ceo nenegativan broj.");

        if (returnDate == null || mileage == null) {
            JOptionPane.showMessageDialog(this, "Proverite datum i kilometrazu.");
            return;
        }

        double penaltyPerDay = priceService.getLatePenaltyPerDay(dataStore.getPriceItems());
        boolean returned = rentalService.returnVehicle(rental, returnDate, mileage, penaltyPerDay);

        if (!returned) {
            JOptionPane.showMessageDialog(this, "Vozilo nije vraceno. Proverite kilometrazu.");
            return;
        }

        JOptionPane.showMessageDialog(this, "Vozilo je vraceno. Kazna: " + rental.getLatePenalty());
        refreshTables();
    }

    private void showDailyRentals() {
        LocalDate date = parseDate(dailyRentalsDateField.getText());

        if (date == null) {
            JOptionPane.showMessageDialog(this, "Datum mora biti u formatu yyyy-mm-dd.");
            return;
        }

        refreshRentalTable(date);
    }

    private Reservation getSelectedReservation() {
        int row = reservationTable.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Izaberite rezervaciju.");
            return null;
        }

        int modelRow = reservationTable.convertRowIndexToModel(row);
        String id = reservationTableModel.getValueAt(modelRow, 0).toString();
        Reservation reservation = entityFinder.findReservationById(id);

        if (reservation == null) {
            JOptionPane.showMessageDialog(this, "Rezervacija nije pronadjena.");
        }

        return reservation;
    }

    private Rental getSelectedRental() {
        int row = rentalTable.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Izaberite izdavanje.");
            return null;
        }

        int modelRow = rentalTable.convertRowIndexToModel(row);
        String id = rentalTableModel.getValueAt(modelRow, 0).toString();
        Rental rental = entityFinder.findRentalById(id);

        if (rental == null) {
            JOptionPane.showMessageDialog(this, "Izdavanje nije pronadjeno.");
        }

        return rental;
    }

    private boolean hasActiveRentalForReservation(Reservation reservation) {
        for (Rental rental : dataStore.getRentals()) {
            if (rental.getReservation().equals(reservation) && !rental.isReturned()) {
                return true;
            }
        }

        return false;
    }

    private Integer parsePositiveInt(String text, String errorMessage) {
        try {
            int value = Integer.parseInt(text.trim());

            if (value < 0) {
                JOptionPane.showMessageDialog(this, errorMessage);
                return null;
            }

            return value;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, errorMessage);
            return null;
        }
    }

    private LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (Exception e) {
            return null;
        }
    }
}

