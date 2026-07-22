package gui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import app.DataStore;
import service.AuthService;
import service.PriceService;
import service.RentalService;
import service.ReservationService;
import service.SubscriptionService;

public class GuiApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Default look and feel is acceptable if the system one is unavailable.
            }
            GuiTheme.install();

            DataStore dataStore = new DataStore();
            dataStore.loadAll();

            AuthService authService = new AuthService();
            SubscriptionService subscriptionService = new SubscriptionService();
            PriceService priceService = new PriceService();
            double yearlySubscriptionPrice = priceService.getYearlySubscriptionPrice(dataStore.getPriceItems());
            int createdSubscriptions = subscriptionService.createMissingInitialSubscriptions(
                    dataStore.getUsers(),
                    dataStore.getSubscriptions(),
                    yearlySubscriptionPrice
            );
            if (createdSubscriptions > 0) {
                dataStore.saveAll();
            }
            RentalService rentalService = new RentalService();
            ReservationService reservationService = new ReservationService(subscriptionService, priceService);
            EntityFinder entityFinder = new EntityFinder(dataStore);

            LoginFrame frame = new LoginFrame(
                    dataStore,
                    authService,
                    priceService,
                    rentalService,
                    subscriptionService,
                    reservationService,
                    entityFinder
            );
            GuiTheme.applyTo(frame);
            frame.setVisible(true);
        });
    }
}
