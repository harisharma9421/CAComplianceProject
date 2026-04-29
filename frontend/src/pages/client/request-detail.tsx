import { useMemo, useState } from 'react';
import { Link, useParams, useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import {
  ArrowLeft,
  CheckCircle2,
  Clock,
  FileCheck2,
  Send,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import { StatusBadge } from '@/components/shared/status-badge';
import { DocumentChecklist } from '@/components/shared/document-checklist';
import { PageHeader } from '@/components/shared/page-header';
import { workflowService } from '@/services/workflow.service';
import { useAuth } from '@/hooks/use-auth';
import { cn } from '@/utils/cn';
import { formatDate } from '@/utils/format';
import type { ChecklistItemResponse, UUID } from '@/types/api';

export default function ClientRequestDetail() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const qc = useQueryClient();
  const { role } = useAuth();
  const canUpload = role === 'CLIENT' || role === 'SUPER_ADMIN';
  const [uploadingId, setUploadingId] = useState<UUID | null>(null);

  const requestQuery = useQuery({
    enabled: !!id,
    queryKey: ['workflow', 'request', id],
    queryFn: () => workflowService.getRequest(id as UUID),
  });

  const checklistQuery = useQuery({
    enabled: !!id,
    queryKey: ['workflow', 'request', id, 'checklist'],
    queryFn: () => workflowService.checklist(id as UUID),
    refetchInterval: (q) => {
      // Poll briefly to catch OCR status flips.
      const items = q.state.data as ChecklistItemResponse[] | undefined;
      if (!items) return 3000;
      const anyProcessing = items.some((i) => i.ocrStatus && i.ocrStatus !== 'APPROVED');
      return anyProcessing ? 4000 : false;
    },
  });

  const uploadMutation = useMutation({
    mutationFn: ({ templateId, file }: { templateId: UUID; file: File }) =>
      workflowService.uploadAgainstTemplate(id as UUID, templateId, file),
    onMutate: ({ templateId }) => setUploadingId(templateId),
    onSettled: () => setUploadingId(null),
    onSuccess: () => {
      toast.success('Uploaded');
      qc.invalidateQueries({ queryKey: ['workflow', 'request', id] });
      qc.invalidateQueries({ queryKey: ['workflow', 'request', id, 'checklist'] });
    },
  });

  const submitMutation = useMutation({
    mutationFn: () => workflowService.submitRequest(id as UUID),
    onSuccess: () => {
      toast.success('Request submitted for review');
      qc.invalidateQueries({ queryKey: ['workflow', 'request', id] });
    },
  });

  const request = requestQuery.data;
  const items = checklistQuery.data ?? request?.items ?? [];
  const progress = useMemo(() => {
    const required = items.filter((i) => i.required);
    if (required.length === 0) return { pct: 100, done: 0, total: 0 };
    const done = required.filter((i) => i.submitted).length;
    return { pct: Math.round((done * 100) / required.length), done, total: required.length };
  }, [items]);
  const canSubmit =
    request?.status === 'DRAFT' &&
    progress.total > 0 &&
    progress.done === progress.total &&
    !submitMutation.isPending;

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title={request?.serviceName ?? 'Service request'}
        description={request ? `Firm: ${request.tenantName ?? '—'}` : ''}
        actions={
          <Button asChild variant="ghost" size="sm">
            <Link to="/client/requests">
              <ArrowLeft className="h-4 w-4" /> All requests
            </Link>
          </Button>
        }
      />

      <div className="grid grid-cols-1 gap-6 xl:grid-cols-3">
        <div className="xl:col-span-2 flex flex-col gap-4">
          <Card>
            <CardHeader>
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                  <CardTitle className="text-base">Required documents</CardTitle>
                  <CardDescription>
                    Upload every required item before submitting for review.
                  </CardDescription>
                </div>
                <div className="flex items-center gap-3 text-xs text-muted-foreground">
                  <div className="min-w-[100px]">
                    <div className="flex justify-between">
                      <span>Progress</span>
                      <span className="font-medium text-foreground">
                        {progress.done}/{progress.total}
                      </span>
                    </div>
                    <div className="mt-1 h-1.5 overflow-hidden rounded-full bg-secondary">
                      <motion.div
                        className="h-full rounded-full bg-gradient-to-r from-primary to-accent"
                        initial={{ width: 0 }}
                        animate={{ width: `${progress.pct}%` }}
                        transition={{ duration: 0.4 }}
                      />
                    </div>
                  </div>
                </div>
              </div>
            </CardHeader>
            <CardContent>
              {checklistQuery.isLoading && !items.length ? (
                <div className="flex flex-col gap-3">
                  {Array.from({ length: 3 }).map((_, i) => (
                    <Skeleton key={i} className="h-16 w-full" />
                  ))}
                </div>
              ) : (
                <DocumentChecklist
                  items={items}
                  onUpload={async (templateId, file) => {
                    await uploadMutation.mutateAsync({ templateId, file });
                  }}
                  uploadingTemplateId={uploadingId}
                  readOnly={!canUpload || request?.status !== 'DRAFT'}
                />
              )}
            </CardContent>
          </Card>
        </div>

        <Card className="h-fit sticky top-6">
          <CardHeader>
            <CardTitle className="flex items-center gap-2 text-base">
              <FileCheck2 className="h-4 w-4 text-primary" />
              Request status
            </CardTitle>
            <CardDescription>
              {request?.serviceName}
              {request?.serviceCode ? ` · ${request.serviceCode}` : ''}
            </CardDescription>
          </CardHeader>
          <CardContent className="flex flex-col gap-4 text-sm">
            {request ? (
              <>
                <div className="flex items-center justify-between">
                  <span className="text-muted-foreground">Status</span>
                  <StatusBadge status={request.status} />
                </div>
                <InfoRow label="Firm" value={request.tenantName} />
                <InfoRow label="Created" value={formatDate(request.createdAt)} />
                {request.submittedAt && (
                  <InfoRow label="Submitted" value={formatDate(request.submittedAt)} />
                )}
                {request.status === 'DRAFT' && (
                  <div className="rounded-lg border border-amber-200 bg-amber-50 p-3 text-xs text-amber-800">
                    <div className="flex items-center gap-1.5 font-medium">
                      <Clock className="h-3.5 w-3.5" />
                      In progress — complete the checklist to submit.
                    </div>
                  </div>
                )}
                {request.status !== 'DRAFT' && (
                  <div className="rounded-lg border border-emerald-200 bg-emerald-50 p-3 text-xs text-emerald-700">
                    <div className="flex items-center gap-1.5 font-medium">
                      <CheckCircle2 className="h-3.5 w-3.5" />
                      Submitted. Your CA will review shortly.
                    </div>
                  </div>
                )}
                <Button
                  variant="gradient"
                  className={cn('w-full', !canSubmit && 'opacity-60')}
                  disabled={!canSubmit}
                  onClick={() => submitMutation.mutate()}
                >
                  <Send className="h-4 w-4" />
                  {submitMutation.isPending ? 'Submitting…' : 'Submit for review'}
                </Button>
                {!canSubmit && request.status === 'DRAFT' && progress.total > 0 && (
                  <p className="text-[11px] text-muted-foreground text-center">
                    {progress.total - progress.done} required document
                    {progress.total - progress.done === 1 ? '' : 's'} left.
                  </p>
                )}
              </>
            ) : (
              <>
                <Skeleton className="h-5 w-24" />
                <Skeleton className="h-4 w-full" />
                <Skeleton className="h-4 w-3/4" />
              </>
            )}
            <Button variant="ghost" size="sm" onClick={() => navigate('/client/requests')}>
              Back to requests
            </Button>
          </CardContent>
        </Card>
      </div>
    </div>
  );
}

function InfoRow({ label, value }: { label: string; value?: string }) {
  return (
    <div className="flex items-start justify-between gap-3">
      <span className="text-muted-foreground">{label}</span>
      <span className="text-right">{value || '—'}</span>
    </div>
  );
}
