import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import { ArrowUpRight, FileText } from 'lucide-react';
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
import { firmService } from '@/services/firm.service';
import type { DocumentResponse, DocumentStatus, UUID } from '@/types/api';
import { formatBytes, formatDate, titleCase } from '@/utils/format';

const STATUSES: DocumentStatus[] = [
  'UPLOADED',
  'UNDER_REVIEW',
  'APPROVED',
  'REJECTED',
  'ARCHIVED',
];

export default function FirmDocuments() {
  const [page, setPage] = useState(0);
  const qc = useQueryClient();

  const { data, isLoading } = useQuery({
    queryKey: ['firm', 'documents', page],
    queryFn: () => firmService.documents({ page, size: 10, sort: 'createdAt,desc' }),
  });

  const update = useMutation({
    mutationFn: ({ id, status }: { id: UUID; status: DocumentStatus }) =>
      firmService.updateDocumentStatus(id, status),
    onSuccess: () => {
      toast.success('Document status updated');
      qc.invalidateQueries({ queryKey: ['firm', 'documents'] });
    },
  });

  const columns: Column<DocumentResponse>[] = [
    {
      key: 'doc',
      header: 'Document',
      cell: (r) => (
        <div className="flex items-start gap-3">
          <div className="mt-0.5 flex h-9 w-9 items-center justify-center rounded-lg bg-primary/10 text-primary">
            <FileText className="h-4 w-4" />
          </div>
          <div className="min-w-0">
            <p className="truncate font-medium">{r.title}</p>
            <p className="truncate text-xs text-muted-foreground">{r.originalFilename}</p>
          </div>
        </div>
      ),
    },
    {
      key: 'client',
      header: 'Client',
      cell: (r) => <span className="text-sm">{r.clientName ?? '—'}</span>,
    },
    {
      key: 'service',
      header: 'Service',
      cell: (r) => (
        <span className="text-sm text-muted-foreground">{r.serviceName ?? '—'}</span>
      ),
    },
    {
      key: 'size',
      header: 'Size',
      cell: (r) => <span className="font-mono text-xs">{formatBytes(r.fileSize)}</span>,
    },
    {
      key: 'status',
      header: 'Status',
      cell: (r) => <StatusBadge status={r.status} />,
    },
    {
      key: 'uploaded',
      header: 'Uploaded',
      cell: (r) => <span className="text-xs text-muted-foreground">{formatDate(r.createdAt)}</span>,
    },
    {
      key: 'actions',
      header: 'Action',
      align: 'right',
      cell: (r) => (
        <div className="flex items-center justify-end gap-2">
          <Select
            value={r.status}
            onValueChange={(v) => update.mutate({ id: r.id, status: v as DocumentStatus })}
          >
            <SelectTrigger className="h-8 w-36 text-xs">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              {STATUSES.map((s) => (
                <SelectItem key={s} value={s}>
                  {titleCase(s)}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
          <Button asChild size="sm" variant="outline">
            <Link to={`/firm/documents/${r.id}`}>
              <ArrowUpRight className="h-3.5 w-3.5" />
              Open
            </Link>
          </Button>
        </div>
      ),
    },
  ];

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title="Documents"
        description="All documents uploaded by clients — review and update status."
      />
      <DataTable
        columns={columns}
        data={data?.content ?? []}
        loading={isLoading}
        empty={
          <div className="flex flex-col items-center gap-2 py-10">
            <FileText className="h-8 w-8 text-muted-foreground" />
            No documents uploaded yet.
          </div>
        }
        page={data?.page ?? 0}
        totalPages={data?.totalPages ?? 1}
        onPageChange={setPage}
        rowKey={(r) => r.id}
      />
    </div>
  );
}
