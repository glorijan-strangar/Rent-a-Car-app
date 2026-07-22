package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import enums.ReservationStatus;

public class Reservation {
    private String id;
    private Client client;
    private VehicleModel vehicleModel;
    private LocalDate startDate;
    private LocalDate endDate;
    private ReservationStatus status;
    private double totalPrice;
    private LocalDate createdAt;
    private LocalDateTime cancelledAt;
    private List<AdditionalService> additionalServices;

    public Reservation(String id, Client client, VehicleModel vehicleModel,
                       LocalDate startDate, LocalDate endDate, double totalPrice) {
        this.id = id;
        this.client = client;
        this.vehicleModel = vehicleModel;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalPrice = totalPrice;
        this.status = ReservationStatus.NA_CEKANJU;
        this.createdAt = LocalDate.now();
        this.cancelledAt = null;
        this.additionalServices = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public VehicleModel getVehicleModel() {
        return vehicleModel;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void addToTotalPrice(double amount) {
        this.totalPrice += amount;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void approve() {
        this.status = ReservationStatus.POTVRDJENA;
    }

    public void reject() {
        this.status = ReservationStatus.ODBIJENA;
    }

    public void cancel() {
        this.status = ReservationStatus.OTKAZANA;
        this.cancelledAt = LocalDateTime.now();
    }

    public boolean overlaps(LocalDate from, LocalDate to) {
        return !startDate.isAfter(to) && !endDate.isBefore(from);
    }
    
    public List<AdditionalService> getAdditionalServices() {
        return additionalServices;
    }

    public void addAdditionalService(AdditionalService service) {
        additionalServices.add(service);
    }
    
    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }
}
