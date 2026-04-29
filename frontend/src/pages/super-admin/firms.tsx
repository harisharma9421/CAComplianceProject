import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import { Building2, Play, Power } from 'lucide-react';
import { Button } from '@/components/ui/button';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { PageHeader } from '@/components/shared/page-header';
import { DataTable, type Column } from '@/components/shared/data-table';
import { StatusBadge } from '@/components/shared/status-badge';
import { superAdminService } from '@/services/super-admin.service';
import type { TenantResponse, TenantStatus, UUID } from '@/types/api';
import { formatDate } from '@/utils/format';

export default function AdminFirms() {
  const [status, setStatus] = useState<TenantStatus | 'ALL'>('ALL');
  const [page, setPage] = useState(0);
  const qc = useQueryClient();

  const param = status === 'ALL' ? undefined : status;

  const { data, isLoading } = useQuery({
    queryKey: ['super-admin', 'firms', status, page],
    queryFn: () =>
      superAdminService.firms(param, { page, size: 10, sort: 'createdAt,desc' }),
  });

  const suspend = useMutation({
    mutationFn: (id: UUID) => superAdminService.suspend(id),
    onSuccess: () => {
      toast.success('Firm suspended');
      qc.invalidateQueries({ queryKey: ['super-admin', 'firms'] });
    },
  });

  const reactivate = useMutation({
    mutationFn: (id: UUID) => superAdminService.reactivate(id),
    onSuccess: () => {
      toast.success('Firm reactivated');
      qc.invalidateQueries({ queryKey: ['super-admin', 'firms'] });
    },
  });

  const columns: Column<TenantResponse>[] = [
    {
      key: 'firm',
      header: 'Firm',
      cell: (r) => (
        <div className="flex items-center gap-3">
          <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-gradient-brand text-white">
            <Building2 className="h-4 w-4" />
          </div>
          <div>
            <p className="font-medium">{r.firmName}</p>
            <p className="text-xs text-muted-foreground">{r.firmEmail}</p>
          </div>
        </div>
      ),
    },
    {
      key: 'location',
      header: 'Location',
      cell: (r) => (
        <span className="text-sm text-muted-foreground">
          {[r.city, r.state].filter(Boolean).join(', ') || '—'}
        </span>
      ),
    },
    {
      key: 'gst',
      header: 'GST / Reg #',
      cell: (r) => (
        <div className="font-mono text-xs text-muted-foreground">
          <p>{r.gstNumber ?? '—'}</p>
          <p>{r.registrationNumber ?? '—'}</p>
        </div>
      ),
    },
    {
      key: 'status',
      header: 'Status',
      cell: (r) => <StatusBadge status={r.status} />,
    },
    {
      key: 'approved',
      header: 'Approved',
      cell: (r) => <span className="text-xs">{formatDate(r.approvedAt)}</span>,
    },
    {
      key: 'actions',
      header: 'Actions',
      align: 'right',
      cell: (r) => (
        <div className="flex justify-end gap-1">
          {r.status === 'APPROVED' && (
            <Button
              size="sm"
              variant="ghost"
              onClick={() => suspend.mutate(r.id)}
              disabled={suspend.isPending}
            >
              <Power className="h-4 w-4 text-rose-600" />
              Suspend
            </Button>
          )}
          {r.status === 'SUSPENDED' && (
            <Button
              size="sm"
              variant="outline"
              onClick={() => reactivate.mutate(r.id)}
              disabled={reactivate.isPending}
            >
              <Play className="h-4 w-4 text-emerald-600" />
              Reactivate
            </Button>
          )}
        </div>
      ),
    },
  ];

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title="All firms"
        description="Manage every tenant workspace on Smart CA."
        actions={
          <Select
            value={status}
            onValueChange={(v) => {
              setStatus(v as TenantStatus | 'ALL');
              setPage(0);
            }}
          >
            <SelectTrigger className="w-44">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="ALL">All</SelectItem>
              <SelectItem value="PENDING">Pending</SelectItem>
              <SelectItem value="APPROVED">Approved</SelectItem>
              <SelectItem value="SUSPENDED">Suspended</SelectItem>
              <SelectItem value="REJECTED">Rejected</SelectItem>
            </SelectContent>
          </Select>
        }
      />
      <DataTable
        columns={columns}
        data={data?.content ?? []}
        loading={isLoading}
        page={data?.page ?? 0}
        totalPages={data?.totalPages ?? 1}
        onPageChange={setPage}
        rowKey={(r) => r.id}
      />
    </div>
  );
}
