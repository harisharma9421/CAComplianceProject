import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';
import { Plus, Receipt, Send } from 'lucide-react';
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
import { PageHeader } from '@/components/shared/page-header';
import { DataTable, type Column } from '@/components/shared/data-table';
import { StatusBadge } from '@/components/shared/status-badge';
import { firmService } from '@/services/firm.service';
import type { FilingResponse, UUID } from '@/types/api';
import { formatDate } from '@/utils/format';

const schema = z.object({
  clientUserId: z.string().uuid('Pick a client'),
  filingType: z.string().min(1, 'Filing type is required'),
  period: z.string().optional().or(z.literal('')),
  financialYear: z.string().optional().or(z.literal('')),
  dueDate: z.string().optional().or(z.literal('')),
  remarks: z.string().optional().or(z.literal('')),
});

type FormValues = z.infer<typeof schema>;

export default function FirmFilings() {
  const qc = useQueryClient();
  const [page, setPage] = useState(0);
  const [open, setOpen] = useState(false);
  const [ackFor, setAckFor] = useState<FilingResponse | null>(null);
  const [ackNumber, setAckNumber] = useState('');

  const { data, isLoading } = useQuery({
    queryKey: ['firm', 'filings', page],
    queryFn: () => firmService.filings({ page, size: 10, sort: 'createdAt,desc' }),
  });
  const { data: clients } = useQuery({
    queryKey: ['firm', 'clients-all'],
    queryFn: () => firmService.clients({ page: 0, size: 100 }),
  });

  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      clientUserId: '',
      filingType: '',
      period: '',
      financialYear: '',
      dueDate: '',
      remarks: '',
    },
  });

  const create = useMutation({
    mutationFn: (v: FormValues) =>
      firmService.createFiling({
        clientUserId: v.clientUserId,
        filingType: v.filingType,
        period: v.period || undefined,
        financialYear: v.financialYear || undefined,
        dueDate: v.dueDate || undefined,
        remarks: v.remarks || undefined,
      }),
    onSuccess: () => {
      toast.success('Filing created');
      setOpen(false);
      form.reset();
      qc.invalidateQueries({ queryKey: ['firm', 'filings'] });
    },
  });

  const submit = useMutation({
    mutationFn: ({ id, ack }: { id: UUID; ack: string }) => firmService.submitFiling(id, ack),
    onSuccess: () => {
      toast.success('Filing submitted');
      setAckFor(null);
      setAckNumber('');
      qc.invalidateQueries({ queryKey: ['firm', 'filings'] });
    },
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
      key: 'client',
      header: 'Client',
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
      key: 'status',
      header: 'Status',
      cell: (r) => <StatusBadge status={r.status} />,
    },
    {
      key: 'actions',
      header: '',
      align: 'right',
      cell: (r) =>
        r.status === 'DRAFT' ? (
          <Button
            size="sm"
            variant="outline"
            onClick={() => {
              setAckFor(r);
              setAckNumber('');
            }}
          >
            <Send className="h-3.5 w-3.5" /> Submit
          </Button>
        ) : null,
    },
  ];

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title="Filings"
        description="Manage compliance filings for every client."
        actions={
          <Dialog open={open} onOpenChange={setOpen}>
            <DialogTrigger asChild>
              <Button variant="gradient">
                <Plus className="h-4 w-4" /> New filing
              </Button>
            </DialogTrigger>
            <DialogContent>
              <DialogHeader>
                <DialogTitle>Create filing</DialogTitle>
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
                  label="Filing type"
                  required
                  error={form.formState.errors.filingType?.message}
                >
                  <Input placeholder="GSTR-3B" {...form.register('filingType')} />
                </FormField>
                <div className="grid grid-cols-2 gap-3">
                  <FormField label="Period" error={form.formState.errors.period?.message}>
                    <Input placeholder="Q2" {...form.register('period')} />
                  </FormField>
                  <FormField
                    label="Financial year"
                    error={form.formState.errors.financialYear?.message}
                  >
                    <Input placeholder="2025-26" {...form.register('financialYear')} />
                  </FormField>
                </div>
                <FormField label="Due date" error={form.formState.errors.dueDate?.message}>
                  <Input type="date" {...form.register('dueDate')} />
                </FormField>
                <FormField label="Remarks" error={form.formState.errors.remarks?.message}>
                  <Textarea rows={3} {...form.register('remarks')} />
                </FormField>
                <DialogFooter>
                  <Button type="button" variant="ghost" onClick={() => setOpen(false)}>
                    Cancel
                  </Button>
                  <Button type="submit" variant="gradient" disabled={create.isPending}>
                    {create.isPending ? 'Creating…' : 'Create filing'}
                  </Button>
                </DialogFooter>
              </form>
            </DialogContent>
          </Dialog>
        }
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

      <Dialog open={!!ackFor} onOpenChange={(o) => !o && setAckFor(null)}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Submit filing</DialogTitle>
          </DialogHeader>
          <FormField label="Acknowledgement number" required>
            <Input
              value={ackNumber}
              onChange={(e) => setAckNumber(e.target.value)}
              placeholder="ACK123456"
            />
          </FormField>
          <DialogFooter>
            <Button variant="ghost" onClick={() => setAckFor(null)}>
              Cancel
            </Button>
            <Button
              variant="gradient"
              disabled={!ackNumber || submit.isPending}
              onClick={() => ackFor && submit.mutate({ id: ackFor.id, ack: ackNumber })}
            >
              {submit.isPending ? 'Submitting…' : 'Confirm submit'}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
