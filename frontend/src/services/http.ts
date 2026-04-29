import axios, {
  AxiosError,
  AxiosInstance,
  InternalAxiosRequestConfig,
} from 'axios';
import { toast } from 'sonner';
import type { ApiResponse } from '@/types/api';
import { clearAuthStorage, refreshTokenStorage, tokenStorage } from '@/utils/storage';
import { logger } from '@/utils/logger';

declare module 'axios' {
  export interface AxiosRequestConfig {
    _retry?: boolean;
    _skipAuth?: boolean;
    _silent?: boolean;
  }
  export interface InternalAxiosRequestConfig {
    _retry?: boolean;
    _skipAuth?: boolean;
    _silent?: boolean;
  }
}

const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';

type RetryableConfig = InternalAxiosRequestConfig;

export const http: AxiosInstance = axios.create({
  baseURL: BASE_URL,
  timeout: 30_000,
});

// ───── Request interceptor: attach token + log
http.interceptors.request.use((config) => {
  const cfg = config as RetryableConfig;
  if (!cfg._skipAuth) {
    const token = tokenStorage.get();
    if (token) {
      cfg.headers.Authorization = `Bearer ${token}`;
    }
  }
  logger.api.request(cfg.method ?? 'get', cfg.url ?? '', {
    params: cfg.params,
    data: cfg.data instanceof FormData ? '[FormData]' : cfg.data,
  });
  return cfg;
});

// ───── Refresh coordination
let isRefreshing = false;
let pendingQueue: Array<{
  resolve: (value: unknown) => void;
  reject: (reason?: unknown) => void;
  cfg: RetryableConfig;
}> = [];

async function refreshAccessToken(): Promise<string> {
  const refreshToken = refreshTokenStorage.get();
  if (!refreshToken) throw new Error('No refresh token');
  const res = await axios.post<ApiResponse<{ accessToken: string; refreshToken: string }>>(
    `${BASE_URL}/auth/refresh`,
    { refreshToken },
    { timeout: 15_000 },
  );
  const data = res.data.data;
  if (!data?.accessToken) throw new Error('Refresh failed');
  tokenStorage.set(data.accessToken);
  if (data.refreshToken) refreshTokenStorage.set(data.refreshToken);
  return data.accessToken;
}

export interface ApiErrorInfo {
  status?: number;
  message: string;
  fieldErrors?: Record<string, string>;
}

export function extractApiError(error: unknown): ApiErrorInfo {
  if (axios.isAxiosError(error)) {
    const status = error.response?.status;
    const url = error.config?.url ?? '';

    // Axios normally parses JSON bodies. If the server sent a malformed body
    // (or misadvertised Content-Type), fall back to parsing the raw string.
    let data: ApiResponse<unknown> | undefined;
    const raw = error.response?.data;
    if (raw && typeof raw === 'object') {
      data = raw as ApiResponse<unknown>;
    } else if (typeof raw === 'string' && raw.trim().startsWith('{')) {
      try {
        data = JSON.parse(raw) as ApiResponse<unknown>;
      } catch {
        // Body is not valid JSON — fall back to text below.
      }
    }

    let fieldErrors: Record<string, string> | undefined;
    if (data?.errors && typeof data.errors === 'object' && !Array.isArray(data.errors)) {
      const entries = Object.entries(data.errors).filter(
        ([, v]) => typeof v === 'string',
      ) as Array<[string, string]>;
      if (entries.length > 0) fieldErrors = Object.fromEntries(entries);
    }

    let message = data?.message ?? '';
    if (!message && fieldErrors) {
      message = Object.values(fieldErrors).join(' · ');
    }
    if (!message && typeof raw === 'string' && raw.trim() && !raw.trim().startsWith('<')) {
      // Server sent a plain-text error — use it verbatim.
      message = raw.trim();
    }
    if (!message) {
      if (error.code === 'ECONNABORTED') message = 'Request timed out. Please retry.';
      else if (error.message === 'Network Error')
        message = 'Unable to reach the server. Check your connection.';
      else if (status === 401 && url.includes('/auth/login'))
        message = 'Invalid email or password.';
      else if (status === 401) message = 'Your session has expired. Please sign in again.';
      else if (status === 403) message = "You don't have permission to perform this action.";
      else if (status === 404) message = 'The requested resource was not found.';
      else if (status === 409) message = 'This conflicts with existing data.';
      else if (status === 413) message = 'File is too large.';
      else if (status === 422) message = 'The request could not be processed.';
      else if (status === 429) message = 'Too many requests. Please slow down.';
      else if (status && status >= 500) message = 'Server error. Please try again shortly.';
      else message = 'Something went wrong';
    }
    return { status, message, fieldErrors };
  }

  if (error instanceof Error) {
    return { message: error.message };
  }
  return { message: 'Something went wrong' };
}

// ───── Response interceptor: log, refresh, toast
http.interceptors.response.use(
  (response) => {
    logger.api.response(
      response.config.method ?? 'get',
      response.config.url ?? '',
      response.status,
    );
    return response;
  },
  async (error: AxiosError<ApiResponse<unknown>>) => {
    const original = error.config as RetryableConfig | undefined;
    const status = error.response?.status;
    const url = original?.url ?? '';
    const isAuthEndpoint = url.includes('/auth/login') || url.includes('/auth/refresh');

    // Attempt silent refresh + retry on 401 for normal endpoints
    if (
      status === 401 &&
      original &&
      !original._retry &&
      !original._skipAuth &&
      !isAuthEndpoint
    ) {
      original._retry = true;

      if (isRefreshing) {
        return new Promise((resolve, reject) => {
          pendingQueue.push({ resolve, reject, cfg: original });
        }).then(() => http(original));
      }

      isRefreshing = true;
      try {
        const newToken = await refreshAccessToken();
        pendingQueue.forEach(({ resolve }) => resolve(newToken));
        pendingQueue = [];
        original.headers.Authorization = `Bearer ${newToken}`;
        return http(original);
      } catch (refreshErr) {
        pendingQueue.forEach(({ reject }) => reject(refreshErr));
        pendingQueue = [];
        clearAuthStorage();
        if (!location.pathname.startsWith('/login') && location.pathname !== '/') {
          toast.error('Your session expired. Please sign in again.');
          location.assign('/login');
        }
        return Promise.reject(refreshErr);
      } finally {
        isRefreshing = false;
      }
    }

    surfaceError(error);
    return Promise.reject(error);
  },
);

function surfaceError(error: AxiosError<ApiResponse<unknown>>) {
  const info = extractApiError(error);
  const original = error.config as RetryableConfig | undefined;

  logger.api.error(
    original?.method ?? 'get',
    original?.url ?? '',
    info.status,
    info.message,
    {
      payload: original?.data instanceof FormData ? '[FormData]' : original?.data,
      response: error.response?.data,
      fieldErrors: info.fieldErrors,
    },
  );

  if (original?._silent) return;

  // 401s that aren't login attempts are handled by refresh flow (redirect toast there).
  // Login/refresh 401 → surface the backend message ("Invalid email or password").
  toast.error(info.message);
}

// ───── Helper — unwrap ApiResponse
export async function apiRequest<T>(
  fn: () => Promise<{ data: ApiResponse<T> }>,
): Promise<T> {
  const res = await fn();
  if (!res.data.success) {
    throw new Error(res.data.message || 'Request failed');
  }
  return res.data.data as T;
}
