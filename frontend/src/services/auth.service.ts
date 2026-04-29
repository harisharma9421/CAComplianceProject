import { apiRequest, http } from './http';
import type { AuthResponse, LoginRequest } from '@/types/api';

export const authService = {
  login(payload: LoginRequest) {
    return apiRequest<AuthResponse>(() =>
      http.post('/auth/login', payload, { _skipAuth: true }),
    );
  },
  refresh(refreshToken: string) {
    return apiRequest<AuthResponse>(() =>
      http.post('/auth/refresh', { refreshToken }, { _skipAuth: true }),
    );
  },
};
