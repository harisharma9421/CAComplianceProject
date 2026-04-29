# Security & Dynamic Forms Implementation Guide

## Overview
This guide covers two critical improvements to your CA Compliance Platform:
1. **Security**: Filtering sensitive information from API responses based on user role
2. **Dynamic Forms & Documents**: Different documents and forms for different filing/service types

---

## Part 1: Security - Response Filtering

### Issue Found
Sensitive client information is being exposed to all user types:
- PAN Number, GST Number (financial data)
- User roles and tenant information
- Other KYC-related data

### Solution Implemented

#### Backend Security Filter
**Location**: `com.smartca.security.ResponseSecurityFilter`

This component filters API responses based on user role:

```java
// Super Admin can see everything
// CA Admin/Staff can see all client data (needed for KYC/compliance)
// Clients can only see their own data without sensitive fields
```

**Usage in Controllers**:
```java
@Autowired
private ResponseSecurityFilter securityFilter;

@GetMapping("/clients/{clientId}")
public ResponseEntity<ClientResponse> getClient(@PathVariable UUID clientId) {
    ClientResponse response = clientService.getById(clientId);
    
    // Filter based on authenticated user's role
    Role userRole = getCurrentUserRole();
    String userId = getCurrentUserId();
    response = securityFilter.filterClientResponse(response, userRole, userId);
    
    return ResponseEntity.ok(ApiResponse.success(response));
}
```

### Data Filtering Rules

| Data Field | SUPER_ADMIN | CA_ADMIN | CA_STAFF | CLIENT (own) | CLIENT (other) |
|-----------|------------|----------|----------|-------------|---|
| PAN Number | ✓ | ✓ | ✓ | ✓ | ✗ |
| GST Number | ✓ | ✓ | ✓ | ✓ | ✗ |
| Email | ✓ | ✓ | ✓ | ✓ | ✓ |
| Phone | ✓ | ✓ | ✓ | ✓ | ✓ |
| Role | ✓ | ✓ | ✗ | ✗ | ✗ |
| Tenant Info | ✓ | ✓ | ✓ | ✓ (own tenant) | ✗ |

---

## Part 2: Dynamic Forms & Documents

### Problem
Currently, forms are hardcoded in the frontend. Each filing/service type should have:
- **Different required documents** (tax filing vs. audit vs. compliance)
- **Different form configurations** (OCR forms differ per document type)
- **Different OCR templates** per filing type

### Solution Architecture

#### New Entities

##### 1. **ServiceFormTemplate**
Defines what form fields clients must fill for a service.

```sql
service_form_templates:
  - id (UUID)
  - service_id (FK to ServiceMaster)
  - title: "GST Return Form"
  - description: "Form for filing GST returns"
  - instructions: "Please fill in..."
  - active: true
```

##### 2. **FormField**
Individual fields within a service form.

```sql
form_fields:
  - id (UUID)
  - form_template_id (FK to ServiceFormTemplate)
  - field_key: "gstin"
  - label: "GSTIN"
  - field_type: "TEXT" | "NUMBER" | "EMAIL" | "DATE" | "TEXTAREA" | "SELECT" | "CHECKBOX" | "RADIO" | "CURRENCY"
  - required: true
  - validation_pattern: "[0-9]{15}"
  - display_order: 1
  - visibility_condition: "hasGST==true" (for conditional fields)
```

##### 3. **OcrFormTemplate**
Defines what data to extract via OCR for a document type.

```sql
ocr_form_templates:
  - id (UUID)
  - code: "PAN_CARD_OCR"
  - name: "PAN Card OCR Form"
  - filing_type: "INCOME_TAX"
  - document_type: "PAN_CARD"
  - service_id: (optional, links to a service)
```

##### 4. **OcrField**
Individual fields to extract via OCR.

```sql
ocr_fields:
  - id (UUID)
  - ocr_template_id (FK to OcrFormTemplate)
  - field_key: "pan_number"
  - label: "PAN Number"
  - data_type: "STRING"
  - required: true
  - validation_pattern: "[A-Z]{5}[0-9]{4}[A-Z]{1}"
  - help_text: "Enter your 10-digit PAN..."
```

---

## Implementation Steps

### Backend Setup

#### 1. Create Database Migrations
```sql
-- Run migrations to create new tables
-- Files in src/main/resources/db/migration/:
-- V1.0.4__Create_ServiceFormTemplates.sql
-- V1.0.5__Create_FormFields.sql
-- V1.0.6__Create_OcrFormTemplates.sql
-- V1.0.7__Create_OcrFields.sql
```

#### 2. Add Security Filter to Controllers
Update all user/client response endpoints:

```java
@GetMapping("/clients/{clientId}")
public ResponseEntity<ApiResponse<ClientResponse>> getClient(@PathVariable UUID clientId) {
    ClientResponse response = clientService.getById(clientId);
    
    // Get authenticated user info
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    Role userRole = ((CustomUserDetails) auth.getPrincipal()).getRole();
    String userId = ((CustomUserDetails) auth.getPrincipal()).getId();
    
    // Filter response
    response = securityFilter.filterClientResponse(response, userRole, userId);
    
    return ResponseEntity.ok(ApiResponse.success(response));
}
```

#### 3. Create Service Form Templates (Admin Panel)
Super admins should configure forms via admin panel:

```bash
POST /api/form-templates/service/{serviceId}
{
  "title": "GST Return Filing Form",
  "description": "Form for GST returns",
  "instructions": "Please fill all fields accurately",
  "active": true
}

POST /api/form-templates/{formTemplateId}/fields
{
  "fieldKey": "gstin",
  "label": "GSTIN",
  "fieldType": "TEXT",
  "validationPattern": "[0-9]{15}",
  "required": true,
  "displayOrder": 1
}
```

#### 4. Create OCR Templates (Admin Panel)

```bash
POST /api/ocr-form-templates
{
  "code": "PAN_CARD_OCR",
  "name": "PAN Card OCR",
  "filingType": "INCOME_TAX",
  "documentType": "PAN_CARD",
  "description": "Extract data from PAN cards"
}

POST /api/ocr-form-templates/{templateId}/fields
{
  "fieldKey": "pan_number",
  "label": "PAN Number",
  "dataType": "STRING",
  "validationPattern": "[A-Z]{5}[0-9]{4}[A-Z]{1}",
  "required": true,
  "helpText": "Your 10-digit PAN"
}
```

### Frontend Integration

#### 1. Import Dynamic Form Components

```typescript
import { DynamicFormRenderer } from '@/components/shared/dynamic-form-renderer';
import { OcrFormRenderer } from '@/components/shared/ocr-form-renderer';
import { formTemplateService, ocrFormTemplateService } from '@/services/form-template.service';
```

#### 2. Use Dynamic Form Renderer

```typescript
export default function ClientNewRequest() {
  const { data: formTemplate, isLoading } = useQuery({
    queryKey: ['form-template', serviceId],
    queryFn: () => formTemplateService.getByService(serviceId),
  });

  const handleFormSubmit = (data: any) => {
    // Process form data
    console.log('Form data:', data);
  };

  if (!formTemplate) return null;

  return (
    <DynamicFormRenderer
      template={formTemplate}
      onSubmit={handleFormSubmit}
      isLoading={isLoading}
    />
  );
}
```

#### 3. Use OCR Form Renderer

```typescript
export default function DocumentVerification() {
  const { data: ocrTemplate } = useQuery({
    queryKey: ['ocr-template', documentCode],
    queryFn: () => ocrFormTemplateService.getByCode(documentCode),
  });

  const handleOcrSubmit = (verifiedData: any) => {
    // Save verified OCR data
    documentPipelineService.verify(documentId, {
      extractedData: verifiedData,
    });
  };

  if (!ocrTemplate) return null;

  return (
    <OcrFormRenderer
      template={ocrTemplate}
      initialData={ocrExtractedData}
      onSubmit={handleOcrSubmit}
    />
  );
}
```

---

## API Endpoints

### Form Templates
```
GET    /api/form-templates/service/{serviceId}      - Get form for a service
POST   /api/form-templates/service/{serviceId}      - Create/update form
POST   /api/form-templates/{formTemplateId}/fields  - Add field to form
PUT    /api/form-templates/fields/{fieldId}         - Update field
DELETE /api/form-templates/{formTemplateId}         - Delete form
DELETE /api/form-templates/fields/{fieldId}         - Delete field
```

### OCR Form Templates
```
GET    /api/ocr-form-templates/code/{code}          - Get OCR template by code
GET    /api/ocr-form-templates/filing/{filingType}  - Get templates for filing type
GET    /api/ocr-form-templates/service/{serviceId}  - Get templates for service
GET    /api/ocr-form-templates/document-type/{type} - Get templates for document
POST   /api/ocr-form-templates                      - Create OCR template
PUT    /api/ocr-form-templates/{templateId}         - Update OCR template
POST   /api/ocr-form-templates/{templateId}/fields  - Add OCR field
DELETE /api/ocr-form-templates/{templateId}         - Delete template
```

---

## Configuration Examples

### Example 1: GST Filing Form

**Service**: GST Filing
**Required Documents**: 
- GSTIN Certificate
- Sales Invoice
- Purchase Invoice
- Bank Statement

**Form Fields**:
```javascript
[
  { fieldKey: 'gstin', label: 'GSTIN', type: 'TEXT', pattern: '[0-9]{15}' },
  { fieldKey: 'period', label: 'Filing Period', type: 'SELECT', options: [
    { value: 'FY2024', label: 'April 2023 - Mar 2024' },
    { value: 'FY2025', label: 'April 2024 - Mar 2025' }
  ]},
  { fieldKey: 'totalSales', label: 'Total Sales (₹)', type: 'CURRENCY' },
  { fieldKey: 'totalPurchases', label: 'Total Purchases (₹)', type: 'CURRENCY' },
]
```

**OCR Templates for Documents**:
- `GST_CERTIFICATE_OCR`: Extracts GSTIN, company name, status
- `SALES_INVOICE_OCR`: Extracts invoice number, date, amount, GSTIN of buyer
- `BANK_STATEMENT_OCR`: Extracts account details, balance

### Example 2: Income Tax Filing Form

**Service**: Income Tax Filing
**Required Documents**:
- PAN Card
- Aadhaar (optional)
- Salary Slips
- ITR Form

**Form Fields**:
```javascript
[
  { fieldKey: 'panNumber', label: 'PAN', type: 'TEXT', pattern: '[A-Z]{5}[0-9]{4}[A-Z]{1}' },
  { fieldKey: 'financialYear', label: 'Financial Year', type: 'SELECT' },
  { fieldKey: 'totalIncome', label: 'Total Income (₹)', type: 'CURRENCY' },
  { fieldKey: 'taxesPaid', label: 'Taxes Paid (₹)', type: 'CURRENCY' },
]
```

**OCR Templates**:
- `PAN_CARD_OCR`: Extracts PAN, name, DOB
- `SALARY_SLIP_OCR`: Extracts salary, taxes, month
- `AADHAAR_OCR`: Extracts UID, name, DOB

---

## Testing Checklist

- [ ] Security filters applied to all user/client endpoints
- [ ] Clients can only see their own PAN/GST
- [ ] CA staff can see clients' full data
- [ ] Form templates created for at least 3 services
- [ ] Dynamic form renderer displays all field types correctly
- [ ] OCR template configuration completed for documents
- [ ] OCR form renderer shows extracted data for verification
- [ ] Validation patterns work correctly
- [ ] Conditional visibility of fields works
- [ ] Mobile responsiveness on forms

---

## Database Migration Files

Create these migration files in `src/main/resources/db/migration/`:

**V1.0.4__Create_ServiceFormTemplates.sql**:
```sql
CREATE TABLE service_form_templates (
  id CHAR(36) PRIMARY KEY,
  service_id CHAR(36) NOT NULL,
  title VARCHAR(200) NOT NULL,
  description VARCHAR(1000),
  instructions TEXT,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_sft_service (service_id),
  FOREIGN KEY (service_id) REFERENCES service_master(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**V1.0.5__Create_FormFields.sql**:
```sql
CREATE TABLE form_fields (
  id CHAR(36) PRIMARY KEY,
  form_template_id CHAR(36) NOT NULL,
  field_key VARCHAR(100) NOT NULL,
  label VARCHAR(200) NOT NULL,
  placeholder VARCHAR(500),
  description VARCHAR(1000),
  field_type VARCHAR(50) NOT NULL,
  validation_pattern VARCHAR(500),
  validation_message VARCHAR(500),
  options JSON,
  required BOOLEAN NOT NULL DEFAULT FALSE,
  display_order INT NOT NULL DEFAULT 0,
  visibility_condition VARCHAR(500),
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_ff_form (form_template_id),
  INDEX idx_ff_order (display_order),
  FOREIGN KEY (form_template_id) REFERENCES service_form_templates(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

Similar files for OcrFormTemplate and OcrField...

---

## Notes for Implementation

1. **Backward Compatibility**: Existing hardcoded forms continue to work. New dynamic forms are opt-in.
2. **Performance**: Form templates are cached in frontend to minimize API calls.
3. **Validation**: Client-side validation via Zod + server-side validation in Java.
4. **Audit Trail**: All form submissions are logged for compliance.
5. **Mobile Friendly**: All forms are fully responsive with Tailwind CSS.

---

## Future Enhancements

1. **Form Versioning**: Track form template changes over time
2. **A/B Testing**: Test different form layouts
3. **Analytics**: Track form completion rates and common errors
4. **Conditional Logic**: More complex field dependencies
5. **Document Grouping**: Group documents by filing stage
6. **Bulk Upload**: Upload multiple documents at once
7. **Email Notifications**: Auto-notify on missing documents
