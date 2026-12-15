
CREATE TABLE patients (

    id BINARY(16) NOT NULL,

    patient_reference VARCHAR(30) NOT NULL,

    name VARCHAR(120) NOT NULL,

    email VARCHAR(150) NOT NULL,

    address VARCHAR(500) NOT NULL,

    date_of_birth DATE NOT NULL,

    phone_number VARCHAR(15),

    gender VARCHAR(20),

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    registered_date DATE NOT NULL,

    billing_account_id BINARY(16),

    created_at DATETIME(6) NOT NULL,

    updated_at DATETIME(6),

    version BIGINT NOT NULL DEFAULT 0,

    deactivated_at DATETIME(6),

    deactivated_by BINARY(16),

    deactivation_reason VARCHAR(500),

    CONSTRAINT pk_patients PRIMARY KEY (id),

    CONSTRAINT uk_patients_reference
        UNIQUE (patient_reference),

    CONSTRAINT uk_patients_email
        UNIQUE (email),

    CONSTRAINT chk_patients_status
        CHECK (status IN ('ACTIVE', 'INACTIVE')),

    INDEX idx_patients_name (name),

    INDEX idx_patients_status (status),

    INDEX idx_patients_registered_date (registered_date)

);
