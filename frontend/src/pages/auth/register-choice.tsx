import { Link } from 'react-router-dom';
import { ArrowRight, Briefcase, User } from 'lucide-react';
import { motion } from 'framer-motion';
import { Card } from '@/components/ui/card';
import { Button } from '@/components/ui/button';

const OPTIONS = [
  {
    to: '/register/firm',
    icon: Briefcase,
    title: "I'm a CA firm",
    description:
      'Set up your firm workspace, invite staff, offer services, and onboard clients. Approval required.',
    cta: 'Register firm',
  },
  {
    to: '/register/client',
    icon: User,
    title: "I'm a client",
    description:
      'Sign up, connect with up to 3 CA firms, upload documents, and track every filing in one place.',
    cta: 'Register as client',
  },
];

export default function RegisterChoice() {
  return (
    <section className="container grid min-h-[calc(100vh-4rem)] place-items-center py-12">
      <div className="w-full max-w-4xl">
        <motion.div
          initial={{ opacity: 0, y: 12 }}
          animate={{ opacity: 1, y: 0 }}
          className="mb-10 text-center"
        >
          <h1 className="font-display text-3xl font-bold md:text-4xl">
            Join Smart CA
          </h1>
          <p className="mt-2 text-muted-foreground">
            Tell us who you are — we'll tailor the experience.
          </p>
        </motion.div>
        <div className="grid gap-5 md:grid-cols-2">
          {OPTIONS.map((o, i) => (
            <motion.div
              key={o.to}
              initial={{ opacity: 0, y: 16 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: i * 0.05 }}
            >
              <Card className="group flex h-full flex-col p-8 transition-all hover:-translate-y-1 hover:shadow-glow">
                <div className="mb-5 flex h-12 w-12 items-center justify-center rounded-xl bg-gradient-brand text-white">
                  <o.icon className="h-6 w-6" />
                </div>
                <h2 className="font-display text-xl font-semibold">{o.title}</h2>
                <p className="mt-2 flex-1 text-sm text-muted-foreground">{o.description}</p>
                <Button asChild variant="gradient" className="mt-6 self-start">
                  <Link to={o.to}>
                    {o.cta} <ArrowRight className="h-4 w-4" />
                  </Link>
                </Button>
              </Card>
            </motion.div>
          ))}
        </div>
      </div>
    </section>
  );
}
