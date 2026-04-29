import { useMutation } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Link, useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { toast } from 'sonner';
import { applyBackendFieldErrors } from '@/utils/form-errors';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { FormField } from '@/components/ui/form-field';
import { firmRegistrationService } from '@/services/firm-registration.service';

const schema = z.object({
  firmName: z.string().min(2, 'Firm name is required').max(200),
  firmEmail: z.string().email('Enter a valid firm email').max(150),
  firmPhone: z.string().max(20).optional().or(z.literal('')),
  adminFullName: z.string().min(2, 'Admin name is required').max(200),
  adminEmail: z.string().email('Enter a valid admin email').max(150),
  adminPassword: z
    .string()
    .min(8, 'Minimum 8 characters')
    .max(100, 'Maximum 100 characters'),
  registrationNumber: z.string().max(100).optional().or(z.literal('')),
  gstNumber: z.string().max(50).optional().or(z.literal('')),
  address: z.string().max(500).optional().or(z.literal('')),
  city: z.string().max(100).optional().or(z.literal('')),
  state: z.string().max(100).optional().or(z.literal('')),
  country: z.string().max(100).optional().or(z.literal('')),
  postalCode: z.string().max(20).optional().or(z.literal('')),
  website: z.string().max(200).optional().or(z.literal('')),
});

type FormValues = z.infer<typeof schema>;

export default function RegisterFirm() {
  const navigate = useNavigate();
  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      firmName: '',
      firmEmail: '',
      firmPhone: '',
      adminFullName: '',
      adminEmail: '',
      adminPassword: '',
      registrationNumber: '',
      gstNumber: '',
      address: '',
      city: '',
      state: '',
      country: 'India',
      postalCode: '',
      website: '',
    },
  });

  const mutation = useMutation({
    mutationFn: (v: FormValues) =>
      firmRegistrationService.submit({
        ...v,
        firmPhone: v.firmPhone || undefined,
        registrationNumber: v.registrationNumber || undefined,
        gstNumber: v.gstNumber || undefined,
        address: v.address || undefined,
        city: v.city || undefined,
        state: v.state || undefined,
        country: v.country || undefined,
        postalCode: v.postalCode || undefined,
        website: v.website || undefined,
      }),
    onSuccess: () => {
      toast.success('Application submitted. Awaiting super admin approval.');
      navigate('/login');
    },
    onError: (err) => applyBackendFieldErrors<FormValues>(err, form.setError),
  });

  return (
    <section className="container py-12">
      <motion.div
        initial={{ opacity: 0, y: 12 }}
        animate={{ opacity: 1, y: 0 }}
        className="mx-auto max-w-3xl"
      >
        <div className="mb-6">
          <h1 className="font-display text-3xl font-bold">Register your firm</h1>
          <p className="mt-1 text-sm text-muted-foreground">
            Submit your details. A super admin will review and approve your workspace.
          </p>
        </div>

        <Card className="p-6 md:p-8">
          <form
            onSubmit={form.handleSubmit((v) => mutation.mutate(v))}
            className="flex flex-col gap-6"
          >
            <div>
              <p className="mb-4 font-display text-sm font-semibold uppercase tracking-wider text-muted-foreground">
                Firm details
              </p>
              <div className="grid gap-4 md:grid-cols-2">
                <FormField
                  label="Firm name"
                  required
                  error={form.formState.errors.firmName?.message}
                >
                  <Input {...form.register('firmName')} placeholder="Acme & Associates" />
                </FormField>
                <FormField
                  label="Firm email"
                  required
                  error={form.formState.errors.firmEmail?.message}
                >
                  <Input type="email" {...form.register('firmEmail')} placeholder="hello@firm.com" />
                </FormField>
                <FormField label="Firm phone" error={form.formState.errors.firmPhone?.message}>
                  <Input {...form.register('firmPhone')} placeholder="+91 9xxxxxxxxx" />
                </FormField>
                <FormField
                  label="Registration #"
                  error={form.formState.errors.registrationNumber?.message}
                >
                  <Input {...form.register('registrationNumber')} />
                </FormField>
                <FormField label="GST number" error={form.formState.errors.gstNumber?.message}>
                  <Input {...form.register('gstNumber')} />
                </FormField>
                <FormField label="Website" error={form.formState.errors.website?.message}>
                  <Input {...form.register('website')} placeholder="https://…" />
                </FormField>
              </div>
            </div>

            <div>
              <p className="mb-4 font-display text-sm font-semibold uppercase tracking-wider text-muted-foreground">
                Admin account
              </p>
              <div className="grid gap-4 md:grid-cols-2">
                <FormField
                  label="Admin name"
                  required
                  error={form.formState.errors.adminFullName?.message}
                >
                  <Input {...form.register('adminFullName')} />
                </FormField>
                <FormField
                  label="Admin email"
                  required
                  error={form.formState.errors.adminEmail?.message}
                >
                  <Input type="email" {...form.register('adminEmail')} />
                </FormField>
                <FormField
                  label="Admin password"
                  required
                  className="md:col-span-2"
                  error={form.formState.errors.adminPassword?.message}
                >
                  <Input type="password" {...form.register('adminPassword')} />
                </FormField>
              </div>
            </div>

            <div>
              <p className="mb-4 font-display text-sm font-semibold uppercase tracking-wider text-muted-foreground">
                Address
              </p>
              <div className="grid gap-4 md:grid-cols-2">
                <FormField
                  label="Street address"
                  className="md:col-span-2"
                  error={form.formState.errors.address?.message}
                >
                  <Input {...form.register('address')} />
                </FormField>
                <FormField label="City" error={form.formState.errors.city?.message}>
                  <Input {...form.register('city')} />
                </FormField>
                <FormField label="State" error={form.formState.errors.state?.message}>
                  <Input {...form.register('state')} />
                </FormField>
                <FormField label="Country" error={form.formState.errors.country?.message}>
                  <Input {...form.register('country')} />
                </FormField>
                <FormField label="Postal code" error={form.formState.errors.postalCode?.message}>
                  <Input {...form.register('postalCode')} />
                </FormField>
              </div>
            </div>

            <div className="flex flex-col-reverse items-center justify-between gap-3 border-t border-border/40 pt-6 sm:flex-row">
              <Link
                to="/register"
                className="text-sm text-muted-foreground hover:text-foreground"
              >
                ← Back
              </Link>
              <Button
                type="submit"
                variant="gradient"
                size="lg"
                disabled={mutation.isPending}
                className="w-full sm:w-auto"
              >
                {mutation.isPending ? 'Submitting…' : 'Submit for approval'}
              </Button>
            </div>
          </form>
        </Card>
      </motion.div>
    </section>
  );
}
