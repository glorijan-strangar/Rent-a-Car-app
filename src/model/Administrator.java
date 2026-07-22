package model;

import java.time.LocalDate;

import enums.EducationLevel;
import enums.Gender;
import enums.UserRole;

public class Administrator extends Employee{
    public Administrator(String id, String firstName, String lastName, Gender gender,
            LocalDate dateOfBirth, String phone, String address,
            String username, String password,
            EducationLevel educationLevel, int yearsOfExperience,
            double salaryBase) {
		super(id, firstName, lastName, gender, dateOfBirth, phone, address,
		 username, password, UserRole.ADMINISTRATOR,
		 educationLevel, yearsOfExperience, salaryBase);
    }
}
