import { useState } from 'react';
import { Check, ChevronDown, X } from 'lucide-react';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from '@/components/ui/popover';
import { cn } from '@/utils/cn';
import type { TenantResponse, UUID } from '@/types/api';

interface MultiFirmSelectProps {
  firms: TenantResponse[];
  value: UUID[];
  onChange: (next: UUID[]) => void;
  max?: number;
  placeholder?: string;
  disabled?: boolean;
}

export function MultiFirmSelect({
  firms,
  value,
  onChange,
  max = 3,
  placeholder = 'Select up to 3 firms',
  disabled,
}: MultiFirmSelectProps) {
  const [open, setOpen] = useState(false);
  const [search, setSearch] = useState('');

  const filtered = firms.filter((f) =>
    f.firmName.toLowerCase().includes(search.toLowerCase()),
  );

  const toggle = (id: UUID) => {
    if (value.includes(id)) {
      onChange(value.filter((v) => v !== id));
      return;
    }
    if (value.length >= max) return;
    onChange([...value, id]);
  };

  const selected = value
    .map((id) => firms.find((f) => f.id === id))
    .filter((f): f is TenantResponse => !!f);

  return (
    <div className="flex flex-col gap-2">
      <Popover open={open} onOpenChange={setOpen}>
        <PopoverTrigger asChild>
          <Button
            type="button"
            variant="outline"
            role="combobox"
            aria-expanded={open}
            disabled={disabled}
            className="h-10 w-full justify-between font-normal"
          >
            <span className={cn('truncate', value.length === 0 && 'text-muted-foreground')}>
              {value.length === 0
                ? placeholder
                : `${value.length} firm${value.length === 1 ? '' : 's'} selected`}
            </span>
            <ChevronDown className="h-4 w-4 opacity-60" />
          </Button>
        </PopoverTrigger>
        <PopoverContent className="w-[var(--radix-popover-trigger-width)] p-2" align="start">
          <input
            placeholder="Search firms…"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="mb-2 h-9 w-full rounded-md border border-input bg-background px-3 text-sm outline-none focus:ring-2 focus:ring-primary"
          />
          <div className="max-h-64 overflow-y-auto">
            {filtered.length === 0 && (
              <p className="px-2 py-3 text-center text-sm text-muted-foreground">
                No firms match.
              </p>
            )}
            {filtered.map((firm) => {
              const isSelected = value.includes(firm.id);
              const disabledItem = !isSelected && value.length >= max;
              return (
                <button
                  key={firm.id}
                  type="button"
                  disabled={disabledItem}
                  onClick={() => toggle(firm.id)}
                  className={cn(
                    'flex w-full items-center gap-2 rounded-md px-2 py-2 text-left text-sm transition-colors',
                    'hover:bg-accent/10',
                    isSelected && 'bg-primary/5',
                    disabledItem && 'cursor-not-allowed opacity-50 hover:bg-transparent',
                  )}
                >
                  <div
                    className={cn(
                      'flex h-4 w-4 items-center justify-center rounded border',
                      isSelected
                        ? 'border-primary bg-primary text-primary-foreground'
                        : 'border-input',
                    )}
                  >
                    {isSelected && <Check className="h-3 w-3" />}
                  </div>
                  <div className="min-w-0 flex-1">
                    <p className="truncate font-medium">{firm.firmName}</p>
                    {firm.city && (
                      <p className="truncate text-xs text-muted-foreground">
                        {firm.city}
                        {firm.state ? `, ${firm.state}` : ''}
                      </p>
                    )}
                  </div>
                </button>
              );
            })}
          </div>
        </PopoverContent>
      </Popover>

      {selected.length > 0 && (
        <div className="flex flex-wrap gap-1.5">
          {selected.map((firm) => (
            <Badge key={firm.id} variant="default" className="gap-1 pr-1">
              <span className="truncate">{firm.firmName}</span>
              <button
                type="button"
                onClick={() => toggle(firm.id)}
                disabled={disabled}
                aria-label={`Remove ${firm.firmName}`}
                className="inline-flex h-4 w-4 items-center justify-center rounded-full transition-colors hover:bg-primary/20"
              >
                <X className="h-3 w-3" />
              </button>
            </Badge>
          ))}
        </div>
      )}

      <p className="text-xs text-muted-foreground">
        {value.length} / {max} firms selected
      </p>
    </div>
  );
}
