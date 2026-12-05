import { useEffect, type ButtonHTMLAttributes, type ReactNode } from 'react';
import { AlertTriangle, Inbox, X } from 'lucide-react';

type Variant = 'primary' | 'subtle' | 'danger' | 'ghost';
const variants: Record<Variant, string> = {
  primary: 'bg-brand text-white hover:bg-blue-500',
  subtle: 'bg-white/5 text-ink hover:bg-white/10',
  danger: 'bg-danger/15 text-red-300 hover:bg-danger/25',
  ghost: 'border border-line text-ink hover:border-brand/60',
};

export function Button({ variant = 'primary', className = '', ...props }: ButtonHTMLAttributes<HTMLButtonElement> & { variant?: Variant }) {
  return (
    <button
      {...props}
      className={`inline-flex items-center justify-center gap-2 rounded-md px-3.5 py-2 text-xs font-medium transition-colors disabled:cursor-not-allowed disabled:opacity-50 ${variants[variant]} ${className}`}
    />
  );
}

export function Card({ children, className = '' }: { children: ReactNode; className?: string }) {
  return <section className={`rounded-xl border border-line bg-card ${className}`}>{children}</section>;
}

export function Skeleton({ className = '' }: { className?: string }) {
  return <div className={`animate-pulse rounded-md bg-line/60 ${className}`} aria-hidden="true" />;
}

export function PageTitle({ title, text, right }: { title: string; text?: string; right?: ReactNode }) {
  return (
    <div className="mb-7 flex flex-wrap items-start justify-between gap-4">
      <div>
        <h1 className="text-2xl font-semibold text-white">{title}</h1>
        {text && <p className="mt-1 text-sm text-muted">{text}</p>}
      </div>
      {right}
    </div>
  );
}

export function SectionHeader({ icon, title, action }: { icon?: ReactNode; title: string; action?: ReactNode }) {
  return (
    <div className="flex items-center justify-between gap-3 px-5 py-4">
      <h2 className="flex items-center gap-2.5 text-sm font-semibold text-ink">{icon}{title}</h2>
      {action}
    </div>
  );
}

export function EmptyState({ title, text, action }: { title: string; text?: string; action?: ReactNode }) {
  return (
    <div className="flex flex-col items-center px-6 py-12 text-center">
      <Inbox size={28} className="text-muted" aria-hidden="true" />
      <p className="mt-3 text-sm font-medium text-ink">{title}</p>
      {text && <p className="mt-1 max-w-sm text-xs text-muted">{text}</p>}
      {action && <div className="mt-4">{action}</div>}
    </div>
  );
}

export function ErrorState({ message, onRetry, what = 'os dados' }: { message?: string | null; onRetry?: () => void; what?: string }) {
  return (
    <div className="flex flex-col items-center px-6 py-12 text-center" role="alert">
      <AlertTriangle size={28} className="text-danger" aria-hidden="true" />
      <p className="mt-3 text-sm font-medium text-ink">Não foi possível carregar {what}.</p>
      {message && <p className="mt-1 text-xs text-muted">{message}</p>}
      {onRetry && <Button variant="ghost" className="mt-4" onClick={onRetry}>Tentar novamente</Button>}
    </div>
  );
}

export function Modal({ title, onClose, children }: { title: string; onClose: () => void; children: ReactNode }) {
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => e.key === 'Escape' && onClose();
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [onClose]);

  return (
    <div className="fixed inset-0 z-40 flex items-center justify-center bg-black/60 p-4" onClick={onClose}>
      <div role="dialog" aria-modal="true" aria-label={title} onClick={(e) => e.stopPropagation()} className="w-full max-w-md rounded-xl border border-line bg-card p-6 shadow-2xl">
        <div className="mb-5 flex items-center justify-between">
          <h2 className="text-base font-semibold text-white">{title}</h2>
          <button type="button" onClick={onClose} aria-label="Fechar" className="text-muted hover:text-ink"><X size={18} /></button>
        </div>
        {children}
      </div>
    </div>
  );
}

export const inputClass = 'w-full rounded-md border border-line bg-base px-3 py-2 text-sm text-ink placeholder:text-muted/70 focus:border-brand focus:outline-none';
