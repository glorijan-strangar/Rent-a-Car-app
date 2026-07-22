package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import app.DataStore;
import model.User;
import service.AuthService;
import service.PriceService;
import service.RentalService;
import service.ReservationService;
import service.SubscriptionService;

public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private DataStore dataStore;
    private AuthService authService;
    private PriceService priceService;
    private RentalService rentalService;
    private SubscriptionService subscriptionService;
    private ReservationService reservationService;
    private EntityFinder entityFinder;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame(DataStore dataStore, AuthService authService, PriceService priceService,
                      RentalService rentalService,
                      SubscriptionService subscriptionService,
                      ReservationService reservationService, EntityFinder entityFinder) {
        this.dataStore = dataStore;
        this.authService = authService;
        this.priceService = priceService;
        this.rentalService = rentalService;
        this.subscriptionService = subscriptionService;
        this.reservationService = reservationService;
        this.entityFinder = entityFinder;

        setTitle("Rent-a-car - Prijava");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 260);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Rent-a-car agencija", JLabel.CENTER);
        title.setFont(title.getFont().deriveFont(20f));
        title.setBorder(BorderFactory.createEmptyBorder(18, 10, 8, 10));
        add(title, BorderLayout.NORTH);
        add(createFormPanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Korisnicko ime:"), gbc);

        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Lozinka:"), gbc);

        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton loginButton = new JButton("Prijava");
        JButton exitButton = new JButton("Izlaz");

        loginButton.addActionListener(e -> login());
        exitButton.addActionListener(e -> {
            dataStore.saveAll();
            dispose();
        });

        panel.add(loginButton);
        panel.add(exitButton);

        return panel;
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        User user = authService.login(username, password, dataStore.getUsers());

        if (user == null) {
            JOptionPane.showMessageDialog(this, "Neispravno korisnicko ime ili lozinka.");
            return;
        }

        MainFrame mainFrame = new MainFrame(
                dataStore,
                user,
                priceService,
                rentalService,
                subscriptionService,
                reservationService,
                entityFinder
        );
        GuiTheme.applyTo(mainFrame);
        mainFrame.setVisible(true);
        dispose();
    }
}

