
package com.pms.patientservice.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class GlobalExceptionHandlerTest {

    @Test
    void duplicateEmailShouldReturnConflictResponse() {

        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        DuplicatePatientEmailException exception =
                new DuplicatePatientEmailException(
                    "Patient email is already registered"
                );

        ResponseEntity<ErrorResponse> response =
                handler.handleDuplicatePatientEmail(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(409, response.getBody().getStatus());

        assertEquals(
            "CONFLICT",
            response.getBody().getError()
        );

        assertEquals(
            "Patient email is already registered",
            response.getBody().getMessage()
        );

        assertNotNull(response.getBody().getTimestamp());
    }
}
