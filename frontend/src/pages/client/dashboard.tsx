import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import {
  ArrowUpRight,
  Briefcase,
  FileText,
  ListChecks,
  Receipt,
  Sparkles,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { PageHeader } from '@/components/shared/page-header';
import { StatCard } from '@/components/shared/stat-card';
import { StatusBadge } from '@/components/shared/status-badge';
import { clientService } from '@/services/client.service';
import { publicService } from '@/services/public.service';
import { formatDate, titleCase } from '@/utils/format';
import { useAuth } from '@/hooks/use-auth';

export default function ClientDashboard() {
  const { user } = useAuth();
  const { data: dashboard, isLoading } = useQuery({
    queryKey: ['client', 'dashboard'],
    queryFn: () => clientService.dashboard(),
  });
  const { data: me } = useQuery({
    queryKey: ['client', 'me'],
    queryFn: () => clientService.me(),
  });
  const { data: firms } = useQuery({
    queryKey: ['public', 'firms'],
    queryFn: () => publicService.approvedFirms(),
  });
  const { data: recentDocs } = useQuery({
    queryKey: ['client', 'documents', { page: 0, size: 5 }],
    queryFn: () => clientService.myDocuments({ page: 0, size: 5, sort: 'createdAt,desc' }),
  });
  const { data: recentTasks } = useQuery({
    queryKey: ['client', 'tasks', { page: 0, size: 5 }],
    queryFn: () => clientService.myTasks({ page: 0, size: 5, sort: 'createdAt,desc' }),
  });

  const linkedFirms = (firms ?? []).filter((f) =>
    (me?.linkedFirmIds ?? []).includes(f.id),
  );
  const docsCount = Object.values(dashboard?.documents ?? {}).reduce(
    (acc: number, v) => acc + (v as number),
    0,
  );
  const tasksCount = Object.values(dashboard?.tasks ?? {}).reduce(
    (acc: number, v) => acc + (v as number),
    0,
  );
  const filingsCount = Object.values(dashboard?.filings ?? {}).reduce(
    (acc: number, v) => acc + (v as number),
    0,
  );

  return (
    <div className="flex flex-col gap-8">
      <PageHeader
        title={`Hi ${user?.fullName?.split(' ')[0] ?? 'there'} 👋`}
        description="Here's what's happening across your firms."
      />

      <div className="grid gap-5 md:grid-cols-2 lg:grid-cols-4">
        <StatCard
          icon={Briefcase}
          label="Linked firms"
          value={linkedFirms.length}
          hint="Max 3"
          tone="primary"
        />
        <StatCard
          icon={FileText}
          label="My documents"
          value={isLoading ? '…' : docsCount}
          tone="accent"
          delay={0.05}
        />
        <StatCard
          icon={ListChecks}
          label="My tasks"
          value={isLoading ? '…' : tasksCount}
          tone="violet"
          delay={0.1}
        />
        <StatCard
          icon={Receipt}
          label="My filings"
          value={isLoading ? '…' : filingsCount}
          tone="emerald"
          delay={0.15}
        />
      </div>

      <div className="grid gap-6 lg:grid-cols-3">
        <Card className="lg:col-span-2">
          <CardHeader className="flex flex-row items-center justify-between">
            <CardTitle>Your firms</CardTitle>
            <Button asChild variant="ghost" size="sm">
              <Link to="/client/firms">
                Manage
                <ArrowUpRight className="h-4 w-4" />
              </Link>
            </Button>
          </CardHeader>
          <CardContent>
            {linkedFirms.length === 0 ? (
              <div className="flex flex-col items-center gap-2 rounded-xl border border-dashed border-border/60 py-10">
                <Sparkles className="h-6 w-6 text-primary" />
                <p className="text-sm">Connect with your first firm.</p>
                <Button asChild variant="gradient" size="sm">
                  <Link to="/client/firms">Browse firms</Link>
                </Button>
              </div>
            ) : (
              <div className="grid gap-3 sm:grid-cols-2">
                {linkedFirms.map((f) => (
                  <div
                    key={f.id}
                    className="flex items-start gap-3 rounded-xl border border-border/50 bg-secondary/30 p-4"
                  >
                    <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-gradient-brand text-white">
                      <Briefcase className="h-5 w-5" />
                    </div>
                    <div className="min-w-0">
                      <p className="truncate font-medium">{f.firmName}</p>
                      <p className="truncate text-xs text-muted-foreground">
                        {f.city ?? '—'}
                        {f.state ? `, ${f.state}` : ''}
                      </p>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Recent documents</CardTitle>
          </CardHeader>
          <CardContent className="flex flex-col gap-2">
            {(recentDocs?.content ?? []).length === 0 && (
              <p className="text-sm text-muted-foreground">Nothing uploaded yet.</p>
            )}
            {(recentDocs?.content ?? []).slice(0, 5).map((d) => (
              <div
                key={d.id}
                className="flex items-center justify-between rounded-lg px-2 py-1.5 hover:bg-secondary"
              >
                <div className="min-w-0">
                  <p className="truncate text-sm font-medium">{d.title}</p>
                  <p className="text-xs text-muted-foreground">{formatDate(d.createdAt)}</p>
                </div>
                <StatusBadge status={d.status} />
              </div>
            ))}
          </CardContent>
        </Card>
      </div>

      <Card>
        <CardHeader className="flex flex-row items-center justify-between">
          <CardTitle>Recent tasks</CardTitle>
          <Button asChild size="sm" variant="ghost">
            <Link to="/client/tasks">
              View all <ArrowUpRight className="h-4 w-4" />
            </Link>
          </Button>
        </CardHeader>
        <CardContent>
          {(recentTasks?.content ?? []).length === 0 ? (
            <p className="text-sm text-muted-foreground">No tasks yet.</p>
          ) : (
            <ul className="flex flex-col gap-2">
              {recentTasks!.content.map((t) => (
                <li
                  key={t.id}
                  className="flex items-center justify-between rounded-xl border border-border/40 bg-secondary/30 px-4 py-3"
                >
                  <div className="min-w-0">
                    <p className="truncate font-medium">{t.title}</p>
                    <p className="text-xs text-muted-foreground">
                      {titleCase(t.priority)} · due {formatDate(t.dueDate)}
                    </p>
                  </div>
                  <StatusBadge status={t.status} />
                </li>
              ))}
            </ul>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
