import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Users } from 'lucide-react';
import { Avatar, AvatarFallback } from '@/components/ui/avatar';
import { Badge } from '@/components/ui/badge';
import { PageHeader } from '@/components/shared/page-header';
import { DataTable, type Column } from '@/components/shared/data-table';
import { firmService } from '@/services/firm.service';
import type { ClientResponse } from '@/types/api';
import { formatDate, initials } from '@/utils/format';

export default function FirmClients() {
  const [page, setPage] = useState(0);
  const { data, isLoading } = useQuery({
    queryKey: ['firm', 'clients', page],
    queryFn: () => firmService.clients({ page, size: 10, sort: 'createdAt,desc' }),
  });

  const columns: Column<ClientResponse>[] = [
    {
      key: 'name',
      header: 'Client',
      cell: (r) => (
        <div className="flex items-center gap-3">
          <Avatar className="h-9 w-9">
            <AvatarFallback>{initials(r.fullName)}</AvatarFallback>
          </Avatar>
          <div>
            <p className="font-medium">{r.fullName}</p>
            <p className="text-xs text-muted-foreground">{r.email}</p>
          </div>
        </div>
      ),
    },
    {
      key: 'phone',
      header: 'Phone',
      cell: (r) => <span className="text-sm text-muted-foreground">{r.phone ?? '—'}</span>,
    },
    {
      key: 'business',
      header: 'Business',
      cell: (r) => (
        <div className="text-sm">
          <p>{r.businessName ?? '—'}</p>
          <p className="text-xs text-muted-foreground">{r.businessType ?? ''}</p>
        </div>
      ),
    },
    {
      key: 'pan',
      header: 'PAN',
      cell: (r) => <span className="font-mono text-xs">{r.panNumber ?? '—'}</span>,
    },
    {
      key: 'status',
      header: 'Status',
      cell: (r) => (
        <Badge variant={r.active ? 'success' : 'secondary'}>
          {r.active ? 'Active' : 'Inactive'}
        </Badge>
      ),
    },
    {
      key: 'joined',
      header: 'Joined',
      cell: (r) => <span className="text-xs text-muted-foreground">{formatDate(r.createdAt)}</span>,
    },
  ];

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title="Clients"
        description="Every client linked to your firm."
      />
      <DataTable
        columns={columns}
        data={data?.content ?? []}
        loading={isLoading}
        empty={
          <div className="flex flex-col items-center gap-2 py-10">
            <Users className="h-8 w-8 text-muted-foreground" />
            No clients linked yet.
          </div>
        }
        page={data?.page ?? 0}
        totalPages={data?.totalPages ?? 1}
        onPageChange={setPage}
        rowKey={(r) => r.userId}
      />
    </div>
  );
}
