package repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

import enums.VehicleCategoryType;
import model.VehicleCategory;

public class VehicleCategoryRepository {
    private String filePath;
    private static final String SEPARATOR = ";";

    public VehicleCategoryRepository(String filePath) {
        this.filePath = filePath;
    }

    public void saveCategories(List<VehicleCategory> categories) {
        try {
            File file = new File(filePath);
            File parentFolder = file.getParentFile();

            if (parentFolder != null && !parentFolder.exists()) {
                parentFolder.mkdirs();
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (VehicleCategory category : categories) {
                    writer.write(category.getId() + SEPARATOR +
                            category.getType() + SEPARATOR +
                            category.getDescription());
                    writer.newLine();
                }
            }

        } catch (Exception e) {
        }
    }

    public List<VehicleCategory> loadCategories() {
        List<VehicleCategory> categories = new ArrayList<>();

        File file = new File(filePath);

        if (!file.exists()) {
            return categories;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(SEPARATOR, -1);

                VehicleCategory category = new VehicleCategory(
                        parts[0],
                        VehicleCategoryType.valueOf(parts[1]),
                        parts[2]
                );

                categories.add(category);
            }
        } catch (Exception e) {
        }

        return categories;
    }
}
