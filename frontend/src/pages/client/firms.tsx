import { useEffect, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import { Briefcase, Check, Search, Trash2 } from 'lucide-react';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { PageHeader } from '@/components/shared/page-header';
import { clientService } from '@/services/client.service';
import { publicService } from '@/services/public.service';
import { useAuth } from '@/hooks/use-auth';
import type { TenantResponse, UUID } from '@/types/api';
import { useDebounce } from '@/hooks/use-debounce';

export default function ClientFirms() {
  const qc = useQueryClient();
  const { setSelectedFirm } = useAuth();
  const [selected, setSelected] = useState<UUID[]>([]);
  const [search, setSearch] = useState('');
  const debounced = useDebounce(search, 250);

  const firmsQuery = useQuery({
    queryKey: ['public', 'firms'],
    queryFn: () => publicService.approvedFirms(),
  });

  const meQuery = useQuery({
    queryKey: ['client', 'me'],
    queryFn: () => clientService.me(),
  });

  useEffect(() => {
    if (meQuery.data?.linkedFirmIds) {
      setSelected(meQuery.data.linkedFirmIds);
    }
  }, [meQuery.data]);

  const linkMutation = useMutation({
    mutationFn: (firmIds: UUID[]) => clientService.linkFirms({ firmIds }),
    onSuccess: () => {
      toast.success('Firms updated');
      qc.invalidateQueries({ queryKey: ['client', 'me'] });
    },
  });

  const unlinkMutation = useMutation({
    mutationFn: (firmId: UUID) => clientService.unlinkFirm(firmId),
    onSuccess: (_, firmId) => {
      toast.success('Firm unlinked');
      setSelected((prev) => prev.filter((id) => id !== firmId));
      qc.invalidateQueries({ queryKey: ['client', 'me'] });
    },
  });

  const all = firmsQuery.data ?? [];
  const filtered = all.filter((f) =>
    f.firmName.toLowerCase().includes(debounced.toLowerCase()),
  );

  const linked = (meQuery.data?.linkedFirmIds ?? []).map(
    (id) => all.find((f) => f.id === id),
  ).filter(Boolean) as TenantResponse[];

  const toggle = (id: UUID) => {
    setSelected((prev) => {
      if (prev.includes(id)) return prev.filter((x) => x !== id);
      if (prev.length >= 3) {
        toast.error('Max 3 firms allowed');
        return prev;
      }
      return [...prev, id];
    });
  };

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title="My firms"
        description="Connect with up to 3 CA firms — they'll serve your compliance needs."
        actions={
          <Button
            variant="gradient"
            disabled={linkMutation.isPending || selected.length === 0}
            onClick={() => linkMutation.mutate(selected)}
          >
            Save selection
          </Button>
        }
      />

      {linked.length > 0 && (
        <div>
          <p className="mb-2 text-xs font-semibold uppercase tracking-wider text-muted-foreground">
            Linked firms
          </p>
          <div className="grid gap-3 md:grid-cols-3">
            {linked.map((f) => (
              <Card key={f.id} className="flex items-start gap-3 p-4">
                <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-gradient-brand text-white">
                  <Briefcase className="h-5 w-5" />
                </div>
                <div className="min-w-0 flex-1">
                  <p className="truncate font-medium">{f.firmName}</p>
                  <p className="truncate text-xs text-muted-foreground">
                    {f.city ?? ''}
                    {f.state ? `, ${f.state}` : ''}
                  </p>
                </div>
                <div className="flex flex-col gap-1.5">
                  <Button
                    size="sm"
                    variant="outline"
                    className="text-xs"
                    onClick={() => setSelectedFirm(f.id)}
                  >
                    Use this firm
                  </Button>
                  <Button
                    size="sm"
                    variant="ghost"
                    className="text-xs text-rose-600"
                    onClick={() => unlinkMutation.mutate(f.id)}
                  >
                    <Trash2 className="h-3.5 w-3.5" /> Unlink
                  </Button>
                </div>
              </Card>
            ))}
          </div>
        </div>
      )}

      <div className="flex flex-col gap-3">
        <div className="relative w-full max-w-sm">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            placeholder="Search firms…"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="pl-9"
          />
        </div>
        <p className="text-xs text-muted-foreground">
          {selected.length} / 3 selected. Tap any firm to toggle.
        </p>

        <div className="grid gap-3 md:grid-cols-2 xl:grid-cols-3">
          {filtered.map((f) => {
            const isSelected = selected.includes(f.id);
            return (
              <button
                type="button"
                key={f.id}
                onClick={() => toggle(f.id)}
                className={`group relative flex w-full items-start gap-3 rounded-2xl border p-4 text-left transition-all ${
                  isSelected
                    ? 'border-primary bg-primary/5 shadow-glow'
                    : 'border-border/60 bg-card hover:-translate-y-0.5 hover:shadow-card'
                }`}
              >
                <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-gradient-brand text-white">
                  <Briefcase className="h-5 w-5" />
                </div>
                <div className="min-w-0 flex-1">
                  <p className="truncate font-display font-semibold">{f.firmName}</p>
                  <p className="truncate text-xs text-muted-foreground">
                    {[f.city, f.state].filter(Boolean).join(', ') || '—'}
                  </p>
                  {f.gstNumber && (
                    <Badge variant="secondary" className="mt-2 font-mono text-[10px]">
                      GST · {f.gstNumber}
                    </Badge>
                  )}
                </div>
                {isSelected && (
                  <span className="flex h-6 w-6 items-center justify-center rounded-full bg-primary text-white">
                    <Check className="h-3.5 w-3.5" />
                  </span>
                )}
              </button>
            );
          })}
          {filtered.length === 0 && (
            <p className="col-span-full rounded-xl border border-dashed py-10 text-center text-sm text-muted-foreground">
              No firms match your search.
            </p>
          )}
        </div>
      </div>
    </div>
  );
}
