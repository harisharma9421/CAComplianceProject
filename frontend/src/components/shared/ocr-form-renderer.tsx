import { useForm, Controller, FieldValues } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { FormField } from '@/components/ui/form-field';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import type { OcrFormTemplateResponse, OcrFieldResponse } from '@/types/api';

interface OcrFormRendererProps {
  template: OcrFormTemplateResponse;
  initialData?: Record<string, any>;
  onSubmit: (data: any) => void;
  isLoading?: boolean;
}

/**
 * Dynamically renders an OCR form based on OcrFormTemplateResponse
 * Allows users to verify and correct OCR-extracted data
 */
export function OcrFormRenderer({
  template,
  initialData = {},
  onSubmit,
  isLoading,
}: OcrFormRendererProps) {
  // Build Zod schema dynamically
  const zodSchema = z.object(
    template.fields
      .filter((f) => f.active !== false)
      .reduce(
        (acc, field) => {
          let fieldSchema: any = z.any();

          switch (field.dataType.toUpperCase()) {
            case 'STRING':
              fieldSchema = z.string();
              break;
            case 'EMAIL':
              fieldSchema = z.string().email('Invalid email');
              break;
            case 'PHONE':
              fieldSchema = z.string().regex(/^\d{10,15}$/);
              break;
            case 'NUMBER':
            case 'CURRENCY':
              fieldSchema = z
                .number()
                .or(z.string().regex(/^\d+(\.\d{1,2})?$/));
              break;
            case 'DATE':
              fieldSchema = z.string().regex(/^\d{4}-\d{2}-\d{2}$/);
              break;
            default:
              fieldSchema = z.string();
          }

          // Apply validation pattern if provided
          if (field.validationPattern) {
            fieldSchema = fieldSchema.refine(
              (val) => new RegExp(field.validationPattern!).test(String(val)),
              field.validationMessage || 'Invalid format',
            );
          }

          // Apply required constraint
          if (field.required) {
            fieldSchema = fieldSchema.refine(
              (val) => val !== null && val !== undefined && val !== '',
              `${field.label} is required`,
            );
          } else {
            fieldSchema = fieldSchema.optional().or(z.literal(''));
          }

          acc[field.fieldKey] = fieldSchema;
          return acc;
        },
        {} as Record<string, any>,
      ),
  );

  const form = useForm({
    resolver: zodResolver(zodSchema),
    defaultValues: template.fields.reduce(
      (acc, field) => {
        acc[field.fieldKey] = initialData[field.fieldKey] ?? '';
        return acc;
      },
      {} as Record<string, any>,
    ),
  });

  const handleFormSubmit = (data: FieldValues) => {
    onSubmit(data);
  };

  return (
    <form onSubmit={form.handleSubmit(handleFormSubmit)} className="space-y-6">
      <div className="rounded-lg border border-blue-200 bg-blue-50 p-4">
        <h3 className="font-semibold text-blue-900">{template.name}</h3>
        {template.description && (
          <p className="mt-2 text-sm text-blue-800">{template.description}</p>
        )}
      </div>

      <div className="space-y-5">
        {template.fields
          .filter((f) => f.active !== false)
          .sort((a, b) => a.displayOrder - b.displayOrder)
          .map((field) => (
            <OcrFieldRenderer
              key={field.id}
              field={field}
              control={form.control}
              formState={form.formState}
            />
          ))}
      </div>

      <div className="flex gap-3">
        <button
          type="submit"
          disabled={isLoading}
          className="flex-1 rounded-lg bg-blue-600 px-4 py-2 font-medium text-white hover:bg-blue-700 disabled:opacity-50"
        >
          {isLoading ? 'Processing...' : 'Verify & Continue'}
        </button>
      </div>
    </form>
  );
}

interface OcrFieldRendererProps {
  field: OcrFieldResponse;
  control: any;
  formState: any;
}

/**
 * Renders a single OCR field with help text and validation feedback
 */
function OcrFieldRenderer({ field, control, formState }: OcrFieldRendererProps) {
  const error = formState.errors[field.fieldKey];
  const isDirty = formState.dirtyFields[field.fieldKey];

  return (
    <Controller
      name={field.fieldKey}
      control={control}
      render={({ field: fieldProps }) => (
        <FormField
          label={field.label}
          required={field.required}
          error={error?.message as string}
          description={field.helpText}
        >
          <div className="space-y-2">
            <Input
              {...fieldProps}
              type={getInputType(field.dataType)}
              placeholder={`Enter ${field.label.toLowerCase()}`}
              step={field.dataType === 'CURRENCY' ? '0.01' : undefined}
              className={
                isDirty && !error
                  ? 'border-green-500 focus:ring-green-500'
                  : ''
              }
            />
            {isDirty && !error && (
              <p className="text-xs text-green-600">✓ Verified</p>
            )}
            {field.helpText && !error && (
              <p className="text-xs text-gray-500">{field.helpText}</p>
            )}
          </div>
        </FormField>
      )}
    />
  );
}

function getInputType(dataType: string): string {
  switch (dataType.toUpperCase()) {
    case 'EMAIL':
      return 'email';
    case 'PHONE':
    case 'NUMBER':
    case 'CURRENCY':
      return 'number';
    case 'DATE':
      return 'date';
    default:
      return 'text';
  }
}
