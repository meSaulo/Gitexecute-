import { useSearchParams } from 'react-router-dom';
import { SuggestionItem } from '../components/domain';
import { Card, EmptyState, ErrorState, PageTitle, Skeleton } from '../components/ui';
import { useResource } from '../hooks/useResource';
import { useAppContext } from '../layouts/AppLayout';
import { suggestionService } from '../services/suggestionService';
import type { SuggestionStatus } from '../types';

const tabs: { status: SuggestionStatus; label: string; empty: string }[] = [
  { status: 'SUGGESTED', label: 'Pendentes', empty: 'Novas sugestões aparecerão aqui quando forem identificadas atividades no GitHub.' },
  { status: 'ACCEPTED', label: 'Aceitas', empty: 'As sugestões que você aceitar aparecerão aqui.' },
  { status: 'REJECTED', label: 'Rejeitadas', empty: 'As sugestões que você rejeitar aparecerão aqui.' },
];

export function SuggestionsPage() {
  const [params, setParams] = useSearchParams();
  const { suggestions } = useAppContext();
  const status = tabs.find((t) => t.status === params.get('status'))?.status ?? 'SUGGESTED';
  const current = tabs.find((t) => t.status === status) ?? tabs[0];
  const list = useResource(() => suggestionService.list(status), [status], { intervalMs: 15000 });
  const changed = () => { list.reload(); suggestions.reload(); };

  return (
    <>
      <PageTitle title="Sugestões" text="Cada branch nova vira uma sugestão de tarefa."
        right={
          <div className="flex gap-1 rounded-lg border border-line bg-card p-1" role="tablist">
            {tabs.map((t) => (
              <button key={t.status} type="button" role="tab" aria-selected={status === t.status} onClick={() => setParams(t.status === 'SUGGESTED' ? {} : { status: t.status }, { replace: true })}
                className={`rounded-md px-3 py-1.5 text-xs ${status === t.status ? 'bg-brand/25 text-white' : 'text-muted hover:text-ink'}`}>{t.label}</button>
            ))}
          </div>
        } />
      {list.error && !list.data ? <Card><ErrorState what="as sugestões" message={list.error} onRetry={list.reload} /></Card>
        : list.loading && !list.data ? <div className="space-y-3"><Skeleton className="h-24 w-full" /><Skeleton className="h-24 w-full" /></div>
        : !list.data || list.data.length === 0 ? <Card><EmptyState title={status === 'SUGGESTED' ? 'Nenhuma sugestão pendente.' : `Nenhuma sugestão ${status === 'ACCEPTED' ? 'aceita' : 'rejeitada'}.`} text={current.empty} /></Card>
        : <ul className="space-y-3">{list.data.map((s) => <SuggestionItem key={s.id} suggestion={s} readOnly={status !== 'SUGGESTED'} onChanged={changed} />)}</ul>}
    </>
  );
}
