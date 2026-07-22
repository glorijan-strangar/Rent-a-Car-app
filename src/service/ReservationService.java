package service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import enums.ReservationStatus;
import enums.VehicleStatus;
import model.AdditionalService;
import model.Client;
import model.PriceListItem;
import model.Reservation;
import model.Subscription;
import model.Vehicle;
import model.VehicleModel;

public class ReservationService {
    private SubscriptionService subscriptionService;
    private PriceService priceService;

    public ReservationService(SubscriptionService subscriptionService, PriceService priceService) {
        this.subscriptionService = subscriptionService;
        this.priceService = priceService;
    }

    public boolean canClientReserve(Client client, List<Subscription> subscriptions) {
        if (!client.hasDrivingLicenceLongEnough()) {
            return false;
        }

        if (!subscriptionService.hasActiveSubscription(client, subscriptions)) {
            return false;
        }

        return true;
    }

    public boolean isVehicleModelAvailable(VehicleModel model, LocalDate startDate, LocalDate endDate,
                                           List<Vehicle> vehicles, List<Reservation> reservations) {
        int totalVehiclesOfModel = 0;
        int reservedVehiclesOfModel = 0;

        for (Vehicle vehicle : vehicles) {
            if (vehicle.getModel().equals(model) && vehicle.getStatus() == VehicleStatus.DOSTUPNO) {
                totalVehiclesOfModel++;
            }
        }

        for (Reservation reservation : reservations) {
            boolean sameModel = reservation.getVehicleModel().equals(model);
            boolean activeReservation = reservation.getStatus() == ReservationStatus.NA_CEKANJU
                    || reservation.getStatus() == ReservationStatus.POTVRDJENA;
            boolean overlaps = reservation.overlaps(startDate, endDate);

            if (sameModel && activeReservation && overlaps) {
                reservedVehiclesOfModel++;
            }
        }

        return totalVehiclesOfModel > reservedVehiclesOfModel;
    }

    public Reservation createReservation(String id, Client client, VehicleModel model,
                                         LocalDate startDate, LocalDate endDate,
                                         List<AdditionalService> additionalServices,
                                         List<Vehicle> vehicles,
                                         List<Reservation> reservations,
                                         List<Subscription> subscriptions,
                                         List<PriceListItem> priceItems) {
        return createReservation(id, client, model, startDate, endDate, additionalServices,
                vehicles, reservations, subscriptions, priceItems, 0);
    }

    public Reservation createReservation(String id, Client client, VehicleModel model,
                                         LocalDate startDate, LocalDate endDate,
                                         List<AdditionalService> additionalServices,
                                         List<Vehicle> vehicles,
                                         List<Reservation> reservations,
                                         List<Subscription> subscriptions,
                                         List<PriceListItem> priceItems,
                                         int defaultRentalDays) {
        if (!canClientReserve(client, subscriptions)) {
            return null;
        }
        
        if (hasRecentCancellation(client, reservations)) {
            return null;
        }

        if (startDate.isBefore(LocalDate.now())) {
            return null;
        }

        if (endDate.isBefore(startDate)) {
            return null;
        }

        boolean available = isVehicleModelAvailable(model, startDate, endDate, vehicles, reservations);

        if (!available) {
            return null;
        }

        double totalPrice = priceService.calculateReservationPrice(
                client,
                model,
                startDate,
                endDate,
                additionalServices,
                priceItems,
                defaultRentalDays
        );

        Reservation reservation = new Reservation(id, client, model, startDate, endDate, totalPrice);

        for (AdditionalService service : additionalServices) {
            reservation.addAdditionalService(service);
        }

        reservations.add(reservation);
        return reservation;
    }

    public boolean approveReservation(Reservation reservation, List<Vehicle> vehicles, List<Reservation> reservations) {
        boolean available = isVehicleModelAvailableForApproval(
                reservation.getVehicleModel(),
                reservation.getStartDate(),
                reservation.getEndDate(),
                vehicles,
                reservations,
                reservation
        );

        if (!available) {
            return false;
        }

        reservation.approve();
        return true;
    }

    public void rejectReservation(Reservation reservation) {
        reservation.reject();
    }

    public void cancelReservation(Reservation reservation) {
        reservation.cancel();
    }

    public void rejectExpiredPendingReservations(List<Reservation> reservations) {
        for (Reservation reservation : reservations) {
            if (reservation.getStatus() == ReservationStatus.NA_CEKANJU
                    && reservation.getStartDate().isBefore(LocalDate.now())) {
                reservation.reject();
            }
        }
    }
    
    public boolean isVehicleModelAvailableForApproval(VehicleModel model, LocalDate startDate, LocalDate endDate,
    		List<Vehicle> vehicles, List<Reservation> reservations, Reservation reservationToApprove) {
    	
        int totalVehiclesOfModel = 0;
        int reservedVehiclesOfModel = 0;

        for (Vehicle vehicle : vehicles) {
            if (vehicle.getModel().equals(model) && vehicle.getStatus() == VehicleStatus.DOSTUPNO) {
                totalVehiclesOfModel++;
            }
        }

        for (Reservation reservation : reservations) {
            if (reservation == reservationToApprove) {
                continue;
            }

            boolean sameModel = reservation.getVehicleModel().equals(model);
            boolean activeReservation = reservation.getStatus() == ReservationStatus.NA_CEKANJU
                    || reservation.getStatus() == ReservationStatus.POTVRDJENA;
            boolean overlaps = reservation.overlaps(startDate, endDate);

            if (sameModel && activeReservation && overlaps) {
                reservedVehiclesOfModel++;
            }
        }

        return totalVehiclesOfModel > reservedVehiclesOfModel;
    }
    
    private boolean hasRecentCancellation(Client client, List<Reservation> reservations) {
        LocalDateTime now = LocalDateTime.now();

        for (Reservation reservation : reservations) {
            boolean sameClient = reservation.getClient().equals(client);
            boolean cancelled = reservation.getStatus() == ReservationStatus.OTKAZANA;
            boolean hasCancelTime = reservation.getCancelledAt() != null;

            if (sameClient && cancelled && hasCancelTime) {
                LocalDateTime blockedUntil = reservation.getCancelledAt().plusHours(24);

                if (now.isBefore(blockedUntil)) {
                    return true;
                }
            }
        }

        return false;
    }
    
}
