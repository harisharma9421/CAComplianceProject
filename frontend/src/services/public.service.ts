import { apiRequest, http } from './http';
import type { ServiceResponse, TenantResponse } from '@/types/api';

export const publicService = {
  approvedFirms() {
    return apiRequest<TenantResponse[]>(() => http.get('/public/firms'));
  },
  services() {
    return apiRequest<ServiceResponse[]>(() => http.get('/public/services'));
  },
};
