package app;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.net.URISyntaxException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import enums.PriceItemType;
import model.Client;
import model.AdditionalService;
import model.PriceListItem;
import model.Rental;
import model.Reservation;
import model.Subscription;
import model.User;
import model.Vehicle;
import model.VehicleCategory;
import model.VehicleModel;
import repository.AdditionalServiceRepository;
import repository.PriceListItemRepository;
import repository.RentalRepository;
import repository.ReservationRepository;
import repository.SubscriptionRepository;
import repository.UserRepository;
import repository.VehicleCategoryRepository;
import repository.VehicleModelRepository;
import repository.VehicleRepository;

public class DataStore {
    private List<User> users;
    private List<VehicleCategory> vehicleCategories;
    private List<VehicleModel> vehicleModels;
    private List<Vehicle> vehicles;
    private List<AdditionalService> additionalServices;
    private List<PriceListItem> priceItems;
    private List<Subscription> subscriptions;
    private List<Reservation> reservations;
    private List<Rental> rentals;
    private int defaultRentalDays;

    private UserRepository userRepository;
    private VehicleCategoryRepository vehicleCategoryRepository;
    private VehicleModelRepository vehicleModelRepository;
    private VehicleRepository vehicleRepository;
    private AdditionalServiceRepository additionalServiceRepository;
    private PriceListItemRepository priceListItemRepository;
    private SubscriptionRepository subscriptionRepository;
    private ReservationRepository reservationRepository;
    private RentalRepository rentalRepository;

    public DataStore() {
        users = new ArrayList<>();
        vehicleCategories = new ArrayList<>();
        vehicleModels = new ArrayList<>();
        vehicles = new ArrayList<>();
        additionalServices = new ArrayList<>();
        priceItems = new ArrayList<>();
        subscriptions = new ArrayList<>();
        reservations = new ArrayList<>();
        rentals = new ArrayList<>();
        defaultRentalDays = 3;

        userRepository = new UserRepository(dataPath("users.csv"));
        vehicleCategoryRepository = new VehicleCategoryRepository(dataPath("vehicle_categories.csv"));
        vehicleModelRepository = new VehicleModelRepository(dataPath("vehicle_models.csv"));
        vehicleRepository = new VehicleRepository(dataPath("vehicles.csv"));
        additionalServiceRepository = new AdditionalServiceRepository(dataPath("additional_services.csv"));
        priceListItemRepository = new PriceListItemRepository(dataPath("price_items.csv"));
        subscriptionRepository = new SubscriptionRepository(dataPath("subscriptions.csv"));
        reservationRepository = new ReservationRepository(dataPath("reservations.csv"));
        rentalRepository = new RentalRepository(dataPath("rentals.csv"));
    }

    public void loadAll() {
        users = userRepository.loadUsers();
        vehicleCategories = vehicleCategoryRepository.loadCategories();
        vehicleModels = vehicleModelRepository.loadModels(vehicleCategories);
        vehicles = vehicleRepository.loadVehicles(vehicleModels);
        additionalServices = additionalServiceRepository.loadAdditionalServices();
        priceItems = priceListItemRepository.loadPriceItems();
        subscriptions = subscriptionRepository.loadSubscriptions(users);
        int createdSubscriptions = ensureClientsHaveSubscriptions();
        if (createdSubscriptions > 0) {
            subscriptionRepository.saveSubscriptions(subscriptions);
        }
        reservations = reservationRepository.loadReservations(users, vehicleModels, additionalServices);
        rentals = rentalRepository.loadRentals(reservations, vehicles, users);
        loadSettings();

        System.out.println("Svi podaci su ucitani.");
    }

    public void saveAll() {
        ensureClientsHaveSubscriptions();
        userRepository.saveUsers(users);
        vehicleCategoryRepository.saveCategories(vehicleCategories);
        vehicleModelRepository.saveModels(vehicleModels);
        vehicleRepository.saveVehicles(vehicles);
        additionalServiceRepository.saveAdditionalServices(additionalServices);
        priceListItemRepository.savePriceItems(priceItems);
        subscriptionRepository.saveSubscriptions(subscriptions);
        reservationRepository.saveReservations(reservations);
        rentalRepository.saveRentals(rentals);
        saveSettings();

        System.out.println("Svi podaci su sacuvani.");
    }

    public List<User> getUsers() {
        return users;
    }

    public List<VehicleCategory> getVehicleCategories() {
        return vehicleCategories;
    }

    public List<VehicleModel> getVehicleModels() {
        return vehicleModels;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public List<AdditionalService> getAdditionalServices() {
        return additionalServices;
    }

    public List<PriceListItem> getPriceItems() {
        return priceItems;
    }

    public List<Subscription> getSubscriptions() {
        return subscriptions;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public List<Rental> getRentals() {
        return rentals;
    }

    public int getDefaultRentalDays() {
        return defaultRentalDays;
    }

    public void setDefaultRentalDays(int defaultRentalDays) {
        if (defaultRentalDays > 0) {
            this.defaultRentalDays = defaultRentalDays;
        }
    }

    private void loadSettings() {
        File file = new File(dataPath("settings.csv"));
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";", -1);
                if (parts.length == 2 && parts[0].equals("defaultRentalDays")) {
                    setDefaultRentalDays(Integer.parseInt(parts[1]));
                }
            }
        } catch (Exception e) {
        }
    }

    private void saveSettings() {
        try {
            File file = new File(dataPath("settings.csv"));
            File parentFolder = file.getParentFile();
            if (parentFolder != null && !parentFolder.exists()) {
                parentFolder.mkdirs();
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write("defaultRentalDays;" + defaultRentalDays);
                writer.newLine();
            }
        } catch (Exception e) {
        }
    }

    private String dataPath(String fileName) {
        File classDataFile = new File(getProjectFolderFromClassPath(), "data" + File.separator + fileName);
        if (classDataFile.exists() || classDataFile.getParentFile().exists()) {
            return classDataFile.getPath();
        }

        return new File("data" + File.separator + fileName).getPath();
    }

    private File getProjectFolderFromClassPath() {
        try {
            File classPathRoot = new File(DataStore.class.getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI());

            if (classPathRoot.isFile()) {
                classPathRoot = classPathRoot.getParentFile();
            }

            if ("bin".equals(classPathRoot.getName()) && classPathRoot.getParentFile() != null) {
                return classPathRoot.getParentFile();
            }

            return classPathRoot;
        } catch (URISyntaxException e) {
            return new File(".");
        }
    }

    private int ensureClientsHaveSubscriptions() {
        double yearlyPrice = findYearlySubscriptionPrice();
        if (yearlyPrice <= 0) {
            return 0;
        }

        int createdCount = 0;

        for (User user : users) {
            if (user instanceof Client) {
                Client client = (Client) user;
                if (!hasSubscription(client)) {
                    LocalDate startDate = LocalDate.now();
                    subscriptions.add(new Subscription(
                            generateSubscriptionId(),
                            client,
                            startDate,
                            startDate.plusYears(1),
                            yearlyPrice
                    ));
                    createdCount++;
                }
            }
        }

        return createdCount;
    }

    private double findYearlySubscriptionPrice() {
        LocalDate today = LocalDate.now();
        double fallbackPrice = 0;

        for (PriceListItem item : priceItems) {
            if (item.getType() == PriceItemType.SUBSCRIPTION && "YEARLY".equals(item.getCode())) {
                if (item.isValidOn(today)) {
                    return item.getPrice();
                }
                if (fallbackPrice <= 0) {
                    fallbackPrice = item.getPrice();
                }
            }
        }

        return fallbackPrice;
    }

    private boolean hasSubscription(Client client) {
        for (Subscription subscription : subscriptions) {
            if (subscription.getClient().equals(client)) {
                return true;
            }
        }

        return false;
    }

    private String generateSubscriptionId() {
        int maxNumber = 0;

        for (Subscription subscription : subscriptions) {
            String id = subscription.getId();
            if (id != null && id.startsWith("s")) {
                try {
                    maxNumber = Math.max(maxNumber, Integer.parseInt(id.substring(1)));
                } catch (NumberFormatException e) {
                }
            }
        }

        return "s" + (maxNumber + 1);
    }
}
