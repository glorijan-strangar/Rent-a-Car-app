package model;

import java.time.LocalDate;

public class Rental {
    private String id;
    private Reservation reservation;
    private Vehicle vehicle;
    private Agent agent;
    private LocalDate pickupDate;
    private LocalDate returnDate;
    private int mileageAtPickup;
    private int mileageAtReturn;
    private double latePenalty;

    public Rental(String id, Reservation reservation, Vehicle vehicle, Agent agent,
                  LocalDate pickupDate, int mileageAtPickup) {
        this.id = id;
        this.reservation = reservation;
        this.vehicle = vehicle;
        this.agent = agent;
        this.pickupDate = pickupDate;
        this.mileageAtPickup = mileageAtPickup;
        this.returnDate = null;
        this.mileageAtReturn = 0;
        this.latePenalty = 0;
    }

    public String getId() {
        return id;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Agent getAgent() {
        return agent;
    }

    public LocalDate getPickupDate() {
        return pickupDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public int getMileageAtPickup() {
        return mileageAtPickup;
    }

    public int getMileageAtReturn() {
        return mileageAtReturn;
    }

    public double getLatePenalty() {
        return latePenalty;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public void finishRental(LocalDate returnDate, int mileageAtReturn, double latePenalty) {
        this.returnDate = returnDate;
        this.mileageAtReturn = mileageAtReturn;
        this.latePenalty = latePenalty;
        this.vehicle.setMileage(mileageAtReturn);
    }
}
