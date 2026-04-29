# Quick Start Checklist

## What's Done ✅
All backend entities, services, controllers, DTOs, and repositories have been created.
All frontend components and services have been created.
Complete documentation provided.

## What You Need to Do

### 1. Backend - Database Migrations [HIGH PRIORITY]
Create 4 migration files in `backend/src/main/resources/db/migration/`:

- [ ] `V1.0.4__Create_ServiceFormTemplates.sql`
- [ ] `V1.0.5__Create_FormFields.sql`
- [ ] `V1.0.6__Create_OcrFormTemplates.sql`
- [ ] `V1.0.7__Create_OcrFields.sql`

**Use the migration templates in IMPLEMENTATION_GUIDE.md**

Run migrations:
```bash
cd backend
./mvnw flyway:migrate
```

### 2. Backend - Apply Security Filter [HIGH PRIORITY]

In **every** controller method that returns `UserResponse` or `ClientResponse`:

```java
@Autowired
private ResponseSecurityFilter securityFilter;

@GetMapping("/clients/{id}")
public ResponseEntity<ApiResponse<ClientResponse>> getClient(@PathVariable UUID id) {
    ClientResponse response = clientService.getById(id);
    
    // Add these 3 lines:
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    Role userRole = ((CustomUserDetails) auth.getPrincipal()).getRole();
    String userId = ((CustomUserDetails) auth.getPrincipal()).getId();
    response = securityFilter.filterClientResponse(response, userRole, userId);
    
    return ResponseEntity.ok(ApiResponse.success(response));
}
```

**Controllers to update**:
- ClientController (all user response methods)
- UserController (if exists)
- StaffController (if exists)

### 3. Backend - Test the Code

```bash
cd backend
./mvnw clean test
./mvnw spring-boot:run
```

Verify endpoints work:
- [ ] `GET /api/form-templates/service/{serviceId}` returns 404 (no template yet)
- [ ] `GET /api/ocr-form-templates/code/test` returns 404 (no template yet)

### 4. Frontend - Import Components

In your form/document pages:

```typescript
import { DynamicFormRenderer } from '@/components/shared/dynamic-form-renderer';
import { OcrFormRenderer } from '@/components/shared/ocr-form-renderer';
import { formTemplateService, ocrFormTemplateService } from '@/services/form-template.service';
```

### 5. Frontend - Update Document Upload Flow

In `ClientDocuments.tsx` or similar:

```typescript
// Get form template for the selected service
const { data: formTemplate } = useQuery({
  queryKey: ['form-template', serviceId],
  queryFn: () => formTemplateService.getByService(serviceId),
});

// Use dynamic form instead of hardcoded form
if (formTemplate) {
  return (
    <DynamicFormRenderer
      template={formTemplate}
      onSubmit={handleFormSubmit}
      isLoading={isSubmitting}
    />
  );
}
```

### 6. Frontend - Update Document Verification Flow

In your OCR/verification component:

```typescript
// Get OCR template for document type
const { data: ocrTemplate } = useQuery({
  queryKey: ['ocr-template', documentType],
  queryFn: () => ocrFormTemplateService.getByDocumentType(documentType),
});

// Use OCR form for verification
if (ocrTemplate && extractedData) {
  return (
    <OcrFormRenderer
      template={ocrTemplate}
      initialData={extractedData}
      onSubmit={handleVerification}
      isLoading={isVerifying}
    />
  );
}
```

### 7. Admin Panel - Create Form Templates

Add admin endpoints to create/configure forms:

```bash
# Example: Create GST Filing form
curl -X POST http://localhost:8080/api/form-templates/service/{serviceId} \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "GST Return Form",
    "description": "Form for GST returns",
    "instructions": "Please fill in all fields",
    "active": true
  }'

# Get the returned formTemplateId, then add fields:
curl -X POST http://localhost:8080/api/form-templates/{formTemplateId}/fields \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "fieldKey": "gstin",
    "label": "GSTIN",
    "fieldType": "TEXT",
    "validationPattern": "[0-9]{15}",
    "required": true,
    "displayOrder": 1
  }'
```

### 8. Create OCR Templates

```bash
# Create OCR template
curl -X POST http://localhost:8080/api/ocr-form-templates \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "code": "PAN_CARD_OCR",
    "name": "PAN Card OCR",
    "documentType": "PAN_CARD",
    "filingType": "INCOME_TAX"
  }'

# Add OCR fields
curl -X POST http://localhost:8080/api/ocr-form-templates/{templateId}/fields \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "fieldKey": "pan_number",
    "label": "PAN Number",
    "dataType": "STRING",
    "validationPattern": "[A-Z]{5}[0-9]{4}[A-Z]{1}",
    "required": true,
    "displayOrder": 1
  }'
```

### 9. Testing - Manual Test Flow

1. [ ] Login as CA Admin
2. [ ] Create a service form template via API
3. [ ] Add fields to the form template
4. [ ] Login as Client
5. [ ] Select the service that has the form
6. [ ] Verify dynamic form renders with all fields
7. [ ] Upload a document
8. [ ] Verify OCR template is fetched and rendered
9. [ ] Verify form can be submitted successfully

### 10. Security Testing

1. [ ] Login as Client A
2. [ ] Try to view Client B's PAN/GST - should NOT see
3. [ ] Verify own PAN/GST is visible - should see
4. [ ] Login as CA Admin
5. [ ] Verify CA can see all clients' data - should see

---

## File Count Summary

| Category | Count | Status |
|----------|-------|--------|
| Backend Entities | 4 | ✅ Done |
| Backend Services | 2 | ✅ Done |
| Backend Controllers | 2 | ✅ Done |
| Backend DTOs | 8 | ✅ Done |
| Backend Repositories | 4 | ✅ Done |
| Backend Security | 1 | ✅ Done |
| Frontend Services | 1 | ✅ Done |
| Frontend Components | 2 | ✅ Done |
| Frontend Types | Updated | ✅ Done |
| Documentation | 2 | ✅ Done |
| **TOTAL** | **26** | **✅ DONE** |
| Database Migrations | 4 | ⏳ TODO |
| Controller Updates | 3+ | ⏳ TODO |
| Admin UI | - | ⏳ TODO |
| E2E Tests | - | ⏳ TODO |

---

## File Locations

### Backend Java Files
```
backend/src/main/java/com/smartca/
├── entity/
│   ├── ServiceFormTemplate.java ✅
│   ├── FormField.java ✅
│   ├── OcrFormTemplate.java ✅
│   └── OcrField.java ✅
├── service/
│   ├── ServiceFormTemplateService.java ✅
│   └── OcrFormTemplateService.java ✅
├── controller/
│   ├── ServiceFormTemplateController.java ✅
│   └── OcrFormTemplateController.java ✅
├── dto/
│   ├── request/
│   │   ├── ServiceFormTemplateRequest.java ✅
│   │   ├── FormFieldRequest.java ✅
│   │   ├── OcrFormTemplateRequest.java ✅
│   │   └── OcrFieldRequest.java ✅
│   └── response/
│       ├── ServiceFormTemplateResponse.java ✅
│       ├── FormFieldResponse.java ✅
│       ├── OcrFormTemplateResponse.java ✅
│       └── OcrFieldResponse.java ✅
├── repository/
│   ├── ServiceFormTemplateRepository.java ✅
│   ├── FormFieldRepository.java ✅
│   ├── OcrFormTemplateRepository.java ✅
│   └── OcrFieldRepository.java ✅
└── security/
    └── ResponseSecurityFilter.java ✅
```

### Frontend Files
```
frontend/src/
├── services/
│   └── form-template.service.ts ✅
├── components/shared/
│   ├── dynamic-form-renderer.tsx ✅
│   └── ocr-form-renderer.tsx ✅
└── types/
    └── api.ts (updated) ✅
```

### Documentation
```
CA_Project/
├── IMPLEMENTATION_GUIDE.md ✅
└── CHANGES_SUMMARY.md ✅
```

---

## Next Priority Actions

1. **URGENT**: Create database migrations (blocking for backend)
2. **HIGH**: Update controllers with security filter
3. **HIGH**: Test backend endpoints
4. **MEDIUM**: Integrate frontend components
5. **MEDIUM**: Create test data (form templates)
6. **LOW**: Create admin UI for form management

---

## Troubleshooting

### "Form template not found"
- Ensure migration V1.0.4 has run
- Check if form was created via API
- Verify service ID is correct

### "ResponseSecurityFilter not autowired"
- Make sure `@Component` annotation is present
- Check if component scanning includes security package
- Verify no typos in injection

### "Form not rendering"
- Check browser console for errors
- Verify template data structure matches TypeScript interface
- Check that `fields` array is not empty

### "OcrFormRenderer showing empty fields"
- Verify `initialData` prop is passed correctly
- Check if OCR extraction actually returned data
- Ensure OCR template was created with fields

---

## Questions?

Refer to:
1. `IMPLEMENTATION_GUIDE.md` - Detailed instructions
2. `CHANGES_SUMMARY.md` - Technical overview
3. Component files - Code comments explain usage
4. API endpoint comments - Swagger docs describe inputs/outputs
