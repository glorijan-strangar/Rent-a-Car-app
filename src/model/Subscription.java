package model;

import java.time.LocalDate;

import enums.SubscriptionStatus;

public class Subscription {
    private String id;
    private Client client;
    private LocalDate startDate;
    private LocalDate endDate;
    private SubscriptionStatus status;
    private double price;
    private LocalDate requestDate;

    public Subscription(String id, Client client, LocalDate startDate,
                        LocalDate endDate, double price) {
        this.id = id;
        this.client = client;
        this.startDate = startDate;
        this.endDate = endDate;
        this.price = price;
        this.status = SubscriptionStatus.AKTIVNA;
        this.requestDate = null;
    }

    public String getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public double getPrice() {
        return price;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public void setStatus(SubscriptionStatus status) {
        this.status = status;
    }

    public void setRequestDate(LocalDate requestDate) {
        this.requestDate = requestDate;
    }

    public boolean isActive() {
        return status == SubscriptionStatus.AKTIVNA
                && !LocalDate.now().isAfter(endDate);
    }

    public void createRenewalRequest() {
        this.status = SubscriptionStatus.ZAHTEV_NA_CEKANJU;
        this.requestDate = LocalDate.now();
    }

    public void approveRenewal(LocalDate newStartDate, LocalDate newEndDate, double newPrice) {
        this.startDate = newStartDate;
        this.endDate = newEndDate;
        this.price = newPrice;
        this.status = SubscriptionStatus.AKTIVNA;
        this.requestDate = null;
    }

    public void rejectRenewal() {
        this.status = SubscriptionStatus.ODBIJENA;
    }

    public void markExpiredIfNeeded() {
        if (LocalDate.now().isAfter(endDate)) {
            this.status = SubscriptionStatus.ISTEKLA;
        }
    }
}
