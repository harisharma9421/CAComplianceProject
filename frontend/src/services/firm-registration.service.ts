import { apiRequest, http } from './http';
import type { FirmRegistrationRequestDto, FirmRegistrationResponse } from '@/types/api';

export const firmRegistrationService = {
  submit(payload: FirmRegistrationRequestDto) {
    return apiRequest<FirmRegistrationResponse>(() =>
      http.post('/firm-registration', payload, { _skipAuth: true }),
    );
  },
};
