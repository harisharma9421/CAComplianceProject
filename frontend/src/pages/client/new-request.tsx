import { useMemo, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { useMutation, useQuery } from '@tanstack/react-query';
import { toast } from 'sonner';
import {
  ArrowLeft,
  Building2,
  ChevronRight,
  FileText,
  Sparkles,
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
import { PageHeader } from '@/components/shared/page-header';
import { clientService } from '@/services/client.service';
import { publicService } from '@/services/public.service';
import { workflowService } from '@/services/workflow.service';
import { cn } from '@/utils/cn';
import type {
  FirmServiceResponse,
  TenantResponse,
  UUID,
} from '@/types/api';

type Step = 'firm' | 'service';

export default function ClientNewRequest() {
  const navigate = useNavigate();
  const [step, setStep] = useState<Step>('firm');
  const [firmId, setFirmId] = useState<UUID | null>(null);

  const meQuery = useQuery({
    queryKey: ['client', 'me'],
    queryFn: () => clientService.me(),
  });
  const firmsQuery = useQuery({
    queryKey: ['public', 'firms'],
    queryFn: () => publicService.approvedFirms(),
  });

  const linkedFirms = useMemo(() => {
    const ids = new Set(meQuery.data?.linkedFirmIds ?? []);
    return (firmsQuery.data ?? []).filter((f) => ids.has(f.id));
  }, [meQuery.data, firmsQuery.data]);

  const servicesQuery = useQuery({
    enabled: !!firmId,
    queryKey: ['client', 'firm-services', firmId],
    queryFn: () => clientService.firmServices(firmId as UUID),
  });

  const createRequest = useMutation({
    mutationFn: (serviceId: UUID) =>
      workflowService.createRequest({
        tenantId: firmId as UUID,
        serviceId,
      }),
    onSuccess: (r) => {
      toast.success('Request created');
      navigate(`/client/requests/${r.id}`);
    },
  });

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title="Start a new service request"
        description="Pick a firm and the service you need. We'll show you exactly which documents to upload."
        actions={
          <Button asChild variant="ghost" size="sm">
            <Link to="/client">
              <ArrowLeft className="h-4 w-4" /> Back
            </Link>
          </Button>
        }
      />

      {/* Wizard breadcrumb */}
      <div className="flex items-center gap-2 text-xs text-muted-foreground">
        <StepChip label="1. Firm" active={step === 'firm'} done={step === 'service'} />
        <ChevronRight className="h-3 w-3" />
        <StepChip label="2. Service" active={step === 'service'} />
        <ChevronRight className="h-3 w-3" />
        <StepChip label="3. Upload documents" />
      </div>

      {step === 'firm' && (
        <motion.div
          initial={{ opacity: 0, y: 6 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.2 }}
          className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3"
        >
          {firmsQuery.isLoading ? (
            Array.from({ length: 3 }).map((_, i) => (
              <Skeleton key={i} className="h-28 w-full" />
            ))
          ) : linkedFirms.length === 0 ? (
            <div className="col-span-full rounded-xl border border-dashed border-border/60 bg-secondary/30 p-6 text-center text-sm text-muted-foreground">
              You haven't linked any firms yet.{' '}
              <Link to="/client/firms" className="font-medium text-primary">
                Link a firm
              </Link>{' '}
              to continue.
            </div>
          ) : (
            linkedFirms.map((firm) => (
              <FirmCard
                key={firm.id}
                firm={firm}
                active={firmId === firm.id}
                onSelect={() => {
                  setFirmId(firm.id);
                  setStep('service');
                }}
              />
            ))
          )}
        </motion.div>
      )}

      {step === 'service' && firmId && (
        <motion.div
          initial={{ opacity: 0, y: 6 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.2 }}
          className="flex flex-col gap-4"
        >
          <Button
            variant="ghost"
            size="sm"
            className="w-fit"
            onClick={() => setStep('firm')}
          >
            <ArrowLeft className="h-4 w-4" /> Change firm
          </Button>

          <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3">
            {servicesQuery.isLoading &&
              Array.from({ length: 6 }).map((_, i) => (
                <Skeleton key={i} className="h-28 w-full" />
              ))}
            {(servicesQuery.data ?? [])
              .filter((s) => s.offered)
              .map((svc) => (
                <ServiceCard
                  key={svc.serviceId}
                  svc={svc}
                  busy={createRequest.isPending}
                  onSelect={() => createRequest.mutate(svc.serviceId)}
                />
              ))}
            {servicesQuery.data && servicesQuery.data.filter((s) => s.offered).length === 0 && (
              <div className="col-span-full rounded-xl border border-dashed border-border/60 bg-secondary/30 p-6 text-center text-sm text-muted-foreground">
                This firm hasn't enabled any services yet.
              </div>
            )}
          </div>
        </motion.div>
      )}
    </div>
  );
}

function StepChip({
  label,
  active,
  done,
}: {
  label: string;
  active?: boolean;
  done?: boolean;
}) {
  return (
    <span
      className={cn(
        'rounded-full px-2.5 py-1 font-medium',
        done
          ? 'bg-emerald-100 text-emerald-700'
          : active
            ? 'bg-primary/10 text-primary'
            : 'bg-secondary text-muted-foreground',
      )}
    >
      {label}
    </span>
  );
}

function FirmCard({
  firm,
  active,
  onSelect,
}: {
  firm: TenantResponse;
  active: boolean;
  onSelect: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onSelect}
      className={cn(
        'text-left rounded-2xl border bg-card p-5 shadow-card transition-all hover:shadow-glow',
        active ? 'border-primary ring-2 ring-primary/20' : 'border-border/60',
      )}
    >
      <div className="flex items-start justify-between gap-3">
        <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10 text-primary">
          <Building2 className="h-5 w-5" />
        </div>
        <ChevronRight className="h-4 w-4 text-muted-foreground" />
      </div>
      <p className="mt-3 font-display text-base font-semibold">{firm.firmName}</p>
      <p className="mt-0.5 text-xs text-muted-foreground">
        {firm.city ? `${firm.city}, ` : ''}{firm.state ?? firm.country ?? ''}
      </p>
    </button>
  );
}

function ServiceCard({
  svc,
  busy,
  onSelect,
}: {
  svc: FirmServiceResponse;
  busy: boolean;
  onSelect: () => void;
}) {
  return (
    <Card className="transition-all hover:shadow-glow">
      <CardHeader className="pb-2">
        <div className="flex items-start justify-between gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-accent/10 text-accent">
            <FileText className="h-5 w-5" />
          </div>
          <span className="rounded-full bg-secondary px-2 py-0.5 text-[11px] font-medium uppercase tracking-wide text-muted-foreground">
            {svc.category}
          </span>
        </div>
        <CardTitle className="mt-2 text-base">{svc.name}</CardTitle>
        {svc.description && (
          <CardDescription className="line-clamp-2">{svc.description}</CardDescription>
        )}
      </CardHeader>
      <CardContent>
        <Button
          type="button"
          variant="gradient"
          size="sm"
          className="w-full"
          onClick={onSelect}
          disabled={busy}
        >
          <Sparkles className="h-3.5 w-3.5" /> Start request
        </Button>
      </CardContent>
    </Card>
  );
}
