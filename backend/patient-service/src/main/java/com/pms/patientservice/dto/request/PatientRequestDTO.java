
package com.pms.patientservice.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class PatientRequestDTO {

    @NotBlank(message = "Patient name is required")
    @Size(min = 2, max = 120,
          message = "Name must be between 2 and 120 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Size(max = 150, message = "Email cannot exceed 150 characters")
    private String email;

    @NotBlank(message = "Address is required")
    @Size(max = 500, message = "Address cannot exceed 500 characters")
    private String address;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @Pattern(
        regexp = "^(\\+?[1-9]\\d{9,14})?$",
        message = "Phone number must contain 10 to 15 digits"
    )
    private String phoneNumber;

    @Size(max = 20, message = "Gender cannot exceed 20 characters")
    private String gender;




    @AssertTrue(message = "Patient age cannot be more than 150 years")
public boolean isDateOfBirthWithin150Years() {

    if (dateOfBirth == null) {
        return true;
    }

    LocalDate maximumAllowedDate = LocalDate.now().minusYears(150);

    return dateOfBirth.isAfter(maximumAllowedDate)
            || dateOfBirth.isEqual(maximumAllowedDate);
}
    // Getters and Setters

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }
}
