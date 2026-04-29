import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { ClipboardList, Plus } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { PageHeader } from '@/components/shared/page-header';
import { DataTable, type Column } from '@/components/shared/data-table';
import { StatusBadge } from '@/components/shared/status-badge';
import { workflowService } from '@/services/workflow.service';
import { formatDate } from '@/utils/format';
import type { ClientServiceRequestResponse } from '@/types/api';

export default function ClientRequests() {
  const [page, setPage] = useState(0);

  const { data, isLoading } = useQuery({
    queryKey: ['workflow', 'my-requests', page],
    queryFn: () => workflowService.myRequests({ page, size: 10, sort: 'createdAt,desc' }),
  });

  const columns: Column<ClientServiceRequestResponse>[] = [
    {
      key: 'service',
      header: 'Service',
      cell: (r) => (
        <div className="min-w-0">
          <p className="truncate font-medium">{r.serviceName}</p>
          <p className="truncate text-xs text-muted-foreground">{r.tenantName ?? '—'}</p>
        </div>
      ),
    },
    {
      key: 'progress',
      header: 'Checklist',
      cell: (r) => (
        <span className="font-mono text-xs text-muted-foreground">
          {r.completedRequired}/{r.totalRequired}
        </span>
      ),
    },
    {
      key: 'status',
      header: 'Status',
      cell: (r) => <StatusBadge status={r.status} />,
    },
    {
      key: 'created',
      header: 'Created',
      cell: (r) => (
        <span className="text-xs text-muted-foreground">{formatDate(r.createdAt)}</span>
      ),
    },
    {
      key: 'actions',
      header: '',
      align: 'right',
      cell: (r) => (
        <Button asChild size="sm" variant="ghost">
          <Link to={`/client/requests/${r.id}`}>Open</Link>
        </Button>
      ),
    },
  ];

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title="My service requests"
        description="Track the checklist and status of every service you've engaged a firm for."
        actions={
          <Button asChild variant="gradient">
            <Link to="/client/requests/new">
              <Plus className="h-4 w-4" /> New request
            </Link>
          </Button>
        }
      />
      <DataTable
        columns={columns}
        data={data?.content ?? []}
        loading={isLoading}
        empty={
          <div className="flex flex-col items-center gap-2 py-10">
            <ClipboardList className="h-8 w-8 text-muted-foreground" />
            No requests yet. Start one to see the checklist.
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
