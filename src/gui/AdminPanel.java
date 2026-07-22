package gui;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import app.DataStore;
import service.PriceService;
import service.SubscriptionService;

public class AdminPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    public AdminPanel(DataStore dataStore, PriceService priceService,
            SubscriptionService subscriptionService) {
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", new AdminDashboardPanel(dataStore));
        tabs.addTab("Korisnici", new AdminUsersPanel(dataStore));
        tabs.addTab("Vozila", new AdminVehiclesPanel(dataStore));
        tabs.addTab("Modeli i kategorije", new AdminCatalogPanel(dataStore));
        tabs.addTab("Dodatne usluge", new AdminAdditionalServicesPanel(dataStore));
        tabs.addTab("Cenovnik", new AdminPricePanel(dataStore));
        tabs.addTab("Pretplate", new AdminSubscriptionsPanel(dataStore, priceService, subscriptionService));
        tabs.addTab("Rezervacije i izdavanja", new AdminOperationsPanel(dataStore));
        tabs.addTab("Izvestaji", new AdminReportsPanel(dataStore));
        tabs.addTab("Chartovi", new AdminChartsPanel(dataStore));
        tabs.addTab("Podesavanja", new AdminSettingsPanel(dataStore));

        add(tabs, BorderLayout.CENTER);
    }
}

