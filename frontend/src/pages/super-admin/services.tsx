import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';
import { Plus, Wrench } from 'lucide-react';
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
import { Switch } from '@/components/ui/switch';
import { FormField } from '@/components/ui/form-field';
import { Badge } from '@/components/ui/badge';
import { PageHeader } from '@/components/shared/page-header';
import { DataTable, type Column } from '@/components/shared/data-table';
import { publicService } from '@/services/public.service';
import { superAdminService } from '@/services/super-admin.service';
import type { ServiceCategory, ServiceResponse, UUID } from '@/types/api';
import { titleCase } from '@/utils/format';

const schema = z.object({
  code: z.string().min(1, 'Code is required').max(50),
  name: z.string().min(1, 'Name is required').max(150),
  description: z.string().max(1000).optional().or(z.literal('')),
  category: z.enum(
    [
      'TAXATION',
      'AUDIT',
      'COMPLIANCE',
      'REGISTRATION',
      'ADVISORY',
      'ACCOUNTING',
      'OTHER',
    ],
    { required_error: 'Category is required' },
  ),
});

type FormValues = z.infer<typeof schema>;

export default function AdminServices() {
  const qc = useQueryClient();
  const [open, setOpen] = useState(false);

  const { data, isLoading } = useQuery({
    queryKey: ['public', 'services'],
    queryFn: () => publicService.services(),
  });

  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { code: '', name: '', description: '', category: 'TAXATION' },
  });

  const createMutation = useMutation({
    mutationFn: (v: FormValues) =>
      superAdminService.createService({
        code: v.code,
        name: v.name,
        description: v.description || undefined,
        category: v.category as ServiceCategory,
      }),
    onSuccess: () => {
      toast.success('Service created');
      setOpen(false);
      form.reset();
      qc.invalidateQueries({ queryKey: ['public', 'services'] });
    },
  });

  const toggleMutation = useMutation({
    mutationFn: ({ id, active }: { id: UUID; active: boolean }) =>
      superAdminService.toggleService(id, active),
    onSuccess: () => {
      toast.success('Service updated');
      qc.invalidateQueries({ queryKey: ['public', 'services'] });
    },
  });

  const columns: Column<ServiceResponse>[] = [
    {
      key: 'service',
      header: 'Service',
      cell: (r) => (
        <div>
          <p className="font-medium">{r.name}</p>
          <p className="font-mono text-xs text-muted-foreground">{r.code}</p>
        </div>
      ),
    },
    {
      key: 'category',
      header: 'Category',
      cell: (r) => <Badge variant="accent">{titleCase(r.category)}</Badge>,
    },
    {
      key: 'description',
      header: 'Description',
      cell: (r) => (
        <span className="line-clamp-2 text-sm text-muted-foreground">{r.description ?? '—'}</span>
      ),
    },
    {
      key: 'active',
      header: 'Active',
      align: 'right',
      cell: (r) => (
        <Switch
          checked={r.active}
          onCheckedChange={(v) => toggleMutation.mutate({ id: r.id, active: v })}
        />
      ),
    },
  ];

  const CATEGORIES: ServiceCategory[] = [
    'TAXATION',
    'AUDIT',
    'COMPLIANCE',
    'REGISTRATION',
    'ADVISORY',
    'ACCOUNTING',
    'OTHER',
  ];

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title="Service catalog"
        description="Master list of services that firms can offer."
        actions={
          <Dialog open={open} onOpenChange={setOpen}>
            <DialogTrigger asChild>
              <Button variant="gradient">
                <Plus className="h-4 w-4" /> New service
              </Button>
            </DialogTrigger>
            <DialogContent>
              <DialogHeader>
                <DialogTitle>Create master service</DialogTitle>
              </DialogHeader>
              <form
                onSubmit={form.handleSubmit((v) => createMutation.mutate(v))}
                className="flex flex-col gap-4"
              >
                <FormField
                  label="Code"
                  required
                  error={form.formState.errors.code?.message}
                >
                  <Input placeholder="SRV_INCOME_TAX" {...form.register('code')} />
                </FormField>
                <FormField
                  label="Name"
                  required
                  error={form.formState.errors.name?.message}
                >
                  <Input placeholder="Income tax filing" {...form.register('name')} />
                </FormField>
                <FormField
                  label="Category"
                  required
                  error={form.formState.errors.category?.message}
                >
                  <Select
                    value={form.watch('category')}
                    onValueChange={(v) => form.setValue('category', v as ServiceCategory)}
                  >
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      {CATEGORIES.map((c) => (
                        <SelectItem key={c} value={c}>
                          {titleCase(c)}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </FormField>
                <FormField label="Description" error={form.formState.errors.description?.message}>
                  <Textarea {...form.register('description')} rows={3} />
                </FormField>
                <DialogFooter>
                  <Button type="button" variant="ghost" onClick={() => setOpen(false)}>
                    Cancel
                  </Button>
                  <Button type="submit" variant="gradient" disabled={createMutation.isPending}>
                    {createMutation.isPending ? 'Saving…' : 'Create service'}
                  </Button>
                </DialogFooter>
              </form>
            </DialogContent>
          </Dialog>
        }
      />

      <DataTable
        columns={columns}
        data={data ?? []}
        loading={isLoading}
        empty={
          <div className="flex flex-col items-center gap-2 py-10">
            <Wrench className="h-8 w-8 text-muted-foreground" />
            No services yet.
          </div>
        }
        rowKey={(r) => r.id}
      />
    </div>
  );
}
