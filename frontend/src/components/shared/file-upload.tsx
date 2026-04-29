import { useCallback, useState } from 'react';
import { useDropzone } from 'react-dropzone';
import { File as FileIcon, UploadCloud, X } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { cn } from '@/utils/cn';
import { formatBytes } from '@/utils/format';

interface FileUploadProps {
  value?: File | null;
  onChange: (file: File | null) => void;
  maxSizeMB?: number;
  accept?: Record<string, string[]>;
  disabled?: boolean;
}

export function FileUpload({
  value,
  onChange,
  maxSizeMB = 25,
  accept,
  disabled,
}: FileUploadProps) {
  const [error, setError] = useState<string | null>(null);

  const onDrop = useCallback(
    (accepted: File[], rejected: unknown[]) => {
      setError(null);
      if (rejected.length > 0) {
        setError('File rejected. Check type and size.');
        return;
      }
      const [f] = accepted;
      if (!f) return;
      if (f.size > maxSizeMB * 1024 * 1024) {
        setError(`File is larger than ${maxSizeMB} MB.`);
        return;
      }
      onChange(f);
    },
    [maxSizeMB, onChange],
  );

  const { getRootProps, getInputProps, isDragActive } = useDropzone({
    onDrop,
    accept,
    maxFiles: 1,
    disabled,
  });

  if (value) {
    return (
      <div className="flex items-center justify-between rounded-xl border border-border/60 bg-secondary/40 p-4">
        <div className="flex min-w-0 items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10 text-primary">
            <FileIcon className="h-5 w-5" />
          </div>
          <div className="min-w-0">
            <p className="truncate text-sm font-medium">{value.name}</p>
            <p className="text-xs text-muted-foreground">{formatBytes(value.size)}</p>
          </div>
        </div>
        <Button
          type="button"
          variant="ghost"
          size="icon"
          onClick={() => onChange(null)}
          disabled={disabled}
        >
          <X className="h-4 w-4" />
        </Button>
      </div>
    );
  }

  return (
    <div>
      <div
        {...getRootProps()}
        className={cn(
          'flex cursor-pointer flex-col items-center justify-center rounded-xl border-2 border-dashed px-6 py-10 text-center transition-all',
          'border-border/70 bg-secondary/20 hover:border-primary/50 hover:bg-primary/5',
          isDragActive && 'border-primary bg-primary/10',
          disabled && 'cursor-not-allowed opacity-60',
        )}
      >
        <input {...getInputProps()} />
        <div className="flex h-12 w-12 items-center justify-center rounded-full bg-primary/10 text-primary">
          <UploadCloud className="h-6 w-6" />
        </div>
        <p className="mt-3 text-sm font-medium">
          {isDragActive ? 'Drop the file here' : 'Drag & drop or click to upload'}
        </p>
        <p className="mt-1 text-xs text-muted-foreground">
          Up to {maxSizeMB} MB · PDF, images, office documents
        </p>
      </div>
      {error && <p className="mt-2 text-xs font-medium text-destructive">{error}</p>}
    </div>
  );
}
