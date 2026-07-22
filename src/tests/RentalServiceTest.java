package tests;

import static org.junit.Assert.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import enums.ClientCategory;
import enums.VehicleCategoryType;
import enums.VehicleStatus;
import model.Agent;
import model.Client;
import model.Rental;
import model.Reservation;
import model.Vehicle;
import model.VehicleModel;
import service.RentalService;

public class RentalServiceTest {

    @Test
    public void returnVehicleRacunaKaznuIAzuriraVozilo() {
        RentalService rentalService = new RentalService();
        Client client = TestDataFactory.createClient("c1", ClientCategory.NONE);
        Agent agent = TestDataFactory.createAgent("a1");
        VehicleModel model = TestDataFactory.createModel(VehicleCategoryType.ECONOMY);
        Vehicle vehicle = TestDataFactory.createVehicle("v1", model);
        Reservation reservation = new Reservation(
                "r1",
                client,
                model,
                LocalDate.now().minusDays(5),
                LocalDate.now().minusDays(2),
                9000
        );
        reservation.approve();

        Rental rental = new Rental("rent1", reservation, vehicle, agent, LocalDate.now().minusDays(5), 1000);
        boolean returned = rentalService.returnVehicle(rental, LocalDate.now(), 1300, 1000);

        assertTrue(returned);
        assertEquals(2000, rental.getLatePenalty(), 0.001);
        assertEquals(VehicleStatus.DOSTUPNO, vehicle.getStatus());
        assertEquals(1300, vehicle.getMileage());
    }

    @Test
    public void issueVehicleMenjaStatusIDodajeIzdavanje() {
        RentalService rentalService = new RentalService();
        Client client = TestDataFactory.createClient("c1", ClientCategory.NONE);
        Agent agent = TestDataFactory.createAgent("a1");
        VehicleModel model = TestDataFactory.createModel(VehicleCategoryType.STANDARD);
        Vehicle vehicle = TestDataFactory.createVehicle("v1", model);
        Reservation reservation = new Reservation("r1", client, model,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(3), 12000);
        reservation.approve();
        List<Rental> rentals = new ArrayList<>();

        Rental rental = rentalService.issueVehicle("rent1", reservation, vehicle, agent, 1200, rentals);

        assertNotNull(rental);
        assertEquals(VehicleStatus.IZDATO, vehicle.getStatus());
        assertEquals(1, rentals.size());
    }

    @Test
    public void issueVehicleOdbijaPogresanModelVozila() {
        RentalService rentalService = new RentalService();
        Client client = TestDataFactory.createClient("c1", ClientCategory.NONE);
        Agent agent = TestDataFactory.createAgent("a1");
        VehicleModel requestedModel = TestDataFactory.createModel(VehicleCategoryType.STANDARD);
        VehicleModel wrongModel = TestDataFactory.createModel(VehicleCategoryType.ECONOMY);
        Vehicle vehicle = TestDataFactory.createVehicle("v1", wrongModel);
        Reservation reservation = new Reservation("r1", client, requestedModel,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(3), 12000);
        reservation.approve();
        List<Rental> rentals = new ArrayList<>();

        Rental rental = rentalService.issueVehicle("rent1", reservation, vehicle, agent, 1200, rentals);

        assertNull(rental);
        assertEquals(VehicleStatus.DOSTUPNO, vehicle.getStatus());
        assertTrue(rentals.isEmpty());
    }
}
