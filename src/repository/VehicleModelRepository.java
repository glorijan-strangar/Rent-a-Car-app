package repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

import model.VehicleCategory;
import model.VehicleModel;

public class VehicleModelRepository {
    private String filePath;
    private static final String SEPARATOR = ";";

    public VehicleModelRepository(String filePath) {
        this.filePath = filePath;
    }

    public void saveModels(List<VehicleModel> models) {
        try {
            File file = new File(filePath);
            File parentFolder = file.getParentFile();

            if (parentFolder != null && !parentFolder.exists()) {
                parentFolder.mkdirs();
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (VehicleModel model : models) {
                    writer.write(model.getId() + SEPARATOR +
                            model.getManufacturer() + SEPARATOR +
                            model.getName() + SEPARATOR +
                            model.getCategory().getId());
                    writer.newLine();
                }
            }

        } catch (Exception e) {
        }
    }

    public List<VehicleModel> loadModels(List<VehicleCategory> categories) {
        List<VehicleModel> models = new ArrayList<>();

        File file = new File(filePath);

        if (!file.exists()) {
            return models;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(SEPARATOR, -1);

                String id = parts[0];
                String manufacturer = parts[1];
                String name = parts[2];
                String categoryId = parts[3];

                VehicleCategory category = findCategoryById(categoryId, categories);

                if (category == null) {
                    continue;
                }

                VehicleModel model = new VehicleModel(id, manufacturer, name, category);
                models.add(model);
            }
        } catch (Exception e) {
        }

        return models;
    }

    private VehicleCategory findCategoryById(String id, List<VehicleCategory> categories) {
        for (VehicleCategory category : categories) {
            if (category.getId().equals(id)) {
                return category;
            }
        }

        return null;
    }
}
