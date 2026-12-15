
package com.pms.patientservice.service;

import java.time.LocalDate;
import java.util.UUID;

import com.pms.patientservice.dto.request.PatientRequestDTO;
import com.pms.patientservice.dto.request.PatientUpdateRequestDTO;
import com.pms.patientservice.dto.response.PageResponseDTO;
import com.pms.patientservice.dto.response.PatientResponseDTO;

public interface PatientService {

    PatientResponseDTO getPatientById(UUID id);

    PageResponseDTO<PatientResponseDTO> getPatients(
            int page,
            int size,
            String sort,
            String status,
            String search,
            LocalDate fromDate,
            LocalDate toDate);

    PatientResponseDTO updatePatient(
            UUID id,
            PatientUpdateRequestDTO request,
            boolean partial);

    boolean emailAlreadyExists(String email);

    void validateUniqueEmail(String email);

    PatientResponseDTO registerPatient(PatientRequestDTO request);

    void deactivatePatient(UUID id, String reason);
}
