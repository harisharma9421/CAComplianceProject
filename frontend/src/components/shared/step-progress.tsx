import { motion } from 'framer-motion';
import { Check, Loader2, X } from 'lucide-react';
import { cn } from '@/utils/cn';

export type StepState = 'idle' | 'active' | 'done' | 'failed';

export interface PipelineStep {
  key: string;
  label: string;
  state: StepState;
  hint?: string;
}

interface StepProgressProps {
  steps: PipelineStep[];
  className?: string;
}

const ringMap: Record<StepState, string> = {
  idle: 'bg-secondary text-muted-foreground ring-1 ring-border/60',
  active:
    'bg-gradient-brand text-white shadow-glow ring-2 ring-primary/30',
  done: 'bg-emerald-500 text-white shadow-[0_0_0_4px_rgba(16,185,129,0.15)]',
  failed: 'bg-red-500 text-white shadow-[0_0_0_4px_rgba(239,68,68,0.15)]',
};

const labelMap: Record<StepState, string> = {
  idle: 'text-muted-foreground',
  active: 'text-foreground',
  done: 'text-foreground',
  failed: 'text-red-600',
};

export function StepProgress({ steps, className }: StepProgressProps) {
  return (
    <div className={cn('w-full', className)}>
      <div className="hidden md:flex items-start justify-between gap-2">
        {steps.map((step, idx) => {
          const isLast = idx === steps.length - 1;
          const next = steps[idx + 1];
          const connectorDone =
            step.state === 'done' && next && next.state !== 'idle';
          return (
            <div
              key={step.key}
              className="flex flex-1 flex-col items-center gap-2 relative"
            >
              <div className="flex w-full items-center">
                <div className="flex-1" />
                <StepCircle state={step.state} index={idx} />
                <div className="flex-1 relative">
                  {!isLast && (
                    <div className="absolute left-0 right-0 top-1/2 -translate-y-1/2 h-0.5 mx-2 overflow-hidden rounded-full bg-border/60">
                      <motion.div
                        initial={{ width: '0%' }}
                        animate={{
                          width: connectorDone
                            ? '100%'
                            : step.state === 'active'
                              ? '60%'
                              : '0%',
                        }}
                        transition={{ duration: 0.6, ease: 'easeOut' }}
                        className={cn(
                          'h-full',
                          step.state === 'failed'
                            ? 'bg-red-500'
                            : 'bg-gradient-to-r from-primary to-accent',
                        )}
                      />
                    </div>
                  )}
                </div>
              </div>
              <div className="text-center">
                <p className={cn('text-sm font-medium', labelMap[step.state])}>
                  {step.label}
                </p>
                {step.hint && (
                  <p className="text-xs text-muted-foreground max-w-[14ch] mx-auto">
                    {step.hint}
                  </p>
                )}
              </div>
            </div>
          );
        })}
      </div>

      {/* Mobile: vertical stack */}
      <ol className="md:hidden flex flex-col gap-3">
        {steps.map((step, idx) => (
          <li key={step.key} className="flex items-start gap-3">
            <StepCircle state={step.state} index={idx} />
            <div className="flex-1 pt-1">
              <p className={cn('text-sm font-medium', labelMap[step.state])}>
                {step.label}
              </p>
              {step.hint && (
                <p className="text-xs text-muted-foreground">{step.hint}</p>
              )}
            </div>
          </li>
        ))}
      </ol>
    </div>
  );
}

function StepCircle({ state, index }: { state: StepState; index: number }) {
  return (
    <motion.div
      layout
      initial={{ scale: 0.8, opacity: 0 }}
      animate={{ scale: 1, opacity: 1 }}
      transition={{ type: 'spring', stiffness: 220, damping: 20 }}
      className={cn(
        'relative flex h-10 w-10 items-center justify-center rounded-full text-sm font-semibold shrink-0',
        ringMap[state],
      )}
    >
      {state === 'done' ? (
        <Check className="h-5 w-5" />
      ) : state === 'failed' ? (
        <X className="h-5 w-5" />
      ) : state === 'active' ? (
        <Loader2 className="h-5 w-5 animate-spin" />
      ) : (
        <span>{index + 1}</span>
      )}
      {state === 'active' && (
        <motion.span
          className="absolute inset-0 rounded-full bg-primary/30"
          initial={{ scale: 1, opacity: 0.6 }}
          animate={{ scale: 1.6, opacity: 0 }}
          transition={{
            duration: 1.6,
            repeat: Infinity,
            ease: 'easeOut',
          }}
        />
      )}
    </motion.div>
  );
}
