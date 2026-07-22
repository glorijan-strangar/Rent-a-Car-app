package repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

import enums.AdditionalServiceType;
import model.AdditionalService;

public class AdditionalServiceRepository {
    private String filePath;
    private static final String SEPARATOR = ";";

    public AdditionalServiceRepository(String filePath) {
        this.filePath = filePath;
    }

    public void saveAdditionalServices(List<AdditionalService> services) {
        try {
            File file = new File(filePath);
            File parentFolder = file.getParentFile();

            if (parentFolder != null && !parentFolder.exists()) {
                parentFolder.mkdirs();
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (AdditionalService service : services) {
                    writer.write(service.getId() + SEPARATOR +
                            service.getType() + SEPARATOR +
                            service.getName() + SEPARATOR +
                            service.isChargedPerDay());
                    writer.newLine();
                }
            }

        } catch (Exception e) {
        }
    }

    public List<AdditionalService> loadAdditionalServices() {
        List<AdditionalService> services = new ArrayList<>();

        File file = new File(filePath);

        if (!file.exists()) {
            return services;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(SEPARATOR, -1);

                AdditionalService service = new AdditionalService(
                        parts[0],
                        AdditionalServiceType.valueOf(parts[1]),
                        parts[2],
                        Boolean.parseBoolean(parts[3])
                );

                services.add(service);
            }
        } catch (Exception e) {
        }

        return services;
    }
}
