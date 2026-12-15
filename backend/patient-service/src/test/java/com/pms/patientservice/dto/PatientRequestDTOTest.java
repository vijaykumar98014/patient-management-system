package com.pms.patientservice.dto;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.pms.patientservice.dto.request.PatientRequestDTO;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class PatientRequestDTOTest {

    private Validator validator;
    private ValidatorFactory factory;

    @BeforeEach
    void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private PatientRequestDTO createValidPatient() {

        PatientRequestDTO patient = new PatientRequestDTO();

        patient.setName("Vijay Kumar");
        patient.setEmail("vijay@gmail.com");
        patient.setAddress("Hyderabad, India");
        patient.setDateOfBirth(LocalDate.of(2003, 7, 9));
        patient.setPhoneNumber("9876543210");
        patient.setGender("Male");

        return patient;
    }

    @Test
    void validPatientDataShouldPassValidation() {

        PatientRequestDTO patient = createValidPatient();

        Set<ConstraintViolation<PatientRequestDTO>> violations =
                validator.validate(patient);

        assertTrue(violations.isEmpty());
    }

    @Test
    void futureDateOfBirthShouldFailValidation() {

        PatientRequestDTO patient = createValidPatient();
        patient.setDateOfBirth(LocalDate.now().plusDays(1));

        Set<ConstraintViolation<PatientRequestDTO>> violations =
                validator.validate(patient);

        assertFalse(violations.isEmpty());
    }

    @Test
    void ageGreaterThan150YearsShouldFailValidation() {

        PatientRequestDTO patient = createValidPatient();
        patient.setDateOfBirth(LocalDate.now().minusYears(151));

        Set<ConstraintViolation<PatientRequestDTO>> violations =
                validator.validate(patient);

        assertFalse(violations.isEmpty());
    }

    @Test
    void ageExactly150YearsShouldPassAgeValidation() {

        PatientRequestDTO patient = createValidPatient();
        patient.setDateOfBirth(LocalDate.now().minusYears(150));

        Set<ConstraintViolation<PatientRequestDTO>> violations =
                validator.validate(patient);

        boolean ageViolationExists = violations.stream()
                .anyMatch(v -> v.getPropertyPath()
                        .toString()
                        .equals("dateOfBirthWithin150Years"));

        assertFalse(ageViolationExists);
    }

    @Test
    void invalidEmailShouldFailValidation() {

        PatientRequestDTO patient = createValidPatient();
        patient.setEmail("invalid-email");

        Set<ConstraintViolation<PatientRequestDTO>> violations =
                validator.validate(patient);

        assertFalse(violations.isEmpty());
    }

    @Test
    void blankNameShouldFailValidation() {

        PatientRequestDTO patient = createValidPatient();
        patient.setName(" ");

        Set<ConstraintViolation<PatientRequestDTO>> violations =
                validator.validate(patient);

        assertFalse(violations.isEmpty());
    }
}
