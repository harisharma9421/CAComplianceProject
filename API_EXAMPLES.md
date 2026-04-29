# API Examples - Form Templates & OCR

This document contains real-world API request/response examples for testing the dynamic forms implementation.

## Prerequisites
- Backend running on `http://localhost:8080`
- Authenticated with valid JWT token
- Database migrations applied
- Sample data created

---

## Form Template Endpoints

### 1. Create Form Template for a Service

**Request**:
```bash
curl -X POST http://localhost:8080/api/form-templates/service/550e8400-e29b-41d4-a716-446655440000 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "GST Return Filing Form",
    "description": "Comprehensive form for GST return filing",
    "instructions": "1. Fill in your GSTIN\n2. Enter financial details\n3. Review and submit",
    "active": true
  }'
```

**Response** (201 Created):
```json
{
  "success": true,
  "message": "Form template created/updated",
  "data": {
    "id": "660e8400-e29b-41d4-a716-446655440001",
    "serviceId": "550e8400-e29b-41d4-a716-446655440000",
    "title": "GST Return Filing Form",
    "description": "Comprehensive form for GST return filing",
    "instructions": "1. Fill in your GSTIN\n2. Enter financial details\n3. Review and submit",
    "fields": [],
    "active": true
  },
  "timestamp": "2024-04-28T10:30:45Z"
}
```

---

### 2. Add Form Fields

**Request** (Add GSTIN field):
```bash
curl -X POST http://localhost:8080/api/form-templates/660e8400-e29b-41d4-a716-446655440001/fields \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "fieldKey": "gstin",
    "label": "GSTIN",
    "placeholder": "Enter your 15-digit GSTIN",
    "description": "Goods and Services Tax Identification Number",
    "fieldType": "TEXT",
    "validationPattern": "[0-9]{15}",
    "validationMessage": "GSTIN must be exactly 15 digits",
    "required": true,
    "displayOrder": 1,
    "active": true
  }'
```

**Response** (201 Created):
```json
{
  "success": true,
  "message": "Field added",
  "data": {
    "id": "770e8400-e29b-41d4-a716-446655440002",
    "fieldKey": "gstin",
    "label": "GSTIN",
    "placeholder": "Enter your 15-digit GSTIN",
    "description": "Goods and Services Tax Identification Number",
    "fieldType": "TEXT",
    "validationPattern": "[0-9]{15}",
    "validationMessage": "GSTIN must be exactly 15 digits",
    "options": null,
    "required": true,
    "displayOrder": 1,
    "visibilityCondition": null,
    "active": true
  },
  "timestamp": "2024-04-28T10:31:15Z"
}
```

**Request** (Add filing period SELECT field):
```bash
curl -X POST http://localhost:8080/api/form-templates/660e8400-e29b-41d4-a716-446655440001/fields \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "fieldKey": "filing_period",
    "label": "Filing Period",
    "description": "Select the quarter for which you are filing",
    "fieldType": "SELECT",
    "options": "[{\"value\":\"Q1\",\"label\":\"April-June\"},{\"value\":\"Q2\",\"label\":\"July-September\"},{\"value\":\"Q3\",\"label\":\"October-December\"},{\"value\":\"Q4\",\"label\":\"January-March\"}]",
    "required": true,
    "displayOrder": 2,
    "active": true
  }'
```

**Response** (201 Created):
```json
{
  "success": true,
  "message": "Field added",
  "data": {
    "id": "880e8400-e29b-41d4-a716-446655440003",
    "fieldKey": "filing_period",
    "label": "Filing Period",
    "description": "Select the quarter for which you are filing",
    "fieldType": "SELECT",
    "options": "[{\"value\":\"Q1\",\"label\":\"April-June\"},{\"value\":\"Q2\",\"label\":\"July-September\"},{\"value\":\"Q3\",\"label\":\"October-December\"},{\"value\":\"Q4\",\"label\":\"January-March\"}]",
    "required": true,
    "displayOrder": 2,
    "active": true
  }
}
```

**Request** (Add currency field for sales):
```bash
curl -X POST http://localhost:8080/api/form-templates/660e8400-e29b-41d4-a716-446655440001/fields \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "fieldKey": "total_sales",
    "label": "Total Sales (₹)",
    "placeholder": "0.00",
    "fieldType": "CURRENCY",
    "required": false,
    "displayOrder": 3,
    "active": true
  }'
```

---

### 3. Get Form Template (Client-facing)

**Request**:
```bash
curl -X GET http://localhost:8080/api/form-templates/service/550e8400-e29b-41d4-a716-446655440000 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Form template retrieved",
  "data": {
    "id": "660e8400-e29b-41d4-a716-446655440001",
    "serviceId": "550e8400-e29b-41d4-a716-446655440000",
    "title": "GST Return Filing Form",
    "description": "Comprehensive form for GST return filing",
    "instructions": "1. Fill in your GSTIN\n2. Enter financial details\n3. Review and submit",
    "fields": [
      {
        "id": "770e8400-e29b-41d4-a716-446655440002",
        "fieldKey": "gstin",
        "label": "GSTIN",
        "placeholder": "Enter your 15-digit GSTIN",
        "fieldType": "TEXT",
        "validationPattern": "[0-9]{15}",
        "required": true,
        "displayOrder": 1,
        "active": true
      },
      {
        "id": "880e8400-e29b-41d4-a716-446655440003",
        "fieldKey": "filing_period",
        "label": "Filing Period",
        "fieldType": "SELECT",
        "options": "[{\"value\":\"Q1\",\"label\":\"April-June\"},{\"value\":\"Q2\",\"label\":\"July-September\"}]",
        "required": true,
        "displayOrder": 2,
        "active": true
      }
    ],
    "active": true
  }
}
```

---

### 4. Update Form Field

**Request**:
```bash
curl -X PUT http://localhost:8080/api/form-templates/fields/770e8400-e29b-41d4-a716-446655440002 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "label": "GSTIN (15-digit number)",
    "placeholder": "Format: 27ABCDE1234F1Z5",
    "validationMessage": "Invalid GSTIN format",
    "required": true,
    "displayOrder": 1,
    "active": true
  }'
```

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Field updated",
  "data": {
    "id": "770e8400-e29b-41d4-a716-446655440002",
    "fieldKey": "gstin",
    "label": "GSTIN (15-digit number)",
    "placeholder": "Format: 27ABCDE1234F1Z5",
    "validationMessage": "Invalid GSTIN format",
    "required": true,
    "displayOrder": 1,
    "active": true
  }
}
```

---

### 5. Delete Form Field

**Request**:
```bash
curl -X DELETE http://localhost:8080/api/form-templates/fields/770e8400-e29b-41d4-a716-446655440002 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Field deleted",
  "data": null
}
```

---

## OCR Form Template Endpoints

### 1. Create OCR Template

**Request**:
```bash
curl -X POST http://localhost:8080/api/ocr-form-templates \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "code": "PAN_CARD_OCR",
    "name": "PAN Card OCR Form",
    "description": "Extract and verify information from PAN cards",
    "documentType": "PAN_CARD",
    "filingType": "INCOME_TAX",
    "active": true
  }'
```

**Response** (201 Created):
```json
{
  "success": true,
  "message": "OCR template created",
  "data": {
    "id": "990e8400-e29b-41d4-a716-446655440004",
    "code": "PAN_CARD_OCR",
    "name": "PAN Card OCR Form",
    "description": "Extract and verify information from PAN cards",
    "documentType": "PAN_CARD",
    "filingType": "INCOME_TAX",
    "fields": [],
    "active": true
  },
  "timestamp": "2024-04-28T10:45:30Z"
}
```

---

### 2. Add OCR Fields

**Request**:
```bash
curl -X POST http://localhost:8080/api/ocr-form-templates/990e8400-e29b-41d4-a716-446655440004/fields \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "fieldKey": "pan_number",
    "label": "PAN Number",
    "description": "10-digit Permanent Account Number",
    "dataType": "STRING",
    "validationPattern": "[A-Z]{5}[0-9]{4}[A-Z]{1}",
    "validationMessage": "PAN must be in format: ABCDE1234F",
    "required": true,
    "displayOrder": 1,
    "helpText": "Your PAN is a 10-digit alphanumeric identifier",
    "active": true
  }'
```

**Response** (201 Created):
```json
{
  "success": true,
  "message": "OCR field added",
  "data": {
    "id": "aa0e8400-e29b-41d4-a716-446655440005",
    "fieldKey": "pan_number",
    "label": "PAN Number",
    "dataType": "STRING",
    "validationPattern": "[A-Z]{5}[0-9]{4}[A-Z]{1}",
    "required": true,
    "displayOrder": 1,
    "helpText": "Your PAN is a 10-digit alphanumeric identifier",
    "active": true
  }
}
```

**Request** (Add name field):
```bash
curl -X POST http://localhost:8080/api/ocr-form-templates/990e8400-e29b-41d4-a716-446655440004/fields \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "fieldKey": "holder_name",
    "label": "Name of PAN Holder",
    "description": "Name as per PAN card",
    "dataType": "STRING",
    "required": true,
    "displayOrder": 2,
    "helpText": "Name must match your PAN card exactly",
    "active": true
  }'
```

---

### 3. Get OCR Template by Code (Client-facing)

**Request**:
```bash
curl -X GET http://localhost:8080/api/ocr-form-templates/code/PAN_CARD_OCR \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Response** (200 OK):
```json
{
  "success": true,
  "message": "OCR template retrieved",
  "data": {
    "id": "990e8400-e29b-41d4-a716-446655440004",
    "code": "PAN_CARD_OCR",
    "name": "PAN Card OCR Form",
    "description": "Extract and verify information from PAN cards",
    "documentType": "PAN_CARD",
    "filingType": "INCOME_TAX",
    "fields": [
      {
        "id": "aa0e8400-e29b-41d4-a716-446655440005",
        "fieldKey": "pan_number",
        "label": "PAN Number",
        "dataType": "STRING",
        "validationPattern": "[A-Z]{5}[0-9]{4}[A-Z]{1}",
        "required": true,
        "displayOrder": 1,
        "helpText": "Your PAN is a 10-digit alphanumeric identifier"
      },
      {
        "id": "bb0e8400-e29b-41d4-a716-446655440006",
        "fieldKey": "holder_name",
        "label": "Name of PAN Holder",
        "dataType": "STRING",
        "required": true,
        "displayOrder": 2,
        "helpText": "Name must match your PAN card exactly"
      }
    ],
    "active": true
  }
}
```

---

### 4. Get OCR Templates by Filing Type

**Request**:
```bash
curl -X GET http://localhost:8080/api/ocr-form-templates/filing/INCOME_TAX \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Response** (200 OK):
```json
{
  "success": true,
  "message": "OCR templates retrieved",
  "data": [
    {
      "id": "990e8400-e29b-41d4-a716-446655440004",
      "code": "PAN_CARD_OCR",
      "name": "PAN Card OCR Form",
      "filingType": "INCOME_TAX",
      "documentType": "PAN_CARD",
      "fields": [...]
    },
    {
      "id": "cc0e8400-e29b-41d4-a716-446655440007",
      "code": "AADHAAR_OCR",
      "name": "Aadhaar OCR Form",
      "filingType": "INCOME_TAX",
      "documentType": "AADHAAR",
      "fields": [...]
    }
  ],
  "timestamp": "2024-04-28T11:00:00Z"
}
```

---

### 5. Update OCR Field

**Request**:
```bash
curl -X PUT http://localhost:8080/api/ocr-form-templates/fields/aa0e8400-e29b-41d4-a716-446655440005 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "label": "PAN Number (10 digits)",
    "validationMessage": "PAN must be exactly 10 alphanumeric characters",
    "displayOrder": 1,
    "active": true
  }'
```

---

## Frontend Usage Examples

### Using DynamicFormRenderer

```typescript
import { DynamicFormRenderer } from '@/components/shared/dynamic-form-renderer';
import { formTemplateService } from '@/services/form-template.service';
import { useQuery } from '@tanstack/react-query';

export function ServiceFormPage() {
  const serviceId = 'some-service-id';
  
  const { data: formTemplate, isLoading } = useQuery({
    queryKey: ['form-template', serviceId],
    queryFn: () => formTemplateService.getByService(serviceId),
  });

  const handleFormSubmit = async (data) => {
    console.log('Form submitted:', data);
    // Send to backend
  };

  if (isLoading) return <div>Loading form...</div>;
  if (!formTemplate) return <div>No form available</div>;

  return (
    <DynamicFormRenderer
      template={formTemplate}
      onSubmit={handleFormSubmit}
      isLoading={false}
    />
  );
}
```

**Expected Form Render**:
- GSTIN field (text input with validation)
- Filing Period dropdown
- Total Sales currency field
- Submit button

### Using OcrFormRenderer

```typescript
import { OcrFormRenderer } from '@/components/shared/ocr-form-renderer';
import { ocrFormTemplateService } from '@/services/form-template.service';
import { useQuery } from '@tanstack/react-query';

export function DocumentVerificationPage() {
  const documentCode = 'PAN_CARD_OCR';
  const extractedData = {
    pan_number: 'ABCDE1234F',
    holder_name: 'John Doe'
  };

  const { data: ocrTemplate } = useQuery({
    queryKey: ['ocr-template', documentCode],
    queryFn: () => ocrFormTemplateService.getByCode(documentCode),
  });

  const handleVerification = async (verifiedData) => {
    console.log('Verified data:', verifiedData);
    // Send to backend
  };

  if (!ocrTemplate) return <div>Loading...</div>;

  return (
    <OcrFormRenderer
      template={ocrTemplate}
      initialData={extractedData}
      onSubmit={handleVerification}
    />
  );
}
```

---

## Error Responses

### 400 Bad Request
```json
{
  "success": false,
  "message": "Validation failed",
  "errors": {
    "title": "Title is required",
    "validationPattern": "Invalid regex pattern"
  }
}
```

### 404 Not Found
```json
{
  "success": false,
  "message": "Form Template not found",
  "data": null
}
```

### 409 Conflict
```json
{
  "success": false,
  "message": "Form template already exists for this service",
  "data": null
}
```

---

## Testing Checklist

- [ ] Create form template
- [ ] Add TEXT field
- [ ] Add SELECT field with options
- [ ] Add CURRENCY field
- [ ] Get form template (verify fields ordered by displayOrder)
- [ ] Update field
- [ ] Delete field
- [ ] Create OCR template
- [ ] Add OCR fields
- [ ] Get OCR by code
- [ ] Get OCR by filing type
- [ ] Test validation patterns
- [ ] Test conditional visibility
- [ ] Frontend: Render form with all field types
- [ ] Frontend: Submit form data
- [ ] Frontend: Verify OCR form with pre-filled data

---

## Load Testing

### Create multiple forms
```bash
for i in {1..5}; do
  curl -X POST http://localhost:8080/api/form-templates/service/SERVICE_ID_$i \
    -H "Authorization: Bearer TOKEN" \
    -H "Content-Type: application/json" \
    -d "{\"title\": \"Form $i\", \"active\": true}"
done
```

### Create multiple OCR templates
```bash
for i in {1..10}; do
  curl -X POST http://localhost:8080/api/ocr-form-templates \
    -H "Authorization: Bearer TOKEN" \
    -H "Content-Type: application/json" \
    -d "{\"code\": \"OCR_$i\", \"name\": \"OCR Template $i\", \"documentType\": \"TYPE_$i\"}"
done
```
