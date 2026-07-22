package repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

import enums.VehicleStatus;
import model.Vehicle;
import model.VehicleModel;

public class VehicleRepository {
    private String filePath;
    private static final String SEPARATOR = ";";

    public VehicleRepository(String filePath) {
        this.filePath = filePath;
    }

    public void saveVehicles(List<Vehicle> vehicles) {
        try {
            File file = new File(filePath);
            File parentFolder = file.getParentFile();

            if (parentFolder != null && !parentFolder.exists()) {
                parentFolder.mkdirs();
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (Vehicle vehicle : vehicles) {
                    writer.write(vehicle.getId() + SEPARATOR +
                            vehicle.getRegistrationNumber() + SEPARATOR +
                            vehicle.getModel().getId() + SEPARATOR +
                            vehicle.getStatus() + SEPARATOR +
                            vehicle.getMileage());
                    writer.newLine();
                }
            }

        } catch (Exception e) {
        }
    }

    public List<Vehicle> loadVehicles(List<VehicleModel> models) {
        List<Vehicle> vehicles = new ArrayList<>();

        File file = new File(filePath);

        if (!file.exists()) {
            return vehicles;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(SEPARATOR, -1);

                String id = parts[0];
                String registrationNumber = parts[1];
                String modelId = parts[2];
                VehicleStatus status = VehicleStatus.valueOf(parts[3]);
                int mileage = Integer.parseInt(parts[4]);

                VehicleModel model = findModelById(modelId, models);

                if (model == null) {
                    continue;
                }

                Vehicle vehicle = new Vehicle(id, registrationNumber, model, status, mileage);
                vehicles.add(vehicle);
            }
        } catch (Exception e) {
        }

        return vehicles;
    }

    private VehicleModel findModelById(String id, List<VehicleModel> models) {
        for (VehicleModel model : models) {
            if (model.getId().equals(id)) {
                return model;
            }
        }

        return null;
    }
}
