package gui;

import app.DataStore;
import model.Client;
import model.Rental;
import model.Reservation;
import model.Subscription;
import model.User;
import model.Vehicle;
import model.VehicleModel;

public class EntityFinder {
    private DataStore dataStore;

    public EntityFinder(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public VehicleModel findVehicleModelById(String id) {
        for (VehicleModel model : dataStore.getVehicleModels()) {
            if (model.getId().equals(id)) {
                return model;
            }
        }

        return null;
    }

    public Client findClientById(String id) {
        for (User user : dataStore.getUsers()) {
            if (user instanceof Client && user.getId().equals(id)) {
                return (Client) user;
            }
        }

        return null;
    }

    public Reservation findReservationById(String id) {
        for (Reservation reservation : dataStore.getReservations()) {
            if (reservation.getId().equals(id)) {
                return reservation;
            }
        }

        return null;
    }

    public Subscription findSubscriptionByClient(Client client) {
        for (Subscription subscription : dataStore.getSubscriptions()) {
            if (subscription.getClient().equals(client)) {
                return subscription;
            }
        }

        return null;
    }

    public Vehicle findVehicleById(String id) {
        for (Vehicle vehicle : dataStore.getVehicles()) {
            if (vehicle.getId().equals(id)) {
                return vehicle;
            }
        }

        return null;
    }

    public Rental findRentalById(String id) {
        for (Rental rental : dataStore.getRentals()) {
            if (rental.getId().equals(id)) {
                return rental;
            }
        }

        return null;
    }
}
