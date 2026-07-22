package service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import enums.ReservationStatus;
import enums.VehicleStatus;
import model.Agent;
import model.Rental;
import model.Reservation;
import model.Vehicle;

public class RentalService {

    public Rental issueVehicle(String id, Reservation reservation, Vehicle vehicle, Agent agent,
                               int mileageAtPickup, List<Rental> rentals) {
        if (reservation.getStatus() != ReservationStatus.POTVRDJENA) {
            return null;
        }

        if (!vehicle.getModel().equals(reservation.getVehicleModel())) {
            return null;
        }

        if (vehicle.getStatus() != VehicleStatus.DOSTUPNO) {
            return null;
        }

        if (mileageAtPickup < vehicle.getMileage()) {
            return null;
        }

        vehicle.setStatus(VehicleStatus.IZDATO);

        Rental rental = new Rental(
                id,
                reservation,
                vehicle,
                agent,
                LocalDate.now(),
                mileageAtPickup
        );

        rentals.add(rental);
        return rental;
    }

    public boolean returnVehicle(Rental rental, LocalDate returnDate, int mileageAtReturn,
                                 double penaltyPerDay) {
        if (rental.isReturned()) {
            return false;
        }

        if (mileageAtReturn < rental.getMileageAtPickup()) {
            return false;
        }

        long daysLate = ChronoUnit.DAYS.between(
                rental.getReservation().getEndDate(),
                returnDate
        );

        double latePenalty = 0;

        if (daysLate > 0) {
            latePenalty = daysLate * penaltyPerDay;
        }

        rental.finishRental(returnDate, mileageAtReturn, latePenalty);
        rental.getVehicle().setStatus(VehicleStatus.DOSTUPNO);

        return true;
    }
}
