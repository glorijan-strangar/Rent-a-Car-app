package tests;

import static org.junit.Assert.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import enums.ClientCategory;
import enums.ReservationStatus;
import enums.VehicleCategoryType;
import model.Client;
import model.Reservation;
import model.Subscription;
import model.Vehicle;
import model.VehicleModel;
import service.PriceService;
import service.ReservationService;
import service.SubscriptionService;

public class ReservationServiceTest {

    @Test
    public void createReservationOdbijaKlijentaBezAktivnePretplate() {
        ReservationService reservationService = new ReservationService(new SubscriptionService(), new PriceService());
        Client client = TestDataFactory.createClient("c1", ClientCategory.NONE);
        VehicleModel model = TestDataFactory.createModel(VehicleCategoryType.ECONOMY);
        List<Vehicle> vehicles = new ArrayList<>();
        vehicles.add(TestDataFactory.createVehicle("v1", model));
        List<Reservation> reservations = new ArrayList<>();
        List<Subscription> subscriptions = new ArrayList<>();

        Reservation reservation = reservationService.createReservation(
                "r1",
                client,
                model,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(2),
                new ArrayList<>(),
                vehicles,
                reservations,
                subscriptions,
                TestDataFactory.createPriceItems()
        );

        assertNull(reservation);
        assertTrue(reservations.isEmpty());
    }

    @Test
    public void createReservationBlokiraRezervacijuPosleSkorasnjegOtkazivanja() {
        ReservationService reservationService = new ReservationService(new SubscriptionService(), new PriceService());
        Client client = TestDataFactory.createClient("c1", ClientCategory.NONE);
        VehicleModel model = TestDataFactory.createModel(VehicleCategoryType.ECONOMY);
        List<Vehicle> vehicles = new ArrayList<>();
        vehicles.add(TestDataFactory.createVehicle("v1", model));
        List<Reservation> reservations = new ArrayList<>();
        List<Subscription> subscriptions = new ArrayList<>();
        subscriptions.add(TestDataFactory.createActiveSubscription("s1", client));

        Reservation cancelled = new Reservation(
                "old",
                client,
                model,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(2),
                1000
        );
        cancelled.cancel();
        reservations.add(cancelled);

        Reservation reservation = reservationService.createReservation(
                "r1",
                client,
                model,
                LocalDate.now().plusDays(3),
                LocalDate.now().plusDays(4),
                new ArrayList<>(),
                vehicles,
                reservations,
                subscriptions,
                TestDataFactory.createPriceItems()
        );

        assertNull(reservation);
    }

    @Test
    public void rejectExpiredPendingReservationsOdbijaIstekleRezervacije() {
        ReservationService reservationService = new ReservationService(new SubscriptionService(), new PriceService());
        Client client = TestDataFactory.createClient("c1", ClientCategory.NONE);
        VehicleModel model = TestDataFactory.createModel(VehicleCategoryType.ECONOMY);
        Reservation reservation = new Reservation("r1", client, model,
                LocalDate.now().minusDays(1), LocalDate.now(), 5000);
        List<Reservation> reservations = new ArrayList<>();
        reservations.add(reservation);

        reservationService.rejectExpiredPendingReservations(reservations);

        assertEquals(ReservationStatus.ODBIJENA, reservation.getStatus());
    }

    @Test
    public void isVehicleModelAvailableVracaFalseZaPreklopljenTermin() {
        ReservationService reservationService = new ReservationService(new SubscriptionService(), new PriceService());
        Client client = TestDataFactory.createClient("c1", ClientCategory.NONE);
        VehicleModel model = TestDataFactory.createModel(VehicleCategoryType.ECONOMY);
        List<Vehicle> vehicles = new ArrayList<>();
        vehicles.add(TestDataFactory.createVehicle("v1", model));
        List<Reservation> reservations = new ArrayList<>();
        Reservation existing = new Reservation("r1", client, model,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(3), 9000);
        existing.approve();
        reservations.add(existing);

        boolean available = reservationService.isVehicleModelAvailable(
                model,
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(4),
                vehicles,
                reservations
        );

        assertFalse(available);
    }

    @Test
    public void approveRejectCancelMenjajuStatusRezervacije() {
        ReservationService reservationService = new ReservationService(new SubscriptionService(), new PriceService());
        Client client = TestDataFactory.createClient("c1", ClientCategory.NONE);
        VehicleModel model = TestDataFactory.createModel(VehicleCategoryType.ECONOMY);
        Vehicle vehicle = TestDataFactory.createVehicle("v1", model);
        List<Vehicle> vehicles = new ArrayList<>();
        vehicles.add(vehicle);
        List<Reservation> reservations = new ArrayList<>();
        Reservation reservation = new Reservation("r1", client, model,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(2), 5000);
        reservations.add(reservation);

        boolean approved = reservationService.approveReservation(reservation, vehicles, reservations);
        reservationService.rejectReservation(reservation);
        boolean rejected = reservation.getStatus() == ReservationStatus.ODBIJENA;
        reservationService.cancelReservation(reservation);

        assertTrue(approved);
        assertTrue(rejected);
        assertEquals(ReservationStatus.OTKAZANA, reservation.getStatus());
    }
}
