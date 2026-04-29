import { Avatar, AvatarFallback } from '@/components/ui/avatar';
import { Badge } from '@/components/ui/badge';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Separator } from '@/components/ui/separator';
import { PageHeader } from '@/components/shared/page-header';
import { useAuth } from '@/hooks/use-auth';
import { initials, titleCase } from '@/utils/format';

export default function Profile() {
  const { user } = useAuth();

  return (
    <div className="flex flex-col gap-6">
      <PageHeader title="My profile" description="Account and session details." />
      <Card>
        <CardHeader className="flex flex-row items-center gap-4">
          <Avatar className="h-16 w-16">
            <AvatarFallback>{initials(user?.fullName)}</AvatarFallback>
          </Avatar>
          <div>
            <CardTitle>{user?.fullName}</CardTitle>
            <p className="text-sm text-muted-foreground">{user?.email}</p>
            <Badge variant="default" className="mt-2">
              {titleCase(user?.role)}
            </Badge>
          </div>
        </CardHeader>
        <Separator />
        <CardContent className="grid gap-4 pt-6 md:grid-cols-2">
          <Info label="User ID" value={user?.userId} />
          <Info label="Email" value={user?.email} />
          <Info label="Role" value={titleCase(user?.role)} />
          <Info label="Tenant" value={user?.tenantName ?? '—'} />
        </CardContent>
      </Card>
    </div>
  );
}

function Info({ label, value }: { label: string; value?: React.ReactNode }) {
  return (
    <div className="rounded-xl border border-border/50 bg-secondary/30 p-4">
      <p className="text-xs font-semibold uppercase tracking-wider text-muted-foreground">
        {label}
      </p>
      <p className="mt-1 truncate text-sm">{value || '—'}</p>
    </div>
  );
}
