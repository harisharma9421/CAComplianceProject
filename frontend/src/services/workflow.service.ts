import { apiRequest, http } from './http';
import type {
  ChecklistItemResponse,
  ClientServiceRequestResponse,
  CreateServiceRequestDto,
  PageResponse,
  Pageable,
  ServiceDocumentTemplateRequest,
  ServiceDocumentTemplateResponse,
  ServiceRequestStatus,
  UUID,
} from '@/types/api';

function pageParams(pageable?: Pageable) {
  const { page = 0, size = 10, sort } = pageable ?? {};
  return { page, size, ...(sort ? { sort } : {}) };
}

/**
 * Service-based document workflow endpoints.
 *
 *   GET    /services/{id}/documents
 *   POST   /services/{id}/documents        (CA_ADMIN / SUPER_ADMIN)
 *   POST   /requests
 *   GET    /requests/mine
 *   GET    /requests/firm
 *   GET    /requests/{id}
 *   GET    /requests/{id}/checklist
 *   POST   /requests/{id}/upload?templateId=UUID
 *   POST   /requests/{id}/submit
 */
export const workflowService = {
  // ─── Templates ────────────────────────────────────────────────────
  listTemplates(serviceId: UUID) {
    return apiRequest<ServiceDocumentTemplateResponse[]>(() =>
      http.get(`/services/${serviceId}/documents`),
    );
  },
  createTemplate(serviceId: UUID, payload: ServiceDocumentTemplateRequest) {
    return apiRequest<ServiceDocumentTemplateResponse>(() =>
      http.post(`/services/${serviceId}/documents`, payload),
    );
  },
  deleteTemplate(serviceId: UUID, templateId: UUID) {
    return apiRequest<void>(() =>
      http.delete(`/services/${serviceId}/documents/${templateId}`),
    );
  },

  // ─── Requests ─────────────────────────────────────────────────────
  createRequest(payload: CreateServiceRequestDto) {
    return apiRequest<ClientServiceRequestResponse>(() =>
      http.post('/requests', payload),
    );
  },
  myRequests(pageable?: Pageable) {
    return apiRequest<PageResponse<ClientServiceRequestResponse>>(() =>
      http.get('/requests/mine', { params: pageParams(pageable) }),
    );
  },
  firmRequests(status?: ServiceRequestStatus, pageable?: Pageable) {
    return apiRequest<PageResponse<ClientServiceRequestResponse>>(() =>
      http.get('/requests/firm', {
        params: { ...pageParams(pageable), ...(status ? { status } : {}) },
      }),
    );
  },
  getRequest(id: UUID) {
    return apiRequest<ClientServiceRequestResponse>(() =>
      http.get(`/requests/${id}`),
    );
  },
  checklist(id: UUID) {
    return apiRequest<ChecklistItemResponse[]>(() =>
      http.get(`/requests/${id}/checklist`),
    );
  },
  uploadAgainstTemplate(id: UUID, templateId: UUID, file: File) {
    const form = new FormData();
    form.append('file', file);
    return apiRequest<ChecklistItemResponse>(() =>
      http.post(`/requests/${id}/upload`, form, {
        params: { templateId },
        headers: { 'Content-Type': 'multipart/form-data' },
      }),
    );
  },
  submitRequest(id: UUID) {
    return apiRequest<ClientServiceRequestResponse>(() =>
      http.post(`/requests/${id}/submit`),
    );
  },
};
