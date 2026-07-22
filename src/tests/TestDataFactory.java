package tests;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import enums.AdditionalServiceType;
import enums.ClientCategory;
import enums.EducationLevel;
import enums.Gender;
import enums.PriceItemType;
import enums.VehicleCategoryType;
import enums.VehicleStatus;
import model.AdditionalService;
import model.Agent;
import model.Client;
import model.PriceListItem;
import model.Subscription;
import model.Vehicle;
import model.VehicleCategory;
import model.VehicleModel;

class TestDataFactory {
    private TestDataFactory() {
    }

    static Client createClient(String id, ClientCategory category) {
        return new Client(
                id,
                "Test",
                "Klijent",
                Gender.MUSKI,
                LocalDate.of(1995, 1, 1),
                "060000000",
                "Adresa",
                id + "@mail.com",
                "123",
                LocalDate.now().minusYears(3),
                category
        );
    }

    static Agent createAgent(String id) {
        return new Agent(
                id,
                "Test",
                "Agent",
                Gender.ZENSKI,
                LocalDate.of(1990, 1, 1),
                "061000000",
                "Adresa",
                id,
                "123",
                EducationLevel.VISOKA,
                5,
                60000
        );
    }

    static VehicleModel createModel(VehicleCategoryType type) {
        return new VehicleModel(
                "vm" + type.name(),
                "Test",
                type.name(),
                new VehicleCategory("vc" + type.name(), type, "Opis")
        );
    }

    static Vehicle createVehicle(String id, VehicleModel model) {
        return new Vehicle(id, "TEST-" + id, model, VehicleStatus.DOSTUPNO, 1000);
    }

    static Subscription createActiveSubscription(String id, Client client) {
        return new Subscription(
                id,
                client,
                LocalDate.now().minusMonths(1),
                LocalDate.now().plusMonths(11),
                6000
        );
    }

    static AdditionalService createService(String id, AdditionalServiceType type, boolean chargedPerDay) {
        return new AdditionalService(id, type, type.name(), chargedPerDay);
    }

    static List<PriceListItem> createPriceItems() {
        List<PriceListItem> items = new ArrayList<>();
        LocalDate from = LocalDate.now().minusYears(1);
        LocalDate to = LocalDate.now().plusYears(1);

        items.add(new PriceListItem("p1", PriceItemType.RENTAL, "ECONOMY", "Economy", 3000, from, to));
        items.add(new PriceListItem("p2", PriceItemType.RENTAL, "STANDARD", "Standard", 4200, from, to));
        items.add(new PriceListItem("p3", PriceItemType.RENTAL, "FAMILY", "Family", 5500, from, to));
        items.add(new PriceListItem("p4", PriceItemType.RENTAL, "LUXURY", "Luxury", 9000, from, to));
        items.add(new PriceListItem("p5", PriceItemType.ADDITIONAL_SERVICE, "GPS_NAVIGACIJA", "GPS", 500, from, to));
        items.add(new PriceListItem("p6", PriceItemType.SUBSCRIPTION, "YEARLY", "Pretplata", 6000, from, to));
        items.add(new PriceListItem("p7", PriceItemType.LATE_PENALTY, "DAILY", "Kazna", 1000, from, to));
        items.add(new PriceListItem("p8", PriceItemType.DISCOUNT, "STUDENT", "Studentski popust", 0.10, from, to));
        items.add(new PriceListItem("p9", PriceItemType.DISCOUNT, "PENZIONER", "Penzionerski popust", 0.15, from, to));
        items.add(new PriceListItem("p10", PriceItemType.DISCOUNT, "FIRMA", "Popust za firme", 0.20, from, to));

        return items;
    }
}
