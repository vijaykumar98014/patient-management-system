
package com.pms.patientservice.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.pms.patientservice.entity.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID>,
        JpaSpecificationExecutor<Patient> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id);

    boolean existsByPatientReference(String patientReference);

}
