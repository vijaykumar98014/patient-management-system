
-- =====================================================
-- PMS AUTH SERVICE
-- Flyway Migration V1
-- =====================================================

-- 1. USERS TABLE
CREATE TABLE users (
    id BINARY(16) NOT NULL,

    full_name VARCHAR(100) NOT NULL,

    email VARCHAR(255) NOT NULL,

    password_hash VARCHAR(60) NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    email_verified BOOLEAN NOT NULL DEFAULT FALSE,

    failed_login_attempts INT NOT NULL DEFAULT 0,

    locked_until DATETIME(6) NULL,

    last_login_at DATETIME(6) NULL,

    password_changed_at DATETIME(6) NULL,

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    updated_at DATETIME(6) NULL,

    version BIGINT NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT uk_users_email UNIQUE (email),

    CONSTRAINT chk_users_status
        CHECK (status IN ('ACTIVE', 'DISABLED', 'DEACTIVATED', 'LOCKED')),

    CONSTRAINT chk_failed_login_attempts
        CHECK (failed_login_attempts >= 0),

    INDEX idx_users_status (status),

    INDEX idx_users_created_at (created_at)
);


-- 2. ROLES TABLE
CREATE TABLE roles (
    id BIGINT NOT NULL AUTO_INCREMENT,

    name VARCHAR(50) NOT NULL,

    description VARCHAR(255),

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uk_roles_name UNIQUE (name)
);


-- 3. USER ROLES MAPPING TABLE
CREATE TABLE user_roles (
    user_id BINARY(16) NOT NULL,

    role_id BIGINT NOT NULL,

    assigned_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (user_id, role_id),

    CONSTRAINT fk_user_roles_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_user_roles_role
        FOREIGN KEY (role_id)
        REFERENCES roles(id)
        ON DELETE RESTRICT,

    INDEX idx_user_roles_role (role_id)
);


-- 4. REFRESH TOKENS TABLE
CREATE TABLE refresh_tokens (
    id BINARY(16) NOT NULL,

    user_id BINARY(16) NOT NULL,

    token_hash CHAR(64) NOT NULL,

    token_family_id BINARY(16) NOT NULL,

    expires_at DATETIME(6) NOT NULL,

    revoked_at DATETIME(6) NULL,

    replaced_by_token_id BINARY(16) NULL,

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    created_ip VARCHAR(45) NULL,

    PRIMARY KEY (id),

    CONSTRAINT uk_refresh_token_hash UNIQUE (token_hash),

    CONSTRAINT fk_refresh_tokens_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_refresh_token_replacement
        FOREIGN KEY (replaced_by_token_id)
        REFERENCES refresh_tokens(id)
        ON DELETE RESTRICT,

    INDEX idx_refresh_tokens_user (user_id),

    INDEX idx_refresh_tokens_family (token_family_id),

    INDEX idx_refresh_tokens_expiry (expires_at),

    INDEX idx_refresh_tokens_revoked (revoked_at)
);


-- 5. AUDIT LOGS TABLE
CREATE TABLE audit_logs (
    id BINARY(16) NOT NULL,

    actor_id BINARY(16) NULL,

    action VARCHAR(100) NOT NULL,

    entity_type VARCHAR(100) NOT NULL,

    entity_id VARCHAR(100) NULL,

    outcome VARCHAR(30) NOT NULL,

    correlation_id BINARY(16) NULL,

    ip_address VARCHAR(45) NULL,

    user_agent VARCHAR(500) NULL,

    details JSON NULL,

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT fk_audit_logs_actor
        FOREIGN KEY (actor_id)
        REFERENCES users(id)
        ON DELETE RESTRICT,

    INDEX idx_audit_actor (actor_id),

    INDEX idx_audit_action (action),

    INDEX idx_audit_entity (entity_type, entity_id),

    INDEX idx_audit_created_at (created_at),

    INDEX idx_audit_correlation (correlation_id)
);


-- =====================================================
-- INITIAL ROLE DATA
-- =====================================================

INSERT INTO roles (name, description) VALUES
('ROLE_ADMIN', 'System Administrator'),
('ROLE_STAFF', 'Hospital Staff'),
('ROLE_DOCTOR', 'Medical Doctor'),
('ROLE_PATIENT', 'Registered Patient');
