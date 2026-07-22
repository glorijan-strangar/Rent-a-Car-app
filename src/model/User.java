package model;

import java.time.LocalDate;

import enums.Gender;
import enums.UserRole;

public abstract class User {
    protected String id;
    protected String firstName;
    protected String lastName;
    protected Gender gender;
    protected LocalDate dateOfBirth;
    protected String phone;
    protected String address;
    protected String username;
    protected String password;
    protected UserRole role;
    
    
	public User(String id, String firstName, String lastName, Gender gender, LocalDate dateOfBirth, String phone,
			String address, String username, String password, UserRole role) {
		super();
		this.id = id;
		this.firstName = firstName;
		this.lastName = lastName;
		this.gender = gender;
		this.dateOfBirth = dateOfBirth;
		this.phone = phone;
		this.address = address;
		this.username = username;
		this.password = password;
		this.role = role;
	}
    

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public UserRole getRole() {
        return role;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

	public String getId() {
		return id;
	}
	
	public String getFirstName() {
	    return firstName;
	}

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

	public String getLastName() {
	    return lastName;
	}

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }


	public Gender getGender() {
		return gender;
	}


	public void setGender(Gender gender) {
		this.gender = gender;
	}


	public LocalDate getDateOfBirth() {
		return dateOfBirth;
	}


	public void setDateOfBirth(LocalDate dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}


	public String getPhone() {
		return phone;
	}


	public void setPhone(String phone) {
		this.phone = phone;
	}


	public String getAddress() {
		return address;
	}


	public void setAddress(String address) {
		this.address = address;
	}

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }
	
	
	
}
