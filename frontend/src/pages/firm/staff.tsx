import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';
import { Plus, Trash2, Users } from 'lucide-react';
import { Avatar, AvatarFallback } from '@/components/ui/avatar';
import { Badge } from '@/components/ui/badge';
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
import { FormField } from '@/components/ui/form-field';
import { PageHeader } from '@/components/shared/page-header';
import { DataTable, type Column } from '@/components/shared/data-table';
import { firmService } from '@/services/firm.service';
import type { UserResponse } from '@/types/api';
import { formatDate, initials, titleCase } from '@/utils/format';

const schema = z.object({
  fullName: z.string().min(2).max(200),
  email: z.string().email().max(150),
  password: z.string().min(8).max(100),
  phone: z.string().max(20).optional().or(z.literal('')),
});
type FormValues = z.infer<typeof schema>;

export default function FirmStaff() {
  const qc = useQueryClient();
  const [page, setPage] = useState(0);
  const [open, setOpen] = useState(false);

  const { data, isLoading } = useQuery({
    queryKey: ['firm', 'staff', page],
    queryFn: () => firmService.staff({ page, size: 10, sort: 'createdAt,desc' }),
  });

  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { fullName: '', email: '', password: '', phone: '' },
  });

  const create = useMutation({
    mutationFn: (v: FormValues) =>
      firmService.createStaff({
        fullName: v.fullName,
        email: v.email,
        password: v.password,
        phone: v.phone || undefined,
      }),
    onSuccess: () => {
      toast.success('Staff member added');
      form.reset();
      setOpen(false);
      qc.invalidateQueries({ queryKey: ['firm', 'staff'] });
    },
  });

  const deactivate = useMutation({
    mutationFn: (id: string) => firmService.deactivateStaff(id),
    onSuccess: () => {
      toast.success('Staff deactivated');
      qc.invalidateQueries({ queryKey: ['firm', 'staff'] });
    },
  });

  const columns: Column<UserResponse>[] = [
    {
      key: 'name',
      header: 'Member',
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
      key: 'role',
      header: 'Role',
      cell: (r) => <Badge variant="default">{titleCase(r.role)}</Badge>,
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
      cell: (r) => <span className="text-xs">{formatDate(r.createdAt)}</span>,
    },
    {
      key: 'actions',
      header: '',
      align: 'right',
      cell: (r) => (
        <Button
          size="sm"
          variant="ghost"
          onClick={() => deactivate.mutate(r.id)}
          disabled={!r.active || deactivate.isPending}
        >
          <Trash2 className="h-4 w-4 text-rose-600" />
        </Button>
      ),
    },
  ];

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title="Staff"
        description="Invite team members to your firm."
        actions={
          <Dialog open={open} onOpenChange={setOpen}>
            <DialogTrigger asChild>
              <Button variant="gradient">
                <Plus className="h-4 w-4" /> Invite staff
              </Button>
            </DialogTrigger>
            <DialogContent>
              <DialogHeader>
                <DialogTitle>Add staff member</DialogTitle>
              </DialogHeader>
              <form
                onSubmit={form.handleSubmit((v) => create.mutate(v))}
                className="flex flex-col gap-4"
              >
                <FormField
                  label="Full name"
                  required
                  error={form.formState.errors.fullName?.message}
                >
                  <Input {...form.register('fullName')} />
                </FormField>
                <FormField
                  label="Email"
                  required
                  error={form.formState.errors.email?.message}
                >
                  <Input type="email" {...form.register('email')} />
                </FormField>
                <FormField
                  label="Temporary password"
                  required
                  error={form.formState.errors.password?.message}
                >
                  <Input type="password" {...form.register('password')} />
                </FormField>
                <FormField label="Phone" error={form.formState.errors.phone?.message}>
                  <Input {...form.register('phone')} />
                </FormField>
                <DialogFooter>
                  <Button type="button" variant="ghost" onClick={() => setOpen(false)}>
                    Cancel
                  </Button>
                  <Button type="submit" variant="gradient" disabled={create.isPending}>
                    {create.isPending ? 'Inviting…' : 'Add member'}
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
            <Users className="h-8 w-8 text-muted-foreground" />
            No staff members yet.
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
