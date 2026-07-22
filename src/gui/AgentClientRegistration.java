package gui;

import java.awt.GridLayout;
import java.time.LocalDate;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import app.DataStore;
import enums.ClientCategory;
import enums.Gender;
import model.Client;
import model.User;

public class AgentClientRegistration {
    private AgentClientRegistration() {
    }

    public static void showDialog(JPanel parent, DataStore dataStore) {
        JTextField firstName = new JTextField();
        JTextField lastName = new JTextField();
        JComboBox<Gender> gender = new JComboBox<>(Gender.values());
        JTextField birthDate = new JTextField("1990-01-01");
        JTextField phone = new JTextField();
        JTextField address = new JTextField();
        JTextField username = new JTextField();
        JTextField password = new JTextField();
        JTextField licenceDate = new JTextField(LocalDate.now().minusYears(3).toString());
        JComboBox<ClientCategory> category = new JComboBox<>(ClientCategory.values());

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Ime"));
        panel.add(firstName);
        panel.add(new JLabel("Prezime"));
        panel.add(lastName);
        panel.add(new JLabel("Pol"));
        panel.add(gender);
        panel.add(new JLabel("Datum rodjenja"));
        panel.add(birthDate);
        panel.add(new JLabel("Telefon"));
        panel.add(phone);
        panel.add(new JLabel("Adresa"));
        panel.add(address);
        panel.add(new JLabel("E-mail / username"));
        panel.add(username);
        panel.add(new JLabel("Lozinka"));
        panel.add(password);
        panel.add(new JLabel("Datum dozvole"));
        panel.add(licenceDate);
        panel.add(new JLabel("Kategorija"));
        panel.add(category);

        int result = JOptionPane.showConfirmDialog(parent, panel, "Registracija klijenta", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        LocalDate birth = parseDate(birthDate.getText());
        LocalDate licence = parseDate(licenceDate.getText());
        if (birth == null || licence == null || userExists(username.getText(), dataStore)) {
            JOptionPane.showMessageDialog(parent, "Proverite datume i username.");
            return;
        }

        Client client = new Client(
                "c" + (countClients(dataStore) + 1),
                firstName.getText(),
                lastName.getText(),
                (Gender) gender.getSelectedItem(),
                birth,
                phone.getText(),
                address.getText(),
                username.getText().trim(),
                password.getText(),
                licence,
                (ClientCategory) category.getSelectedItem()
        );
        dataStore.getUsers().add(client);
        dataStore.saveAll();
        JOptionPane.showMessageDialog(parent, "Klijent je registrovan. Pretplata: " + getSubscriptionId(client, dataStore));
    }

    private static String getSubscriptionId(Client client, DataStore dataStore) {
        for (model.Subscription subscription : dataStore.getSubscriptions()) {
            if (subscription.getClient().equals(client)) {
                return subscription.getId();
            }
        }

        return "nije dodeljena";
    }

    private static boolean userExists(String username, DataStore dataStore) {
        for (User user : dataStore.getUsers()) {
            if (user.getUsername().equals(username.trim())) {
                return true;
            }
        }
        return false;
    }

    private static int countClients(DataStore dataStore) {
        int count = 0;
        for (User user : dataStore.getUsers()) {
            if (user instanceof Client) {
                count++;
            }
        }
        return count;
    }

    private static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
