import { Suspense, lazy } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { PublicLayout } from '@/layouts/public-layout';
import { DashboardLayout } from '@/layouts/dashboard-layout';
import { ProtectedRoute, roleHome } from '@/routes/protected-route';
import { useAuth } from '@/hooks/use-auth';

// ───── Public pages
const Landing = lazy(() => import('@/pages/public/landing'));
const Login = lazy(() => import('@/pages/auth/login'));
const RegisterChoice = lazy(() => import('@/pages/auth/register-choice'));
const RegisterFirm = lazy(() => import('@/pages/auth/register-firm'));
const RegisterClient = lazy(() => import('@/pages/auth/register-client'));

// ───── Super admin
const AdminDashboard = lazy(() => import('@/pages/super-admin/dashboard'));
const AdminRegistrations = lazy(() => import('@/pages/super-admin/registrations'));
const AdminFirms = lazy(() => import('@/pages/super-admin/firms'));
const AdminClients = lazy(() => import('@/pages/super-admin/clients'));
const AdminServices = lazy(() => import('@/pages/super-admin/services'));

// ───── Firm
const FirmDashboard = lazy(() => import('@/pages/firm/dashboard'));
const FirmClients = lazy(() => import('@/pages/firm/clients'));
const FirmDocuments = lazy(() => import('@/pages/firm/documents'));
const FirmTasks = lazy(() => import('@/pages/firm/tasks'));
const FirmFilings = lazy(() => import('@/pages/firm/filings'));
const FirmServices = lazy(() => import('@/pages/firm/services'));
const FirmStaff = lazy(() => import('@/pages/firm/staff'));

// ───── Client
const ClientDashboard = lazy(() => import('@/pages/client/dashboard'));
const ClientFirms = lazy(() => import('@/pages/client/firms'));
const ClientDocuments = lazy(() => import('@/pages/client/documents'));
const ClientTasks = lazy(() => import('@/pages/client/tasks'));
const ClientFilings = lazy(() => import('@/pages/client/filings'));
const ClientRequests = lazy(() => import('@/pages/client/requests'));
const ClientNewRequest = lazy(() => import('@/pages/client/new-request'));
const ClientRequestDetail = lazy(() => import('@/pages/client/request-detail'));

// ───── Common
const Profile = lazy(() => import('@/pages/common/profile'));
const DocumentDetail = lazy(() => import('@/pages/common/document-detail'));
const NotFound = lazy(() => import('@/pages/common/not-found'));

function LoadingFallback() {
  return (
    <div className="flex h-screen items-center justify-center bg-gradient-hero">
      <div className="h-10 w-10 animate-spin rounded-full border-4 border-primary border-t-transparent" />
    </div>
  );
}

function HomeRedirect() {
  const { user } = useAuth();
  if (!user) return <Landing />;
  return <Navigate to={roleHome(user.role)} replace />;
}

export default function App() {
  return (
    <Suspense fallback={<LoadingFallback />}>
      <Routes>
        <Route element={<PublicLayout />}>
          <Route index element={<HomeRedirect />} />
          <Route path="login" element={<Login />} />
          <Route path="register" element={<RegisterChoice />} />
          <Route path="register/firm" element={<RegisterFirm />} />
          <Route path="register/client" element={<RegisterClient />} />
        </Route>

        {/* Super Admin */}
        <Route
          path="/admin"
          element={
            <ProtectedRoute roles={['SUPER_ADMIN']}>
              <DashboardLayout />
            </ProtectedRoute>
          }
        >
          <Route index element={<AdminDashboard />} />
          <Route path="registrations" element={<AdminRegistrations />} />
          <Route path="firms" element={<AdminFirms />} />
          <Route path="clients" element={<AdminClients />} />
          <Route path="services" element={<AdminServices />} />
        </Route>

        {/* Firm */}
        <Route
          path="/firm"
          element={
            <ProtectedRoute roles={['CA_ADMIN', 'CA_STAFF']}>
              <DashboardLayout />
            </ProtectedRoute>
          }
        >
          <Route index element={<FirmDashboard />} />
          <Route path="clients" element={<FirmClients />} />
          <Route path="documents" element={<FirmDocuments />} />
          <Route path="documents/:id" element={<DocumentDetail />} />
          <Route path="tasks" element={<FirmTasks />} />
          <Route path="filings" element={<FirmFilings />} />
          <Route path="services" element={<FirmServices />} />
          <Route path="staff" element={<FirmStaff />} />
        </Route>

        {/* Client */}
        <Route
          path="/client"
          element={
            <ProtectedRoute roles={['CLIENT']}>
              <DashboardLayout />
            </ProtectedRoute>
          }
        >
          <Route index element={<ClientDashboard />} />
          <Route path="firms" element={<ClientFirms />} />
          <Route path="documents" element={<ClientDocuments />} />
          <Route path="documents/:id" element={<DocumentDetail />} />
          <Route path="requests" element={<ClientRequests />} />
          <Route path="requests/new" element={<ClientNewRequest />} />
          <Route path="requests/:id" element={<ClientRequestDetail />} />
          <Route path="tasks" element={<ClientTasks />} />
          <Route path="filings" element={<ClientFilings />} />
        </Route>

        {/* Shared */}
        <Route
          path="/profile"
          element={
            <ProtectedRoute>
              <DashboardLayout />
            </ProtectedRoute>
          }
        >
          <Route index element={<Profile />} />
        </Route>

        <Route path="*" element={<NotFound />} />
      </Routes>
    </Suspense>
  );
}
