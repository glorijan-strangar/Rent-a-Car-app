package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import app.DataStore;
import enums.ReservationStatus;
import model.Rental;
import model.Reservation;

public class AdminOperationsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final DataStore dataStore;
    private DefaultTableModel reservationModel;
    private DefaultTableModel rentalModel;
    private JTable reservationTable;
    private JTable rentalTable;

    public AdminOperationsPanel(DataStore dataStore) {
        this.dataStore = dataStore;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(14, 14, 14, 14));
        add(createContentPanel(), BorderLayout.CENTER);
        refresh();
    }

    private JTabbedPane createContentPanel() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Rezervacije", createReservationsPanel());
        tabs.addTab("Izdavanja", createRentalsPanel());
        return tabs;
    }

    private JPanel createReservationButtons() {
        JPanel buttons = AdminUi.actionBar("Rezervacije", "Pregled i osnovne izmene");
        JButton status = new JButton("Izmeni status");
        JButton deleteReservation = new JButton("Obrisi rezervaciju");
        JButton refresh = new JButton("Osvezi");

        status.addActionListener(e -> editReservationStatus());
        deleteReservation.addActionListener(e -> deleteSelectedReservation());
        refresh.addActionListener(e -> refresh());

        buttons.add(status);
        buttons.add(deleteReservation);
        buttons.add(refresh);
        return buttons;
    }

    private JPanel createRentalButtons() {
        JPanel buttons = AdminUi.actionBar("Izdavanja", "Pregled i osnovno brisanje");
        JButton deleteRental = new JButton("Obrisi izdavanje");
        JButton refresh = new JButton("Osvezi");

        deleteRental.addActionListener(e -> deleteSelectedRental());
        refresh.addActionListener(e -> refresh());

        buttons.add(deleteRental);
        buttons.add(refresh);
        return buttons;
    }

    private JPanel createReservationsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(createReservationButtons(), BorderLayout.NORTH);
        reservationModel = new DefaultTableModel(
                new Object[]{"ID", "Klijent", "Model", "Od", "Do", "Status", "Cena"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reservationTable = new JTable(reservationModel);
        reservationTable.setAutoCreateRowSorter(true);
        panel.add(new JScrollPane(reservationTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRentalsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(createRentalButtons(), BorderLayout.NORTH);
        rentalModel = new DefaultTableModel(
                new Object[]{"ID", "Rezervacija", "Vozilo", "Agent", "Preuzimanje", "Vracanje", "Kazna"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        rentalTable = new JTable(rentalModel);
        rentalTable.setAutoCreateRowSorter(true);
        panel.add(new JScrollPane(rentalTable), BorderLayout.CENTER);
        return panel;
    }

    private void refresh() {
        reservationModel.setRowCount(0);
        for (Reservation reservation : dataStore.getReservations()) {
            reservationModel.addRow(new Object[]{
                    reservation.getId(),
                    reservation.getClient().getFullName(),
                    reservation.getVehicleModel().getFullName(),
                    reservation.getStartDate(),
                    reservation.getEndDate(),
                    reservation.getStatus(),
                    reservation.getTotalPrice()
            });
        }

        rentalModel.setRowCount(0);
        for (Rental rental : dataStore.getRentals()) {
            String returnDate = rental.getReturnDate() == null ? "-" : rental.getReturnDate().toString();
            rentalModel.addRow(new Object[]{
                    rental.getId(),
                    rental.getReservation().getId(),
                    rental.getVehicle().getRegistrationNumber(),
                    rental.getAgent().getFullName(),
                    rental.getPickupDate(),
                    returnDate,
                    rental.getLatePenalty()
            });
        }
    }

    private void editReservationStatus() {
        Reservation reservation = getSelectedReservation();
        if (reservation == null) {
            return;
        }

        JComboBox<ReservationStatus> status = new JComboBox<>(ReservationStatus.values());
        status.setSelectedItem(reservation.getStatus());
        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(status);

        if (JOptionPane.showConfirmDialog(this, panel, "Status rezervacije",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            reservation.setStatus((ReservationStatus) status.getSelectedItem());
            refresh();
        }
    }

    private void deleteSelectedReservation() {
        Reservation reservation = getSelectedReservation();
        if (reservation == null) {
            return;
        }
        if (reservationHasRental(reservation)) {
            show("Rezervacija ne moze da se obrise jer ima izdavanje.");
            return;
        }
        dataStore.getReservations().remove(reservation);
        refresh();
    }

    private void deleteSelectedRental() {
        Rental rental = getSelectedRental();
        if (rental == null) {
            return;
        }
        dataStore.getRentals().remove(rental);
        refresh();
    }

    private Reservation getSelectedReservation() {
        int row = reservationTable.getSelectedRow();
        if (row < 0) {
            show("Izaberite rezervaciju.");
            return null;
        }
        String id = reservationModel.getValueAt(reservationTable.convertRowIndexToModel(row), 0).toString();
        for (Reservation reservation : dataStore.getReservations()) {
            if (reservation.getId().equals(id)) {
                return reservation;
            }
        }
        return null;
    }

    private Rental getSelectedRental() {
        int row = rentalTable.getSelectedRow();
        if (row < 0) {
            show("Izaberite izdavanje.");
            return null;
        }
        String id = rentalModel.getValueAt(rentalTable.convertRowIndexToModel(row), 0).toString();
        for (Rental rental : dataStore.getRentals()) {
            if (rental.getId().equals(id)) {
                return rental;
            }
        }
        return null;
    }

    private boolean reservationHasRental(Reservation reservation) {
        for (Rental rental : dataStore.getRentals()) {
            if (rental.getReservation().equals(reservation)) {
                return true;
            }
        }
        return false;
    }

    private void show(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}
