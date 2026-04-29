import { Component, type ErrorInfo, type ReactNode } from 'react';
import { AlertTriangle, RotateCcw } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { logger } from '@/utils/logger';

interface Props {
  children: ReactNode;
}

interface State {
  error: Error | null;
}

export class ErrorBoundary extends Component<Props, State> {
  state: State = { error: null };

  static getDerivedStateFromError(error: Error): State {
    return { error };
  }

  componentDidCatch(error: Error, info: ErrorInfo): void {
    logger.error('React render error', {
      message: error.message,
      stack: error.stack,
      componentStack: info.componentStack,
    });
  }

  private reset = () => {
    this.setState({ error: null });
  };

  render() {
    if (this.state.error) {
      return (
        <div className="flex min-h-screen items-center justify-center bg-gradient-hero p-6">
          <div className="flex max-w-md flex-col items-center rounded-2xl border border-border/50 bg-white/80 p-10 text-center shadow-card backdrop-blur-xl">
            <div className="mb-4 flex h-12 w-12 items-center justify-center rounded-full bg-destructive/10 text-destructive">
              <AlertTriangle className="h-6 w-6" />
            </div>
            <h1 className="font-display text-xl font-bold">Something went wrong</h1>
            <p className="mt-2 text-sm text-muted-foreground">
              An unexpected error occurred while rendering this page. You can try again or head
              back home.
            </p>
            {import.meta.env.DEV && (
              <pre className="mt-4 max-h-40 w-full overflow-auto rounded-lg bg-secondary/50 p-3 text-left text-[11px] text-muted-foreground">
                {this.state.error.message}
              </pre>
            )}
            <div className="mt-6 flex gap-2">
              <Button variant="gradient" onClick={this.reset}>
                <RotateCcw className="h-4 w-4" /> Try again
              </Button>
              <Button variant="outline" onClick={() => (location.href = '/')}>
                Go home
              </Button>
            </div>
          </div>
        </div>
      );
    }
    return this.props.children;
  }
}
