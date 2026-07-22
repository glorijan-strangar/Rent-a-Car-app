package model;

import enums.AdditionalServiceType;

public class AdditionalService {
    private String id;
    private AdditionalServiceType type;
    private String name;
    private boolean chargedPerDay;

    public AdditionalService(String id, AdditionalServiceType type, String name, boolean chargedPerDay) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.chargedPerDay = chargedPerDay;
    }

    public String getId() {
        return id;
    }

    public AdditionalServiceType getType() {
        return type;
    }

    public void setType(AdditionalServiceType type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isChargedPerDay() {
        return chargedPerDay;
    }

    public void setChargedPerDay(boolean chargedPerDay) {
        this.chargedPerDay = chargedPerDay;
    }
}
