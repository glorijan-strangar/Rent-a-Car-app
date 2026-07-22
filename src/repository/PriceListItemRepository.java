package repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import enums.PriceItemType;
import model.PriceListItem;

public class PriceListItemRepository {
    private String filePath;
    private static final String SEPARATOR = ";";

    public PriceListItemRepository(String filePath) {
        this.filePath = filePath;
    }

    public void savePriceItems(List<PriceListItem> priceItems) {
        try {
            File file = new File(filePath);
            File parentFolder = file.getParentFile();

            if (parentFolder != null && !parentFolder.exists()) {
                parentFolder.mkdirs();
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (PriceListItem item : priceItems) {
                    writer.write(item.getId() + SEPARATOR +
                            item.getType() + SEPARATOR +
                            item.getCode() + SEPARATOR +
                            item.getName() + SEPARATOR +
                            item.getPrice() + SEPARATOR +
                            item.getValidFrom() + SEPARATOR +
                            item.getValidTo());
                    writer.newLine();
                }
            }

        } catch (Exception e) {
        }
    }

    public List<PriceListItem> loadPriceItems() {
        List<PriceListItem> priceItems = new ArrayList<>();

        File file = new File(filePath);

        if (!file.exists()) {
            return priceItems;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(SEPARATOR, -1);

                PriceListItem item = new PriceListItem(
                        parts[0],
                        PriceItemType.valueOf(parts[1]),
                        parts[2],
                        parts[3],
                        Double.parseDouble(parts[4]),
                        LocalDate.parse(parts[5]),
                        LocalDate.parse(parts[6])
                );

                priceItems.add(item);
            }
        } catch (Exception e) {
        }

        return priceItems;
    }
}
