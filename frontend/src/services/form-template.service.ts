import { apiRequest, http } from './http';
import type {
  ServiceFormTemplateResponse,
  OcrFormTemplateResponse,
  UUID,
} from '@/types/api';

/**
 * Service endpoints:
 *   GET    /form-templates/service/{serviceId}
 *   POST   /form-templates/service/{serviceId}
 *   POST   /form-templates/{formTemplateId}/fields
 *   PUT    /form-templates/fields/{fieldId}
 *   DELETE /form-templates/{formTemplateId}
 */
export const formTemplateService = {
  // Get form template for a service (client-facing)
  getByService(serviceId: UUID) {
    return apiRequest<ServiceFormTemplateResponse>(() =>
      http.get(`/form-templates/service/${serviceId}`),
    );
  },

  // Create or update form template (firm admin)
  createOrUpdate(serviceId: UUID, payload: Partial<ServiceFormTemplateResponse>) {
    return apiRequest<ServiceFormTemplateResponse>(() =>
      http.post(`/form-templates/service/${serviceId}`, payload),
    );
  },

  // Add field to form template
  addField(formTemplateId: UUID, payload: any) {
    return apiRequest<any>(() =>
      http.post(`/form-templates/${formTemplateId}/fields`, payload),
    );
  },

  // Update form field
  updateField(fieldId: UUID, payload: any) {
    return apiRequest<any>(() =>
      http.put(`/form-templates/fields/${fieldId}`, payload),
    );
  },

  // Delete form field
  deleteField(fieldId: UUID) {
    return apiRequest<void>(() =>
      http.delete(`/form-templates/fields/${fieldId}`),
    );
  },

  // Delete form template
  deleteTemplate(formTemplateId: UUID) {
    return apiRequest<void>(() =>
      http.delete(`/form-templates/${formTemplateId}`),
    );
  },
};

/**
 * OCR Form Template Service
 * Endpoints:
 *   GET    /ocr-form-templates/code/{code}
 *   GET    /ocr-form-templates/filing/{filingType}
 *   GET    /ocr-form-templates/service/{serviceId}
 *   GET    /ocr-form-templates/document-type/{documentType}
 *   POST   /ocr-form-templates
 *   PUT    /ocr-form-templates/{templateId}
 *   POST   /ocr-form-templates/{templateId}/fields
 */
export const ocrFormTemplateService = {
  // Get OCR template by code
  getByCode(code: string) {
    return apiRequest<OcrFormTemplateResponse>(() =>
      http.get(`/ocr-form-templates/code/${code}`),
    );
  },

  // Get OCR templates by filing type
  getByFilingType(filingType: string) {
    return apiRequest<OcrFormTemplateResponse[]>(() =>
      http.get(`/ocr-form-templates/filing/${filingType}`),
    );
  },

  // Get OCR templates by service
  getByService(serviceId: UUID) {
    return apiRequest<OcrFormTemplateResponse[]>(() =>
      http.get(`/ocr-form-templates/service/${serviceId}`),
    );
  },

  // Get OCR templates by document type
  getByDocumentType(documentType: string) {
    return apiRequest<OcrFormTemplateResponse[]>(() =>
      http.get(`/ocr-form-templates/document-type/${documentType}`),
    );
  },

  // Create OCR template (super admin)
  create(payload: any) {
    return apiRequest<OcrFormTemplateResponse>(() =>
      http.post('/ocr-form-templates', payload),
    );
  },

  // Update OCR template
  update(templateId: UUID, payload: any) {
    return apiRequest<OcrFormTemplateResponse>(() =>
      http.put(`/ocr-form-templates/${templateId}`, payload),
    );
  },

  // Add field to OCR template
  addField(templateId: UUID, payload: any) {
    return apiRequest<any>(() =>
      http.post(`/ocr-form-templates/${templateId}/fields`, payload),
    );
  },

  // Update OCR field
  updateField(fieldId: UUID, payload: any) {
    return apiRequest<any>(() =>
      http.put(`/ocr-form-templates/fields/${fieldId}`, payload),
    );
  },

  // Delete OCR field
  deleteField(fieldId: UUID) {
    return apiRequest<void>(() =>
      http.delete(`/ocr-form-templates/fields/${fieldId}`),
    );
  },

  // Delete OCR template
  deleteTemplate(templateId: UUID) {
    return apiRequest<void>(() =>
      http.delete(`/ocr-form-templates/${templateId}`),
    );
  },
};
