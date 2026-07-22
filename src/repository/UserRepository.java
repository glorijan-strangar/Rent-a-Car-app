package repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import enums.ClientCategory;
import enums.EducationLevel;
import enums.Gender;
import enums.UserRole;
import model.Administrator;
import model.Agent;
import model.Client;
import model.Employee;
import model.User;

public class UserRepository {
    private String filePath;
    private static final String SEPARATOR = ";";

    public UserRepository(String filePath) {
        this.filePath = filePath;
    }

    public void saveUsers(List<User> users) {
        try {
            java.io.File file = new java.io.File(filePath);
            java.io.File parentFolder = file.getParentFile();

            if (parentFolder != null && !parentFolder.exists()) {
                parentFolder.mkdirs();
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (User user : users) {
                    writer.write(user.getRole() + SEPARATOR +
                            user.getId() + SEPARATOR +
                            user.getFirstName() + SEPARATOR +
                            user.getLastName() + SEPARATOR +
                            user.getGender() + SEPARATOR +
                            user.getDateOfBirth() + SEPARATOR +
                            user.getPhone() + SEPARATOR +
                            user.getAddress() + SEPARATOR +
                            user.getUsername() + SEPARATOR +
                            user.getPassword() + SEPARATOR);

                    if (user instanceof Client) {
                        Client client = (Client) user;

                        writer.write(client.getDrivingLicenceIssueDate() + SEPARATOR +
                                client.getCategory() + SEPARATOR +
                                "");
                    } else if (user instanceof Employee) {
                        Employee employee = (Employee) user;

                        writer.write(employee.getEducationLevel() + SEPARATOR +
                                employee.getYearsOfExperience() + SEPARATOR +
                                employee.getSalaryBase());
                    }

                    writer.newLine();
                }
            }

        } catch (IOException e) {
        }
    }
    
    
    public List<User> loadUsers() {
        List<User> users = new ArrayList<>();

        File file = new File(filePath);

        if (!file.exists()) {
            return users;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(SEPARATOR, -1);

                UserRole role = UserRole.valueOf(parts[0]);
                String id = parts[1];
                String firstName = parts[2];
                String lastName = parts[3];
                Gender gender = Gender.valueOf(parts[4]);
                LocalDate dateOfBirth = LocalDate.parse(parts[5]);
                String phone = parts[6];
                String address = parts[7];
                String username = parts[8];
                String password = parts[9];

                if (role == UserRole.KLIJENT) {
                    LocalDate drivingLicenceIssueDate = LocalDate.parse(parts[10]);
                    ClientCategory category = ClientCategory.valueOf(parts[11]);

                    Client client = new Client(
                            id,
                            firstName,
                            lastName,
                            gender,
                            dateOfBirth,
                            phone,
                            address,
                            username,
                            password,
                            drivingLicenceIssueDate,
                            category
                    );

                    users.add(client);
                } else if (role == UserRole.AGENT) {
                    EducationLevel educationLevel = EducationLevel.valueOf(parts[10]);
                    int yearsOfExperience = Integer.parseInt(parts[11]);
                    double salaryBase = Double.parseDouble(parts[12]);

                    Agent agent = new Agent(
                            id,
                            firstName,
                            lastName,
                            gender,
                            dateOfBirth,
                            phone,
                            address,
                            username,
                            password,
                            educationLevel,
                            yearsOfExperience,
                            salaryBase
                    );

                    users.add(agent);
                } else if (role == UserRole.ADMINISTRATOR) {
                    EducationLevel educationLevel = EducationLevel.valueOf(parts[10]);
                    int yearsOfExperience = Integer.parseInt(parts[11]);
                    double salaryBase = Double.parseDouble(parts[12]);

                    Administrator administrator = new Administrator(
                            id,
                            firstName,
                            lastName,
                            gender,
                            dateOfBirth,
                            phone,
                            address,
                            username,
                            password,
                            educationLevel,
                            yearsOfExperience,
                            salaryBase
                    );

                    users.add(administrator);
                }
            }
        } catch (Exception e) {
        }

        return users;
    }
    
}
