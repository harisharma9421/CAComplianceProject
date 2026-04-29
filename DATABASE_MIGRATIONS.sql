-- Database Migrations for Dynamic Forms & Security
-- Copy these files to: backend/src/main/resources/db/migration/
-- Files will be executed automatically by Flyway on startup

-- ==============================================================================
-- File: V1.0.4__Create_ServiceFormTemplates.sql
-- ==============================================================================

CREATE TABLE IF NOT EXISTS service_form_templates (
    id CHAR(36) COLLATE utf8mb4_unicode_ci NOT NULL,
    service_id CHAR(36) COLLATE utf8mb4_unicode_ci NOT NULL,
    title VARCHAR(200) COLLATE utf8mb4_unicode_ci NOT NULL,
    description VARCHAR(1000) COLLATE utf8mb4_unicode_ci,
    instructions LONGTEXT COLLATE utf8mb4_unicode_ci,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(255) COLLATE utf8mb4_unicode_ci,
    updated_by VARCHAR(255) COLLATE utf8mb4_unicode_ci,
    PRIMARY KEY (id),
    UNIQUE KEY uk_sft_service (service_id),
    KEY idx_sft_active (active),
    CONSTRAINT fk_sft_service FOREIGN KEY (service_id) REFERENCES service_master(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==============================================================================
-- File: V1.0.5__Create_FormFields.sql
-- ==============================================================================

CREATE TABLE IF NOT EXISTS form_fields (
    id CHAR(36) COLLATE utf8mb4_unicode_ci NOT NULL,
    form_template_id CHAR(36) COLLATE utf8mb4_unicode_ci NOT NULL,
    field_key VARCHAR(100) COLLATE utf8mb4_unicode_ci NOT NULL,
    label VARCHAR(200) COLLATE utf8mb4_unicode_ci NOT NULL,
    placeholder VARCHAR(500) COLLATE utf8mb4_unicode_ci,
    description VARCHAR(1000) COLLATE utf8mb4_unicode_ci,
    field_type VARCHAR(50) COLLATE utf8mb4_unicode_ci NOT NULL,
    validation_pattern VARCHAR(500) COLLATE utf8mb4_unicode_ci,
    validation_message VARCHAR(500) COLLATE utf8mb4_unicode_ci,
    options JSON,
    required BOOLEAN NOT NULL DEFAULT FALSE,
    display_order INT NOT NULL DEFAULT 0,
    visibility_condition VARCHAR(500) COLLATE utf8mb4_unicode_ci,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(255) COLLATE utf8mb4_unicode_ci,
    updated_by VARCHAR(255) COLLATE utf8mb4_unicode_ci,
    PRIMARY KEY (id),
    KEY idx_ff_form (form_template_id),
    KEY idx_ff_order (display_order),
    KEY idx_ff_active (active),
    CONSTRAINT fk_ff_form_template FOREIGN KEY (form_template_id) REFERENCES service_form_templates(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==============================================================================
-- File: V1.0.6__Create_OcrFormTemplates.sql
-- ==============================================================================

CREATE TABLE IF NOT EXISTS ocr_form_templates (
    id CHAR(36) COLLATE utf8mb4_unicode_ci NOT NULL,
    code VARCHAR(100) COLLATE utf8mb4_unicode_ci NOT NULL,
    name VARCHAR(200) COLLATE utf8mb4_unicode_ci NOT NULL,
    description VARCHAR(1000) COLLATE utf8mb4_unicode_ci,
    service_id CHAR(36) COLLATE utf8mb4_unicode_ci,
    filing_type VARCHAR(100) COLLATE utf8mb4_unicode_ci,
    document_type VARCHAR(100) COLLATE utf8mb4_unicode_ci,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(255) COLLATE utf8mb4_unicode_ci,
    updated_by VARCHAR(255) COLLATE utf8mb4_unicode_ci,
    PRIMARY KEY (id),
    UNIQUE KEY uk_oft_code (code),
    KEY idx_oft_service (service_id),
    KEY idx_oft_filing (filing_type),
    KEY idx_oft_document (document_type),
    KEY idx_oft_active (active),
    CONSTRAINT fk_oft_service FOREIGN KEY (service_id) REFERENCES service_master(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==============================================================================
-- File: V1.0.7__Create_OcrFields.sql
-- ==============================================================================

CREATE TABLE IF NOT EXISTS ocr_fields (
    id CHAR(36) COLLATE utf8mb4_unicode_ci NOT NULL,
    ocr_template_id CHAR(36) COLLATE utf8mb4_unicode_ci NOT NULL,
    field_key VARCHAR(100) COLLATE utf8mb4_unicode_ci NOT NULL,
    label VARCHAR(200) COLLATE utf8mb4_unicode_ci NOT NULL,
    description VARCHAR(1000) COLLATE utf8mb4_unicode_ci,
    data_type VARCHAR(50) COLLATE utf8mb4_unicode_ci NOT NULL,
    validation_pattern VARCHAR(500) COLLATE utf8mb4_unicode_ci,
    validation_message VARCHAR(500) COLLATE utf8mb4_unicode_ci,
    required BOOLEAN NOT NULL DEFAULT TRUE,
    display_order INT NOT NULL DEFAULT 0,
    help_text VARCHAR(500) COLLATE utf8mb4_unicode_ci,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(255) COLLATE utf8mb4_unicode_ci,
    updated_by VARCHAR(255) COLLATE utf8mb4_unicode_ci,
    PRIMARY KEY (id),
    KEY idx_ocr_template (ocr_template_id),
    KEY idx_ocr_order (display_order),
    KEY idx_ocr_active (active),
    CONSTRAINT fk_ocr_field_template FOREIGN KEY (ocr_template_id) REFERENCES ocr_form_templates(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==============================================================================
-- Sample Data (Optional - for testing)
-- ==============================================================================

-- Insert sample service form template for GST Filing
INSERT INTO service_form_templates (id, service_id, title, description, instructions, active)
SELECT 
    UUID(),
    id,
    'GST Filing Form',
    'Collect information for GST return filing',
    'Please fill in all required fields. Ensure accuracy of financial information.',
    TRUE
FROM service_master
WHERE code = 'GST_FILING'
LIMIT 1;

-- Insert sample OCR template for PAN Card
INSERT INTO ocr_form_templates (id, code, name, description, document_type, filing_type, active)
VALUES (
    UUID(),
    'PAN_CARD_OCR',
    'PAN Card OCR',
    'Extract and verify PAN card information',
    'PAN_CARD',
    'INCOME_TAX',
    TRUE
);

-- ==============================================================================
-- Verification Queries (Run after migration)
-- ==============================================================================

-- Verify tables created:
-- SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'YOUR_DB_NAME' AND TABLE_NAME IN ('service_form_templates', 'form_fields', 'ocr_form_templates', 'ocr_fields');

-- Check table structure:
-- DESCRIBE service_form_templates;
-- DESCRIBE form_fields;
-- DESCRIBE ocr_form_templates;
-- DESCRIBE ocr_fields;

-- ==============================================================================
-- Cleanup Queries (If needed - for rolling back)
-- ==============================================================================

-- DROP TABLE IF EXISTS ocr_fields;
-- DROP TABLE IF EXISTS ocr_form_templates;
-- DROP TABLE IF EXISTS form_fields;
-- DROP TABLE IF EXISTS service_form_templates;
