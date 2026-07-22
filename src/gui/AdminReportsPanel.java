package gui;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import app.DataStore;
import enums.ReservationStatus;
import model.Agent;
import model.Employee;
import model.Reservation;
import model.Subscription;
import model.User;
import model.VehicleModel;

public class AdminReportsPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private DataStore dataStore;
    private JTextField fromField;
    private JTextField toField;
    private JTextArea reportArea;

    public AdminReportsPanel(DataStore dataStore) {
        this.dataStore = dataStore;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(14, 14, 14, 14));

        add(createHeader(), BorderLayout.NORTH);
        reportArea = new JTextArea(22, 80);
        reportArea.setEditable(false);
        reportArea.setBorder(new EmptyBorder(18, 18, 18, 18));
        reportArea.setText(buildReportText(parseDate(fromField.getText()), parseDate(toField.getText())));
        add(new JScrollPane(reportArea), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = AdminUi.actionBar("Izvestaji", "Statusi rezervacija i modeli");
        fromField = new JTextField(LocalDate.now().minusMonths(1).toString(), 10);
        toField = new JTextField(LocalDate.now().toString(), 10);
        JButton generate = new JButton("Prikazi");
        generate.addActionListener(e -> updateReport());

        header.add(new JLabel("Od:"));
        header.add(fromField);
        header.add(new JLabel("Do:"));
        header.add(toField);
        header.add(generate);
        return header;
    }

    private void updateReport() {
        LocalDate from = parseDate(fromField.getText());
        LocalDate to = parseDate(toField.getText());
        if (from == null || to == null || to.isBefore(from)) {
            JOptionPane.showMessageDialog(this, "Datumi moraju biti ispravni i u formatu yyyy-mm-dd.");
            return;
        }
        reportArea.setText(buildReportText(from, to));
    }

    private String buildReportText(LocalDate from, LocalDate to) {
        String text = "Period: " + from + " - " + to + "\n\n";
        text += "Izdavanja po agentu\n";

        for (User user : dataStore.getUsers()) {
            if (user instanceof Agent) {
                int count = 0;
                for (model.Rental rental : dataStore.getRentals()) {
                    if (rental.getAgent().equals(user) && isBetween(rental.getPickupDate(), from, to)) {
                        count++;
                    }
                }
                text += user.getFullName() + ": " + count + "\n";
            }
        }

        text += "\nRezervacije po statusu\n";
        for (ReservationStatus status : ReservationStatus.values()) {
            int count = 0;
            for (Reservation reservation : dataStore.getReservations()) {
                if (reservation.getStatus() == status && isBetween(reservation.getCreatedAt(), from, to)) {
                    count++;
                }
            }
            text += status + ": " + count + "\n";
        }

        text += "\nModeli po rezervacijama i izdavanjima\n";
        for (VehicleModel model : dataStore.getVehicleModels()) {
            int reservations = 0;
            int rentals = 0;

            for (Reservation reservation : dataStore.getReservations()) {
                if (reservation.getVehicleModel().equals(model) && isBetween(reservation.getCreatedAt(), from, to)) {
                    reservations++;
                }
            }

            for (model.Rental rental : dataStore.getRentals()) {
                if (rental.getVehicle().getModel().equals(model) && isBetween(rental.getPickupDate(), from, to)) {
                    rentals++;
                }
            }

            text += model.getFullName() + " (" + model.getCategory().getType() + ") - rezervacije "
                    + reservations + ", izdavanja " + rentals + "\n";
        }

        double income = calculateIncome(from, to);
        double expenses = calculateExpenses(from, to);
        text += "\nPrihodi i rashodi\n";
        text += "Prihodi: " + formatAmount(income) + "\n";
        text += "Rashodi plate: " + formatAmount(expenses) + "\n";
        text += "Rezultat: " + formatAmount(income - expenses) + "\n";
        return text;
    }

    private String formatAmount(double amount) {
        return String.format("%.1f", amount);
    }

    private boolean isBetween(LocalDate date, LocalDate from, LocalDate to) {
        return !date.isBefore(from) && !date.isAfter(to);
    }

    private double calculateIncome(LocalDate from, LocalDate to) {
        double income = 0;
        for (Reservation reservation : dataStore.getReservations()) {
            if (reservation.getStatus() == ReservationStatus.POTVRDJENA
                    && isBetween(reservation.getCreatedAt(), from, to)) {
                income += reservation.getTotalPrice();
            }
        }
        for (model.Rental rental : dataStore.getRentals()) {
            if (rental.getReturnDate() != null && isBetween(rental.getReturnDate(), from, to)) {
                income += rental.getLatePenalty();
            }
        }
        for (Subscription subscription : dataStore.getSubscriptions()) {
            if (isBetween(subscription.getStartDate(), from, to)) {
                income += subscription.getPrice();
            }
        }
        return income;
    }

    private double calculateExpenses(LocalDate from, LocalDate to) {
        long days = ChronoUnit.DAYS.between(from, to) + 1;
        double monthFactor = Math.max(1.0 / 30.0, days / 30.0);
        double expenses = 0;
        for (User user : dataStore.getUsers()) {
            if (user instanceof Employee) {
                expenses += ((Employee) user).calculateSalary() * monthFactor;
            }
        }
        return expenses;
    }

    private LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (Exception e) {
            return null;
        }
    }
}

