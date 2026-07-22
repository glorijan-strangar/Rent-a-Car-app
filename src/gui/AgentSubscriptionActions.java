package gui;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import app.DataStore;
import enums.SubscriptionStatus;
import model.Subscription;
import service.PriceService;
import service.SubscriptionService;

public class AgentSubscriptionActions {
    private AgentSubscriptionActions() {
    }

    public static void approveRenewal(JPanel parent, DataStore dataStore,
                                      PriceService priceService,
                                      SubscriptionService subscriptionService) {
        Subscription subscription = choosePendingSubscription(parent, dataStore);
        if (subscription == null) {
            return;
        }

        double yearlyPrice = priceService.getYearlySubscriptionPrice(dataStore.getPriceItems());
        if (yearlyPrice <= 0) {
            JOptionPane.showMessageDialog(parent, "Cena godisnje pretplate nije definisana.");
            return;
        }

        subscriptionService.approveRenewal(subscription.getClient(), dataStore.getSubscriptions(),
                dataStore.getRentals(), yearlyPrice);
        JOptionPane.showMessageDialog(parent, "Obnova pretplate je odobrena.");
    }

    public static void rejectRenewal(JPanel parent, DataStore dataStore,
                                     SubscriptionService subscriptionService) {
        Subscription subscription = choosePendingSubscription(parent, dataStore);
        if (subscription == null) {
            return;
        }

        subscriptionService.rejectRenewal(subscription.getClient(), dataStore.getSubscriptions());
        JOptionPane.showMessageDialog(parent, "Obnova pretplate je odbijena.");
    }

    private static Subscription choosePendingSubscription(JPanel parent, DataStore dataStore) {
        List<Subscription> pending = new ArrayList<>();
        JComboBox<String> combo = new JComboBox<>();

        for (Subscription subscription : dataStore.getSubscriptions()) {
            if (subscription.getStatus() == SubscriptionStatus.ZAHTEV_NA_CEKANJU) {
                pending.add(subscription);
                combo.addItem(subscription.getId() + " - " + subscription.getClient().getFullName());
            }
        }

        if (pending.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Nema zahteva za obnovu pretplate.");
            return null;
        }

        int result = JOptionPane.showConfirmDialog(parent, combo, "Zahtevi za obnovu", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        return pending.get(combo.getSelectedIndex());
    }
}
