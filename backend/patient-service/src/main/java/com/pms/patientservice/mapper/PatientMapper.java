
package com.pms.patientservice.mapper;

import org.springframework.stereotype.Component;

import com.pms.patientservice.dto.response.PatientResponseDTO;
import com.pms.patientservice.entity.Patient;

@Component
public class PatientMapper {

    public PatientResponseDTO toResponseDTO(Patient patient) {

        if (patient == null) {
            return null;
        }

        PatientResponseDTO response = new PatientResponseDTO();

        response.setId(patient.getId());
        response.setPatientReference(patient.getPatientReference());
        response.setName(patient.getName());
        response.setEmail(patient.getEmail());
        response.setAddress(patient.getAddress());
        response.setDateOfBirth(patient.getDateOfBirth());
        response.setPhoneNumber(patient.getPhoneNumber());
        response.setGender(patient.getGender());
        response.setStatus(patient.getStatus());
        response.setRegisteredDate(patient.getRegisteredDate());
        response.setVersion(patient.getVersion());

        return response;
    }
}
