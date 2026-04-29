import { motion } from 'framer-motion';
import { type LucideIcon } from 'lucide-react';
import { Card } from '@/components/ui/card';
import { cn } from '@/utils/cn';

interface StatCardProps {
  icon: LucideIcon;
  label: string;
  value: number | string;
  hint?: string;
  tone?: 'primary' | 'accent' | 'violet' | 'emerald' | 'rose' | 'amber';
  delay?: number;
  className?: string;
}

const toneMap: Record<NonNullable<StatCardProps['tone']>, string> = {
  primary: 'from-primary-500/15 to-primary-500/0 text-primary-700',
  accent: 'from-teal-500/15 to-teal-500/0 text-teal-700',
  violet: 'from-violet-500/15 to-violet-500/0 text-violet-700',
  emerald: 'from-emerald-500/15 to-emerald-500/0 text-emerald-700',
  rose: 'from-rose-500/15 to-rose-500/0 text-rose-700',
  amber: 'from-amber-500/15 to-amber-500/0 text-amber-700',
};

export function StatCard({
  icon: Icon,
  label,
  value,
  hint,
  tone = 'primary',
  delay = 0,
  className,
}: StatCardProps) {
  return (
    <motion.div
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.35, delay }}
    >
      <Card
        className={cn(
          'relative overflow-hidden border-border/60 p-6 transition-all hover:-translate-y-0.5 hover:shadow-glow',
          className,
        )}
      >
        <div
          className={cn(
            'absolute inset-0 bg-gradient-to-br opacity-70 pointer-events-none',
            toneMap[tone],
          )}
        />
        <div className="relative flex items-start justify-between">
          <div>
            <p className="text-xs font-semibold uppercase tracking-wider text-muted-foreground">
              {label}
            </p>
            <p className="mt-2 font-display text-3xl font-bold tracking-tight">{value}</p>
            {hint && <p className="mt-1 text-xs text-muted-foreground">{hint}</p>}
          </div>
          <div
            className={cn(
              'flex h-11 w-11 items-center justify-center rounded-xl bg-white/70 shadow-soft',
            )}
          >
            <Icon className="h-5 w-5" />
          </div>
        </div>
      </Card>
    </motion.div>
  );
}
