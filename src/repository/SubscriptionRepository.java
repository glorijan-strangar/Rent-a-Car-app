package repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import enums.SubscriptionStatus;
import model.Client;
import model.Subscription;
import model.User;

public class SubscriptionRepository {
    private String filePath;
    private static final String SEPARATOR = ";";

    public SubscriptionRepository(String filePath) {
        this.filePath = filePath;
    }

    public void saveSubscriptions(List<Subscription> subscriptions) {
        try {
            File file = new File(filePath);
            File parentFolder = file.getParentFile();

            if (parentFolder != null && !parentFolder.exists()) {
                parentFolder.mkdirs();
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (Subscription subscription : subscriptions) {
                    String requestDate = "";

                    if (subscription.getRequestDate() != null) {
                        requestDate = subscription.getRequestDate().toString();
                    }

                    writer.write(subscription.getId() + SEPARATOR +
                            subscription.getClient().getId() + SEPARATOR +
                            subscription.getStartDate() + SEPARATOR +
                            subscription.getEndDate() + SEPARATOR +
                            subscription.getStatus() + SEPARATOR +
                            subscription.getPrice() + SEPARATOR +
                            requestDate);
                    writer.newLine();
                }
            }

        } catch (Exception e) {
        }
    }

    public List<Subscription> loadSubscriptions(List<User> users) {
        List<Subscription> subscriptions = new ArrayList<>();

        File file = new File(filePath);

        if (!file.exists()) {
            return subscriptions;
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
                LocalDate startDate = LocalDate.parse(parts[2]);
                LocalDate endDate = LocalDate.parse(parts[3]);
                SubscriptionStatus status = SubscriptionStatus.valueOf(parts[4]);
                double price = Double.parseDouble(parts[5]);
                String requestDateText = parts[6];

                Client client = findClientById(clientId, users);

                if (client == null) {
                    continue;
                }

                Subscription subscription = new Subscription(
                        id,
                        client,
                        startDate,
                        endDate,
                        price
                );

                subscription.setStatus(status);

                if (!requestDateText.isEmpty()) {
                    subscription.setRequestDate(LocalDate.parse(requestDateText));
                }

                subscriptions.add(subscription);
            }
        } catch (Exception e) {
        }

        return subscriptions;
    }

    private Client findClientById(String id, List<User> users) {
        for (User user : users) {
            if (user instanceof Client && user.getId().equals(id)) {
                return (Client) user;
            }
        }

        return null;
    }
}
