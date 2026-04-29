import { Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import {
  ArrowRight,
  Briefcase,
  CheckCircle2,
  FileText,
  Gauge,
  Lock,
  Rocket,
  ShieldCheck,
  Sparkles,
  Users,
  Zap,
} from 'lucide-react';
import { useQuery } from '@tanstack/react-query';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { publicService } from '@/services/public.service';

const FEATURES = [
  {
    icon: Briefcase,
    title: 'Multi-tenant CA firms',
    description:
      'Each firm gets its own workspace with staff, clients, services, and analytics — all isolated and secure.',
  },
  {
    icon: FileText,
    title: 'Document workflows',
    description:
      'Drag-and-drop uploads with version control, review states, and per-client folders out of the box.',
  },
  {
    icon: Gauge,
    title: 'Real-time analytics',
    description:
      'Beautiful dashboards show filings, overdue tasks, and progress at a glance — for admins and clients.',
  },
  {
    icon: ShieldCheck,
    title: 'Compliance-first',
    description:
      'JWT auth, role-based access, and audit trails are built in. Your data stays yours.',
  },
  {
    icon: Zap,
    title: 'Tasks & deadlines',
    description:
      'Assign work to staff, set due dates, and never miss a filing cycle again.',
  },
  {
    icon: Rocket,
    title: 'Fast onboarding',
    description:
      'Clients pick up to 3 firms, upload documents in seconds, and track every request in one place.',
  },
];

const STEPS = [
  {
    step: '01',
    title: 'Firms apply',
    description:
      'CA firms register with their details. A super-admin reviews and approves the workspace.',
  },
  {
    step: '02',
    title: 'Clients connect',
    description:
      'Clients sign up and link to up to three approved firms to access their catalog of services.',
  },
  {
    step: '03',
    title: 'Work gets done',
    description:
      'Upload documents, create tasks, track filings, and share progress — all inside Smart CA.',
  },
];

export default function Landing() {
  const { data: firms } = useQuery({
    queryKey: ['public', 'firms'],
    queryFn: () => publicService.approvedFirms(),
  });

  return (
    <div>
      {/* HERO */}
      <section className="relative overflow-hidden">
        <div className="absolute inset-0 -z-10 bg-gradient-hero" />
        <div className="container flex flex-col items-center gap-10 py-20 text-center md:py-32">
          <motion.div
            initial={{ opacity: 0, y: 16 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5 }}
          >
            <Badge
              variant="default"
              className="gap-1.5 rounded-full border-border/50 bg-white/70 px-4 py-1.5 backdrop-blur-md"
            >
              <Sparkles className="h-3.5 w-3.5" />
              Trusted by chartered accountants across India
            </Badge>
          </motion.div>

          <motion.h1
            initial={{ opacity: 0, y: 16 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5, delay: 0.05 }}
            className="max-w-4xl text-balance font-display text-4xl font-bold leading-[1.05] tracking-tight md:text-6xl"
          >
            Run your CA practice like a <span className="brand-text">premium</span> SaaS.
          </motion.h1>

          <motion.p
            initial={{ opacity: 0, y: 16 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5, delay: 0.1 }}
            className="max-w-2xl text-balance text-base text-muted-foreground md:text-lg"
          >
            Smart CA is the all-in-one portal for tax and compliance automation — workspaces for firms,
            self-serve access for clients, and zero-spreadsheet workflows for both.
          </motion.p>

          <motion.div
            initial={{ opacity: 0, y: 16 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5, delay: 0.15 }}
            className="flex flex-col gap-3 sm:flex-row"
          >
            <Button asChild size="lg" variant="gradient">
              <Link to="/register/firm">
                Register your firm <ArrowRight className="h-4 w-4" />
              </Link>
            </Button>
            <Button asChild size="lg" variant="outline">
              <Link to="/register/client">Sign up as a client</Link>
            </Button>
          </motion.div>

          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            transition={{ delay: 0.3 }}
            className="mt-10 grid w-full max-w-4xl grid-cols-2 gap-4 md:grid-cols-4"
          >
            {[
              { label: 'Firms onboarded', value: `${firms?.length ?? 0}+` },
              { label: 'Avg. setup time', value: '10 min' },
              { label: 'Uptime SLA', value: '99.9%' },
              { label: 'Happy clients', value: '5k+' },
            ].map((s) => (
              <div
                key={s.label}
                className="rounded-xl border border-border/50 bg-white/70 p-4 text-left backdrop-blur-md"
              >
                <p className="font-display text-2xl font-bold">{s.value}</p>
                <p className="text-xs text-muted-foreground">{s.label}</p>
              </div>
            ))}
          </motion.div>
        </div>
      </section>

      {/* FEATURES */}
      <section id="features" className="container py-20">
        <div className="mx-auto max-w-2xl text-center">
          <Badge variant="accent" className="mb-3">
            Platform
          </Badge>
          <h2 className="font-display text-3xl font-bold md:text-4xl">
            Everything your practice needs.
          </h2>
          <p className="mt-3 text-muted-foreground">
            Client management, document workflows, task tracking, filings, and analytics — unified.
          </p>
        </div>
        <div className="mt-14 grid gap-6 md:grid-cols-2 lg:grid-cols-3">
          {FEATURES.map((f, i) => (
            <motion.div
              key={f.title}
              initial={{ opacity: 0, y: 16 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true }}
              transition={{ duration: 0.4, delay: i * 0.04 }}
            >
              <Card className="h-full p-6 transition-all hover:-translate-y-1 hover:shadow-glow">
                <div className="mb-4 flex h-12 w-12 items-center justify-center rounded-xl bg-gradient-to-br from-primary-500/20 to-teal-500/20 text-primary-700">
                  <f.icon className="h-6 w-6" />
                </div>
                <h3 className="font-display text-lg font-semibold">{f.title}</h3>
                <p className="mt-1 text-sm text-muted-foreground">{f.description}</p>
              </Card>
            </motion.div>
          ))}
        </div>
      </section>

      {/* HOW IT WORKS */}
      <section id="how" className="border-t border-border/40 bg-secondary/30 py-20">
        <div className="container">
          <div className="mx-auto max-w-2xl text-center">
            <Badge className="mb-3">How it works</Badge>
            <h2 className="font-display text-3xl font-bold md:text-4xl">
              From signup to signed in <br className="hidden sm:block" />in three steps.
            </h2>
          </div>
          <div className="mt-14 grid gap-6 md:grid-cols-3">
            {STEPS.map((s) => (
              <Card key={s.step} className="relative p-6">
                <div className="absolute right-4 top-4 text-6xl font-bold text-primary/10">
                  {s.step}
                </div>
                <h3 className="font-display text-lg font-semibold">{s.title}</h3>
                <p className="mt-2 text-sm text-muted-foreground">{s.description}</p>
                <CheckCircle2 className="mt-4 h-5 w-5 text-teal-600" />
              </Card>
            ))}
          </div>
        </div>
      </section>

      {/* FIRMS */}
      <section id="firms" className="container py-20">
        <div className="mx-auto max-w-2xl text-center">
          <Badge variant="accent" className="mb-3">
            Network
          </Badge>
          <h2 className="font-display text-3xl font-bold md:text-4xl">
            Partner firms already on Smart CA
          </h2>
          <p className="mt-3 text-muted-foreground">
            Browse the directory of approved firms your clients can connect with today.
          </p>
        </div>

        <div className="mt-12 grid gap-4 md:grid-cols-2 lg:grid-cols-3">
          {(firms ?? []).slice(0, 6).map((firm) => (
            <Card key={firm.id} className="p-5">
              <div className="flex items-start gap-3">
                <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-gradient-brand text-white">
                  <Briefcase className="h-5 w-5" />
                </div>
                <div className="min-w-0">
                  <p className="truncate font-display font-semibold">{firm.firmName}</p>
                  <p className="truncate text-xs text-muted-foreground">
                    {firm.city ?? '—'}
                    {firm.state ? `, ${firm.state}` : ''}
                  </p>
                </div>
              </div>
            </Card>
          ))}
          {(firms?.length ?? 0) === 0 && (
            <p className="col-span-full rounded-xl border border-dashed p-10 text-center text-muted-foreground">
              Be the first — register your firm today.
            </p>
          )}
        </div>
      </section>

      {/* CTA */}
      <section className="container pb-24">
        <Card className="relative overflow-hidden bg-gradient-brand p-12 text-white">
          <div className="absolute inset-0 opacity-20 [background:radial-gradient(ellipse_at_top_right,_white,_transparent_60%)]" />
          <div className="relative flex flex-col items-start justify-between gap-6 md:flex-row md:items-center">
            <div>
              <h3 className="font-display text-2xl font-bold md:text-3xl">
                Ready to modernize your practice?
              </h3>
              <p className="mt-2 max-w-xl text-white/80">
                Free to start. Onboard your team in minutes and give clients a portal they'll love.
              </p>
            </div>
            <div className="flex gap-2">
              <Button asChild size="lg" variant="secondary">
                <Link to="/register/firm">Register firm</Link>
              </Button>
              <Button
                asChild
                size="lg"
                variant="outline"
                className="border-white/30 bg-transparent text-white hover:bg-white/10"
              >
                <Link to="/login">
                  <Lock className="h-4 w-4" /> Sign in
                </Link>
              </Button>
            </div>
          </div>
          <div className="relative mt-6 grid grid-cols-2 gap-4 text-sm text-white/80 md:grid-cols-4">
            {[
              { icon: Users, label: 'Role-based access' },
              { icon: Gauge, label: 'Realtime dashboards' },
              { icon: FileText, label: 'Document vault' },
              { icon: ShieldCheck, label: 'Audit trail' },
            ].map((x) => (
              <div key={x.label} className="flex items-center gap-2">
                <x.icon className="h-4 w-4" />
                {x.label}
              </div>
            ))}
          </div>
        </Card>
      </section>
    </div>
  );
}
