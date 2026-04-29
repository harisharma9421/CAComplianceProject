import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import { CheckCircle2, Eye, Handshake, XCircle } from 'lucide-react';
import { Button } from '@/components/ui/button';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Textarea } from '@/components/ui/textarea';
import { PageHeader } from '@/components/shared/page-header';
import { DataTable, type Column } from '@/components/shared/data-table';
import { StatusBadge } from '@/components/shared/status-badge';
import { superAdminService } from '@/services/super-admin.service';
import type { FirmRegistrationResponse, RegistrationStatus, UUID } from '@/types/api';
import { formatDateTime } from '@/utils/format';

export default function AdminRegistrations() {
  const [status, setStatus] = useState<RegistrationStatus | 'ALL'>('PENDING');
  const [page, setPage] = useState(0);
  const [detail, setDetail] = useState<FirmRegistrationResponse | null>(null);
  const [rejectFor, setRejectFor] = useState<FirmRegistrationResponse | null>(null);
  const [reason, setReason] = useState('');
  const qc = useQueryClient();

  const statusParam = status === 'ALL' ? undefined : status;

  const { data, isLoading } = useQuery({
    queryKey: ['super-admin', 'registrations', status, page],
    queryFn: () =>
      superAdminService.registrations(statusParam, { page, size: 10, sort: 'createdAt,desc' }),
  });

  const approve = useMutation({
    mutationFn: (id: UUID) => superAdminService.approveRegistration(id),
    onSuccess: () => {
      toast.success('Firm approved');
      qc.invalidateQueries({ queryKey: ['super-admin'] });
    },
  });

  const reject = useMutation({
    mutationFn: (id: UUID) =>
      superAdminService.rejectRegistration(id, { rejectionReason: reason || undefined }),
    onSuccess: () => {
      toast.success('Firm rejected');
      setRejectFor(null);
      setReason('');
      qc.invalidateQueries({ queryKey: ['super-admin'] });
    },
  });

  const columns: Column<FirmRegistrationResponse>[] = [
    {
      key: 'firm',
      header: 'Firm',
      cell: (r) => (
        <div>
          <p className="font-medium">{r.firmName}</p>
          <p className="text-xs text-muted-foreground">{r.firmEmail}</p>
        </div>
      ),
    },
    {
      key: 'admin',
      header: 'Admin',
      cell: (r) => (
        <div>
          <p className="font-medium">{r.adminFullName}</p>
          <p className="text-xs text-muted-foreground">{r.adminEmail}</p>
        </div>
      ),
    },
    {
      key: 'location',
      header: 'Location',
      cell: (r) => (
        <span className="text-sm text-muted-foreground">
          {[r.city, r.state, r.country].filter(Boolean).join(', ') || '—'}
        </span>
      ),
    },
    {
      key: 'status',
      header: 'Status',
      cell: (r) => <StatusBadge status={r.status} />,
    },
    {
      key: 'createdAt',
      header: 'Submitted',
      cell: (r) => <span className="text-xs text-muted-foreground">{formatDateTime(r.createdAt)}</span>,
    },
    {
      key: 'actions',
      header: 'Actions',
      align: 'right',
      cell: (r) => (
        <div className="flex items-center justify-end gap-1">
          <Button variant="ghost" size="sm" onClick={() => setDetail(r)}>
            <Eye className="h-4 w-4" /> View
          </Button>
          {r.status === 'PENDING' && (
            <>
              <Button
                size="sm"
                variant="outline"
                onClick={() => approve.mutate(r.id)}
                disabled={approve.isPending}
              >
                <CheckCircle2 className="h-4 w-4 text-emerald-600" />
                Approve
              </Button>
              <Button size="sm" variant="ghost" onClick={() => setRejectFor(r)}>
                <XCircle className="h-4 w-4 text-rose-600" />
                Reject
              </Button>
            </>
          )}
        </div>
      ),
    },
  ];

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title="Firm registration requests"
        description="Review and approve new firms joining the platform."
        actions={
          <Select
            value={status}
            onValueChange={(v) => {
              setStatus(v as RegistrationStatus | 'ALL');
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
              <SelectItem value="REJECTED">Rejected</SelectItem>
            </SelectContent>
          </Select>
        }
      />

      <DataTable
        columns={columns}
        data={data?.content ?? []}
        loading={isLoading}
        empty={
          <div className="flex flex-col items-center gap-2 py-10">
            <Handshake className="h-8 w-8 text-muted-foreground" />
            <p>No registrations here yet.</p>
          </div>
        }
        page={data?.page ?? 0}
        totalPages={data?.totalPages ?? 1}
        onPageChange={setPage}
        rowKey={(r) => r.id}
      />

      {/* Detail dialog */}
      <Dialog open={!!detail} onOpenChange={(o) => !o && setDetail(null)}>
        <DialogContent className="max-w-2xl">
          <DialogHeader>
            <DialogTitle>{detail?.firmName}</DialogTitle>
            <DialogDescription>Firm registration details</DialogDescription>
          </DialogHeader>
          <div className="grid gap-3 text-sm">
            <DetailRow label="Firm email" value={detail?.firmEmail} />
            <DetailRow label="Firm phone" value={detail?.firmPhone} />
            <DetailRow label="Admin" value={`${detail?.adminFullName} (${detail?.adminEmail})`} />
            <DetailRow label="Registration #" value={detail?.registrationNumber} />
            <DetailRow label="GST number" value={detail?.gstNumber} />
            <DetailRow label="Website" value={detail?.website} />
            <DetailRow
              label="Address"
              value={[detail?.address, detail?.city, detail?.state, detail?.country, detail?.postalCode]
                .filter(Boolean)
                .join(', ')}
            />
            <DetailRow
              label="Status"
              value={<StatusBadge status={detail?.status ?? 'PENDING'} />}
            />
            {detail?.rejectionReason && (
              <DetailRow label="Rejection reason" value={detail.rejectionReason} />
            )}
          </div>
        </DialogContent>
      </Dialog>

      {/* Reject dialog */}
      <Dialog open={!!rejectFor} onOpenChange={(o) => !o && setRejectFor(null)}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Reject {rejectFor?.firmName}</DialogTitle>
            <DialogDescription>
              Provide an optional reason. The admin will be notified.
            </DialogDescription>
          </DialogHeader>
          <Textarea
            value={reason}
            onChange={(e) => setReason(e.target.value)}
            placeholder="Reason (optional)"
            rows={4}
          />
          <DialogFooter>
            <Button variant="ghost" onClick={() => setRejectFor(null)}>
              Cancel
            </Button>
            <Button
              variant="destructive"
              onClick={() => rejectFor && reject.mutate(rejectFor.id)}
              disabled={reject.isPending}
            >
              Reject firm
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}

function DetailRow({
  label,
  value,
}: {
  label: string;
  value?: React.ReactNode;
}) {
  return (
    <div className="grid grid-cols-3 items-start gap-3 border-b border-border/30 pb-2 last:border-0">
      <span className="text-xs font-semibold uppercase tracking-wider text-muted-foreground">
        {label}
      </span>
      <span className="col-span-2">{value || '—'}</span>
    </div>
  );
}
