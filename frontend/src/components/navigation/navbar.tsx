import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Bell, ChevronDown, LogOut, Menu, User, WifiOff } from 'lucide-react';
import { useQuery } from '@tanstack/react-query';
import { useOnlineStatus } from '@/hooks/use-online-status';
import { Avatar, AvatarFallback } from '@/components/ui/avatar';
import { Button } from '@/components/ui/button';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from '@/components/ui/popover';
import { Badge } from '@/components/ui/badge';
import { useAuth } from '@/hooks/use-auth';
import { initials, formatRelative, titleCase } from '@/utils/format';
import { notificationService } from '@/services/notification.service';
import { MobileSidebar } from './mobile-sidebar';

export function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [mobileOpen, setMobileOpen] = useState(false);
  const online = useOnlineStatus();

  const { data: unread } = useQuery({
    queryKey: ['notifications', 'unread'],
    queryFn: () => notificationService.unreadCount(),
    refetchInterval: 60_000,
    enabled: !!user,
  });

  const { data: notificationsPage, refetch } = useQuery({
    queryKey: ['notifications', 'recent'],
    queryFn: () => notificationService.list({ page: 0, size: 6 }),
    enabled: !!user,
  });

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="sticky top-0 z-30 flex h-16 items-center justify-between gap-4 border-b border-border/40 bg-white/80 px-4 backdrop-blur-xl md:px-6">
      <div className="flex items-center gap-3">
        <Button
          variant="ghost"
          size="icon"
          className="lg:hidden"
          onClick={() => setMobileOpen(true)}
        >
          <Menu className="h-5 w-5" />
        </Button>
        <div className="hidden flex-col md:flex">
          <p className="text-xs font-medium text-muted-foreground">Welcome back</p>
          <p className="font-display text-sm font-semibold">{user?.fullName}</p>
        </div>
      </div>

      <div className="flex items-center gap-2">
        {!online && (
          <Badge variant="destructive" className="gap-1">
            <WifiOff className="h-3 w-3" />
            Offline
          </Badge>
        )}
        <Popover>
          <PopoverTrigger asChild>
            <Button variant="ghost" size="icon" className="relative">
              <Bell className="h-5 w-5" />
              {unread?.unread ? (
                <span className="absolute right-1 top-1 flex h-4 min-w-4 items-center justify-center rounded-full bg-destructive px-1 text-[10px] font-semibold text-white">
                  {unread.unread > 9 ? '9+' : unread.unread}
                </span>
              ) : null}
            </Button>
          </PopoverTrigger>
          <PopoverContent align="end" className="w-80 p-0">
            <div className="border-b border-border/50 p-3">
              <p className="font-display text-sm font-semibold">Notifications</p>
              <p className="text-xs text-muted-foreground">Latest updates from your workspace</p>
            </div>
            <div className="max-h-80 overflow-y-auto">
              {notificationsPage?.content?.length === 0 && (
                <p className="p-6 text-center text-sm text-muted-foreground">
                  You're all caught up.
                </p>
              )}
              {notificationsPage?.content?.map((n) => (
                <button
                  key={n.id}
                  type="button"
                  onClick={async () => {
                    if (n.status === 'UNREAD') {
                      await notificationService.markRead(n.id);
                      refetch();
                    }
                  }}
                  className="flex w-full flex-col gap-1 border-b border-border/40 p-3 text-left text-sm transition-colors hover:bg-secondary"
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="font-medium">{n.title}</span>
                    {n.status === 'UNREAD' && (
                      <Badge variant="default" className="text-[10px]">
                        New
                      </Badge>
                    )}
                  </div>
                  {n.message && (
                    <p className="line-clamp-2 text-xs text-muted-foreground">{n.message}</p>
                  )}
                  <p className="text-[10px] text-muted-foreground">
                    {titleCase(n.type)} · {formatRelative(n.createdAt)}
                  </p>
                </button>
              ))}
            </div>
          </PopoverContent>
        </Popover>

        <DropdownMenu>
          <DropdownMenuTrigger asChild>
            <Button variant="ghost" className="h-10 gap-2 px-2">
              <Avatar className="h-8 w-8">
                <AvatarFallback>{initials(user?.fullName)}</AvatarFallback>
              </Avatar>
              <div className="hidden flex-col text-left sm:flex">
                <span className="text-sm font-medium leading-none">{user?.fullName}</span>
                <span className="mt-0.5 text-xs text-muted-foreground">
                  {titleCase(user?.role)}
                </span>
              </div>
              <ChevronDown className="h-4 w-4 opacity-50" />
            </Button>
          </DropdownMenuTrigger>
          <DropdownMenuContent align="end" className="w-56">
            <DropdownMenuLabel>{user?.email}</DropdownMenuLabel>
            <DropdownMenuSeparator />
            <DropdownMenuItem onClick={() => navigate('/profile')}>
              <User className="h-4 w-4" />
              Profile
            </DropdownMenuItem>
            <DropdownMenuSeparator />
            <DropdownMenuItem onClick={handleLogout} className="text-destructive focus:text-destructive">
              <LogOut className="h-4 w-4" />
              Sign out
            </DropdownMenuItem>
          </DropdownMenuContent>
        </DropdownMenu>
      </div>

      <MobileSidebar open={mobileOpen} onClose={() => setMobileOpen(false)} />
    </header>
  );
}
