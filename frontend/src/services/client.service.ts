import { apiRequest, http } from './http';
import type {
  ClientDashboardResponse,
  ClientRegisterRequest,
  ClientResponse,
  DocumentResponse,
  DocumentUploadRequest,
  FilingResponse,
  FirmServiceResponse,
  LinkFirmsRequest,
  PageResponse,
  Pageable,
  TaskResponse,
  UUID,
} from '@/types/api';

function pageParams(pageable?: Pageable) {
  const { page = 0, size = 10, sort } = pageable ?? {};
  return { page, size, ...(sort ? { sort } : {}) };
}

export const clientService = {
  register(payload: ClientRegisterRequest) {
    return apiRequest<ClientResponse>(() =>
      http.post('/client/register', payload, { _skipAuth: true }),
    );
  },
  me() {
    return apiRequest<ClientResponse>(() => http.get('/client/me'));
  },
  linkFirms(payload: LinkFirmsRequest) {
    return apiRequest<ClientResponse>(() => http.post('/client/firms/link', payload));
  },
  unlinkFirm(firmId: UUID) {
    return apiRequest<void>(() => http.delete(`/client/firms/${firmId}`));
  },
  firmServices(firmId: UUID) {
    return apiRequest<FirmServiceResponse[]>(() =>
      http.get(`/client/firms/${firmId}/services`),
    );
  },
  uploadDocument(metadata: DocumentUploadRequest, file: File) {
    const form = new FormData();
    form.append(
      'metadata',
      new Blob([JSON.stringify(metadata)], { type: 'application/json' }),
    );
    form.append('file', file);
    return apiRequest<DocumentResponse>(() =>
      http.post('/client/documents', form, {
        headers: { 'Content-Type': 'multipart/form-data' },
      }),
    );
  },
  myDocuments(pageable?: Pageable) {
    return apiRequest<PageResponse<DocumentResponse>>(() =>
      http.get('/client/documents', { params: pageParams(pageable) }),
    );
  },
  myTasks(pageable?: Pageable) {
    return apiRequest<PageResponse<TaskResponse>>(() =>
      http.get('/client/tasks', { params: pageParams(pageable) }),
    );
  },
  myFilings(pageable?: Pageable) {
    return apiRequest<PageResponse<FilingResponse>>(() =>
      http.get('/client/filings', { params: pageParams(pageable) }),
    );
  },
  dashboard() {
    return apiRequest<ClientDashboardResponse>(() => http.get('/client/dashboard'));
  },
};
