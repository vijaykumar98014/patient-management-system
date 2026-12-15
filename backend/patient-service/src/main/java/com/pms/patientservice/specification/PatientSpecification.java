
package com.pms.patientservice.specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.pms.patientservice.entity.Patient;

import jakarta.persistence.criteria.Predicate;

public class PatientSpecification {

    private PatientSpecification() {
    }

    public static Specification<Patient> filterPatients(
            String search,
            String status,
            LocalDate fromDate,
            LocalDate toDate) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (status != null && !status.isBlank()) {
                predicates.add(
                    criteriaBuilder.equal(root.get("status"), status)
                );
            }

            if (search != null && !search.isBlank()) {

                String escapedSearch = search.trim()
                        .toLowerCase()
                        .replace("!", "!!")
                        .replace("%", "!%")
                        .replace("_", "!_");

                String pattern = "%" + escapedSearch + "%";

                Predicate nameMatch = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("name")),
                    pattern,
                    '!'
                );

                Predicate emailMatch = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("email")),
                    pattern,
                    '!'
                );

                Predicate referenceMatch = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("patientReference")),
                    pattern,
                    '!'
                );

                predicates.add(
                    criteriaBuilder.or(
                        nameMatch,
                        emailMatch,
                        referenceMatch
                    )
                );
            }

            if (fromDate != null) {
                predicates.add(
                    criteriaBuilder.greaterThanOrEqualTo(
                        root.get("registeredDate"),
                        fromDate
                    )
                );
            }

            if (toDate != null) {
                predicates.add(
                    criteriaBuilder.lessThanOrEqualTo(
                        root.get("registeredDate"),
                        toDate
                    )
                );
            }

            return criteriaBuilder.and(
                predicates.toArray(new Predicate[0])
            );
        };
    }
}
