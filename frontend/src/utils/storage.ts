const TOKEN_KEY = 'smartca.accessToken';
const REFRESH_KEY = 'smartca.refreshToken';
const USER_KEY = 'smartca.user';
const SELECTED_FIRM_KEY = 'smartca.selectedFirmId';

export const tokenStorage = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (t: string) => localStorage.setItem(TOKEN_KEY, t),
  clear: () => localStorage.removeItem(TOKEN_KEY),
};

export const refreshTokenStorage = {
  get: () => localStorage.getItem(REFRESH_KEY),
  set: (t: string) => localStorage.setItem(REFRESH_KEY, t),
  clear: () => localStorage.removeItem(REFRESH_KEY),
};

export const userStorage = {
  get<T>() {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as T;
    } catch {
      return null;
    }
  },
  set: (u: unknown) => localStorage.setItem(USER_KEY, JSON.stringify(u)),
  clear: () => localStorage.removeItem(USER_KEY),
};

export const selectedFirmStorage = {
  get: () => localStorage.getItem(SELECTED_FIRM_KEY),
  set: (id: string) => localStorage.setItem(SELECTED_FIRM_KEY, id),
  clear: () => localStorage.removeItem(SELECTED_FIRM_KEY),
};

export function clearAuthStorage() {
  tokenStorage.clear();
  refreshTokenStorage.clear();
  userStorage.clear();
  selectedFirmStorage.clear();
}
