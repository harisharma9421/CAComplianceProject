import { useRef, useState } from 'react';
import { motion } from 'framer-motion';
import { CheckCircle2, Circle, Loader2, Paperclip, Upload } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { cn } from '@/utils/cn';
import { formatBytes, formatRelative } from '@/utils/format';
import type { ChecklistItemResponse, UUID } from '@/types/api';

interface DocumentChecklistProps {
  items: ChecklistItemResponse[];
  onUpload: (templateId: UUID, file: File) => Promise<void>;
  uploadingTemplateId?: UUID | null;
  readOnly?: boolean;
}

/**
 * Service-driven document checklist. Each row is one required/optional
 * template; uploading flips the checkbox and shows a deep link to the
 * document detail page (which the parent can render separately).
 */
export function DocumentChecklist({
  items,
  onUpload,
  uploadingTemplateId,
  readOnly,
}: DocumentChecklistProps) {
  if (items.length === 0) {
    return (
      <div className="rounded-xl border border-dashed border-border/60 bg-secondary/30 p-6 text-center text-sm text-muted-foreground">
        No documents are defined for this service yet.
      </div>
    );
  }
  return (
    <ul className="flex flex-col gap-3">
      {items.map((item) => (
        <ChecklistRow
          key={item.templateId}
          item={item}
          busy={uploadingTemplateId === item.templateId}
          readOnly={readOnly}
          onUpload={onUpload}
        />
      ))}
    </ul>
  );
}

function ChecklistRow({
  item,
  busy,
  readOnly,
  onUpload,
}: {
  item: ChecklistItemResponse;
  busy: boolean;
  readOnly?: boolean;
  onUpload: (templateId: UUID, file: File) => Promise<void>;
}) {
  const inputRef = useRef<HTMLInputElement>(null);
  const [localError, setLocalError] = useState<string | null>(null);

  const accept = normalizeAccept(item.allowedTypes);

  const pick = () => inputRef.current?.click();

  const handle = async (file: File | null) => {
    if (!file) return;
    setLocalError(null);
    if (file.size > 25 * 1024 * 1024) {
      setLocalError('File exceeds 25 MB.');
      return;
    }
    try {
      await onUpload(item.templateId, file);
    } catch (err) {
      setLocalError(err instanceof Error ? err.message : 'Upload failed');
    } finally {
      if (inputRef.current) inputRef.current.value = '';
    }
  };

  return (
    <motion.li
      initial={{ opacity: 0, y: 4 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.2 }}
      className={cn(
        'group flex flex-col gap-3 rounded-xl border bg-card p-4 shadow-card transition-all',
        item.submitted ? 'border-emerald-200' : 'border-border/60',
      )}
    >
      <div className="flex items-start justify-between gap-3">
        <div className="flex min-w-0 items-start gap-3">
          <div className="mt-0.5 shrink-0">
            {item.submitted ? (
              <CheckCircle2 className="h-5 w-5 text-emerald-500" />
            ) : (
              <Circle className="h-5 w-5 text-muted-foreground" />
            )}
          </div>
          <div className="min-w-0">
            <div className="flex flex-wrap items-center gap-2">
              <p className="font-medium leading-tight">{item.label}</p>
              {item.required ? (
                <Badge variant="default">Required</Badge>
              ) : (
                <Badge variant="secondary">Optional</Badge>
              )}
              {item.submitted && <Badge variant="success">Uploaded</Badge>}
            </div>
            {item.description && (
              <p className="mt-0.5 text-xs text-muted-foreground">{item.description}</p>
            )}
            {item.allowedTypes && !item.submitted && (
              <p className="mt-1 text-[11px] uppercase tracking-wide text-muted-foreground">
                Accepts: {item.allowedTypes}
              </p>
            )}
          </div>
        </div>

        {!readOnly && (
          <Button
            type="button"
            variant={item.submitted ? 'outline' : 'gradient'}
            size="sm"
            onClick={pick}
            disabled={busy}
          >
            {busy ? (
              <>
                <Loader2 className="h-3.5 w-3.5 animate-spin" /> Uploading
              </>
            ) : item.submitted ? (
              <>
                <Upload className="h-3.5 w-3.5" /> Replace
              </>
            ) : (
              <>
                <Upload className="h-3.5 w-3.5" /> Upload
              </>
            )}
          </Button>
        )}
        <input
          ref={inputRef}
          type="file"
          accept={accept}
          className="hidden"
          onChange={(e) => handle(e.target.files?.[0] ?? null)}
        />
      </div>

      {item.submitted && (
        <div className="ml-8 flex flex-wrap items-center gap-3 rounded-lg bg-secondary/40 px-3 py-2 text-xs text-muted-foreground">
          <Paperclip className="h-3.5 w-3.5" />
          <span className="truncate font-medium text-foreground">
            {item.originalFilename ?? item.documentTitle ?? 'file'}
          </span>
          {item.fileSize !== undefined && (
            <span className="font-mono">{formatBytes(item.fileSize)}</span>
          )}
          {item.uploadedAt && <span>· {formatRelative(item.uploadedAt)}</span>}
        </div>
      )}

      {localError && (
        <p className="ml-8 text-xs font-medium text-destructive">{localError}</p>
      )}
    </motion.li>
  );
}

function normalizeAccept(allowedTypes?: string): string | undefined {
  if (!allowedTypes) return undefined;
  // Backend stores either ".pdf,.png" or "application/pdf,image/*" — either works in <input accept>.
  return allowedTypes
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean)
    .join(',');
}
