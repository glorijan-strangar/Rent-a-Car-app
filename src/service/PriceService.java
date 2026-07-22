package service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import enums.AdditionalServiceType;
import enums.PriceItemType;
import model.AdditionalService;
import model.Client;
import model.PriceListItem;
import model.VehicleModel;

public class PriceService {

    public double calculateReservationPrice(Client client, VehicleModel model,
                                            LocalDate startDate, LocalDate endDate,
                                            List<AdditionalService> additionalServices,
                                            List<PriceListItem> priceItems) {
        return calculateReservationPrice(client, model, startDate, endDate, additionalServices, priceItems, 0);
    }

    public double calculateReservationPrice(Client client, VehicleModel model,
                                            LocalDate startDate, LocalDate endDate,
                                            List<AdditionalService> additionalServices,
                                            List<PriceListItem> priceItems,
                                            int defaultRentalDays) {
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;

        double rentalPricePerDay = findPrice(
                PriceItemType.RENTAL,
                model.getCategory().getType().name(),
                LocalDate.now(),
                priceItems
        );

        double total = rentalPricePerDay * days;

        for (AdditionalService service : additionalServices) {
            double servicePrice = findPrice(
                    PriceItemType.ADDITIONAL_SERVICE,
                    service.getType().name(),
                    LocalDate.now(),
                    priceItems
            );

            total += servicePrice * getServiceChargedDays(service, days, defaultRentalDays);
        }

        total = applyClientDiscount(client, total, priceItems);

        return total;
    }

    public double getYearlySubscriptionPrice(List<PriceListItem> priceItems) {
        return findPrice(
                PriceItemType.SUBSCRIPTION,
                "YEARLY",
                LocalDate.now(),
                priceItems
        );
    }

    public double getLatePenaltyPerDay(List<PriceListItem> priceItems) {
        return findPrice(
                PriceItemType.LATE_PENALTY,
                "DAILY",
                LocalDate.now(),
                priceItems
        );
    }

    public double calculateAdditionalServicesPrice(LocalDate startDate, LocalDate endDate,
                                                   List<AdditionalService> additionalServices,
                                                   List<PriceListItem> priceItems) {
        return calculateAdditionalServicesPrice(startDate, endDate, additionalServices, priceItems, 0);
    }

    public double calculateAdditionalServicesPrice(LocalDate startDate, LocalDate endDate,
                                                   List<AdditionalService> additionalServices,
                                                   List<PriceListItem> priceItems,
                                                   int defaultRentalDays) {
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        double total = 0;

        for (AdditionalService service : additionalServices) {
            double servicePrice = findPrice(
                    PriceItemType.ADDITIONAL_SERVICE,
                    service.getType().name(),
                    LocalDate.now(),
                    priceItems
            );

            total += servicePrice * getServiceChargedDays(service, days, defaultRentalDays);
        }

        return total;
    }

    private double findPrice(PriceItemType type, String code, LocalDate date,
                             List<PriceListItem> priceItems) {
        for (PriceListItem item : priceItems) {
            if (item.getType() == type
                    && item.getCode().equals(code)
                    && item.isValidOn(date)) {
                return item.getPrice();
            }
        }

        return 0;
    }

    private long getServiceChargedDays(AdditionalService service, long rentalDays, int defaultRentalDays) {
        if (!service.isChargedPerDay()) {
            return 1;
        }

        if (service.getType() == AdditionalServiceType.PRODUZENO_KORISCENJE && defaultRentalDays > 0) {
            return Math.max(0, rentalDays - defaultRentalDays);
        }

        return rentalDays;
    }

    private double applyClientDiscount(Client client, double total, List<PriceListItem> priceItems) {
        if (client.getCategory() == null) {
            return total;
        }

        double discount = findPrice(
                PriceItemType.DISCOUNT,
                client.getCategory().name(),
                LocalDate.now(),
                priceItems
        );

        if (discount <= 0) {
            return total;
        }

        if (discount > 1) {
            discount = discount / 100;
        }

        return total * (1 - discount);
    }
}
