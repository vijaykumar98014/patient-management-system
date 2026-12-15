
package com.pms.patientservice.exception;

public class DuplicatePatientEmailException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DuplicatePatientEmailException(String message) {
        super(message);
    }
}
