import { useMemo } from 'react';
import { useForm, Controller, FieldValues } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { FormField } from '@/components/ui/form-field';
import { Input } from '@/components/ui/input';
import { Textarea } from '@/components/ui/textarea';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Checkbox } from '@/components/ui/checkbox';
import { RadioGroup, RadioGroupItem } from '@/components/ui/radio-group';
import { Label } from '@/components/ui/label';
import type { FormFieldResponse, ServiceFormTemplateResponse } from '@/types/api';

interface DynamicFormProps {
  template: ServiceFormTemplateResponse;
  onSubmit: (data: any) => void;
  isLoading?: boolean;
}

/**
 * Dynamically renders a form based on ServiceFormTemplateResponse
 * Handles various field types: TEXT, NUMBER, EMAIL, DATE, TEXTAREA, SELECT, CHECKBOX, RADIO, CURRENCY
 */
export function DynamicFormRenderer({ template, onSubmit, isLoading }: DynamicFormProps) {
  // Build Zod schema dynamically
  const zodSchema = useMemo(() => {
    let schemaObject: Record<string, any> = {};

    template.fields
      .filter((f) => f.active !== false)
      .forEach((field) => {
        let fieldSchema: any = z.any();

        switch (field.fieldType.toUpperCase()) {
          case 'TEXT':
          case 'TEXTAREA':
            fieldSchema = z.string();
            break;
          case 'EMAIL':
            fieldSchema = z.string().email('Invalid email');
            break;
          case 'NUMBER':
          case 'CURRENCY':
            fieldSchema = z.number().or(z.string().regex(/^\d+(\.\d{1,2})?$/));
            break;
          case 'DATE':
            fieldSchema = z.string().regex(/^\d{4}-\d{2}-\d{2}$/);
            break;
          case 'CHECKBOX':
            fieldSchema = z.boolean();
            break;
          case 'RADIO':
          case 'SELECT':
            fieldSchema = z.string();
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

        // Make required if necessary
        if (field.required) {
          fieldSchema = fieldSchema.refine(
            (val) => val !== null && val !== undefined && val !== '',
            `${field.label} is required`,
          );
        } else {
          fieldSchema = fieldSchema.optional().or(z.literal(''));
        }

        schemaObject[field.fieldKey] = fieldSchema;
      });

    return z.object(schemaObject);
  }, [template.fields]);

  const form = useForm({
    resolver: zodResolver(zodSchema),
    defaultValues: template.fields.reduce(
      (acc, field) => {
        acc[field.fieldKey] = field.fieldType === 'CHECKBOX' ? false : '';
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
      {template.instructions && (
        <div className="rounded-lg bg-blue-50 p-4 text-sm text-blue-900">
          {template.instructions}
        </div>
      )}

      <div className="space-y-4">
        {template.fields
          .filter((f) => f.active !== false)
          .sort((a, b) => a.displayOrder - b.displayOrder)
          .map((field) => (
            <FormFieldRenderer
              key={field.id}
              field={field}
              control={form.control}
              formState={form.formState}
            />
          ))}
      </div>

      <button
        type="submit"
        disabled={isLoading}
        className="w-full rounded-lg bg-blue-600 px-4 py-2 font-medium text-white hover:bg-blue-700 disabled:opacity-50"
      >
        {isLoading ? 'Submitting...' : 'Submit'}
      </button>
    </form>
  );
}

interface FormFieldRendererProps {
  field: FormFieldResponse;
  control: any;
  formState: any;
}

/**
 * Renders a single form field based on its type
 */
function FormFieldRenderer({ field, control, formState }: FormFieldRendererProps) {
  const options = field.options ? JSON.parse(field.options) : [];
  const error = formState.errors[field.fieldKey];

  return (
    <Controller
      name={field.fieldKey}
      control={control}
      render={({ field: fieldProps }) => {
        switch (field.fieldType.toUpperCase()) {
          case 'TEXTAREA':
            return (
              <FormField
                label={field.label}
                required={field.required}
                error={error?.message as string}
              >
                <Textarea
                  {...fieldProps}
                  placeholder={field.placeholder}
                  className="min-h-[100px]"
                />
              </FormField>
            );

          case 'EMAIL':
            return (
              <FormField
                label={field.label}
                required={field.required}
                error={error?.message as string}
              >
                <Input
                  {...fieldProps}
                  type="email"
                  placeholder={field.placeholder}
                />
              </FormField>
            );

          case 'NUMBER':
          case 'CURRENCY':
            return (
              <FormField
                label={field.label}
                required={field.required}
                error={error?.message as string}
              >
                <Input
                  {...fieldProps}
                  type="number"
                  placeholder={field.placeholder}
                  step={field.fieldType === 'CURRENCY' ? '0.01' : '1'}
                />
              </FormField>
            );

          case 'DATE':
            return (
              <FormField
                label={field.label}
                required={field.required}
                error={error?.message as string}
              >
                <Input {...fieldProps} type="date" placeholder={field.placeholder} />
              </FormField>
            );

          case 'SELECT':
            return (
              <FormField
                label={field.label}
                required={field.required}
                error={error?.message as string}
              >
                <Select value={fieldProps.value || ''} onValueChange={fieldProps.onChange}>
                  <SelectTrigger>
                    <SelectValue placeholder={field.placeholder || 'Select option'} />
                  </SelectTrigger>
                  <SelectContent>
                    {options.map((opt: any) => (
                      <SelectItem
                        key={opt.value || opt}
                        value={opt.value || opt}
                      >
                        {opt.label || opt}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </FormField>
            );

          case 'RADIO':
            return (
              <FormField label={field.label} required={field.required} error={error?.message as string}>
                <RadioGroup value={fieldProps.value || ''} onValueChange={fieldProps.onChange}>
                  <div className="space-y-2">
                    {options.map((opt: any) => (
                      <div key={opt.value || opt} className="flex items-center space-x-2">
                        <RadioGroupItem
                          value={opt.value || opt}
                          id={`${field.fieldKey}-${opt.value || opt}`}
                        />
                        <Label htmlFor={`${field.fieldKey}-${opt.value || opt}`}>
                          {opt.label || opt}
                        </Label>
                      </div>
                    ))}
                  </div>
                </RadioGroup>
              </FormField>
            );

          case 'CHECKBOX':
            return (
              <div className="flex items-center space-x-2">
                <Checkbox
                  {...fieldProps}
                  checked={fieldProps.value === true}
                  onCheckedChange={fieldProps.onChange}
                  id={field.fieldKey}
                />
                <Label htmlFor={field.fieldKey}>
                  {field.label}
                  {field.required && <span className="text-red-500">*</span>}
                </Label>
              </div>
            );

          case 'TEXT':
          default:
            return (
              <FormField
                label={field.label}
                required={field.required}
                error={error?.message as string}
              >
                <Input
                  {...fieldProps}
                  type="text"
                  placeholder={field.placeholder}
                />
              </FormField>
            );
        }
      }}
    />
  );
}
