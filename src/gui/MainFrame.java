package gui;

import java.awt.BorderLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

import app.DataStore;
import enums.UserRole;
import model.Agent;
import model.User;
import service.PriceService;
import service.RentalService;
import service.ReservationService;
import service.SubscriptionService;

public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private DataStore dataStore;
    private service.AuthService authService;
    private PriceService priceService;
    private RentalService rentalService;
    private SubscriptionService subscriptionService;
    private ReservationService reservationService;
    private EntityFinder entityFinder;
    private boolean loggingOut;

    public MainFrame(DataStore dataStore, User user, PriceService priceService,
                     RentalService rentalService,
                     SubscriptionService subscriptionService,
                     ReservationService reservationService, EntityFinder entityFinder) {
        this.dataStore = dataStore;
        this.authService = new service.AuthService();
        this.priceService = priceService;
        this.rentalService = rentalService;
        this.subscriptionService = subscriptionService;
        this.reservationService = reservationService;
        this.entityFinder = entityFinder;
        this.loggingOut = false;

        setTitle("Rent-a-car - " + user.getFullName() + " (" + user.getRole() + ")");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setSize(1120, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createHeader(user), BorderLayout.NORTH);

        if (user.getRole() == UserRole.KLIJENT) {
            add(new ClientPanel(dataStore, user, reservationService, subscriptionService, entityFinder), BorderLayout.CENTER);
        } else if (user.getRole() == UserRole.AGENT) {
            add(new AgentPanel(dataStore, (Agent) user, reservationService, rentalService, priceService,
                    subscriptionService, entityFinder), BorderLayout.CENTER);
        } else if (user.getRole() == UserRole.ADMINISTRATOR) {
            add(new AdminPanel(dataStore, priceService, subscriptionService), BorderLayout.CENTER);
        } else {
            add(new JLabel("Nepoznata uloga korisnika.", SwingConstants.CENTER), BorderLayout.CENTER);
        }

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                if (!loggingOut) {
                    MainFrame.this.dataStore.saveAll();
                }
            }
        });
    }

    private JPanel createHeader(User user) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(GuiTheme.SURFACE_ALT);
        panel.setBorder(new EmptyBorder(4, 8, 4, 8));

        JLabel label = new JLabel("  Rent-a-car agencija    |    " + user.getFullName() + " - " + user.getRole());
        label.setBorder(new EmptyBorder(8, 8, 8, 8));
        label.setFont(label.getFont().deriveFont(15f));
        panel.add(label, BorderLayout.CENTER);

        JButton logout = new JButton("Odjava");
        logout.addActionListener(e -> logout());
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(GuiTheme.SURFACE_ALT);
        right.setBorder(new EmptyBorder(4, 4, 4, 4));
        right.add(logout, BorderLayout.CENTER);
        panel.add(right, BorderLayout.EAST);
        return panel;
    }

    private void logout() {
        loggingOut = true;
        dataStore.saveAll();
        LoginFrame loginFrame = new LoginFrame(
                dataStore,
                authService,
                priceService,
                rentalService,
                subscriptionService,
                reservationService,
                entityFinder
        );
        GuiTheme.applyTo(loginFrame);
        loginFrame.setVisible(true);
        dispose();
    }
}

