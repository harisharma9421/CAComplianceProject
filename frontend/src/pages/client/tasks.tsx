import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { ListChecks } from 'lucide-react';
import { PageHeader } from '@/components/shared/page-header';
import { DataTable, type Column } from '@/components/shared/data-table';
import { StatusBadge } from '@/components/shared/status-badge';
import { Progress } from '@/components/ui/progress';
import { clientService } from '@/services/client.service';
import type { TaskResponse } from '@/types/api';
import { formatDate } from '@/utils/format';

export default function ClientTasks() {
  const [page, setPage] = useState(0);
  const { data, isLoading } = useQuery({
    queryKey: ['client', 'tasks', page],
    queryFn: () => clientService.myTasks({ page, size: 10, sort: 'createdAt,desc' }),
  });

  const columns: Column<TaskResponse>[] = [
    {
      key: 'title',
      header: 'Task',
      cell: (r) => (
        <div>
          <p className="font-medium">{r.title}</p>
          <p className="line-clamp-1 text-xs text-muted-foreground">{r.description ?? ''}</p>
        </div>
      ),
    },
    {
      key: 'priority',
      header: 'Priority',
      cell: (r) => <StatusBadge status={r.priority} />,
    },
    {
      key: 'due',
      header: 'Due',
      cell: (r) => <span className="text-xs">{formatDate(r.dueDate)}</span>,
    },
    {
      key: 'progress',
      header: 'Progress',
      cell: (r) => (
        <div className="flex w-36 items-center gap-2">
          <Progress value={r.progressPercent ?? 0} className="h-1.5" />
          <span className="text-xs font-medium text-muted-foreground">
            {r.progressPercent ?? 0}%
          </span>
        </div>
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
        title="My tasks"
        description="Track every task your firms are working on for you."
      />
      <DataTable
        columns={columns}
        data={data?.content ?? []}
        loading={isLoading}
        empty={
          <div className="flex flex-col items-center gap-2 py-10">
            <ListChecks className="h-8 w-8 text-muted-foreground" />
            No tasks yet.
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
