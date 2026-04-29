import { apiRequest, http } from './http';
import type {
  DocumentResponse,
  ExtractedDataResponse,
  FilingStatusResponse,
  OcrStatusResponse,
  UUID,
  VerifyDocumentRequest,
} from '@/types/api';

/**
 * Pipeline endpoints:
 *   POST   /documents/upload
 *   GET    /documents/{id}
 *   GET    /documents/{id}/ocr-status
 *   GET    /documents/{id}/extracted-data
 *   POST   /documents/{id}/verify
 *   GET    /documents/{id}/filing-status
 */
export const documentPipelineService = {
  get(id: UUID) {
    return apiRequest<DocumentResponse>(() => http.get(`/documents/${id}`));
  },
  ocrStatus(id: UUID) {
    return apiRequest<OcrStatusResponse>(() =>
      http.get(`/documents/${id}/ocr-status`, { _silent: true }),
    );
  },
  extractedData(id: UUID) {
    return apiRequest<ExtractedDataResponse>(() =>
      http.get(`/documents/${id}/extracted-data`),
    );
  },
  verify(id: UUID, payload: VerifyDocumentRequest) {
    return apiRequest<ExtractedDataResponse>(() =>
      http.post(`/documents/${id}/verify`, payload),
    );
  },
  filingStatus(id: UUID) {
    return apiRequest<FilingStatusResponse>(() =>
      http.get(`/documents/${id}/filing-status`, { _silent: true }),
    );
  },
};
