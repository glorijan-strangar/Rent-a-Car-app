package model;

import java.time.LocalDate;

import enums.ClientCategory;
import enums.Gender;
import enums.UserRole;

public class Client extends User {
	
    private LocalDate drivingLicenceIssueDate;
    private ClientCategory category;
	public Client(String id, String firstName, String lastName, Gender gender, LocalDate dateOfBirth, String phone,
			String address, String username, String password, LocalDate drivingLicenceIssueDate,
			ClientCategory category) {
		super(id, firstName, lastName, gender, dateOfBirth, phone, address, username, password, UserRole.KLIJENT);
		this.drivingLicenceIssueDate = drivingLicenceIssueDate;
		this.category = category;
	}
    
    public LocalDate getDrivingLicenceIssueDate() {
        return drivingLicenceIssueDate;
    }

    public ClientCategory getCategory() {
        return category;
    }

    public void setDrivingLicenceIssueDate(LocalDate drivingLicenceIssueDate) {
        this.drivingLicenceIssueDate = drivingLicenceIssueDate;
    }

    public void setCategory(ClientCategory category) {
        this.category = category;
    }

    public boolean hasDrivingLicenceLongEnough() {
        return drivingLicenceIssueDate.plusYears(2).isBefore(LocalDate.now())
                || drivingLicenceIssueDate.plusYears(2).isEqual(LocalDate.now());
    }
    
}
