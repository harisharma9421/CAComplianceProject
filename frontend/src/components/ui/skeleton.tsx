import { cn } from '@/utils/cn';

export function Skeleton({ className, ...props }: React.HTMLAttributes<HTMLDivElement>) {
  return (
    <div
      className={cn(
        'animate-pulse rounded-lg bg-gradient-to-r from-secondary via-muted to-secondary bg-[length:200%_100%] animate-shimmer',
        className,
      )}
      {...props}
    />
  );
}
