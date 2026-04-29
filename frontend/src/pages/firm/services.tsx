import { useEffect, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import { Save, Wrench } from 'lucide-react';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import { Checkbox } from '@/components/ui/checkbox';
import { Input } from '@/components/ui/input';
import { PageHeader } from '@/components/shared/page-header';
import { firmService } from '@/services/firm.service';
import { publicService } from '@/services/public.service';
import type { FirmServiceItem, UUID } from '@/types/api';
import { titleCase } from '@/utils/format';

interface Draft {
  [serviceId: UUID]: {
    offered: boolean;
    basePrice?: number;
    customNotes?: string;
  };
}

export default function FirmServices() {
  const qc = useQueryClient();
  const [draft, setDraft] = useState<Draft>({});

  const { data: masters, isLoading: loadingMasters } = useQuery({
    queryKey: ['public', 'services'],
    queryFn: () => publicService.services(),
  });

  const { data: mine, isLoading: loadingMine } = useQuery({
    queryKey: ['firm', 'services'],
    queryFn: () => firmService.services(),
  });

  useEffect(() => {
    if (!masters) return;
    const base: Draft = {};
    masters.forEach((m) => {
      const current = mine?.find((f) => f.serviceId === m.id);
      base[m.id] = {
        offered: current?.offered ?? false,
        basePrice: current?.basePrice,
        customNotes: current?.customNotes,
      };
    });
    setDraft(base);
  }, [masters, mine]);

  const save = useMutation({
    mutationFn: async () => {
      const services: FirmServiceItem[] = Object.entries(draft).map(([serviceId, d]) => ({
        serviceId,
        offered: d.offered,
        basePrice: d.basePrice,
        customNotes: d.customNotes,
      }));
      return firmService.selectServices({ services });
    },
    onSuccess: () => {
      toast.success('Services updated');
      qc.invalidateQueries({ queryKey: ['firm', 'services'] });
    },
  });

  const activeCount = Object.values(draft).filter((d) => d.offered).length;

  if (loadingMasters || loadingMine) {
    return (
      <div className="space-y-4">
        <div className="h-24 animate-pulse rounded-xl bg-secondary/50" />
        <div className="grid gap-3 md:grid-cols-2">
          {Array.from({ length: 6 }).map((_, i) => (
            <div key={i} className="h-32 animate-pulse rounded-xl bg-secondary/50" />
          ))}
        </div>
      </div>
    );
  }

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title="Services offered"
        description="Pick which services your firm offers and set your base pricing."
        actions={
          <div className="flex items-center gap-2">
            <Badge variant="accent">{activeCount} active</Badge>
            <Button variant="gradient" onClick={() => save.mutate()} disabled={save.isPending}>
              <Save className="h-4 w-4" />
              {save.isPending ? 'Saving…' : 'Save changes'}
            </Button>
          </div>
        }
      />

      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
        {(masters ?? []).map((m) => {
          const d = draft[m.id] ?? { offered: false };
          return (
            <Card
              key={m.id}
              className={`p-5 transition-all ${d.offered ? 'ring-2 ring-primary/40 shadow-glow' : ''}`}
            >
              <div className="flex items-start justify-between gap-3">
                <div className="flex min-w-0 items-start gap-3">
                  <div className="mt-1 flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-primary/10 text-primary">
                    <Wrench className="h-4 w-4" />
                  </div>
                  <div className="min-w-0">
                    <p className="truncate font-display font-semibold">{m.name}</p>
                    <p className="font-mono text-[10px] uppercase tracking-wider text-muted-foreground">
                      {m.code}
                    </p>
                    <Badge variant="accent" className="mt-2">
                      {titleCase(m.category)}
                    </Badge>
                  </div>
                </div>
                <Checkbox
                  checked={d.offered}
                  onCheckedChange={(v) =>
                    setDraft((prev) => ({
                      ...prev,
                      [m.id]: { ...prev[m.id], offered: !!v },
                    }))
                  }
                />
              </div>

              {m.description && (
                <p className="mt-3 text-xs text-muted-foreground">{m.description}</p>
              )}

              {d.offered && (
                <div className="mt-4 space-y-2">
                  <Input
                    type="number"
                    inputMode="decimal"
                    placeholder="Base price (INR)"
                    value={d.basePrice ?? ''}
                    onChange={(e) =>
                      setDraft((prev) => ({
                        ...prev,
                        [m.id]: {
                          ...prev[m.id],
                          basePrice: e.target.value ? Number(e.target.value) : undefined,
                        },
                      }))
                    }
                  />
                  <Input
                    placeholder="Custom notes"
                    value={d.customNotes ?? ''}
                    onChange={(e) =>
                      setDraft((prev) => ({
                        ...prev,
                        [m.id]: { ...prev[m.id], customNotes: e.target.value },
                      }))
                    }
                  />
                </div>
              )}
            </Card>
          );
        })}
      </div>
    </div>
  );
}
