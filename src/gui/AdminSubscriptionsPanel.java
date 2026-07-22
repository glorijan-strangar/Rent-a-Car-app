package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import app.DataStore;
import enums.SubscriptionStatus;
import model.Subscription;
import service.PriceService;
import service.SubscriptionService;

public class AdminSubscriptionsPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final DataStore dataStore;
    private final PriceService priceService;
    private final SubscriptionService subscriptionService;
    private final DefaultTableModel subscriptionsModel;
    private final JTable subscriptionsTable;

    public AdminSubscriptionsPanel(DataStore dataStore, PriceService priceService,
            SubscriptionService subscriptionService) {
        this.dataStore = dataStore;
        this.priceService = priceService;
        this.subscriptionService = subscriptionService;

        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        AdminUi.styleActionBar(buttons, "Pretplate", "Obnove i statusi clanstva");

        JButton approve = new JButton("Odobri obnovu");
        JButton reject = new JButton("Odbij obnovu");
        JButton refresh = new JButton("Osvezi");
        approve.addActionListener(e -> approveSelectedSubscription());
        reject.addActionListener(e -> rejectSelectedSubscription());
        refresh.addActionListener(e -> refresh());
        buttons.add(approve);
        buttons.add(reject);
        buttons.add(refresh);

        subscriptionsModel = new DefaultTableModel(new Object[]{"ID", "Klijent", "Od", "Do", "Status", "Cena", "Zahtev"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        subscriptionsTable = new JTable(subscriptionsModel);
        subscriptionsTable.setAutoCreateRowSorter(true);

        add(buttons, BorderLayout.NORTH);
        add(new JScrollPane(subscriptionsTable), BorderLayout.CENTER);
        refresh();
    }

    private void refresh() {
        subscriptionsModel.setRowCount(0);
        for (Subscription subscription : dataStore.getSubscriptions()) {
            subscription.markExpiredIfNeeded();
            String requestDate = subscription.getRequestDate() == null
                    ? "-"
                    : subscription.getRequestDate().toString();
            subscriptionsModel.addRow(new Object[]{
                    subscription.getId(),
                    subscription.getClient().getFullName(),
                    subscription.getStartDate(),
                    subscription.getEndDate(),
                    subscription.getStatus(),
                    subscription.getPrice(),
                    requestDate
            });
        }
    }

    private void approveSelectedSubscription() {
        Subscription subscription = getSelectedSubscription();
        if (subscription == null) {
            return;
        }
        if (subscription.getStatus() != SubscriptionStatus.ZAHTEV_NA_CEKANJU) {
            show("Samo zahtevi na cekanju mogu da se odobre.");
            return;
        }
        double yearlyPrice = priceService.getYearlySubscriptionPrice(dataStore.getPriceItems());
        if (yearlyPrice <= 0) {
            show("Cena godisnje pretplate nije definisana.");
            return;
        }
        subscriptionService.approveRenewal(subscription.getClient(), dataStore.getSubscriptions(),
                dataStore.getRentals(), yearlyPrice);
        refresh();
    }

    private void rejectSelectedSubscription() {
        Subscription subscription = getSelectedSubscription();
        if (subscription == null) {
            return;
        }
        if (subscription.getStatus() != SubscriptionStatus.ZAHTEV_NA_CEKANJU) {
            show("Samo zahtevi na cekanju mogu da se odbiju.");
            return;
        }
        subscriptionService.rejectRenewal(subscription.getClient(), dataStore.getSubscriptions());
        refresh();
    }

    private Subscription getSelectedSubscription() {
        int row = subscriptionsTable.getSelectedRow();
        if (row < 0) {
            show("Izaberite pretplatu.");
            return null;
        }
        String id = subscriptionsModel.getValueAt(subscriptionsTable.convertRowIndexToModel(row), 0).toString();
        for (Subscription subscription : dataStore.getSubscriptions()) {
            if (subscription.getId().equals(id)) {
                return subscription;
            }
        }
        return null;
    }

    private void show(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}

