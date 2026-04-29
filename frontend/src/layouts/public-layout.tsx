import { Link, NavLink, Outlet } from 'react-router-dom';
import { motion } from 'framer-motion';
import { ArrowRight } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Logo } from '@/components/shared/logo';
import { useAuth } from '@/hooks/use-auth';

export function PublicLayout() {
  const { user } = useAuth();

  return (
    <div className="flex min-h-screen flex-col bg-gradient-hero">
      <header className="sticky top-0 z-40 border-b border-border/40 bg-white/70 backdrop-blur-xl">
        <div className="container flex h-16 items-center justify-between">
          <Link to="/">
            <Logo />
          </Link>
          <nav className="hidden items-center gap-8 md:flex">
            {[
              { to: '/#features', label: 'Features' },
              { to: '/#how', label: 'How it works' },
              { to: '/#firms', label: 'Firms' },
              { to: '/register/client', label: 'For Clients' },
            ].map((l) => (
              <a
                key={l.to}
                href={l.to}
                className="text-sm font-medium text-muted-foreground transition-colors hover:text-foreground"
              >
                {l.label}
              </a>
            ))}
          </nav>
          <div className="flex items-center gap-2">
            {user ? (
              <Button asChild variant="gradient" size="sm">
                <NavLink to={roleHome(user.role)}>
                  Go to dashboard <ArrowRight className="h-4 w-4" />
                </NavLink>
              </Button>
            ) : (
              <>
                <Button asChild variant="ghost" size="sm">
                  <Link to="/login">Sign in</Link>
                </Button>
                <Button asChild variant="gradient" size="sm">
                  <Link to="/register">Get started</Link>
                </Button>
              </>
            )}
          </div>
        </div>
      </header>

      <main className="flex-1">
        <Outlet />
      </main>

      <footer className="border-t border-border/40 bg-white/60 backdrop-blur-xl">
        <div className="container flex flex-col items-center justify-between gap-3 py-8 sm:flex-row">
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            className="flex items-center gap-3"
          >
            <Logo />
          </motion.div>
          <p className="text-xs text-muted-foreground">
            © {new Date().getFullYear()} Smart CA — Tax & Compliance Automation. All rights reserved.
          </p>
        </div>
      </footer>
    </div>
  );
}

function roleHome(role: string) {
  switch (role) {
    case 'SUPER_ADMIN':
      return '/admin';
    case 'CA_ADMIN':
    case 'CA_STAFF':
      return '/firm';
    case 'CLIENT':
      return '/client';
    default:
      return '/';
  }
}
