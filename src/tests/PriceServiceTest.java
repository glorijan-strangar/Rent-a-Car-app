package tests;

import static org.junit.Assert.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import enums.AdditionalServiceType;
import enums.ClientCategory;
import enums.PriceItemType;
import enums.VehicleCategoryType;
import model.AdditionalService;
import model.Client;
import model.PriceListItem;
import model.VehicleModel;
import service.PriceService;

public class PriceServiceTest {

    @Test
    public void calculateReservationPriceRacunaStudentskiPopust() {
        PriceService priceService = new PriceService();
        Client client = TestDataFactory.createClient("c1", ClientCategory.STUDENT);
        VehicleModel model = TestDataFactory.createModel(VehicleCategoryType.ECONOMY);
        List<AdditionalService> services = new ArrayList<>();
        services.add(TestDataFactory.createService("as1", AdditionalServiceType.GPS_NAVIGACIJA, false));

        double price = priceService.calculateReservationPrice(
                client,
                model,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3),
                services,
                TestDataFactory.createPriceItems(),
                3
        );

        assertEquals(8550, price, 0.001);
    }

    @Test
    public void calculateAdditionalServicesPriceRacunaFiksneIUslugePoDanu() {
        PriceService priceService = new PriceService();
        List<AdditionalService> services = new ArrayList<>();
        services.add(TestDataFactory.createService("as1", AdditionalServiceType.GPS_NAVIGACIJA, false));
        services.add(TestDataFactory.createService("as2", AdditionalServiceType.PRODUZENO_KORISCENJE, true));
        List<PriceListItem> prices = TestDataFactory.createPriceItems();
        prices.add(new PriceListItem("p8", PriceItemType.ADDITIONAL_SERVICE, "PRODUZENO_KORISCENJE",
                "Produzenje", 700, LocalDate.now().minusYears(1), LocalDate.now().plusYears(1)));

        double total = priceService.calculateAdditionalServicesPrice(
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(5),
                services,
                prices,
                3
        );

        assertEquals(1900, total, 0.001);
    }
}
