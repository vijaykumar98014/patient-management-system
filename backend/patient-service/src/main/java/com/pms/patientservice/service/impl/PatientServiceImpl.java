
package com.pms.patientservice.service.impl;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.pms.patientservice.dto.request.PatientRequestDTO;
import com.pms.patientservice.dto.request.PatientUpdateRequestDTO;
import com.pms.patientservice.dto.response.PageResponseDTO;
import com.pms.patientservice.dto.response.PatientResponseDTO;
import com.pms.patientservice.entity.Patient;
import com.pms.patientservice.exception.DuplicatePatientEmailException;
import com.pms.patientservice.exception.PatientNotFoundException;
import com.pms.patientservice.mapper.PatientMapper;
import com.pms.patientservice.repository.PatientRepository;
import com.pms.patientservice.service.PatientService;
import com.pms.patientservice.specification.PatientSpecification;

@Service
public class PatientServiceImpl implements PatientService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "createdAt",
            "registeredDate",
            "name",
            "email",
            "patientReference",
            "status");

    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;

    public PatientServiceImpl(
            PatientRepository patientRepository,
            PatientMapper patientMapper) {

        this.patientRepository = patientRepository;
        this.patientMapper = patientMapper;
    }

    @Override
    public PatientResponseDTO getPatientById(UUID id) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(
                        "Patient not found with ID: " + id));

        return patientMapper.toResponseDTO(patient);
    }

    @Override
    public PageResponseDTO<PatientResponseDTO> getPatients(
            int page,
            int size,
            String sort,
            String status,
            String search,
            LocalDate fromDate,
            LocalDate toDate) {

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be non-negative and size must be between 1 and 100");
        }

        if (search != null && search.trim().length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search term cannot exceed 100 characters");
        }

        if (fromDate != null && toDate != null
                && fromDate.isAfter(toDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "fromDate cannot be after toDate");
        }

        String[] sortParts = sort.split(",");

        if (sortParts.length != 2) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sort format must be field,direction");
        }

        String sortField = sortParts[0].trim();
        String sortDirection = sortParts[1].trim();

        if (!ALLOWED_SORT_FIELDS.contains(sortField)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sorting by this field is not allowed");
        }

        Sort.Direction direction;

        try {
            direction = Sort.Direction.fromString(sortDirection);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sort direction must be asc or desc");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortField));

        Specification<Patient> specification = PatientSpecification.filterPatients(
                search,
                status,
                fromDate,
                toDate);

        Page<Patient> patientPage = patientRepository.findAll(specification, pageable);

        Page<PatientResponseDTO> responsePage = patientPage.map(patientMapper::toResponseDTO);

        return new PageResponseDTO<>(
                responsePage.getContent(),
                responsePage.getNumber(),
                responsePage.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages());
    }

    @Override
    public boolean emailAlreadyExists(String email) {

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        return patientRepository.existsByEmailIgnoreCase(normalizedEmail);
    }

    @Override
    public void validateUniqueEmail(String email) {

        if (emailAlreadyExists(email)) {
            throw new DuplicatePatientEmailException(
                    "Patient email is already registered: " + email);
        }
    }

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[1-9]\\d{9,14}$");

    @Transactional
    @Override
    public PatientResponseDTO updatePatient(
            UUID id,
            PatientUpdateRequestDTO request,
            boolean partial) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Update request cannot be empty");
        }

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(
                        "Patient not found with id: " + id));

        if (!"ACTIVE".equalsIgnoreCase(patient.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Inactive patients cannot be updated");
        }

        if (request.getVersion() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Patient version is required for update");
        }

        if (!request.getVersion().equals(patient.getVersion())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "CONCURRENT_MODIFICATION_CONFLICT: Reload latest patient data");
        }

        // PUT requires all mandatory mutable fields.
        if (!partial) {
            if (isBlank(request.getName())
                    || isBlank(request.getEmail())
                    || isBlank(request.getAddress())
                    || request.getDateOfBirth() == null) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "PUT requires name, email, address and dateOfBirth");
            }
        }

        // PATCH ignores omitted and null fields.
        if (request.getName() != null) {
            String name = request.getName().trim();

            if (name.length() < 2 || name.length() > 120) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Name must contain 2 to 120 characters");
            }

            patient.setName(name);
        }

        if (request.getEmail() != null) {
            String email = request.getEmail().trim().toLowerCase(
                    java.util.Locale.ROOT);

            if (email.length() > 150
                    || !EMAIL_PATTERN.matcher(email).matches()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Please provide a valid email address");
            }

            if (!email.equalsIgnoreCase(patient.getEmail())
                    && patientRepository.existsByEmailIgnoreCaseAndIdNot(
                            email, id)) {
                throw new DuplicatePatientEmailException(
                        "Email already exists: " + email);
            }

            patient.setEmail(email);
        }

        if (request.getAddress() != null) {
            String address = request.getAddress().trim();

            if (address.isBlank() || address.length() > 500) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Address must contain 1 to 500 characters");
            }

            patient.setAddress(address);
        }

        if (request.getDateOfBirth() != null) {
            LocalDate dob = request.getDateOfBirth();

            if (!dob.isBefore(LocalDate.now())
                    || dob.isBefore(LocalDate.now().minusYears(150))) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Date of birth must be in the past and within 150 years");
            }

            patient.setDateOfBirth(dob);
        }

        if (request.getPhoneNumber() != null) {
            String phone = request.getPhoneNumber().trim();

            if (!phone.isEmpty()
                    && !PHONE_PATTERN.matcher(phone).matches()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Phone number must contain 10 to 15 digits");
            }

            patient.setPhoneNumber(phone.isEmpty() ? null : phone);
        }

        if (request.getGender() != null) {
            String gender = request.getGender().trim();

            if (gender.length() > 20) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Gender cannot exceed 20 characters");
            }

            patient.setGender(gender.isEmpty() ? null : gender);
        }

        try {
            Patient updatedPatient = patientRepository.saveAndFlush(patient);
            return patientMapper.toResponseDTO(updatedPatient);

        } catch (ObjectOptimisticLockingFailureException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "CONCURRENT_MODIFICATION_CONFLICT: Reload latest patient data",
                    ex);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static final String REFERENCE_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final SecureRandom RANDOM = new SecureRandom();

    private String generatePatientReference() {

        String date = LocalDate.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd"));

        for (int attempt = 0; attempt < 10; attempt++) {

            StringBuilder suffix = new StringBuilder();

            for (int i = 0; i < 4; i++) {
                int index = RANDOM.nextInt(REFERENCE_CHARACTERS.length());
                suffix.append(REFERENCE_CHARACTERS.charAt(index));
            }

            String reference = "PAT-" + date + "-" + suffix;

            if (!patientRepository.existsByPatientReference(reference)) {
                return reference;
            }
        }

        throw new IllegalStateException(
                "Unable to generate a unique patient reference");
    }

    @Transactional
    @Override
    public PatientResponseDTO registerPatient(PatientRequestDTO request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Patient request cannot be empty");
        }

        String normalizedEmail = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Duplicate email must be checked before saving.
        if (patientRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicatePatientEmailException(
                    "Patient email already exists: " + normalizedEmail);
        }

        Patient patient = new Patient();

        patient.setPatientReference(generatePatientReference());

        patient.setName(request.getName().trim());
        patient.setEmail(normalizedEmail);
        patient.setAddress(request.getAddress().trim());
        patient.setDateOfBirth(request.getDateOfBirth());

        patient.setPhoneNumber(
                request.getPhoneNumber() == null
                        || request.getPhoneNumber().isBlank()
                                ? null
                                : request.getPhoneNumber().trim());

        patient.setGender(
                request.getGender() == null
                        || request.getGender().isBlank()
                                ? null
                                : request.getGender().trim());

        patient.setStatus("ACTIVE");
        patient.setRegisteredDate(LocalDate.now());

        Patient savedPatient = patientRepository.saveAndFlush(patient);

        return patientMapper.toResponseDTO(savedPatient);
    }

    @Transactional
    @Override
    public void deactivatePatient(UUID id, String reason) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(
                        "Patient not found with id: " + id));

        if (!"ACTIVE".equalsIgnoreCase(patient.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Patient is already deactivated");
        }

        patient.setStatus("INACTIVE");
        patient.setDeactivatedAt(java.time.LocalDateTime.now());

        if (reason != null && !reason.isBlank()) {

            if (reason.trim().length() > 500) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Deactivation reason cannot exceed 500 characters");
            }

            patient.setDeactivationReason(reason.trim());
        }

        patientRepository.saveAndFlush(patient);
    }

}
