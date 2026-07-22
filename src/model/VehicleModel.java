package model;

public class VehicleModel {
    private String id;
    private String manufacturer;
    private String name;
    private VehicleCategory category;

    public VehicleModel(String id, String manufacturer, String name, VehicleCategory category) {
        this.id = id;
        this.manufacturer = manufacturer;
        this.name = name;
        this.category = category;
    }

    public String getId() {
        return id;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public VehicleCategory getCategory() {
        return category;
    }

    public void setCategory(VehicleCategory category) {
        this.category = category;
    }

    public String getFullName() {
        return manufacturer + " " + name;
    }

    @Override
    public String toString() {
        return id + " - " + getFullName();
    }
}
