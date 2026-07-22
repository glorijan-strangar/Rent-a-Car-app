package model;

import enums.VehicleStatus;

public class Vehicle {
    private String id;
    private String registrationNumber;
    private VehicleModel model;
    private VehicleStatus status;
    private int mileage;

    public Vehicle(String id, String registrationNumber, VehicleModel model,
                   VehicleStatus status, int mileage) {
        this.id = id;
        this.registrationNumber = registrationNumber;
        this.model = model;
        this.status = status;
        this.mileage = mileage;
    }

    public String getId() {
        return id;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public VehicleModel getModel() {
        return model;
    }

    public void setModel(VehicleModel model) {
        this.model = model;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public int getMileage() {
        return mileage;
    }

    public void setStatus(VehicleStatus status) {
        this.status = status;
    }

    public void setMileage(int mileage) {
        this.mileage = mileage;
    }

    public boolean isAvailable() {
        return status == VehicleStatus.DOSTUPNO;
    }

    @Override
    public String toString() {
        return registrationNumber + " - " + model.getFullName() + " - " + mileage + " km";
    }
}
