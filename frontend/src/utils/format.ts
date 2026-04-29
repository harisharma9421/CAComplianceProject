import { format, formatDistanceToNow, parseISO, isValid } from 'date-fns';

export function formatDate(value?: string | null, pattern = 'dd MMM yyyy') {
  if (!value) return '—';
  const d = typeof value === 'string' ? parseISO(value) : value;
  if (!isValid(d)) return '—';
  return format(d, pattern);
}

export function formatDateTime(value?: string | null) {
  return formatDate(value, 'dd MMM yyyy · HH:mm');
}

export function formatRelative(value?: string | null) {
  if (!value) return '—';
  const d = parseISO(value);
  if (!isValid(d)) return '—';
  return formatDistanceToNow(d, { addSuffix: true });
}

export function formatBytes(bytes?: number) {
  if (bytes === undefined || bytes === null) return '—';
  if (bytes === 0) return '0 B';
  const k = 1024;
  const sizes = ['B', 'KB', 'MB', 'GB'];
  const i = Math.min(Math.floor(Math.log(bytes) / Math.log(k)), sizes.length - 1);
  return `${(bytes / Math.pow(k, i)).toFixed(1)} ${sizes[i]}`;
}

export function formatCurrency(value?: number | null, currency = 'INR') {
  if (value === undefined || value === null) return '—';
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency }).format(value);
}

export function titleCase(input?: string) {
  if (!input) return '';
  return input
    .toLowerCase()
    .split(/[\s_]+/)
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
    .join(' ');
}

export function initials(name?: string) {
  if (!name) return '??';
  return name
    .split(/\s+/)
    .map((n) => n[0])
    .slice(0, 2)
    .join('')
    .toUpperCase();
}
