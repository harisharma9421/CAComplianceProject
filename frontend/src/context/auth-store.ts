import { create } from 'zustand';
import type { AuthResponse, Role, UUID } from '@/types/api';
import {
  clearAuthStorage,
  refreshTokenStorage,
  selectedFirmStorage,
  tokenStorage,
  userStorage,
} from '@/utils/storage';

export interface AuthUser {
  userId: UUID;
  email: string;
  fullName: string;
  role: Role;
  tenantId?: UUID | null;
  tenantName?: string | null;
}

interface AuthState {
  user: AuthUser | null;
  hydrated: boolean;
  selectedFirmId: UUID | null;
  setAuth: (auth: AuthResponse) => void;
  setUser: (user: AuthUser | null) => void;
  setSelectedFirm: (firmId: UUID | null) => void;
  hydrate: () => void;
  logout: () => void;
}

export const useAuthStore = create<AuthState>((set) => ({
  user: null,
  hydrated: false,
  selectedFirmId: null,

  setAuth: (auth) => {
    tokenStorage.set(auth.accessToken);
    refreshTokenStorage.set(auth.refreshToken);
    const user: AuthUser = {
      userId: auth.userId,
      email: auth.email,
      fullName: auth.fullName,
      role: auth.role,
      tenantId: auth.tenantId ?? null,
      tenantName: auth.tenantName ?? null,
    };
    userStorage.set(user);
    set({ user });
  },

  setUser: (user) => {
    if (user) userStorage.set(user);
    else userStorage.clear();
    set({ user });
  },

  setSelectedFirm: (firmId) => {
    if (firmId) selectedFirmStorage.set(firmId);
    else selectedFirmStorage.clear();
    set({ selectedFirmId: firmId });
  },

  hydrate: () => {
    const user = userStorage.get<AuthUser>();
    const token = tokenStorage.get();
    const firmId = selectedFirmStorage.get();
    set({
      user: token && user ? user : null,
      selectedFirmId: firmId ?? null,
      hydrated: true,
    });
  },

  logout: () => {
    clearAuthStorage();
    set({ user: null, selectedFirmId: null });
  },
}));

export const selectIsAuthenticated = (s: AuthState) => !!s.user;
export const selectRole = (s: AuthState) => s.user?.role ?? null;
