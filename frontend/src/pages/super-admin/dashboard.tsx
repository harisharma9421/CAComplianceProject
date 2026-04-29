import { useQuery } from '@tanstack/react-query';
import {
  Briefcase,
  CheckCircle2,
  Clock,
  FileText,
  ListChecks,
  Users,
  Wrench,
  XCircle,
} from 'lucide-react';
import {
  Bar,
  BarChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { PageHeader } from '@/components/shared/page-header';
import { StatCard } from '@/components/shared/stat-card';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import { superAdminService } from '@/services/super-admin.service';

export default function AdminDashboard() {
  const { data, isLoading } = useQuery({
    queryKey: ['super-admin', 'dashboard'],
    queryFn: () => superAdminService.dashboard(),
  });

  const firmSplit = [
    { label: 'Pending', value: data?.pendingFirms ?? 0 },
    { label: 'Approved', value: data?.approvedFirms ?? 0 },
    { label: 'Rejected', value: data?.rejectedFirms ?? 0 },
  ];

  return (
    <div className="flex flex-col gap-8">
      <PageHeader
        title="Platform overview"
        description="A bird's-eye view of every firm, client, and filing on Smart CA."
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
            icon={Briefcase}
            label="Total firms"
            value={data?.totalFirms ?? 0}
            hint={`${data?.approvedFirms ?? 0} approved`}
            tone="primary"
            delay={0}
          />
          <StatCard
            icon={Users}
            label="Clients"
            value={data?.totalClients ?? 0}
            tone="violet"
            delay={0.05}
          />
          <StatCard
            icon={FileText}
            label="Documents"
            value={data?.totalDocuments ?? 0}
            tone="accent"
            delay={0.1}
          />
          <StatCard
            icon={ListChecks}
            label="Tasks"
            value={data?.totalTasks ?? 0}
            tone="emerald"
            delay={0.15}
          />
        </div>
      )}

      <div className="grid gap-6 lg:grid-cols-3">
        <Card className="lg:col-span-2">
          <CardHeader>
            <CardTitle>Firm lifecycle</CardTitle>
          </CardHeader>
          <CardContent className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={firmSplit}>
                <CartesianGrid strokeDasharray="3 3" strokeOpacity={0.2} />
                <XAxis dataKey="label" className="text-xs" />
                <YAxis allowDecimals={false} className="text-xs" />
                <Tooltip
                  contentStyle={{
                    borderRadius: 12,
                    border: '1px solid rgba(99,102,241,0.15)',
                    background: 'white',
                  }}
                />
                <Bar dataKey="value" fill="#6366f1" radius={[8, 8, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Highlights</CardTitle>
          </CardHeader>
          <CardContent className="flex flex-col gap-4">
            <HighlightRow
              icon={Clock}
              label="Pending firm requests"
              value={data?.pendingFirms ?? 0}
              tone="text-amber-600"
            />
            <HighlightRow
              icon={CheckCircle2}
              label="Approved firms"
              value={data?.approvedFirms ?? 0}
              tone="text-emerald-600"
            />
            <HighlightRow
              icon={XCircle}
              label="Rejected firms"
              value={data?.rejectedFirms ?? 0}
              tone="text-rose-600"
            />
            <HighlightRow
              icon={Wrench}
              label="Master services"
              value={data?.totalServices ?? 0}
              tone="text-primary"
            />
            <HighlightRow
              icon={Users}
              label="Total users"
              value={data?.totalUsers ?? 0}
              tone="text-violet-600"
            />
          </CardContent>
        </Card>
      </div>
    </div>
  );
}

function HighlightRow({
  icon: Icon,
  label,
  value,
  tone,
}: {
  icon: React.ComponentType<{ className?: string }>;
  label: string;
  value: number;
  tone: string;
}) {
  return (
    <div className="flex items-center justify-between rounded-xl border border-border/50 bg-secondary/30 px-3 py-2.5">
      <div className="flex items-center gap-3 text-sm">
        <Icon className={`h-4 w-4 ${tone}`} />
        <span>{label}</span>
      </div>
      <span className="font-display font-bold">{value}</span>
    </div>
  );
}
