import type { FieldValues, Path, UseFormSetError } from 'react-hook-form';
import { extractApiError } from '@/services/http';

/**
 * Maps backend field errors (e.g. `{ email: "must be a valid email" }`)
 * onto a react-hook-form instance so they render inline.
 *
 * Returns the top-level message so the caller can still show it if needed.
 */
export function applyBackendFieldErrors<T extends FieldValues>(
  error: unknown,
  setError: UseFormSetError<T>,
  allowedFields?: Array<Path<T>>,
): string {
  const info = extractApiError(error);
  if (info.fieldErrors) {
    Object.entries(info.fieldErrors).forEach(([field, message]) => {
      if (!allowedFields || allowedFields.includes(field as Path<T>)) {
        setError(field as Path<T>, { type: 'server', message });
      }
    });
  }
  return info.message;
}
