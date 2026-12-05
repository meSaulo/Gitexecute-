import { useCallback, useEffect, useRef, useState } from 'react';
import { errorMessage } from '../services/api';

export interface Resource<T> { data: T | null; error: string | null; loading: boolean; reload: () => void }

// Carrega dados de um serviço com estados de loading e erro; reload() atualiza sem piscar a tela.
export function useResource<T>(fetcher: () => Promise<T>, deps: unknown[] = [], options: { intervalMs?: number } = {}): Resource<T> {
  const [data, setData] = useState<T | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [tick, setTick] = useState(0);
  const hasData = useRef(false);
  const reload = useCallback(() => setTick((t) => t + 1), []);

  useEffect(() => {
    let alive = true;
    const run = () => {
      if (!hasData.current) setLoading(true);
      fetcher()
        .then((d) => { if (alive) { hasData.current = true; setData(d); setError(null); } })
        .catch((e) => { if (alive) setError(errorMessage(e)); })
        .finally(() => { if (alive) setLoading(false); });
    };
    run();
    const id = options.intervalMs ? window.setInterval(run, options.intervalMs) : undefined;
    return () => { alive = false; if (id) window.clearInterval(id); };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [...deps, tick]);

  return { data, error, loading, reload };
}
