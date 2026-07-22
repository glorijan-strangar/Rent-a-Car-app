package model;

import enums.VehicleCategoryType;

public class VehicleCategory {
    private String id;
    private VehicleCategoryType type;
    private String description;

    public VehicleCategory(String id, VehicleCategoryType type, String description) {
        this.id = id;
        this.type = type;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public VehicleCategoryType getType() {
        return type;
    }

    public void setType(VehicleCategoryType type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return id + " - " + type;
    }
	
}
