import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';
import { ListChecks, Plus } from 'lucide-react';
import { Button } from '@/components/ui/button';
import {
  Dialog,
  DialogContent,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import { Input } from '@/components/ui/input';
import { Textarea } from '@/components/ui/textarea';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { FormField } from '@/components/ui/form-field';
import { Progress } from '@/components/ui/progress';
import { PageHeader } from '@/components/shared/page-header';
import { DataTable, type Column } from '@/components/shared/data-table';
import { StatusBadge } from '@/components/shared/status-badge';
import { firmService } from '@/services/firm.service';
import type { Priority, TaskResponse, TaskStatus } from '@/types/api';
import { formatDate, titleCase } from '@/utils/format';

const PRIORITIES: Priority[] = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'];
const TASK_STATUSES: TaskStatus[] = [
  'PENDING',
  'IN_PROGRESS',
  'UNDER_REVIEW',
  'COMPLETED',
  'CANCELLED',
  'OVERDUE',
];

const createSchema = z.object({
  clientUserId: z.string().uuid('Pick a client'),
  title: z.string().min(2).max(250),
  description: z.string().max(2000).optional().or(z.literal('')),
  priority: z.enum(['LOW', 'MEDIUM', 'HIGH', 'CRITICAL']),
  dueDate: z.string().optional().or(z.literal('')),
});
type CreateValues = z.infer<typeof createSchema>;

export default function FirmTasks() {
  const qc = useQueryClient();
  const [status, setStatus] = useState<TaskStatus | 'ALL'>('ALL');
  const [page, setPage] = useState(0);
  const [open, setOpen] = useState(false);

  const param = status === 'ALL' ? undefined : status;

  const { data, isLoading } = useQuery({
    queryKey: ['firm', 'tasks', status, page],
    queryFn: () => firmService.tasks({ page, size: 10, sort: 'createdAt,desc' }, param),
  });

  const { data: clients } = useQuery({
    queryKey: ['firm', 'clients-all'],
    queryFn: () => firmService.clients({ page: 0, size: 100 }),
  });

  const form = useForm<CreateValues>({
    resolver: zodResolver(createSchema),
    defaultValues: { clientUserId: '', title: '', description: '', priority: 'MEDIUM', dueDate: '' },
  });

  const create = useMutation({
    mutationFn: (v: CreateValues) =>
      firmService.createTask({
        clientUserId: v.clientUserId,
        title: v.title,
        description: v.description || undefined,
        priority: v.priority,
        dueDate: v.dueDate || undefined,
      }),
    onSuccess: () => {
      toast.success('Task created');
      setOpen(false);
      form.reset();
      qc.invalidateQueries({ queryKey: ['firm', 'tasks'] });
    },
  });

  const update = useMutation({
    mutationFn: ({ id, status }: { id: string; status: TaskStatus }) =>
      firmService.updateTask(id, { status }),
    onSuccess: () => {
      toast.success('Task updated');
      qc.invalidateQueries({ queryKey: ['firm', 'tasks'] });
    },
  });

  const columns: Column<TaskResponse>[] = [
    {
      key: 'title',
      header: 'Task',
      cell: (r) => (
        <div>
          <p className="font-medium">{r.title}</p>
          <p className="text-xs text-muted-foreground">{r.clientName}</p>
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
      cell: (r) => (
        <Select
          value={r.status}
          onValueChange={(v) => update.mutate({ id: r.id, status: v as TaskStatus })}
        >
          <SelectTrigger className="h-8 w-36 text-xs">
            <SelectValue />
          </SelectTrigger>
          <SelectContent>
            {TASK_STATUSES.map((s) => (
              <SelectItem key={s} value={s}>
                {titleCase(s)}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
      ),
    },
  ];

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title="Tasks"
        description="Assign, track, and complete client work across the firm."
        actions={
          <div className="flex items-center gap-2">
            <Select
              value={status}
              onValueChange={(v) => {
                setStatus(v as TaskStatus | 'ALL');
                setPage(0);
              }}
            >
              <SelectTrigger className="w-40">
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="ALL">All statuses</SelectItem>
                {TASK_STATUSES.map((s) => (
                  <SelectItem key={s} value={s}>
                    {titleCase(s)}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>

            <Dialog open={open} onOpenChange={setOpen}>
              <DialogTrigger asChild>
                <Button variant="gradient">
                  <Plus className="h-4 w-4" />
                  New task
                </Button>
              </DialogTrigger>
              <DialogContent>
                <DialogHeader>
                  <DialogTitle>Create task</DialogTitle>
                </DialogHeader>
                <form
                  onSubmit={form.handleSubmit((v) => create.mutate(v))}
                  className="flex flex-col gap-4"
                >
                  <FormField
                    label="Client"
                    required
                    error={form.formState.errors.clientUserId?.message}
                  >
                    <Select
                      value={form.watch('clientUserId')}
                      onValueChange={(v) => form.setValue('clientUserId', v)}
                    >
                      <SelectTrigger>
                        <SelectValue placeholder="Select client" />
                      </SelectTrigger>
                      <SelectContent>
                        {(clients?.content ?? []).map((c) => (
                          <SelectItem key={c.userId} value={c.userId}>
                            {c.fullName}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                  </FormField>
                  <FormField
                    label="Title"
                    required
                    error={form.formState.errors.title?.message}
                  >
                    <Input {...form.register('title')} placeholder="File Q2 GST return" />
                  </FormField>
                  <FormField
                    label="Description"
                    error={form.formState.errors.description?.message}
                  >
                    <Textarea rows={3} {...form.register('description')} />
                  </FormField>
                  <div className="grid grid-cols-2 gap-3">
                    <FormField
                      label="Priority"
                      required
                      error={form.formState.errors.priority?.message}
                    >
                      <Select
                        value={form.watch('priority')}
                        onValueChange={(v) => form.setValue('priority', v as Priority)}
                      >
                        <SelectTrigger>
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          {PRIORITIES.map((p) => (
                            <SelectItem key={p} value={p}>
                              {titleCase(p)}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                    </FormField>
                    <FormField
                      label="Due date"
                      error={form.formState.errors.dueDate?.message}
                    >
                      <Input type="date" {...form.register('dueDate')} />
                    </FormField>
                  </div>
                  <DialogFooter>
                    <Button variant="ghost" type="button" onClick={() => setOpen(false)}>
                      Cancel
                    </Button>
                    <Button type="submit" variant="gradient" disabled={create.isPending}>
                      {create.isPending ? 'Creating…' : 'Create task'}
                    </Button>
                  </DialogFooter>
                </form>
              </DialogContent>
            </Dialog>
          </div>
        }
      />

      <DataTable
        columns={columns}
        data={data?.content ?? []}
        loading={isLoading}
        empty={
          <div className="flex flex-col items-center gap-2 py-10">
            <ListChecks className="h-8 w-8 text-muted-foreground" />
            No tasks yet. Create one to get started.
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
