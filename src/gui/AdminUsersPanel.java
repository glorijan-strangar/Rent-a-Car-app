package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import app.DataStore;
import enums.ClientCategory;
import enums.EducationLevel;
import enums.Gender;
import model.Administrator;
import model.Agent;
import model.Client;
import model.Employee;
import model.Reservation;
import model.Subscription;
import model.User;

public class AdminUsersPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private DataStore dataStore;
    private DefaultTableModel usersModel;
    private JTable usersTable;

    public AdminUsersPanel(DataStore dataStore) {
        this.dataStore = dataStore;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(14, 14, 14, 14));
        add(createButtons(), BorderLayout.NORTH);
        add(new JScrollPane(createTable()), BorderLayout.CENTER);
        refresh();
    }

    private JPanel createButtons() {
        JPanel buttons = AdminUi.actionBar("Korisnici", "Dodavanje zaposlenih i klijenata");
        JButton addClient = new JButton("Dodaj klijenta");
        JButton addAgent = new JButton("Dodaj agenta");
        JButton addAdmin = new JButton("Dodaj admina");
        JButton edit = new JButton("Izmeni");
        JButton delete = new JButton("Obrisi korisnika");
        JButton refresh = new JButton("Osvezi");
        addClient.addActionListener(e -> addClient());
        addAgent.addActionListener(e -> addAgent());
        addAdmin.addActionListener(e -> addAdministrator());
        edit.addActionListener(e -> editSelectedUser());
        delete.addActionListener(e -> deleteSelectedUser());
        refresh.addActionListener(e -> refresh());
        buttons.add(addClient);
        buttons.add(addAgent);
        buttons.add(addAdmin);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(refresh);
        return buttons;
    }

    private JTable createTable() {
        usersModel = new DefaultTableModel(new Object[]{"ID", "Ime", "Uloga", "Username", "Detalji"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        usersTable = new JTable(usersModel);
        usersTable.setAutoCreateRowSorter(true);
        return usersTable;
    }

    private void refresh() {
        usersModel.setRowCount(0);
        for (User user : dataStore.getUsers()) {
            String details = "";
            if (user instanceof Client) {
                Client client = (Client) user;
                details = "Dozvola: " + client.getDrivingLicenceIssueDate() + ", " + client.getCategory();
            } else if (user instanceof Employee) {
                Employee employee = (Employee) user;
                details = employee.getEducationLevel() + ", plata " + employee.calculateSalary();
            }
            usersModel.addRow(new Object[]{user.getId(), user.getFullName(), user.getRole(), user.getUsername(), details});
        }
    }

    private void addClient() {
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
        JPanel panel = formPanel(new String[]{"Ime", "Prezime", "Datum rodjenja", "Telefon", "Adresa",
                "Username", "Lozinka", "Datum dozvole"},
                new JTextField[]{firstName, lastName, birthDate, phone, address, username, password, licenceDate});
        panel.add(new JLabel("Pol"));
        panel.add(gender);
        panel.add(new JLabel("Kategorija"));
        panel.add(category);
        if (confirm(panel, "Dodavanje klijenta")) {
            LocalDate birth = parseDate(birthDate.getText());
            LocalDate licence = parseDate(licenceDate.getText());
            if (birth == null || licence == null || userExists(username.getText())) {
                show("Proverite datume i username.");
                return;
            }
            Client client = new Client("c" + (countClients() + 1), firstName.getText(), lastName.getText(),
                    (Gender) gender.getSelectedItem(), birth, phone.getText(), address.getText(),
                    username.getText(), password.getText(),
                    licence, (ClientCategory) category.getSelectedItem());
            dataStore.getUsers().add(client);
            dataStore.saveAll();
            show("Klijent je registrovan. Pretplata: " + getSubscriptionId(client));
            refresh();
        }
    }

    private void addAgent() {
        addEmployee(false);
    }

    private void addAdministrator() {
        addEmployee(true);
    }

    private void addEmployee(boolean admin) {
        JTextField firstName = new JTextField();
        JTextField lastName = new JTextField();
        JComboBox<Gender> gender = new JComboBox<>(Gender.values());
        JTextField birthDate = new JTextField("1990-01-01");
        JTextField phone = new JTextField();
        JTextField address = new JTextField();
        JTextField username = new JTextField();
        JTextField password = new JTextField();
        JTextField years = new JTextField("1");
        JTextField salary = new JTextField(admin ? "80000" : "60000");
        JComboBox<EducationLevel> education = new JComboBox<>(EducationLevel.values());
        JPanel panel = formPanel(new String[]{"Ime", "Prezime", "Datum rodjenja", "Telefon", "Adresa",
                "Username", "Lozinka", "Godine iskustva", "Osnovica"},
                new JTextField[]{firstName, lastName, birthDate, phone, address, username, password, years, salary});
        panel.add(new JLabel("Pol"));
        panel.add(gender);
        panel.add(new JLabel("Sprema"));
        panel.add(education);
        if (confirm(panel, admin ? "Dodavanje administratora" : "Dodavanje agenta")) {
            LocalDate birth = parseDate(birthDate.getText());
            Integer experience = parseInt(years.getText());
            Double baseSalary = parseDouble(salary.getText());
            if (birth == null || experience == null || baseSalary == null || userExists(username.getText())) {
                show("Proverite podatke, datum i username.");
                return;
            }
            User user = admin
                    ? new Administrator("admin" + (countAdministrators() + 1), firstName.getText(), lastName.getText(),
                            (Gender) gender.getSelectedItem(), birth, phone.getText(), address.getText(),
                            username.getText(), password.getText(),
                            (EducationLevel) education.getSelectedItem(), experience, baseSalary)
                    : new Agent("a" + (countAgents() + 1), firstName.getText(), lastName.getText(),
                            (Gender) gender.getSelectedItem(), birth, phone.getText(), address.getText(),
                            username.getText(), password.getText(),
                            (EducationLevel) education.getSelectedItem(), experience, baseSalary);
            dataStore.getUsers().add(user);
            refresh();
        }
    }

    private void editSelectedUser() {
        User user = getSelectedUser();
        if (user == null) {
            return;
        }
        JTextField firstName = new JTextField(user.getFirstName());
        JTextField lastName = new JTextField(user.getLastName());
        JComboBox<Gender> gender = new JComboBox<>(Gender.values());
        gender.setSelectedItem(user.getGender());
        JTextField birthDate = new JTextField(user.getDateOfBirth().toString());
        JTextField phone = new JTextField(user.getPhone());
        JTextField address = new JTextField(user.getAddress());
        JTextField username = new JTextField(user.getUsername());
        JTextField password = new JTextField(user.getPassword());
        JPanel panel = formPanel(new String[]{"Ime", "Prezime", "Datum rodjenja", "Telefon", "Adresa",
                "Username", "Lozinka"},
                new JTextField[]{firstName, lastName, birthDate, phone, address, username, password});
        panel.add(new JLabel("Pol"));
        panel.add(gender);
        JComboBox<ClientCategory> clientCategory = null;
        JTextField licenceDate = null;
        JComboBox<EducationLevel> education = null;
        JTextField years = null;
        JTextField salary = null;
        if (user instanceof Client) {
            Client client = (Client) user;
            licenceDate = new JTextField(client.getDrivingLicenceIssueDate().toString());
            clientCategory = new JComboBox<>(ClientCategory.values());
            clientCategory.setSelectedItem(client.getCategory());
            panel.add(new JLabel("Datum dozvole"));
            panel.add(licenceDate);
            panel.add(new JLabel("Kategorija"));
            panel.add(clientCategory);
        } else if (user instanceof Employee) {
            Employee employee = (Employee) user;
            education = new JComboBox<>(EducationLevel.values());
            education.setSelectedItem(employee.getEducationLevel());
            years = new JTextField(String.valueOf(employee.getYearsOfExperience()));
            salary = new JTextField(String.valueOf(employee.getSalaryBase()));
            panel.add(new JLabel("Sprema"));
            panel.add(education);
            panel.add(new JLabel("Godine iskustva"));
            panel.add(years);
            panel.add(new JLabel("Osnovica"));
            panel.add(salary);
        }
        if (confirm(panel, "Izmena korisnika")) {
            if (!user.getUsername().equals(username.getText()) && userExists(username.getText())) {
                show("Username vec postoji.");
                return;
            }
            LocalDate parsedBirth = parseDate(birthDate.getText());
            if (parsedBirth == null) {
                show("Datum rodjenja nije ispravan.");
                return;
            }
            user.setFirstName(firstName.getText());
            user.setLastName(lastName.getText());
            user.setGender((Gender) gender.getSelectedItem());
            user.setDateOfBirth(parsedBirth);
            user.setPhone(phone.getText());
            user.setAddress(address.getText());
            user.setUsername(username.getText());
            user.setPassword(password.getText());
            if (user instanceof Client) {
                LocalDate parsedLicence = parseDate(licenceDate.getText());
                if (parsedLicence == null) {
                    show("Datum dozvole nije ispravan.");
                    return;
                }
                ((Client) user).setDrivingLicenceIssueDate(parsedLicence);
                ((Client) user).setCategory((ClientCategory) clientCategory.getSelectedItem());
            } else if (user instanceof Employee) {
                Integer parsedYears = parseInt(years.getText());
                Double parsedSalary = parseDouble(salary.getText());
                if (parsedYears == null || parsedSalary == null) {
                    show("Proverite staz i osnovicu.");
                    return;
                }
                Employee employee = (Employee) user;
                employee.setEducationLevel((EducationLevel) education.getSelectedItem());
                employee.setYearsOfExperience(parsedYears);
                employee.setSalaryBase(parsedSalary);
            }
            refresh();
        }
    }

    private void deleteSelectedUser() {
        User user = getSelectedUser();
        if (user == null) {
            return;
        }
        if (userHasReferences(user)) {
            show("Korisnik ne moze da se obrise jer ima povezane podatke.");
            return;
        }
        dataStore.getUsers().remove(user);
        refresh();
    }

    private User getSelectedUser() {
        int row = usersTable.getSelectedRow();
        if (row < 0) {
            show("Izaberite korisnika.");
            return null;
        }
        String id = usersModel.getValueAt(usersTable.convertRowIndexToModel(row), 0).toString();
        for (User user : dataStore.getUsers()) {
            if (user.getId().equals(id)) {
                return user;
            }
        }
        return null;
    }

    private boolean userHasReferences(User user) {
        if (user instanceof Client) {
            Client client = (Client) user;
            for (Reservation reservation : dataStore.getReservations()) {
                if (reservation.getClient().equals(client)) {
                    return true;
                }
            }
            for (Subscription subscription : dataStore.getSubscriptions()) {
                if (subscription.getClient().equals(client)) {
                    return true;
                }
            }
        }
        return false;
    }

    private String getSubscriptionId(Client client) {
        for (Subscription subscription : dataStore.getSubscriptions()) {
            if (subscription.getClient().equals(client)) {
                return subscription.getId();
            }
        }

        return "nije dodeljena";
    }

    private boolean userExists(String username) {
        for (User user : dataStore.getUsers()) {
            if (user.getUsername().equals(username)) {
                return true;
            }
        }
        return false;
    }

    private int countClients() {
        int count = 0;
        for (User user : dataStore.getUsers()) {
            if (user instanceof Client) {
                count++;
            }
        }
        return count;
    }

    private int countAgents() {
        int count = 0;
        for (User user : dataStore.getUsers()) {
            if (user instanceof Agent) {
                count++;
            }
        }
        return count;
    }

    private int countAdministrators() {
        int count = 0;
        for (User user : dataStore.getUsers()) {
            if (user instanceof Administrator) {
                count++;
            }
        }
        return count;
    }

    private JPanel formPanel(String[] labels, JTextField[] fields) {
        JPanel panel = new JPanel(new GridLayout(0, 2));
        for (int i = 0; i < labels.length; i++) {
            panel.add(new JLabel(labels[i]));
            panel.add(fields[i]);
        }
        return panel;
    }

    private boolean confirm(JPanel panel, String title) {
        return JOptionPane.showConfirmDialog(this, panel, title, JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION;
    }

    private void show(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private Integer parseInt(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private Double parseDouble(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (Exception e) {
            return null;
        }
    }
}

