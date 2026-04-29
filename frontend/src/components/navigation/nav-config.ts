import {
  Building2,
  ClipboardList,
  FileText,
  Gauge,
  Handshake,
  LayoutDashboard,
  ListChecks,
  Receipt,
  Scale,
  Users,
  Wrench,
  type LucideIcon,
} from 'lucide-react';
import type { Role } from '@/types/api';

export interface NavItem {
  to: string;
  label: string;
  icon: LucideIcon;
  roles: Role[];
  end?: boolean;
}

export const NAV_ITEMS: NavItem[] = [
  // Super Admin
  { to: '/admin', label: 'Overview', icon: Gauge, roles: ['SUPER_ADMIN'], end: true },
  {
    to: '/admin/registrations',
    label: 'Firm Requests',
    icon: Handshake,
    roles: ['SUPER_ADMIN'],
  },
  { to: '/admin/firms', label: 'All Firms', icon: Building2, roles: ['SUPER_ADMIN'] },
  { to: '/admin/clients', label: 'Clients', icon: Users, roles: ['SUPER_ADMIN'] },
  { to: '/admin/services', label: 'Service Catalog', icon: Wrench, roles: ['SUPER_ADMIN'] },

  // Firm
  {
    to: '/firm',
    label: 'Dashboard',
    icon: LayoutDashboard,
    roles: ['CA_ADMIN', 'CA_STAFF'],
    end: true,
  },
  {
    to: '/firm/clients',
    label: 'Clients',
    icon: Users,
    roles: ['CA_ADMIN', 'CA_STAFF'],
  },
  {
    to: '/firm/documents',
    label: 'Documents',
    icon: FileText,
    roles: ['CA_ADMIN', 'CA_STAFF'],
  },
  {
    to: '/firm/tasks',
    label: 'Tasks',
    icon: ListChecks,
    roles: ['CA_ADMIN', 'CA_STAFF'],
  },
  {
    to: '/firm/filings',
    label: 'Filings',
    icon: Receipt,
    roles: ['CA_ADMIN', 'CA_STAFF'],
  },
  {
    to: '/firm/services',
    label: 'Services',
    icon: Scale,
    roles: ['CA_ADMIN'],
  },
  { to: '/firm/staff', label: 'Staff', icon: Users, roles: ['CA_ADMIN'] },

  // Client
  { to: '/client', label: 'Dashboard', icon: LayoutDashboard, roles: ['CLIENT'], end: true },
  { to: '/client/firms', label: 'My Firms', icon: Building2, roles: ['CLIENT'] },
  { to: '/client/requests', label: 'Requests', icon: ClipboardList, roles: ['CLIENT'] },
  { to: '/client/documents', label: 'Documents', icon: FileText, roles: ['CLIENT'] },
  { to: '/client/tasks', label: 'Tasks', icon: ListChecks, roles: ['CLIENT'] },
  { to: '/client/filings', label: 'Filings', icon: Receipt, roles: ['CLIENT'] },
];
