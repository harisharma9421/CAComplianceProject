import { useEffect, useRef, useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { useMutation } from '@tanstack/react-query';
import { Bot, Loader2, MessageCircle, Send, Sparkles, X } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { chatService } from '@/services/chat.service';
import { useAuth } from '@/hooks/use-auth';
import { cn } from '@/utils/cn';
import type { ChatTurn } from '@/types/api';

type Message = ChatTurn & {
  id: string;
  live?: boolean;
  error?: boolean;
};

const SUGGESTIONS = [
  'What documents do I need for GST filing?',
  'How does the OCR verification flow work?',
  'What happens after auto-filing fails?',
];

/**
 * Floating chatbot that calls the backend /chat endpoint. Rendered once at
 * the dashboard layout level so it sits on every authenticated page. Does
 * not touch existing UI — pure additive.
 */
export function ChatWidget() {
  const { isAuthenticated } = useAuth();
  const [open, setOpen] = useState(false);
  const [input, setInput] = useState('');
  const [messages, setMessages] = useState<Message[]>([
    {
      id: 'welcome',
      role: 'assistant',
      content:
        "Hi! I'm the SmartCA assistant. Ask me about services, document checklists, OCR or filing status.",
    },
  ]);
  const scrollRef = useRef<HTMLDivElement>(null);

  const send = useMutation({
    mutationFn: (message: string) =>
      chatService.send({
        message,
        history: messages
          .filter((m) => m.id !== 'welcome')
          .slice(-8)
          .map((m) => ({ role: m.role, content: m.content })),
      }),
    onSuccess: (res) => {
      setMessages((prev) => [
        ...prev,
        {
          id: crypto.randomUUID(),
          role: 'assistant',
          content: res.reply,
          live: res.live,
        },
      ]);
    },
    onError: () => {
      setMessages((prev) => [
        ...prev,
        {
          id: crypto.randomUUID(),
          role: 'assistant',
          content:
            "Sorry, I couldn't reach the assistant. Please try again in a moment.",
          error: true,
        },
      ]);
    },
  });

  useEffect(() => {
    if (!open) return;
    scrollRef.current?.scrollTo({
      top: scrollRef.current.scrollHeight,
      behavior: 'smooth',
    });
  }, [messages, open]);

  const ask = (text: string) => {
    const trimmed = text.trim();
    if (!trimmed || send.isPending) return;
    setMessages((prev) => [
      ...prev,
      { id: crypto.randomUUID(), role: 'user', content: trimmed },
    ]);
    setInput('');
    send.mutate(trimmed);
  };

  if (!isAuthenticated) return null;

  return (
    <>
      {/* Floating launcher */}
      <motion.button
        type="button"
        onClick={() => setOpen((v) => !v)}
        initial={{ scale: 0, opacity: 0 }}
        animate={{ scale: 1, opacity: 1 }}
        whileHover={{ scale: 1.06 }}
        whileTap={{ scale: 0.96 }}
        transition={{ type: 'spring', stiffness: 260, damping: 20 }}
        className={cn(
          'fixed bottom-6 right-6 z-40 flex h-14 w-14 items-center justify-center rounded-full text-white shadow-xl',
          'bg-gradient-brand hover:shadow-glow',
        )}
        aria-label={open ? 'Close assistant' : 'Open assistant'}
      >
        <AnimatePresence mode="wait" initial={false}>
          {open ? (
            <motion.span
              key="x"
              initial={{ rotate: -90, opacity: 0 }}
              animate={{ rotate: 0, opacity: 1 }}
              exit={{ rotate: 90, opacity: 0 }}
              transition={{ duration: 0.15 }}
            >
              <X className="h-5 w-5" />
            </motion.span>
          ) : (
            <motion.span
              key="mc"
              initial={{ rotate: 90, opacity: 0 }}
              animate={{ rotate: 0, opacity: 1 }}
              exit={{ rotate: -90, opacity: 0 }}
              transition={{ duration: 0.15 }}
            >
              <MessageCircle className="h-6 w-6" />
            </motion.span>
          )}
        </AnimatePresence>
      </motion.button>

      {/* Chat panel */}
      <AnimatePresence>
        {open && (
          <motion.div
            initial={{ opacity: 0, y: 14, scale: 0.98 }}
            animate={{ opacity: 1, y: 0, scale: 1 }}
            exit={{ opacity: 0, y: 14, scale: 0.98 }}
            transition={{ duration: 0.18 }}
            className="fixed bottom-24 right-6 z-40 flex h-[560px] w-[min(92vw,400px)] flex-col overflow-hidden rounded-2xl border border-border/60 bg-card shadow-2xl"
          >
            {/* Header */}
            <div className="flex items-center gap-3 border-b border-border/60 bg-gradient-to-br from-primary/10 to-accent/5 px-4 py-3">
              <div className="flex h-9 w-9 items-center justify-center rounded-full bg-gradient-brand text-white shadow-glow">
                <Bot className="h-4 w-4" />
              </div>
              <div className="min-w-0 flex-1">
                <p className="font-semibold leading-tight">SmartCA Assistant</p>
                <p className="text-xs text-muted-foreground">
                  Ask about services, documents, OCR or filings.
                </p>
              </div>
              <Button
                variant="ghost"
                size="icon"
                className="h-8 w-8"
                onClick={() => setOpen(false)}
                aria-label="Close"
              >
                <X className="h-4 w-4" />
              </Button>
            </div>

            {/* Messages */}
            <div
              ref={scrollRef}
              className="flex-1 overflow-y-auto bg-secondary/20 px-4 py-4 space-y-3"
            >
              {messages.map((m) => (
                <MessageBubble key={m.id} m={m} />
              ))}
              {send.isPending && (
                <div className="flex items-center gap-2 text-xs text-muted-foreground">
                  <Loader2 className="h-3.5 w-3.5 animate-spin" /> Thinking…
                </div>
              )}
              {messages.length <= 1 && !send.isPending && (
                <div className="pt-1">
                  <p className="mb-2 text-[11px] uppercase tracking-wide text-muted-foreground">
                    Suggested
                  </p>
                  <div className="flex flex-col gap-2">
                    {SUGGESTIONS.map((s) => (
                      <button
                        key={s}
                        type="button"
                        onClick={() => ask(s)}
                        className="rounded-lg border border-border/60 bg-card px-3 py-2 text-left text-xs hover:border-primary/50 hover:bg-primary/5"
                      >
                        <Sparkles className="mr-1 inline h-3 w-3 text-accent" />
                        {s}
                      </button>
                    ))}
                  </div>
                </div>
              )}
            </div>

            {/* Input */}
            <form
              onSubmit={(e) => {
                e.preventDefault();
                ask(input);
              }}
              className="flex items-center gap-2 border-t border-border/60 bg-card p-3"
            >
              <Input
                value={input}
                onChange={(e) => setInput(e.target.value)}
                placeholder="Ask the assistant…"
                disabled={send.isPending}
                autoFocus
              />
              <Button
                type="submit"
                variant="gradient"
                size="icon"
                disabled={!input.trim() || send.isPending}
                aria-label="Send"
              >
                {send.isPending ? (
                  <Loader2 className="h-4 w-4 animate-spin" />
                ) : (
                  <Send className="h-4 w-4" />
                )}
              </Button>
            </form>
          </motion.div>
        )}
      </AnimatePresence>
    </>
  );
}

function MessageBubble({ m }: { m: Message }) {
  const isUser = m.role === 'user';
  return (
    <motion.div
      initial={{ opacity: 0, y: 4 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.15 }}
      className={cn('flex', isUser ? 'justify-end' : 'justify-start')}
    >
      <div
        className={cn(
          'max-w-[85%] whitespace-pre-wrap rounded-2xl px-3.5 py-2.5 text-sm leading-relaxed shadow-sm',
          isUser
            ? 'rounded-br-sm bg-gradient-brand text-white'
            : m.error
              ? 'rounded-bl-sm bg-red-50 text-red-700'
              : 'rounded-bl-sm bg-card border border-border/60',
        )}
      >
        {m.content}
        {!isUser && !m.error && m.live === false && (
          <div className="mt-1 text-[10px] font-medium uppercase tracking-wide text-muted-foreground">
            Offline tip
          </div>
        )}
      </div>
    </motion.div>
  );
}
