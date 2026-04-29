import { apiRequest, http } from './http';
import type {
  ClientResponse,
  DocumentResponse,
  FirmApprovalRequest,
  FirmRegistrationResponse,
  PageResponse,
  Pageable,
  RegistrationStatus,
  ServiceCreateRequest,
  ServiceResponse,
  SuperAdminDashboardResponse,
  TenantResponse,
  TenantStatus,
  UUID,
} from '@/types/api';

function pageParams(pageable?: Pageable) {
  const { page = 0, size = 10, sort } = pageable ?? {};
  return { page, size, ...(sort ? { sort } : {}) };
}

export const superAdminService = {
  // Firm registrations
  registrations(status?: RegistrationStatus, pageable?: Pageable) {
    return apiRequest<PageResponse<FirmRegistrationResponse>>(() =>
      http.get('/super-admin/firm-registrations', {
        params: { ...pageParams(pageable), ...(status ? { status } : {}) },
      }),
    );
  },
  registration(id: UUID) {
    return apiRequest<FirmRegistrationResponse>(() =>
      http.get(`/super-admin/firm-registrations/${id}`),
    );
  },
  approveRegistration(id: UUID) {
    return apiRequest<FirmRegistrationResponse>(() =>
      http.post(`/super-admin/firm-registrations/${id}/approve`),
    );
  },
  rejectRegistration(id: UUID, body: FirmApprovalRequest) {
    return apiRequest<FirmRegistrationResponse>(() =>
      http.post(`/super-admin/firm-registrations/${id}/reject`, body),
    );
  },

  // Tenants
  firms(status?: TenantStatus, pageable?: Pageable) {
    return apiRequest<PageResponse<TenantResponse>>(() =>
      http.get('/super-admin/firms', {
        params: { ...pageParams(pageable), ...(status ? { status } : {}) },
      }),
    );
  },
  firm(id: UUID) {
    return apiRequest<TenantResponse>(() => http.get(`/super-admin/firms/${id}`));
  },
  suspend(id: UUID) {
    return apiRequest<TenantResponse>(() => http.post(`/super-admin/firms/${id}/suspend`));
  },
  reactivate(id: UUID) {
    return apiRequest<TenantResponse>(() =>
      http.post(`/super-admin/firms/${id}/reactivate`),
    );
  },

  // Clients
  clients(pageable?: Pageable) {
    return apiRequest<PageResponse<ClientResponse>>(() =>
      http.get('/super-admin/clients', { params: pageParams(pageable) }),
    );
  },

  // Documents
  documents(pageable?: Pageable) {
    return apiRequest<PageResponse<DocumentResponse>>(() =>
      http.get('/super-admin/documents', { params: pageParams(pageable) }),
    );
  },

  // Services
  createService(payload: ServiceCreateRequest) {
    return apiRequest<ServiceResponse>(() => http.post('/super-admin/services', payload));
  },
  toggleService(id: UUID, active: boolean) {
    return apiRequest<ServiceResponse>(() =>
      http.put(`/super-admin/services/${id}/toggle`, null, { params: { active } }),
    );
  },

  // Dashboard
  dashboard() {
    return apiRequest<SuperAdminDashboardResponse>(() =>
      http.get('/super-admin/dashboard'),
    );
  },
};
