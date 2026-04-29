import { useAuthStore } from '@/context/auth-store';
import type { Role } from '@/types/api';

export function useAuth() {
  const user = useAuthStore((s) => s.user);
  const selectedFirmId = useAuthStore((s) => s.selectedFirmId);
  const setAuth = useAuthStore((s) => s.setAuth);
  const setSelectedFirm = useAuthStore((s) => s.setSelectedFirm);
  const logout = useAuthStore((s) => s.logout);

  const hasRole = (...roles: Role[]) => (user ? roles.includes(user.role) : false);

  return {
    user,
    isAuthenticated: !!user,
    role: user?.role ?? null,
    selectedFirmId,
    setAuth,
    setSelectedFirm,
    logout,
    hasRole,
  };
}
