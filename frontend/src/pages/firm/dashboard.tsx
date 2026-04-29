import { useQuery } from '@tanstack/react-query';
import { AlertTriangle, FileText, Hourglass, ListChecks, Receipt, Users } from 'lucide-react';
import {
  Cell,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
} from 'recharts';
import { PageHeader } from '@/components/shared/page-header';
import { StatCard } from '@/components/shared/stat-card';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Progress } from '@/components/ui/progress';
import { Skeleton } from '@/components/ui/skeleton';
import { firmService } from '@/services/firm.service';
import { titleCase } from '@/utils/format';

const COLORS = ['#6366f1', '#14b8a6', '#f59e0b', '#ef4444', '#8b5cf6', '#0ea5e9'];

export default function FirmDashboard() {
  const { data, isLoading } = useQuery({
    queryKey: ['firm', 'dashboard'],
    queryFn: () => firmService.dashboard(),
  });

  const tasksData = Object.entries(data?.tasksByStatus ?? {}).map(([name, value]) => ({
    name: titleCase(name),
    value,
  }));
  const docsData = Object.entries(data?.documentsByStatus ?? {}).map(([name, value]) => ({
    name: titleCase(name),
    value,
  }));

  return (
    <div className="flex flex-col gap-8">
      <PageHeader
        title="Firm dashboard"
        description="Everything going on inside your workspace, at a glance."
      />

      {isLoading ? (
        <div className="grid gap-5 md:grid-cols-2 lg:grid-cols-4">
          {Array.from({ length: 4 }).map((_, i) => (
            <Skeleton key={i} className="h-32 w-full" />
          ))}
        </div>
      ) : (
        <div className="grid gap-5 md:grid-cols-2 lg:grid-cols-4">
          <StatCard
            icon={Users}
            label="Clients"
            value={data?.totalClients ?? 0}
            tone="primary"
          />
          <StatCard
            icon={FileText}
            label="Documents"
            value={data?.totalDocuments ?? 0}
            hint={`${data?.pendingDocumentsCount ?? 0} pending review`}
            tone="accent"
            delay={0.05}
          />
          <StatCard
            icon={ListChecks}
            label="Tasks"
            value={data?.totalTasks ?? 0}
            hint={`${data?.overdueTasksCount ?? 0} overdue`}
            tone="emerald"
            delay={0.1}
          />
          <StatCard
            icon={Receipt}
            label="Filings"
            value={data?.totalFilings ?? 0}
            tone="violet"
            delay={0.15}
          />
        </div>
      )}

      <div className="grid gap-6 lg:grid-cols-3">
        <Card className="lg:col-span-2">
          <CardHeader>
            <CardTitle>Work progress</CardTitle>
          </CardHeader>
          <CardContent className="flex flex-col gap-6">
            <div>
              <div className="mb-2 flex items-center justify-between text-sm">
                <span className="font-medium">Overall completion</span>
                <span className="font-display font-bold">
                  {data?.workProgressPercent ?? 0}%
                </span>
              </div>
              <Progress value={data?.workProgressPercent ?? 0} />
            </div>
            <div className="grid gap-4 md:grid-cols-2">
              <MiniStat
                label="Overdue tasks"
                value={data?.overdueTasksCount ?? 0}
                icon={AlertTriangle}
                tone="text-rose-600"
              />
              <MiniStat
                label="Pending documents"
                value={data?.pendingDocumentsCount ?? 0}
                icon={Hourglass}
                tone="text-amber-600"
              />
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Tasks by status</CardTitle>
          </CardHeader>
          <CardContent className="h-60">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={tasksData}
                  innerRadius={45}
                  outerRadius={75}
                  paddingAngle={2}
                  dataKey="value"
                >
                  {tasksData.map((_, i) => (
                    <Cell key={i} fill={COLORS[i % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip
                  contentStyle={{
                    borderRadius: 12,
                    border: '1px solid rgba(99,102,241,0.15)',
                  }}
                />
              </PieChart>
            </ResponsiveContainer>
            <div className="-mt-4 grid grid-cols-2 gap-1 text-xs text-muted-foreground">
              {tasksData.map((t, i) => (
                <div key={t.name} className="flex items-center gap-1.5">
                  <span
                    className="inline-block h-2 w-2 rounded-full"
                    style={{ backgroundColor: COLORS[i % COLORS.length] }}
                  />
                  {t.name} · {t.value}
                </div>
              ))}
            </div>
          </CardContent>
        </Card>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Documents by status</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="grid gap-4 md:grid-cols-5">
            {docsData.map((d, i) => (
              <div
                key={d.name}
                className="rounded-xl border border-border/50 bg-secondary/30 p-4"
              >
                <div className="flex items-center gap-2">
                  <span
                    className="inline-block h-2 w-2 rounded-full"
                    style={{ backgroundColor: COLORS[i % COLORS.length] }}
                  />
                  <p className="text-xs font-semibold uppercase tracking-wider text-muted-foreground">
                    {d.name}
                  </p>
                </div>
                <p className="mt-2 font-display text-2xl font-bold">{d.value}</p>
              </div>
            ))}
            {docsData.length === 0 && (
              <p className="col-span-full text-sm text-muted-foreground">No data yet.</p>
            )}
          </div>
        </CardContent>
      </Card>
    </div>
  );
}

function MiniStat({
  label,
  value,
  icon: Icon,
  tone,
}: {
  label: string;
  value: number;
  icon: React.ComponentType<{ className?: string }>;
  tone: string;
}) {
  return (
    <div className="flex items-center justify-between rounded-xl border border-border/50 bg-secondary/30 p-4">
      <div className="flex items-center gap-3">
        <Icon className={`h-5 w-5 ${tone}`} />
        <span className="text-sm font-medium">{label}</span>
      </div>
      <span className="font-display text-xl font-bold">{value}</span>
    </div>
  );
}
