import { Link, useSearchParams } from 'react-router-dom';
import { ChevronRight } from 'lucide-react';
import { Card, EmptyState, ErrorState, PageTitle, Skeleton } from '../components/ui';
import { useResource } from '../hooks/useResource';
import { timeAgo } from '../lib/format';
import { pullRequestService } from '../services/pullRequestService';
import type { PullRequestState } from '../types';

export const prState: Record<PullRequestState, [string, string]> = {
  OPEN: ['Aberto', 'bg-violet-600 text-white'],
  DRAFT: ['Rascunho', 'bg-slate-600/40 text-slate-200'],
  MERGED: ['Com merge', 'bg-emerald-700/60 text-emerald-200'],
  CLOSED: ['Fechado', 'bg-danger/20 text-red-300'],
};
const filters: { value: PullRequestState | ''; label: string }[] = [
  { value: '', label: 'Todos' }, { value: 'OPEN', label: 'Abertos' }, { value: 'DRAFT', label: 'Rascunho' }, { value: 'MERGED', label: 'Com merge' }, { value: 'CLOSED', label: 'Fechados' },
];

export function PullRequestsPage() {
  const [params, setParams] = useSearchParams();
  const state = (filters.find((f) => f.value === params.get('state'))?.value ?? '') as PullRequestState | '';
  const prs = useResource(() => pullRequestService.list({ state: state || undefined }), [state], { intervalMs: 15000 });
  const list = prs.data ?? [];

  return (
    <>
      <PageTitle title="Pull Requests" text="Os Pull Requests vinculados às suas tarefas."
        right={
          <div className="flex flex-wrap gap-1 rounded-lg border border-line bg-card p-1">
            {filters.map((f) => (
              <button key={f.label} type="button" aria-pressed={state === f.value} onClick={() => setParams(f.value ? { state: f.value } : {}, { replace: true })}
                className={`rounded-md px-3 py-1.5 text-xs ${state === f.value ? 'bg-brand/25 text-white' : 'text-muted hover:text-ink'}`}>{f.label}</button>
            ))}
          </div>
        } />
      {prs.error && !prs.data ? <Card><ErrorState what="os Pull Requests" message={prs.error} onRetry={prs.reload} /></Card>
        : prs.loading && !prs.data ? <div className="space-y-3"><Skeleton className="h-14 w-full" /><Skeleton className="h-14 w-full" /></div>
        : list.length === 0 ? <Card><EmptyState title="Nenhum Pull Request encontrado." text={state ? 'Tente outro filtro.' : 'Quando você abrir um PR em uma branch com tarefa, ele aparecerá aqui.'} /></Card>
        : (
          <Card>
            <ul>
              {list.map((p, i) => (
                <li key={p.id} className={i > 0 ? 'border-t border-line' : ''}>
                  <Link to={`/pull-requests/${p.id}`} className="flex items-center gap-4 px-5 py-4 transition-colors hover:bg-white/[0.03]">
                    <span className="w-12 shrink-0 font-mono text-sm text-muted">#{p.number}</span>
                    <span className="min-w-0 flex-1">
                      <span className="block truncate text-sm text-ink">{p.title || p.taskTitle}</span>
                      <span className="block truncate text-xs text-muted">{p.repository} · {p.branch} · tarefa: {p.taskTitle}</span>
                    </span>
                    <span className={`rounded-md px-2.5 py-1 text-[10px] font-semibold ${prState[p.state][1]}`}>{prState[p.state][0]}</span>
                    <span className="hidden w-16 text-right text-xs text-muted sm:inline">{timeAgo(p.updatedAt)}</span>
                    <ChevronRight size={16} className="text-muted" aria-hidden="true" />
                  </Link>
                </li>
              ))}
            </ul>
          </Card>
        )}
    </>
  );
}
