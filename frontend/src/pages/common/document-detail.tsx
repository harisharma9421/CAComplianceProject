import { useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { motion, AnimatePresence } from 'framer-motion';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import {
  ArrowLeft,
  CheckCircle2,
  FileText,
  Loader2,
  RefreshCw,
  ShieldCheck,
  Sparkles,
  Wallet,
  XCircle,
} from 'lucide-react';

import { Button } from '@/components/ui/button';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Textarea } from '@/components/ui/textarea';
import { FormField } from '@/components/ui/form-field';
import { Skeleton } from '@/components/ui/skeleton';
import { Badge } from '@/components/ui/badge';
import { StatusBadge } from '@/components/shared/status-badge';
import { StepProgress } from '@/components/shared/step-progress';
import { useDocumentPipeline } from '@/hooks/use-document-pipeline';
import { useAuth } from '@/hooks/use-auth';
import { documentPipelineService } from '@/services/document-pipeline.service';
import { applyBackendFieldErrors } from '@/utils/form-errors';
import { formatBytes, formatDateTime, formatRelative } from '@/utils/format';
import { cn } from '@/utils/cn';
import type { UUID, VerifyDocumentRequest } from '@/types/api';

// PAN: 5 uppercase letters, 4 digits, 1 uppercase letter
const PAN_RE = /^[A-Z]{5}[0-9]{4}[A-Z]$/;
// GSTIN: 15 chars — 2 digit state, PAN (10), entity code, Z, checksum
const GSTIN_RE = /^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][0-9A-Z]Z[0-9A-Z]$/;

const verifySchema = z.object({
  name: z.string().min(2, 'Name is required').max(120),
  pan: z
    .string()
    .trim()
    .toUpperCase()
    .regex(PAN_RE, 'PAN must be in the format AAAAA9999A'),
  gstin: z
    .string()
    .trim()
    .toUpperCase()
    .regex(GSTIN_RE, 'Invalid GSTIN format')
    .or(z.literal(''))
    .optional(),
  amount: z
    .coerce.number({ invalid_type_error: 'Amount must be a number' })
    .nonnegative('Amount cannot be negative'),
  notes: z.string().max(500).optional().or(z.literal('')),
});

type VerifyValues = z.infer<typeof verifySchema>;

export default function DocumentDetail() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const qc = useQueryClient();
  const { role } = useAuth();
  const canVerify = role === 'CA_ADMIN' || role === 'CA_STAFF';

  const {
    documentQuery,
    ocrQuery,
    extractedQuery,
    filingQuery,
    steps,
    ocrDone,
    verified,
    filed,
  } = useDocumentPipeline(id as UUID | undefined);

  const doc = documentQuery.data;
  const extracted = extractedQuery.data?.extracted;
  const verificationStatus = extractedQuery.data?.verificationStatus;
  const filing = filingQuery.data;

  const form = useForm<VerifyValues>({
    resolver: zodResolver(verifySchema),
    defaultValues: {
      name: '',
      pan: '',
      gstin: '',
      amount: 0,
      notes: '',
    },
  });

  // Hydrate the form once extracted data arrives.
  useEffect(() => {
    if (!extracted) return;
    form.reset({
      name: extracted.name ?? '',
      pan: (extracted.pan ?? '').toUpperCase(),
      gstin: (extracted.gstin ?? '').toUpperCase(),
      amount: extracted.amount ?? 0,
      notes: '',
    });
  }, [extracted, form]);

  const verifyMutation = useMutation({
    mutationFn: (payload: VerifyDocumentRequest) =>
      documentPipelineService.verify(id as UUID, payload),
    onSuccess: (res) => {
      toast.success('Verified & sent for auto-filing');
      // Prime extracted data immediately so the UI flips without a refetch roundtrip.
      qc.setQueryData(['document', id, 'extracted'], res);
      // Kick filing polling right away.
      qc.invalidateQueries({ queryKey: ['document', id, 'filing-status'] });
      qc.invalidateQueries({ queryKey: ['document', id] });
    },
    onError: (err) => {
      const msg = applyBackendFieldErrors(err, form.setError, [
        'name',
        'pan',
        'gstin',
        'amount',
        'notes',
      ]);
      if (msg) toast.error(msg);
    },
  });

  const onSubmit = form.handleSubmit((values) => {
    if (!id) return;
    verifyMutation.mutate({
      name: values.name,
      pan: values.pan,
      gstin: values.gstin || undefined,
      amount: values.amount,
      notes: values.notes || undefined,
    });
  });

  if (!id) return null;

  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div className="flex items-start gap-3">
          <Button
            variant="ghost"
            size="icon"
            onClick={() => navigate(-1)}
            aria-label="Back"
          >
            <ArrowLeft className="h-4 w-4" />
          </Button>
          <div>
            <h1 className="font-display text-2xl font-semibold tracking-tight">
              {documentQuery.isLoading ? (
                <Skeleton className="h-7 w-56" />
              ) : (
                doc?.title ?? 'Document'
              )}
            </h1>
            <p className="text-sm text-muted-foreground">
              {doc?.originalFilename ?? '—'}
              {doc?.fileSize ? ` · ${formatBytes(doc.fileSize)}` : ''}
            </p>
          </div>
        </div>
        <div className="flex items-center gap-2">
          {doc && <StatusBadge status={doc.status} />}
          {verificationStatus && (
            <StatusBadge
              status={
                verificationStatus === 'VERIFIED'
                  ? 'APPROVED'
                  : verificationStatus === 'REJECTED'
                    ? 'REJECTED'
                    : 'UNDER_REVIEW'
              }
            />
          )}
        </div>
      </div>

      {/* Pipeline */}
      <motion.div
        initial={{ opacity: 0, y: 8 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3 }}
      >
        <Card className="overflow-hidden bg-gradient-to-br from-primary/5 via-transparent to-accent/5">
          <CardHeader className="pb-2">
            <CardTitle className="flex items-center gap-2 text-base">
              <Sparkles className="h-4 w-4 text-primary" />
              Processing pipeline
            </CardTitle>
            <CardDescription>
              Live status, auto-refreshed while work is in progress.
            </CardDescription>
          </CardHeader>
          <CardContent className="py-6">
            <StepProgress steps={steps} />
          </CardContent>
        </Card>
      </motion.div>

      <div className="grid grid-cols-1 gap-6 xl:grid-cols-3">
        {/* OCR + extracted data + verification */}
        <div className="xl:col-span-2">
          <AnimatePresence mode="wait">
            {!ocrDone ? (
              <motion.div
                key="ocr-loading"
                initial={{ opacity: 0, y: 6 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0 }}
                transition={{ duration: 0.25 }}
              >
                <OcrProcessingCard
                  status={ocrQuery.data?.status}
                  progress={ocrQuery.data?.progress}
                  error={ocrQuery.data?.errorMessage}
                />
              </motion.div>
            ) : (
              <motion.div
                key="ocr-result"
                initial={{ opacity: 0, y: 6 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.25 }}
              >
                <Card>
                  <CardHeader>
                    <CardTitle className="flex items-center gap-2 text-base">
                      <FileText className="h-4 w-4 text-primary" />
                      Extracted data
                    </CardTitle>
                    <CardDescription>
                      {canVerify
                        ? 'Review fields extracted via OCR. Correct any mistakes before verifying.'
                        : 'Data extracted from your document. A CA will verify these before filing.'}
                    </CardDescription>
                  </CardHeader>
                  <CardContent>
                    {extractedQuery.isLoading ? (
                      <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
                        {Array.from({ length: 4 }).map((_, i) => (
                          <Skeleton key={i} className="h-10 w-full" />
                        ))}
                      </div>
                    ) : (
                      <form
                        onSubmit={onSubmit}
                        className="flex flex-col gap-4"
                      >
                        <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
                          <FormField
                            label="Name"
                            required
                            error={form.formState.errors.name?.message}
                          >
                            <Input
                              {...form.register('name')}
                              disabled={!canVerify || verified}
                              placeholder="Name on document"
                            />
                          </FormField>

                          <FormField
                            label="PAN"
                            required
                            error={form.formState.errors.pan?.message}
                            hint="10-character Permanent Account Number"
                          >
                            <Input
                              {...form.register('pan')}
                              disabled={!canVerify || verified}
                              className="uppercase tracking-wider font-mono"
                              placeholder="AAAAA9999A"
                              maxLength={10}
                            />
                          </FormField>

                          <FormField
                            label="GSTIN"
                            error={form.formState.errors.gstin?.message}
                            hint="Optional for individuals"
                          >
                            <Input
                              {...form.register('gstin')}
                              disabled={!canVerify || verified}
                              className="uppercase tracking-wider font-mono"
                              placeholder="22AAAAA0000A1Z5"
                              maxLength={15}
                            />
                          </FormField>

                          <FormField
                            label="Amount (INR)"
                            required
                            error={form.formState.errors.amount?.message}
                          >
                            <div className="relative">
                              <Wallet className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                              <Input
                                type="number"
                                step="0.01"
                                {...form.register('amount')}
                                disabled={!canVerify || verified}
                                className="pl-9"
                                placeholder="0.00"
                              />
                            </div>
                          </FormField>
                        </div>

                        {canVerify && !verified && (
                          <FormField
                            label="Verification notes"
                            error={form.formState.errors.notes?.message}
                          >
                            <Textarea
                              rows={2}
                              {...form.register('notes')}
                              placeholder="Anything worth flagging to the client…"
                            />
                          </FormField>
                        )}

                        {extracted?.confidence !== undefined && (
                          <div className="flex items-center gap-2 text-xs text-muted-foreground">
                            <Sparkles className="h-3.5 w-3.5 text-accent" />
                            OCR confidence:&nbsp;
                            <span className="font-medium text-foreground">
                              {(extracted.confidence * 100).toFixed(0)}%
                            </span>
                          </div>
                        )}

                        <div className="flex flex-wrap items-center justify-between gap-2 pt-2">
                          <p className="text-xs text-muted-foreground">
                            {verified
                              ? 'Verified. Filing is handled automatically.'
                              : canVerify
                                ? 'Once verified, auto-filing starts immediately.'
                                : 'Awaiting CA verification.'}
                          </p>
                          {canVerify && !verified && (
                            <Button
                              type="submit"
                              variant="gradient"
                              disabled={verifyMutation.isPending}
                            >
                              {verifyMutation.isPending ? (
                                <>
                                  <Loader2 className="h-4 w-4 animate-spin" />
                                  Verifying…
                                </>
                              ) : (
                                <>
                                  <ShieldCheck className="h-4 w-4" />
                                  Verify &amp; Proceed
                                </>
                              )}
                            </Button>
                          )}
                          {verified && (
                            <div className="inline-flex items-center gap-1.5 rounded-full bg-emerald-100 px-3 py-1 text-xs font-medium text-emerald-700">
                              <CheckCircle2 className="h-3.5 w-3.5" />
                              Verified
                            </div>
                          )}
                        </div>
                      </form>
                    )}
                  </CardContent>
                </Card>
              </motion.div>
            )}
          </AnimatePresence>
        </div>

        {/* Filing status sidebar */}
        <FilingStatusCard
          enabled={verified}
          loading={filingQuery.isLoading}
          data={filing}
          onRefresh={() => filingQuery.refetch()}
          refetching={filingQuery.isFetching}
          filed={filed}
          lastFetchedAt={filingQuery.dataUpdatedAt}
        />
      </div>
    </div>
  );
}

// ─── OCR processing card ──────────────────────────────────────────────────
function OcrProcessingCard({
  status,
  progress,
  error,
}: {
  status?: 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED';
  progress?: number;
  error?: string;
}) {
  const isFailed = status === 'FAILED';
  return (
    <Card
      className={cn(
        'relative overflow-hidden',
        isFailed && 'border-red-200 bg-red-50/50',
      )}
    >
      <CardHeader>
        <CardTitle className="flex items-center gap-2 text-base">
          {isFailed ? (
            <XCircle className="h-4 w-4 text-red-600" />
          ) : (
            <Loader2 className="h-4 w-4 animate-spin text-primary" />
          )}
          {isFailed ? 'OCR failed' : 'Processing OCR…'}
        </CardTitle>
        <CardDescription>
          {isFailed
            ? error ?? 'We could not extract data from this document.'
            : status === 'PENDING'
              ? 'Queued — we will start shortly.'
              : 'Extracting Name, PAN, GSTIN and Amount.'}
        </CardDescription>
      </CardHeader>
      <CardContent>
        {!isFailed && (
          <div className="h-2 w-full overflow-hidden rounded-full bg-secondary">
            <motion.div
              className="h-full rounded-full bg-gradient-to-r from-primary to-accent"
              initial={{ width: '10%' }}
              animate={{ width: `${Math.max(progress ?? 15, 15)}%` }}
              transition={{ duration: 0.6 }}
            />
          </div>
        )}
        {!isFailed && (
          <div className="mt-4 grid grid-cols-2 gap-3 md:grid-cols-4">
            {['Name', 'PAN', 'GSTIN', 'Amount'].map((label, i) => (
              <ShimmerField key={label} label={label} delay={i * 0.15} />
            ))}
          </div>
        )}
      </CardContent>
    </Card>
  );
}

function ShimmerField({ label, delay = 0 }: { label: string; delay?: number }) {
  return (
    <div className="rounded-lg border border-border/60 bg-secondary/40 p-3">
      <p className="mb-2 text-xs font-medium text-muted-foreground">{label}</p>
      <div className="relative h-4 overflow-hidden rounded bg-secondary">
        <motion.div
          className="absolute inset-y-0 w-1/3 bg-gradient-to-r from-transparent via-white/80 to-transparent"
          initial={{ x: '-100%' }}
          animate={{ x: '300%' }}
          transition={{
            duration: 1.2,
            repeat: Infinity,
            ease: 'linear',
            delay,
          }}
        />
      </div>
    </div>
  );
}

// ─── Filing status card ────────────────────────────────────────────────────
function FilingStatusCard({
  enabled,
  loading,
  data,
  onRefresh,
  refetching,
  filed,
  lastFetchedAt,
}: {
  enabled: boolean;
  loading: boolean;
  data?: import('@/types/api').FilingStatusResponse;
  onRefresh: () => void;
  refetching: boolean;
  filed: boolean;
  lastFetchedAt: number;
}) {
  const statusLabel = data?.status ?? (enabled ? 'IN_PROGRESS' : 'NOT_STARTED');

  return (
    <Card className="h-fit sticky top-6">
      <CardHeader>
        <div className="flex items-start justify-between gap-2">
          <div className="min-w-0">
            <CardTitle className="flex items-center gap-2 text-base">
              <ShieldCheck className="h-4 w-4 text-primary" />
              Filing status
            </CardTitle>
            <CardDescription className="flex flex-wrap items-center gap-2">
              <span>Government gateway submission.</span>
              {data?.serviceName && (
                <Badge variant="accent" className="font-medium">
                  {data.serviceName}
                </Badge>
              )}
            </CardDescription>
          </div>
          <Button
            variant="ghost"
            size="icon"
            onClick={onRefresh}
            disabled={!enabled || refetching}
            aria-label="Refresh filing status"
          >
            <RefreshCw
              className={cn('h-4 w-4', refetching && 'animate-spin')}
            />
          </Button>
        </div>
      </CardHeader>
      <CardContent className="flex flex-col gap-4">
        {!enabled ? (
          <p className="text-sm text-muted-foreground">
            Filing will start automatically once the document is verified.
          </p>
        ) : loading ? (
          <>
            <Skeleton className="h-6 w-32" />
            <Skeleton className="h-4 w-full" />
            <Skeleton className="h-4 w-3/4" />
          </>
        ) : (
          <>
            <div className="flex items-center gap-2">
              <FilingPulse status={statusLabel} />
              <span className="font-medium">
                {prettyFilingStatus(statusLabel)}
              </span>
            </div>

            <dl className="flex flex-col gap-3 text-sm">
              <InfoRow
                label="Acknowledgement ID"
                value={data?.acknowledgementId}
                mono
              />
              <InfoRow
                label="Reference"
                value={data?.referenceNumber}
                mono
              />
              <InfoRow
                label="Submitted at"
                value={formatDateTime(data?.submittedAt)}
              />
              <InfoRow
                label="Last updated"
                value={
                  data?.lastUpdatedAt
                    ? formatRelative(data.lastUpdatedAt)
                    : lastFetchedAt
                      ? formatRelative(new Date(lastFetchedAt).toISOString())
                      : '—'
                }
              />
              {data?.retryCount !== undefined && data.retryCount > 0 && (
                <InfoRow
                  label="Retries"
                  value={String(data.retryCount)}
                />
              )}
            </dl>

            {data?.status === 'FAILED' && (
              <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700">
                <p className="font-medium">Filing failed</p>
                <p className="mt-1">
                  {data.errorMessage ?? 'Retrying automatically…'}
                </p>
              </div>
            )}

            {filed && (
              <motion.div
                initial={{ scale: 0.95, opacity: 0 }}
                animate={{ scale: 1, opacity: 1 }}
                transition={{ type: 'spring', stiffness: 200 }}
                className="rounded-lg bg-emerald-50 p-3 text-sm text-emerald-700"
              >
                <div className="flex items-center gap-2 font-medium">
                  <CheckCircle2 className="h-4 w-4" />
                  {data?.serviceMessage ?? 'Successfully filed'}
                </div>
                <p className="mt-1 text-xs">
                  {data?.serviceName
                    ? `${data.serviceName} accepted by the gateway.`
                    : 'The return has been accepted by the government portal.'}
                </p>
              </motion.div>
            )}
          </>
        )}
      </CardContent>
    </Card>
  );
}

function FilingPulse({ status }: { status: string }) {
  const color =
    status === 'FILED'
      ? 'bg-emerald-500'
      : status === 'FAILED'
        ? 'bg-red-500'
        : status === 'IN_PROGRESS'
          ? 'bg-amber-500'
          : 'bg-slate-400';
  return (
    <span className="relative flex h-2.5 w-2.5">
      {status === 'IN_PROGRESS' && (
        <span
          className={cn(
            'absolute inline-flex h-full w-full animate-ping rounded-full opacity-75',
            color,
          )}
        />
      )}
      <span
        className={cn(
          'relative inline-flex h-2.5 w-2.5 rounded-full',
          color,
        )}
      />
    </span>
  );
}

function prettyFilingStatus(s: string) {
  switch (s) {
    case 'NOT_STARTED':
      return 'Not started';
    case 'IN_PROGRESS':
      return 'In progress';
    case 'FILED':
      return 'Filed';
    case 'FAILED':
      return 'Failed';
    default:
      return s;
  }
}

function InfoRow({
  label,
  value,
  mono,
}: {
  label: string;
  value?: string;
  mono?: boolean;
}) {
  return (
    <div className="flex items-start justify-between gap-3">
      <dt className="shrink-0 text-xs uppercase tracking-wide text-muted-foreground">
        {label}
      </dt>
      <dd
        className={cn(
          'text-right text-sm',
          mono && 'font-mono',
          !value && 'text-muted-foreground',
        )}
      >
        {value || '—'}
      </dd>
    </div>
  );
}
