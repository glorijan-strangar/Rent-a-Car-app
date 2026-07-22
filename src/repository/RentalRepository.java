package repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Agent;
import model.Rental;
import model.Reservation;
import model.User;
import model.Vehicle;

public class RentalRepository {
    private String filePath;
    private static final String SEPARATOR = ";";

    public RentalRepository(String filePath) {
        this.filePath = filePath;
    }

    public void saveRentals(List<Rental> rentals) {
        try {
            File file = new File(filePath);
            File parentFolder = file.getParentFile();

            if (parentFolder != null && !parentFolder.exists()) {
                parentFolder.mkdirs();
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (Rental rental : rentals) {
                    String returnDate = "";
                    if (rental.getReturnDate() != null) {
                        returnDate = rental.getReturnDate().toString();
                    }

                    writer.write(rental.getId() + SEPARATOR +
                            rental.getReservation().getId() + SEPARATOR +
                            rental.getVehicle().getId() + SEPARATOR +
                            rental.getAgent().getId() + SEPARATOR +
                            rental.getPickupDate() + SEPARATOR +
                            returnDate + SEPARATOR +
                            rental.getMileageAtPickup() + SEPARATOR +
                            rental.getMileageAtReturn() + SEPARATOR +
                            rental.getLatePenalty());
                    writer.newLine();
                }
            }

        } catch (Exception e) {
        }
    }

    public List<Rental> loadRentals(List<Reservation> reservations,
                                    List<Vehicle> vehicles,
                                    List<User> users) {
        List<Rental> rentals = new ArrayList<>();

        File file = new File(filePath);

        if (!file.exists()) {
            return rentals;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(SEPARATOR, -1);

                String id = parts[0];
                String reservationId = parts[1];
                String vehicleId = parts[2];
                String agentId = parts[3];
                LocalDate pickupDate = LocalDate.parse(parts[4]);
                String returnDateText = parts[5];
                int mileageAtPickup = Integer.parseInt(parts[6]);
                int mileageAtReturn = Integer.parseInt(parts[7]);
                double latePenalty = Double.parseDouble(parts[8]);

                Reservation reservation = findReservationById(reservationId, reservations);
                Vehicle vehicle = findVehicleById(vehicleId, vehicles);
                Agent agent = findAgentById(agentId, users);

                if (reservation == null) {
                    continue;
                }

                if (vehicle == null) {
                    continue;
                }

                if (agent == null) {
                    continue;
                }

                Rental rental = new Rental(
                        id,
                        reservation,
                        vehicle,
                        agent,
                        pickupDate,
                        mileageAtPickup
                );

                if (!returnDateText.isEmpty()) {
                    rental.finishRental(
                            LocalDate.parse(returnDateText),
                            mileageAtReturn,
                            latePenalty
                    );
                }

                rentals.add(rental);
            }
        } catch (Exception e) {
        }

        return rentals;
    }

    private Reservation findReservationById(String id, List<Reservation> reservations) {
        for (Reservation reservation : reservations) {
            if (reservation.getId().equals(id)) {
                return reservation;
            }
        }

        return null;
    }

    private Vehicle findVehicleById(String id, List<Vehicle> vehicles) {
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getId().equals(id)) {
                return vehicle;
            }
        }

        return null;
    }

    private Agent findAgentById(String id, List<User> users) {
        for (User user : users) {
            if (user instanceof Agent && user.getId().equals(id)) {
                return (Agent) user;
            }
        }

        return null;
    }
}
