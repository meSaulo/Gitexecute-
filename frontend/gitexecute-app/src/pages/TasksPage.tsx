import { Link, useSearchParams } from 'react-router-dom';
import { Columns3, LayoutList } from 'lucide-react';
import { StatusBadge, TypeChip } from '../components/domain';
import { Card, EmptyState, ErrorState, PageTitle, Skeleton, inputClass } from '../components/ui';
import { useResource } from '../hooks/useResource';
import { KANBAN_COLUMNS, timeAgo } from '../lib/format';
import { taskService } from '../services/taskService';

export function TasksPage() {
  const [params, setParams] = useSearchParams();
  const view = params.get('view') === 'kanban' ? 'kanban' : 'lista';
  const q = (params.get('q') ?? '').trim().toLowerCase();
  const repo = params.get('repo') ?? '';
  const tasks = useResource(taskService.list, [], { intervalMs: 15000 });

  const set = (key: string, value: string) => {
    const next = new URLSearchParams(params);
    if (value) next.set(key, value); else next.delete(key);
    setParams(next, { replace: true });
  };

  const all = tasks.data ?? [];
  const repoNames = [...new Set(all.map((t) => t.repository))].sort();
  const list = all.filter((t) => (!repo || t.repository === repo) && (!q || `${t.title} ${t.branch} ${t.repository}`.toLowerCase().includes(q)));
  const cancelled = list.filter((t) => t.status === 'CANCELLED').length;

  const toggle = (v: 'lista' | 'kanban', label: string, Icon: typeof LayoutList) => (
    <button type="button" onClick={() => set('view', v === 'lista' ? '' : v)} aria-pressed={view === v}
      className={`flex items-center gap-2 rounded-md px-3 py-1.5 text-xs ${view === v ? 'bg-brand/25 text-white' : 'text-muted hover:text-ink'}`}>
      <Icon size={14} aria-hidden="true" /> {label}
    </button>
  );

  return (
    <>
      <PageTitle title="Tarefas" text={q ? `Resultados para “${params.get('q')}”` : 'O status acompanha o GitHub automaticamente.'}
        right={<div className="flex gap-1 rounded-lg border border-line bg-card p-1">{toggle('lista', 'Lista', LayoutList)}{toggle('kanban', 'Kanban', Columns3)}</div>} />
      <div className="mb-5 flex flex-wrap gap-3">
        <select aria-label="Filtrar por repositório" value={repo} onChange={(e) => set('repo', e.target.value)} className={`${inputClass} max-w-[240px]`}>
          <option value="">Todos os repositórios</option>
          {repoNames.map((n) => <option key={n} value={n}>{n}</option>)}
        </select>
        {q && <button type="button" onClick={() => set('q', '')} className="text-xs text-brand hover:underline">Limpar busca</button>}
      </div>

      {tasks.error && !tasks.data ? <Card><ErrorState what="as tarefas" message={tasks.error} onRetry={tasks.reload} /></Card>
        : tasks.loading && !tasks.data ? <div className="space-y-3"><Skeleton className="h-12 w-full" /><Skeleton className="h-12 w-full" /><Skeleton className="h-12 w-full" /></div>
        : list.length === 0 ? <Card><EmptyState title="Nenhuma tarefa encontrada." text={q || repo ? 'Tente outro filtro ou limpe a busca.' : 'Aceite uma sugestão para criar a primeira tarefa.'} /></Card>
        : view === 'lista' ? (
          <Card className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="text-xs text-muted"><tr><th className="px-5 py-3 font-medium">Título</th><th className="px-5 py-3 font-medium">Repositório</th><th className="px-5 py-3 font-medium">Status</th><th className="px-5 py-3 font-medium">Atualização</th></tr></thead>
              <tbody>
                {list.map((t) => (
                  <tr key={t.id} className="border-t border-line transition-colors hover:bg-white/[0.03]">
                    <td className="px-5 py-3.5"><Link to={`/tarefas/${t.id}`} className="font-medium text-ink hover:text-white">{t.title}</Link><span className="mt-1 block text-xs text-muted">{t.branch}</span></td>
                    <td className="px-5 py-3.5 text-muted">{t.repository}</td>
                    <td className="px-5 py-3.5"><StatusBadge status={t.status} /></td>
                    <td className="px-5 py-3.5 text-xs text-muted">{timeAgo(t.updatedAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </Card>
        ) : (
          <>
            <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-5">
              {KANBAN_COLUMNS.map((col) => {
                const items = list.filter((t) => t.status === col.status);
                return (
                  <section key={col.status} aria-label={col.label} className="rounded-xl border border-line bg-card/60 p-3">
                    <h2 className="mb-3 flex items-center justify-between px-1 text-[11px] font-semibold tracking-wide text-muted">{col.label}<span className="rounded-full bg-white/5 px-2 py-0.5">{items.length}</span></h2>
                    <ul className="space-y-2.5">
                      {items.length === 0 && <li className="px-1 py-4 text-center text-xs text-muted/70">Vazio</li>}
                      {items.map((t) => (
                        <li key={t.id}>
                          <Link to={`/tarefas/${t.id}`} className="block rounded-lg border border-line bg-card p-3.5 transition-colors hover:border-brand/50">
                            <p className="text-sm font-medium text-ink">{t.title}</p>
                            <p className="mt-1 truncate text-xs text-muted">{t.repository} · {t.branch}</p>
                            <div className="mt-2.5 flex flex-wrap items-center gap-2"><TypeChip type={t.type} /><span className="text-[11px] text-muted">{timeAgo(t.updatedAt)}</span></div>
                          </Link>
                        </li>
                      ))}
                    </ul>
                  </section>
                );
              })}
            </div>
            {cancelled > 0 && <p className="mt-4 text-xs text-muted">{cancelled} tarefa(s) cancelada(s) aparecem só na visualização em lista.</p>}
          </>
        )}
    </>
  );
}
