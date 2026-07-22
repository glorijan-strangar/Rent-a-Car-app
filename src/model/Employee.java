package model;

import java.time.LocalDate;

import enums.EducationLevel;
import enums.Gender;
import enums.UserRole;

public class Employee extends User{
    protected EducationLevel educationLevel;
    protected int yearsOfExperience;
    protected double salaryBase;

    public Employee(String id, String firstName, String lastName, Gender gender,
                    LocalDate dateOfBirth, String phone, String address,
                    String username, String password, UserRole role,
                    EducationLevel educationLevel, int yearsOfExperience,
                    double salaryBase) {
        super(id, firstName, lastName, gender, dateOfBirth, phone, address,
              username, password, role);
        this.educationLevel = educationLevel;
        this.yearsOfExperience = yearsOfExperience;
        this.salaryBase = salaryBase;
    }

    public double calculateSalary() {
        return salaryBase * (educationLevel.getCoefficient() + 0.004 * yearsOfExperience);
    }

    public EducationLevel getEducationLevel() {
        return educationLevel;
    }

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    public double getSalaryBase() {
        return salaryBase;
    }

    public void setEducationLevel(EducationLevel educationLevel) {
        this.educationLevel = educationLevel;
    }

    public void setYearsOfExperience(int yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public void setSalaryBase(double salaryBase) {
        this.salaryBase = salaryBase;
    }

    
    
    
}
