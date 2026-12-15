
package com.pms.patientservice.controller;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pms.patientservice.dto.request.PatientRequestDTO;
import com.pms.patientservice.dto.request.PatientUpdateRequestDTO;
import com.pms.patientservice.dto.response.PageResponseDTO;
import com.pms.patientservice.dto.response.PatientResponseDTO;
import com.pms.patientservice.service.PatientService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientResponseDTO> getPatientById(
            @PathVariable UUID id) {

        PatientResponseDTO response = patientService.getPatientById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<PatientResponseDTO>> getPatients(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "20") int size,

            @RequestParam(defaultValue = "createdAt,desc") String sort,

            @RequestParam(defaultValue = "ACTIVE") String status,

            @RequestParam(required = false) String search,

            @RequestParam(required = false) LocalDate fromDate,

            @RequestParam(required = false) LocalDate toDate) {

        PageResponseDTO<PatientResponseDTO> response = patientService.getPatients(
                page,
                size,
                sort,
                status,
                search,
                fromDate,
                toDate);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PatientResponseDTO> updatePatient(
            @PathVariable UUID id,
            @RequestBody PatientUpdateRequestDTO request) {

        PatientResponseDTO response = patientService.updatePatient(id, request, false);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<PatientResponseDTO> partiallyUpdatePatient(
            @PathVariable UUID id,
            @RequestBody PatientUpdateRequestDTO request) {

        PatientResponseDTO response = patientService.updatePatient(id, request, true);

        return ResponseEntity.ok(response);
    }


@PostMapping
public ResponseEntity<PatientResponseDTO> registerPatient(
        @Valid @RequestBody PatientRequestDTO request) {

    PatientResponseDTO response =
            patientService.registerPatient(request);

    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}

@DeleteMapping("/{id}")
public ResponseEntity<Void> deactivatePatient(
        @PathVariable UUID id,
        @RequestParam(required = false) String reason) {

    patientService.deactivatePatient(id, reason);

    return ResponseEntity.noContent().build();
}


}
