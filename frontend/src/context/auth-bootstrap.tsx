import { useEffect, type PropsWithChildren } from 'react';
import { useAuthStore } from './auth-store';

export function AuthBootstrap({ children }: PropsWithChildren) {
  const hydrate = useAuthStore((s) => s.hydrate);
  const hydrated = useAuthStore((s) => s.hydrated);

  useEffect(() => {
    hydrate();
  }, [hydrate]);

  if (!hydrated) {
    return (
      <div className="flex h-screen w-screen items-center justify-center bg-gradient-hero">
        <div className="flex items-center gap-3 text-muted-foreground">
          <span className="h-3 w-3 animate-ping rounded-full bg-primary" />
          Loading Smart CA…
        </div>
      </div>
    );
  }

  return <>{children}</>;
}
