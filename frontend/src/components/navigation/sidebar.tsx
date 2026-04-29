import { NavLink } from 'react-router-dom';
import { motion } from 'framer-motion';
import { LifeBuoy } from 'lucide-react';
import { Logo } from '@/components/shared/logo';
import { useAuth } from '@/hooks/use-auth';
import { cn } from '@/utils/cn';
import { NAV_ITEMS } from './nav-config';

export function Sidebar() {
  const { role } = useAuth();

  const items = NAV_ITEMS.filter((i) => (role ? i.roles.includes(role) : false));

  return (
    <aside className="sticky top-0 hidden h-screen w-64 shrink-0 border-r border-border/50 bg-white/80 backdrop-blur-xl lg:flex lg:flex-col">
      <div className="flex h-16 items-center px-5 border-b border-border/40">
        <Logo />
      </div>

      <nav className="flex-1 overflow-y-auto px-3 py-4">
        <p className="px-3 pb-2 text-[10px] font-semibold uppercase tracking-widest text-muted-foreground">
          Workspace
        </p>
        <ul className="flex flex-col gap-1">
          {items.map((item) => (
            <li key={item.to}>
              <NavLink
                to={item.to}
                end={item.end}
                className={({ isActive }) =>
                  cn(
                    'group relative flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition-all',
                    isActive
                      ? 'bg-gradient-to-r from-primary-500/15 to-primary-500/0 text-primary-700'
                      : 'text-muted-foreground hover:bg-secondary hover:text-foreground',
                  )
                }
              >
                {({ isActive }) => (
                  <>
                    {isActive && (
                      <motion.span
                        layoutId="nav-indicator"
                        className="absolute left-0 h-6 w-1 rounded-full bg-primary"
                      />
                    )}
                    <item.icon className="h-[18px] w-[18px]" />
                    <span>{item.label}</span>
                  </>
                )}
              </NavLink>
            </li>
          ))}
        </ul>
      </nav>

      <div className="border-t border-border/40 p-3">
        <a
          href="mailto:support@smartca.com"
          className="flex items-center gap-2 rounded-xl px-3 py-2 text-xs text-muted-foreground transition-colors hover:bg-secondary hover:text-foreground"
        >
          <LifeBuoy className="h-4 w-4" />
          Need help? Contact support
        </a>
      </div>
    </aside>
  );
}
