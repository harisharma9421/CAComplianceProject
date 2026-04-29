import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Receipt } from 'lucide-react';
import { PageHeader } from '@/components/shared/page-header';
import { DataTable, type Column } from '@/components/shared/data-table';
import { StatusBadge } from '@/components/shared/status-badge';
import { clientService } from '@/services/client.service';
import type { FilingResponse } from '@/types/api';
import { formatDate } from '@/utils/format';

export default function ClientFilings() {
  const [page, setPage] = useState(0);
  const { data, isLoading } = useQuery({
    queryKey: ['client', 'filings', page],
    queryFn: () => clientService.myFilings({ page, size: 10, sort: 'createdAt,desc' }),
  });

  const columns: Column<FilingResponse>[] = [
    {
      key: 'ref',
      header: 'Reference',
      cell: (r) => (
        <div>
          <p className="font-medium">{r.filingType}</p>
          <p className="font-mono text-xs text-muted-foreground">
            {r.referenceNumber ?? '—'}
          </p>
        </div>
      ),
    },
    {
      key: 'firm',
      header: 'Firm',
      cell: (r) => <span className="text-sm">{r.clientName ?? '—'}</span>,
    },
    {
      key: 'period',
      header: 'Period / FY',
      cell: (r) => (
        <div className="text-xs text-muted-foreground">
          <p>{r.period ?? '—'}</p>
          <p>{r.financialYear ?? '—'}</p>
        </div>
      ),
    },
    {
      key: 'due',
      header: 'Due',
      cell: (r) => <span className="text-xs">{formatDate(r.dueDate)}</span>,
    },
    {
      key: 'ack',
      header: 'Acknowledgement',
      cell: (r) => (
        <span className="font-mono text-xs">{r.acknowledgementNumber ?? '—'}</span>
      ),
    },
    {
      key: 'status',
      header: 'Status',
      cell: (r) => <StatusBadge status={r.status} />,
    },
  ];

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title="My filings"
        description="Every compliance filing initiated for you."
      />
      <DataTable
        columns={columns}
        data={data?.content ?? []}
        loading={isLoading}
        empty={
          <div className="flex flex-col items-center gap-2 py-10">
            <Receipt className="h-8 w-8 text-muted-foreground" />
            No filings yet.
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
