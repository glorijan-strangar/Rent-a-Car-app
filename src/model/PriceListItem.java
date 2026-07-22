package model;

import java.time.LocalDate;

import enums.PriceItemType;

public class PriceListItem {
    private String id;
    private PriceItemType type;
    private String code;
    private String name;
    private double price;
    private LocalDate validFrom;
    private LocalDate validTo;

    public PriceListItem(String id, PriceItemType type, String code, String name,
                         double price, LocalDate validFrom, LocalDate validTo) {
        this.id = id;
        this.type = type;
        this.code = code;
        this.name = name;
        this.price = price;
        this.validFrom = validFrom;
        this.validTo = validTo;
    }

    public String getId() {
        return id;
    }

    public PriceItemType getType() {
        return type;
    }

    public void setType(PriceItemType type) {
        this.type = type;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isValidOn(LocalDate date) {
        return !date.isBefore(validFrom) && !date.isAfter(validTo);
    }
    
    public LocalDate getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(LocalDate validFrom) {
        this.validFrom = validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }

    public void setValidTo(LocalDate validTo) {
        this.validTo = validTo;
    }
}
