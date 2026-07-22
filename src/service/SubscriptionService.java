package service;

import java.time.LocalDate;
import java.util.List;

import model.Client;
import model.Rental;
import model.Subscription;
import model.User;

public class SubscriptionService {
    public boolean hasActiveSubscription(Client client, List<Subscription> subscriptions) {
        for (Subscription subscription : subscriptions) {
            if (subscription.getClient().equals(client)) {
                subscription.markExpiredIfNeeded();

                if (subscription.isActive()) {
                    return true;
                }
            }
        }

        return false;
    }

    public Subscription createInitialSubscription(Client client, List<Subscription> subscriptions,
                                                  double yearlySubscriptionPrice) {
        if (yearlySubscriptionPrice <= 0) {
            return null;
        }

        LocalDate startDate = LocalDate.now();
        Subscription subscription = new Subscription(
                generateSubscriptionId(subscriptions),
                client,
                startDate,
                startDate.plusYears(1),
                yearlySubscriptionPrice
        );
        subscriptions.add(subscription);
        return subscription;
    }

    public int createMissingInitialSubscriptions(List<User> users, List<Subscription> subscriptions,
                                                 double yearlySubscriptionPrice) {
        int createdCount = 0;

        for (User user : users) {
            if (user instanceof Client) {
                Client client = (Client) user;
                if (!hasAnySubscription(client, subscriptions)
                        && createInitialSubscription(client, subscriptions, yearlySubscriptionPrice) != null) {
                    createdCount++;
                }
            }
        }

        return createdCount;
    }

    public void createRenewalRequest(Client client, List<Subscription> subscriptions) {
        for (Subscription subscription : subscriptions) {
            if (subscription.getClient().equals(client)) {
                subscription.createRenewalRequest();
                return;
            }
        }

    }

    public boolean approveRenewal(Client client, List<Subscription> subscriptions,
                                  List<Rental> rentals, double yearlySubscriptionPrice) {
        int lateReturnsCount = countLateReturns(client, rentals);

        if (lateReturnsCount > 5) {
            rejectRenewal(client, subscriptions);
            return false;
        }

        for (Subscription subscription : subscriptions) {
            if (subscription.getClient().equals(client)) {
                LocalDate newStartDate = LocalDate.now();
                LocalDate newEndDate = newStartDate.plusYears(1);

                subscription.approveRenewal(newStartDate, newEndDate, yearlySubscriptionPrice);
                return true;
            }
        }

        return false;
    }

    public void rejectRenewal(Client client, List<Subscription> subscriptions) {
        for (Subscription subscription : subscriptions) {
            if (subscription.getClient().equals(client)) {
                subscription.rejectRenewal();
                return;
            }
        }
    }

    public int countLateReturns(Client client, List<Rental> rentals) {
        int count = 0;

        for (Rental rental : rentals) {
            boolean sameClient = rental.getReservation().getClient().equals(client);
            boolean returned = rental.isReturned();
            boolean late = returned && rental.getReturnDate().isAfter(rental.getReservation().getEndDate());

            if (sameClient && late) {
                count++;
            }
        }

        return count;
    }

    private String generateSubscriptionId(List<Subscription> subscriptions) {
        int maxNumber = 0;

        for (Subscription subscription : subscriptions) {
            String id = subscription.getId();
            if (id != null && id.startsWith("s")) {
                try {
                    maxNumber = Math.max(maxNumber, Integer.parseInt(id.substring(1)));
                } catch (NumberFormatException e) {
                    // Ignore manually entered IDs that do not follow the s<number> pattern.
                }
            }
        }

        return "s" + (maxNumber + 1);
    }

    private boolean hasAnySubscription(Client client, List<Subscription> subscriptions) {
        for (Subscription subscription : subscriptions) {
            if (subscription.getClient().equals(client)) {
                return true;
            }
        }

        return false;
    }
}
