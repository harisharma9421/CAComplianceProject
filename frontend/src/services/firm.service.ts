import { apiRequest, http } from './http';
import type {
  ClientResponse,
  DashboardResponse,
  DocumentResponse,
  DocumentStatus,
  FilingCreateRequest,
  FilingResponse,
  FirmServiceResponse,
  FirmServiceSelectionRequest,
  PageResponse,
  Pageable,
  StaffCreateRequest,
  TaskCreateRequest,
  TaskResponse,
  TaskStatus,
  TaskUpdateRequest,
  UUID,
  UserResponse,
} from '@/types/api';

function pageParams(pageable?: Pageable) {
  const { page = 0, size = 10, sort } = pageable ?? {};
  return { page, size, ...(sort ? { sort } : {}) };
}

export const firmService = {
  // Services
  services() {
    return apiRequest<FirmServiceResponse[]>(() => http.get('/firms/services'));
  },
  selectServices(payload: FirmServiceSelectionRequest) {
    return apiRequest<FirmServiceResponse[]>(() => http.put('/firms/services', payload));
  },
  removeService(serviceId: UUID) {
    return apiRequest<void>(() => http.delete(`/firms/services/${serviceId}`));
  },

  // Clients
  clients(pageable?: Pageable) {
    return apiRequest<PageResponse<ClientResponse>>(() =>
      http.get('/firms/clients', { params: pageParams(pageable) }),
    );
  },
  client(id: UUID) {
    return apiRequest<ClientResponse>(() => http.get(`/firms/clients/${id}`));
  },

  // Documents
  documents(pageable?: Pageable) {
    return apiRequest<PageResponse<DocumentResponse>>(() =>
      http.get('/firms/documents', { params: pageParams(pageable) }),
    );
  },
  document(id: UUID) {
    return apiRequest<DocumentResponse>(() => http.get(`/firms/documents/${id}`));
  },
  updateDocumentStatus(id: UUID, status: DocumentStatus, notes?: string) {
    return apiRequest<DocumentResponse>(() =>
      http.patch(`/firms/documents/${id}/status`, null, { params: { status, notes } }),
    );
  },

  // Tasks
  createTask(payload: TaskCreateRequest) {
    return apiRequest<TaskResponse>(() => http.post('/firms/tasks', payload));
  },
  tasks(pageable?: Pageable, status?: TaskStatus) {
    return apiRequest<PageResponse<TaskResponse>>(() =>
      http.get('/firms/tasks', {
        params: { ...pageParams(pageable), ...(status ? { status } : {}) },
      }),
    );
  },
  task(id: UUID) {
    return apiRequest<TaskResponse>(() => http.get(`/firms/tasks/${id}`));
  },
  updateTask(id: UUID, payload: TaskUpdateRequest) {
    return apiRequest<TaskResponse>(() => http.put(`/firms/tasks/${id}`, payload));
  },
  assignTask(id: UUID, userId: UUID) {
    return apiRequest<TaskResponse>(() =>
      http.post(`/firms/tasks/${id}/assign`, null, { params: { userId } }),
    );
  },

  // Filings
  createFiling(payload: FilingCreateRequest) {
    return apiRequest<FilingResponse>(() => http.post('/firms/filings', payload));
  },
  submitFiling(id: UUID, acknowledgementNumber: string) {
    return apiRequest<FilingResponse>(() =>
      http.post(`/firms/filings/${id}/submit`, null, { params: { acknowledgementNumber } }),
    );
  },
  filings(pageable?: Pageable) {
    return apiRequest<PageResponse<FilingResponse>>(() =>
      http.get('/firms/filings', { params: pageParams(pageable) }),
    );
  },

  // Staff
  createStaff(payload: StaffCreateRequest) {
    return apiRequest<UserResponse>(() => http.post('/firms/staff', payload));
  },
  staff(pageable?: Pageable) {
    return apiRequest<PageResponse<UserResponse>>(() =>
      http.get('/firms/staff', { params: pageParams(pageable) }),
    );
  },
  deactivateStaff(id: UUID) {
    return apiRequest<void>(() => http.delete(`/firms/staff/${id}`));
  },

  // Dashboard
  dashboard() {
    return apiRequest<DashboardResponse>(() => http.get('/firms/dashboard'));
  },
};
