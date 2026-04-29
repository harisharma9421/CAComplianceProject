import { useMutation } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { toast } from 'sonner';
import { Lock, Mail, ShieldCheck } from 'lucide-react';
import { applyBackendFieldErrors } from '@/utils/form-errors';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { FormField } from '@/components/ui/form-field';
import { authService } from '@/services/auth.service';
import { useAuth } from '@/hooks/use-auth';
import { roleHome } from '@/routes/protected-route';

const schema = z.object({
  email: z.string().email('Enter a valid email'),
  password: z.string().min(8, 'Password must be at least 8 characters'),
});

type FormValues = z.infer<typeof schema>;

export default function Login() {
  const { setAuth } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const redirectTo = (location.state as { from?: string } | null)?.from;

  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { email: '', password: '' },
  });

  const mutation = useMutation({
    mutationFn: (values: FormValues) => authService.login(values),
    onSuccess: (auth) => {
      setAuth(auth);
      toast.success(`Welcome back, ${auth.fullName}!`);
      navigate(redirectTo ?? roleHome(auth.role), { replace: true });
    },
    onError: (err) => {
      applyBackendFieldErrors<FormValues>(err, form.setError, ['email', 'password']);
    },
  });

  return (
    <section className="container grid min-h-[calc(100vh-4rem)] place-items-center py-12">
      <motion.div
        initial={{ opacity: 0, y: 16 }}
        animate={{ opacity: 1, y: 0 }}
        className="grid w-full max-w-5xl gap-10 lg:grid-cols-2"
      >
        <Card className="p-8 md:p-10">
          <div className="mb-8 flex items-center gap-2 text-primary">
            <ShieldCheck className="h-6 w-6" />
            <span className="font-display font-semibold">Secure sign in</span>
          </div>

          <h1 className="font-display text-3xl font-bold">Welcome back</h1>
          <p className="mt-1 text-sm text-muted-foreground">
            Sign in to your Smart CA workspace.
          </p>

          <form
            onSubmit={form.handleSubmit((v) => mutation.mutate(v))}
            className="mt-8 flex flex-col gap-4"
          >
            <FormField
              label="Email"
              htmlFor="email"
              error={form.formState.errors.email?.message}
              required
            >
              <div className="relative">
                <Mail className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                <Input
                  id="email"
                  type="email"
                  autoComplete="email"
                  placeholder="you@firm.com"
                  className="pl-9"
                  {...form.register('email')}
                />
              </div>
            </FormField>

            <FormField
              label="Password"
              htmlFor="password"
              error={form.formState.errors.password?.message}
              required
            >
              <div className="relative">
                <Lock className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                <Input
                  id="password"
                  type="password"
                  autoComplete="current-password"
                  placeholder="••••••••"
                  className="pl-9"
                  {...form.register('password')}
                />
              </div>
            </FormField>

            <Button
              type="submit"
              variant="gradient"
              size="lg"
              disabled={mutation.isPending}
              className="mt-2 w-full"
            >
              {mutation.isPending ? 'Signing in…' : 'Sign in'}
            </Button>
          </form>

          <p className="mt-6 text-sm text-muted-foreground">
            Don't have an account?{' '}
            <Link to="/register" className="font-medium text-primary hover:underline">
              Create one
            </Link>
          </p>
        </Card>

        <div className="hidden flex-col justify-center gap-6 lg:flex">
          <h2 className="font-display text-3xl font-bold">
            A premium workspace for <span className="brand-text">every CA firm</span>.
          </h2>
          <p className="text-muted-foreground">
            Multi-tenant portal with role-based access, document workflows, task management, and
            analytics — built for compliance-first teams.
          </p>
          <ul className="space-y-3 text-sm">
            {[
              'Super admin approval flow for onboarding firms',
              'Client portals with max-3-firm linking',
              'Real-time notifications & audit trails',
              'End-to-end JWT secured APIs',
            ].map((x) => (
              <li key={x} className="flex items-start gap-2">
                <span className="mt-1 h-2 w-2 rounded-full bg-gradient-brand" />
                {x}
              </li>
            ))}
          </ul>
        </div>
      </motion.div>
    </section>
  );
}
