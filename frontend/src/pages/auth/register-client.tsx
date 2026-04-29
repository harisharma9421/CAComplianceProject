import { useMutation, useQuery } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Link, useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { toast } from 'sonner';
import { useState } from 'react';
import { applyBackendFieldErrors } from '@/utils/form-errors';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { FormField } from '@/components/ui/form-field';
import { MultiFirmSelect } from '@/components/shared/multi-firm-select';
import { publicService } from '@/services/public.service';
import { clientService } from '@/services/client.service';
import { authService } from '@/services/auth.service';
import { useAuth } from '@/hooks/use-auth';
import type { UUID } from '@/types/api';

const schema = z.object({
  fullName: z.string().min(2, 'Required').max(200),
  email: z.string().email().max(150),
  password: z.string().min(8, 'Minimum 8 characters').max(100),
  phone: z.string().max(20).optional().or(z.literal('')),
});

type FormValues = z.infer<typeof schema>;

export default function RegisterClient() {
  const navigate = useNavigate();
  const { setAuth } = useAuth();
  const [firmIds, setFirmIds] = useState<UUID[]>([]);

  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { fullName: '', email: '', password: '', phone: '' },
  });

  const firmsQuery = useQuery({
    queryKey: ['public', 'firms'],
    queryFn: () => publicService.approvedFirms(),
  });

  const mutation = useMutation({
    mutationFn: async (v: FormValues) => {
      await clientService.register({
        fullName: v.fullName,
        email: v.email,
        password: v.password,
        phone: v.phone || undefined,
        firmIds,
      });
      // Auto-login after registration
      return authService.login({ email: v.email, password: v.password });
    },
    onSuccess: (auth) => {
      setAuth(auth);
      toast.success(`Welcome, ${auth.fullName}!`);
      navigate('/client');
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
          <h1 className="font-display text-3xl font-bold">Create your client account</h1>
          <p className="mt-1 text-sm text-muted-foreground">
            Sign up and connect with up to 3 CA firms.
          </p>
        </div>

        <Card className="p-6 md:p-8">
          <form
            onSubmit={form.handleSubmit((v) => mutation.mutate(v))}
            className="flex flex-col gap-6"
          >
            <div className="grid gap-4 md:grid-cols-2">
              <FormField
                label="Full name"
                required
                error={form.formState.errors.fullName?.message}
              >
                <Input {...form.register('fullName')} />
              </FormField>
              <FormField label="Phone" error={form.formState.errors.phone?.message}>
                <Input {...form.register('phone')} placeholder="+91 9xxxxxxxxx" />
              </FormField>
              <FormField
                label="Email"
                required
                error={form.formState.errors.email?.message}
              >
                <Input type="email" {...form.register('email')} />
              </FormField>
              <FormField
                label="Password"
                required
                error={form.formState.errors.password?.message}
                hint="At least 8 characters"
              >
                <Input type="password" {...form.register('password')} />
              </FormField>
            </div>

            <FormField label="Select up to 3 firms" hint="You can add or remove firms later.">
              <MultiFirmSelect
                firms={firmsQuery.data ?? []}
                value={firmIds}
                onChange={setFirmIds}
                max={3}
                disabled={firmsQuery.isLoading}
              />
            </FormField>

            <div className="flex flex-col-reverse items-center justify-between gap-3 border-t border-border/40 pt-6 sm:flex-row">
              <Link to="/register" className="text-sm text-muted-foreground hover:text-foreground">
                ← Back
              </Link>
              <Button
                type="submit"
                variant="gradient"
                size="lg"
                disabled={mutation.isPending}
                className="w-full sm:w-auto"
              >
                {mutation.isPending ? 'Creating account…' : 'Create account'}
              </Button>
            </div>
          </form>
        </Card>
      </motion.div>
    </section>
  );
}
