import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';
import { ArrowUpRight, CheckCircle2, FileText, UploadCloud } from 'lucide-react';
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
import { FileUpload } from '@/components/shared/file-upload';
import { PageHeader } from '@/components/shared/page-header';
import { DataTable, type Column } from '@/components/shared/data-table';
import { StatusBadge } from '@/components/shared/status-badge';
import { DocumentChecklist } from '@/components/shared/document-checklist';
import { clientService } from '@/services/client.service';
import { publicService } from '@/services/public.service';
import { workflowService } from '@/services/workflow.service';
import type { DocumentResponse, UUID } from '@/types/api';
import { formatBytes, formatDate } from '@/utils/format';
import { useAuth } from '@/hooks/use-auth';

const schema = z.object({
  tenantId: z.string().uuid('Select a firm'),
  title: z.string().min(2, 'Title is required').max(250),
  description: z.string().max(1000).optional().or(z.literal('')),
  serviceId: z.string().optional(),
});

type FormValues = z.infer<typeof schema>;

export default function ClientDocuments() {
  const qc = useQueryClient();
  const navigate = useNavigate();
  const { selectedFirmId } = useAuth();
  const [page, setPage] = useState(0);
  const [open, setOpen] = useState(false);
  const [file, setFile] = useState<File | null>(null);
  const [uploadingTemplateId, setUploadingTemplateId] = useState<UUID | null>(null);

  const meQuery = useQuery({
    queryKey: ['client', 'me'],
    queryFn: () => clientService.me(),
  });

  const { data: firms } = useQuery({
    queryKey: ['public', 'firms'],
    queryFn: () => publicService.approvedFirms(),
  });
  const linkedFirms = (firms ?? []).filter((f) =>
    (meQuery.data?.linkedFirmIds ?? []).includes(f.id),
  );

  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      tenantId: selectedFirmId ?? '',
      title: '',
      description: '',
      serviceId: '',
    },
  });

  const tenantId = form.watch('tenantId');
  const serviceId = form.watch('serviceId');

  const { data: firmServices } = useQuery({
    enabled: !!tenantId,
    queryKey: ['client', 'firm-services', tenantId],
    queryFn: () => clientService.firmServices(tenantId as UUID),
  });

  // ─── Service-driven checklist lookup ────────────────────────────────────
  // If the picked service has document templates defined, we switch the
  // dialog into "checklist mode": user uploads one file per slot instead of
  // a single generic file. No templates → original single-file flow.
  const templatesQuery = useQuery({
    enabled: !!serviceId,
    queryKey: ['workflow', 'templates', serviceId],
    queryFn: () => workflowService.listTemplates(serviceId as UUID),
  });
  const hasTemplates = (templatesQuery.data?.length ?? 0) > 0;

  // Resume (or create) the DRAFT service request for (client, firm, service).
  // The backend is idempotent — calling create repeatedly returns the same
  // DRAFT until it's submitted, so we can safely fire on dialog-open.
  const requestQuery = useQuery({
    enabled: !!tenantId && !!serviceId && hasTemplates && open,
    queryKey: ['workflow', 'draft-request', tenantId, serviceId],
    queryFn: () =>
      workflowService.createRequest({
        tenantId: tenantId as UUID,
        serviceId: serviceId as UUID,
      }),
  });
  const requestId = requestQuery.data?.id ?? null;

  // Checklist polls while OCR is active so "Uploaded" / status flips live.
  const checklistQuery = useQuery({
    enabled: !!requestId,
    queryKey: ['workflow', 'checklist', requestId],
    queryFn: () => workflowService.checklist(requestId as UUID),
    refetchInterval: (q) => {
      const items = q.state.data;
      if (!items) return false;
      const anyActive = items.some((i) => i.ocrStatus && i.ocrStatus !== 'APPROVED');
      return anyActive ? 4000 : false;
    },
  });

  const items = checklistQuery.data ?? requestQuery.data?.items ?? [];
  const progress = useMemo(() => {
    const required = items.filter((i) => i.required);
    if (required.length === 0) return { done: 0, total: 0, pct: 100 };
    const done = required.filter((i) => i.submitted).length;
    return { done, total: required.length, pct: Math.round((done * 100) / required.length) };
  }, [items]);

  // Reset local file when the mode switches to checklist, and clear uploading
  // indicator when dialog closes.
  useEffect(() => {
    if (hasTemplates) setFile(null);
  }, [hasTemplates]);
  useEffect(() => {
    if (!open) setUploadingTemplateId(null);
  }, [open]);

  const checklistUpload = useMutation({
    mutationFn: ({ templateId, file: f }: { templateId: UUID; file: File }) =>
      workflowService.uploadAgainstTemplate(requestId as UUID, templateId, f),
    onMutate: ({ templateId }) => setUploadingTemplateId(templateId),
    onSettled: () => setUploadingTemplateId(null),
    onSuccess: () => {
      toast.success('Uploaded — OCR started');
      qc.invalidateQueries({ queryKey: ['workflow', 'checklist', requestId] });
      qc.invalidateQueries({ queryKey: ['client', 'documents'] });
    },
  });

  const { data, isLoading } = useQuery({
    queryKey: ['client', 'documents', page],
    queryFn: () => clientService.myDocuments({ page, size: 10, sort: 'createdAt,desc' }),
  });

  // Generic (single-file) upload — used when no service selected or the
  // service has no template checklist.
  const upload = useMutation({
    mutationFn: async (v: FormValues) => {
      if (!file) throw new Error('Select a file');
      return clientService.uploadDocument(
        {
          tenantId: v.tenantId,
          title: v.title,
          description: v.description || undefined,
          serviceId: v.serviceId || undefined,
        },
        file,
      );
    },
    onSuccess: (doc) => {
      toast.success('Document uploaded — OCR started');
      setOpen(false);
      form.reset();
      setFile(null);
      qc.invalidateQueries({ queryKey: ['client', 'documents'] });
      navigate(`/client/documents/${doc.id}`);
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
      key: 'firm',
      header: 'Firm',
      cell: (r) => <span className="text-sm">{r.tenantName ?? '—'}</span>,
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
      header: '',
      align: 'right',
      cell: (r) => (
        <Button asChild size="sm" variant="ghost">
          <Link to={`/client/documents/${r.id}`} aria-label="Open document">
            <ArrowUpRight className="h-4 w-4" />
          </Link>
        </Button>
      ),
    },
  ];

  const canSubmitGeneric = !hasTemplates && !!file && !upload.isPending;
  const canClose = !checklistUpload.isPending;

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title="Documents"
        description="Upload documents to any firm you've linked."
        actions={
          <Dialog open={open} onOpenChange={setOpen}>
            <DialogTrigger asChild>
              <Button variant="gradient" disabled={linkedFirms.length === 0}>
                <UploadCloud className="h-4 w-4" /> Upload document
              </Button>
            </DialogTrigger>
            <DialogContent className="max-h-[90vh] overflow-y-auto">
              <DialogHeader>
                <DialogTitle>Upload new document</DialogTitle>
              </DialogHeader>
              <form
                onSubmit={form.handleSubmit((v) => {
                  if (hasTemplates) return; // checklist mode handles upload per-row
                  upload.mutate(v);
                })}
                className="flex flex-col gap-4"
              >
                <FormField
                  label="Firm"
                  required
                  error={form.formState.errors.tenantId?.message}
                >
                  <Select
                    value={form.watch('tenantId')}
                    onValueChange={(v) => form.setValue('tenantId', v)}
                  >
                    <SelectTrigger>
                      <SelectValue placeholder="Select firm" />
                    </SelectTrigger>
                    <SelectContent>
                      {linkedFirms.map((f) => (
                        <SelectItem key={f.id} value={f.id}>
                          {f.firmName}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </FormField>

                {/* Title + Description only apply in generic single-file mode. */}
                {!hasTemplates && (
                  <>
                    <FormField
                      label="Title"
                      required
                      error={form.formState.errors.title?.message}
                    >
                      <Input {...form.register('title')} placeholder="Q2 Bank statement" />
                    </FormField>
                    <FormField
                      label="Description"
                      error={form.formState.errors.description?.message}
                    >
                      <Textarea rows={3} {...form.register('description')} />
                    </FormField>
                  </>
                )}

                <FormField label="Related service">
                  <Select
                    value={form.watch('serviceId') || ''}
                    onValueChange={(v) => form.setValue('serviceId', v)}
                    disabled={!tenantId}
                  >
                    <SelectTrigger>
                      <SelectValue placeholder={tenantId ? 'Select service' : 'Pick a firm first'} />
                    </SelectTrigger>
                    <SelectContent>
                      {(firmServices ?? [])
                        .filter((s) => s.offered)
                        .map((s) => (
                          <SelectItem key={s.serviceId} value={s.serviceId}>
                            {s.name}
                          </SelectItem>
                        ))}
                    </SelectContent>
                  </Select>
                </FormField>

                {/* ─── Checklist mode (service has templates) ─────────── */}
                {hasTemplates && (
                  <div className="flex flex-col gap-3 rounded-xl border border-border/60 bg-secondary/20 p-3">
                    <div className="flex items-center justify-between">
                      <div>
                        <p className="text-sm font-medium">Required documents</p>
                        <p className="text-xs text-muted-foreground">
                          Upload each item. Items get checked off as you add them.
                        </p>
                      </div>
                      <div className="text-right">
                        <p className="text-xs text-muted-foreground">
                          {progress.done}/{progress.total}
                        </p>
                        <div className="mt-1 h-1.5 w-24 overflow-hidden rounded-full bg-secondary">
                          <div
                            className="h-full rounded-full bg-gradient-to-r from-primary to-accent transition-all"
                            style={{ width: `${progress.pct}%` }}
                          />
                        </div>
                      </div>
                    </div>
                    {!requestId ? (
                      <div className="rounded-lg border border-dashed border-border/60 bg-card p-4 text-center text-xs text-muted-foreground">
                        Preparing checklist…
                      </div>
                    ) : (
                      <DocumentChecklist
                        items={items}
                        uploadingTemplateId={uploadingTemplateId}
                        onUpload={async (templateId, f) => {
                          await checklistUpload.mutateAsync({ templateId, file: f });
                        }}
                      />
                    )}
                    {progress.total > 0 && progress.done === progress.total && (
                      <div className="flex items-center gap-1.5 rounded-lg bg-emerald-50 px-3 py-2 text-xs font-medium text-emerald-700">
                        <CheckCircle2 className="h-3.5 w-3.5" />
                        All required documents uploaded. You can close this dialog
                        and submit the request from the Requests page when ready.
                      </div>
                    )}
                  </div>
                )}

                {/* ─── Generic single-file mode ─────────────────────────── */}
                {!hasTemplates && (
                  <FormField label="File" required>
                    <FileUpload value={file} onChange={setFile} />
                  </FormField>
                )}

                <DialogFooter>
                  {hasTemplates ? (
                    <Button
                      type="button"
                      variant="gradient"
                      onClick={() => setOpen(false)}
                      disabled={!canClose}
                    >
                      Done
                    </Button>
                  ) : (
                    <>
                      <Button type="button" variant="ghost" onClick={() => setOpen(false)}>
                        Cancel
                      </Button>
                      <Button type="submit" variant="gradient" disabled={!canSubmitGeneric}>
                        {upload.isPending ? 'Uploading…' : 'Upload'}
                      </Button>
                    </>
                  )}
                </DialogFooter>
              </form>
            </DialogContent>
          </Dialog>
        }
      />
      {linkedFirms.length === 0 && (
        <div className="rounded-xl border border-dashed border-border/60 bg-secondary/30 p-6 text-center text-sm text-muted-foreground">
          Link at least one firm before uploading documents.
        </div>
      )}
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
