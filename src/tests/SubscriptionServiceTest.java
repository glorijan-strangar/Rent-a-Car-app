package tests;

import static org.junit.Assert.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import enums.ClientCategory;
import enums.SubscriptionStatus;
import enums.VehicleCategoryType;
import model.Agent;
import model.Client;
import model.Rental;
import model.Reservation;
import model.Subscription;
import model.User;
import model.VehicleModel;
import service.SubscriptionService;

public class SubscriptionServiceTest {

    @Test
    public void approveRenewalOdbijaKlijentaSaViseOdPetKasnjenja() {
        SubscriptionService subscriptionService = new SubscriptionService();
        Client client = TestDataFactory.createClient("c1", ClientCategory.NONE);
        Agent agent = TestDataFactory.createAgent("a1");
        VehicleModel model = TestDataFactory.createModel(VehicleCategoryType.ECONOMY);
        List<Subscription> subscriptions = new ArrayList<>();
        Subscription subscription = TestDataFactory.createActiveSubscription("s1", client);
        subscription.createRenewalRequest();
        subscriptions.add(subscription);
        List<Rental> rentals = new ArrayList<>();

        for (int i = 0; i < 6; i++) {
            Reservation reservation = new Reservation(
                    "r" + i,
                    client,
                    model,
                    LocalDate.now().minusDays(10),
                    LocalDate.now().minusDays(8),
                    9000
            );
            Rental rental = new Rental(
                    "rent" + i,
                    reservation,
                    TestDataFactory.createVehicle("v" + i, model),
                    agent,
                    LocalDate.now().minusDays(10),
                    1000
            );
            rental.finishRental(LocalDate.now().minusDays(7), 1100, 1000);
            rentals.add(rental);
        }

        boolean approved = subscriptionService.approveRenewal(client, subscriptions, rentals, 6000);

        assertFalse(approved);
        assertEquals(SubscriptionStatus.ODBIJENA, subscription.getStatus());
    }

    @Test
    public void createRenewalRequestIApproveRenewalObnavljajuPretplatu() {
        SubscriptionService subscriptionService = new SubscriptionService();
        Client client = TestDataFactory.createClient("c1", ClientCategory.NONE);
        List<Subscription> subscriptions = new ArrayList<>();
        Subscription subscription = TestDataFactory.createActiveSubscription("s1", client);
        subscriptions.add(subscription);

        subscriptionService.createRenewalRequest(client, subscriptions);
        boolean requested = subscription.getRequestDate() != null;
        boolean approved = subscriptionService.approveRenewal(client, subscriptions, new ArrayList<>(), 6000);

        assertTrue(requested);
        assertTrue(approved);
        assertTrue(subscription.isActive());
        assertNull(subscription.getRequestDate());
    }

    @Test
    public void createInitialSubscriptionDodajeAktivnuPretplatuSaCenom() {
        SubscriptionService subscriptionService = new SubscriptionService();
        Client client = TestDataFactory.createClient("c1", ClientCategory.NONE);
        List<Subscription> subscriptions = new ArrayList<>();
        subscriptions.add(TestDataFactory.createActiveSubscription("s3", TestDataFactory.createClient("c2", ClientCategory.NONE)));

        Subscription subscription = subscriptionService.createInitialSubscription(client, subscriptions, 6000);

        assertNotNull(subscription);
        assertEquals("s4", subscription.getId());
        assertEquals(client, subscription.getClient());
        assertEquals(6000, subscription.getPrice(), 0.001);
        assertTrue(subscription.isActive());
        assertTrue(subscriptions.contains(subscription));
    }

    @Test
    public void createMissingInitialSubscriptionsDopunjujeSamoKlijenteBezPretplate() {
        SubscriptionService subscriptionService = new SubscriptionService();
        Client clientWithSubscription = TestDataFactory.createClient("c1", ClientCategory.NONE);
        Client clientWithoutSubscription = TestDataFactory.createClient("c2", ClientCategory.NONE);
        List<User> users = new ArrayList<>();
        users.add(clientWithSubscription);
        users.add(clientWithoutSubscription);
        List<Subscription> subscriptions = new ArrayList<>();
        subscriptions.add(TestDataFactory.createActiveSubscription("s1", clientWithSubscription));

        int created = subscriptionService.createMissingInitialSubscriptions(users, subscriptions, 6000);

        assertEquals(1, created);
        assertEquals(2, subscriptions.size());
        assertEquals(clientWithoutSubscription, subscriptions.get(1).getClient());
    }
}
