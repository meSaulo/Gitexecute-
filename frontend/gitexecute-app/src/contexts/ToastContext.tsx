import { createContext, useCallback, useContext, useMemo, useState, type ReactNode } from 'react';
import { Check, X } from 'lucide-react';

type Kind = 'success' | 'error';
interface Toast { id: number; message: string; kind: Kind }
const ToastContext = createContext<{ notify: (message: string, kind?: Kind) => void } | null>(null);

export function ToastProvider({ children }: { children: ReactNode }) {
  const [toasts, setToasts] = useState<Toast[]>([]);
  const notify = useCallback((message: string, kind: Kind = 'success') => {
    const id = Date.now() + Math.random();
    setToasts((t) => [...t, { id, message, kind }]);
    window.setTimeout(() => setToasts((t) => t.filter((x) => x.id !== id)), 4000);
  }, []);
  const value = useMemo(() => ({ notify }), [notify]);

  return (
    <ToastContext.Provider value={value}>
      {children}
      <div className="pointer-events-none fixed bottom-5 right-5 z-50 flex flex-col gap-2" role="status" aria-live="polite">
        {toasts.map((t) => (
          <div key={t.id} className="pointer-events-auto flex items-center gap-2.5 rounded-lg border border-line bg-card px-4 py-3 text-sm text-ink shadow-xl">
            <span className={`flex h-5 w-5 items-center justify-center rounded-full ${t.kind === 'success' ? 'bg-ok/20 text-ok' : 'bg-danger/20 text-danger'}`}>
              {t.kind === 'success' ? <Check size={12} /> : <X size={12} />}
            </span>
            {t.message}
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  );
}

export function useToast() {
  const ctx = useContext(ToastContext);
  if (!ctx) throw new Error('useToast precisa estar dentro de ToastProvider');
  return ctx;
}
