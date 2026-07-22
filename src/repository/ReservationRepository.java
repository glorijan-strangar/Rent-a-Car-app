package repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import enums.ReservationStatus;
import model.AdditionalService;
import model.Client;
import model.Reservation;
import model.User;
import model.VehicleModel;

public class ReservationRepository {
    private String filePath;
    private static final String SEPARATOR = ";";
    private static final String LIST_SEPARATOR = ",";

    public ReservationRepository(String filePath) {
        this.filePath = filePath;
    }

    public void saveReservations(List<Reservation> reservations) {
        try {
            File file = new File(filePath);
            File parentFolder = file.getParentFile();

            if (parentFolder != null && !parentFolder.exists()) {
                parentFolder.mkdirs();
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (Reservation reservation : reservations) {
                    String cancelledAt = "";

                    if (reservation.getCancelledAt() != null) {
                        cancelledAt = reservation.getCancelledAt().toString();
                    }

                    writer.write(reservation.getId() + SEPARATOR +
                            reservation.getClient().getId() + SEPARATOR +
                            reservation.getVehicleModel().getId() + SEPARATOR +
                            reservation.getStartDate() + SEPARATOR +
                            reservation.getEndDate() + SEPARATOR +
                            reservation.getStatus() + SEPARATOR +
                            reservation.getTotalPrice() + SEPARATOR +
                            reservation.getCreatedAt() + SEPARATOR +
                            buildAdditionalServiceIds(reservation.getAdditionalServices()) + SEPARATOR +
                            cancelledAt);
                    writer.newLine();
                }
            }

        } catch (Exception e) {
        }
    }

    public List<Reservation> loadReservations(List<User> users,
                                              List<VehicleModel> models,
                                              List<AdditionalService> services) {
        List<Reservation> reservations = new ArrayList<>();

        File file = new File(filePath);

        if (!file.exists()) {
            return reservations;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(SEPARATOR, -1);

                String id = parts[0];
                String clientId = parts[1];
                String modelId = parts[2];
                LocalDate startDate = LocalDate.parse(parts[3]);
                LocalDate endDate = LocalDate.parse(parts[4]);
                ReservationStatus status = ReservationStatus.valueOf(parts[5]);
                double totalPrice = Double.parseDouble(parts[6]);
                LocalDate createdAt = LocalDate.parse(parts[7]);
                String additionalServiceIds = parts[8];

                String cancelledAtText = "";
                if (parts.length > 9) {
                    cancelledAtText = parts[9];
                }

                Client client = findClientById(clientId, users);
                VehicleModel model = findModelById(modelId, models);

                if (client == null) {
                    continue;
                }

                if (model == null) {
                    continue;
                }

                Reservation reservation = new Reservation(
                        id,
                        client,
                        model,
                        startDate,
                        endDate,
                        totalPrice
                );

                reservation.setStatus(status);
                reservation.setCreatedAt(createdAt);

                if (!cancelledAtText.isEmpty()) {
                    reservation.setCancelledAt(LocalDateTime.parse(cancelledAtText));
                }

                addServicesToReservation(reservation, additionalServiceIds, services);

                reservations.add(reservation);
            }
        } catch (Exception e) {
        }

        return reservations;
    }

    private String buildAdditionalServiceIds(List<AdditionalService> services) {
        String result = "";

        for (int i = 0; i < services.size(); i++) {
            result += services.get(i).getId();

            if (i < services.size() - 1) {
                result += LIST_SEPARATOR;
            }
        }

        return result;
    }

    private void addServicesToReservation(Reservation reservation,
                                          String additionalServiceIds,
                                          List<AdditionalService> services) {
        if (additionalServiceIds == null || additionalServiceIds.isEmpty()) {
            return;
        }

        String[] ids = additionalServiceIds.split(LIST_SEPARATOR);

        for (String id : ids) {
            AdditionalService service = findServiceById(id, services);

            if (service != null) {
                reservation.addAdditionalService(service);
            }
        }
    }

    private Client findClientById(String id, List<User> users) {
        for (User user : users) {
            if (user instanceof Client && user.getId().equals(id)) {
                return (Client) user;
            }
        }

        return null;
    }

    private VehicleModel findModelById(String id, List<VehicleModel> models) {
        for (VehicleModel model : models) {
            if (model.getId().equals(id)) {
                return model;
            }
        }

        return null;
    }

    private AdditionalService findServiceById(String id, List<AdditionalService> services) {
        for (AdditionalService service : services) {
            if (service.getId().equals(id)) {
                return service;
            }
        }

        return null;
    }
}
