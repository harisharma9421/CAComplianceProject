import { Badge, type BadgeProps } from '@/components/ui/badge';
import { titleCase } from '@/utils/format';
import type {
  DocumentStatus,
  FilingStatus,
  Priority,
  RegistrationStatus,
  TaskStatus,
  TenantStatus,
} from '@/types/api';

type AnyStatus =
  | TaskStatus
  | DocumentStatus
  | FilingStatus
  | TenantStatus
  | RegistrationStatus
  | Priority;

const map: Record<string, BadgeProps['variant']> = {
  // success
  APPROVED: 'success',
  COMPLETED: 'success',
  ACCEPTED: 'success',
  ACKNOWLEDGED: 'success',
  SUBMITTED: 'info',
  // warning
  PENDING: 'warning',
  UNDER_REVIEW: 'warning',
  DRAFT: 'secondary',
  IN_PROGRESS: 'info',
  UPLOADED: 'info',
  // destructive
  REJECTED: 'destructive',
  SUSPENDED: 'destructive',
  CANCELLED: 'destructive',
  OVERDUE: 'destructive',
  // priority
  CRITICAL: 'destructive',
  HIGH: 'warning',
  MEDIUM: 'info',
  LOW: 'secondary',
  // misc
  ARCHIVED: 'secondary',
  REVISED: 'info',
};

export function StatusBadge({ status }: { status: AnyStatus | string }) {
  const variant = map[status] ?? 'outline';
  return <Badge variant={variant}>{titleCase(status)}</Badge>;
}
