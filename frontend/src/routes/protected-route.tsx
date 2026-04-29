import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '@/hooks/use-auth';
import type { Role } from '@/types/api';

interface ProtectedRouteProps {
  roles?: Role[];
  children: React.ReactNode;
}

export function ProtectedRoute({ roles, children }: ProtectedRouteProps) {
  const { user } = useAuth();
  const location = useLocation();

  if (!user) {
    return <Navigate to="/login" state={{ from: location.pathname }} replace />;
  }

  if (roles && !roles.includes(user.role)) {
    return <Navigate to={roleHome(user.role)} replace />;
  }

  return <>{children}</>;
}

export function roleHome(role: Role) {
  switch (role) {
    case 'SUPER_ADMIN':
      return '/admin';
    case 'CA_ADMIN':
    case 'CA_STAFF':
      return '/firm';
    case 'CLIENT':
      return '/client';
  }
}
