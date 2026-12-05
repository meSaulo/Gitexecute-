import { useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { AlertCircle, ArrowRight, CheckCircle2, GitPullRequest, History, Lightbulb, ListChecks, Loader2 } from 'lucide-react';
import { ActivityItem, RepoSelect, SuggestionItem, TaskRow } from '../components/domain';
import { Card, EmptyState, ErrorState, PageTitle, SectionHeader, Skeleton } from '../components/ui';
import { useAuth } from '../contexts/AuthContext';
import { useResource } from '../hooks/useResource';
import { useAppContext } from '../layouts/AppLayout';
import { countBy } from '../lib/format';
import { activityService } from '../services/activityService';
import { repositoryService } from '../services/repositoryService';
import { taskService } from '../services/taskService';

export function DashboardPage() {
  const { name: tokenName } = useAuth();
  const { suggestions, me } = useAppContext();
  const name = me.data?.name ?? tokenName;
  const repos = useResource(repositoryService.list, []);
  const tasks = useResource(taskService.list, [], { intervalMs: 15000 });
  const [repoId, setRepoId] = useState('');
  const activity = useResource(() => activityService.recent({ repositoryId: repoId || undefined, limit: 6 }), [repoId], { intervalMs: 15000 });

  const scoped = useMemo(() => (tasks.data ?? []).filter((t) => !repoId || t.repositoryId === repoId), [tasks.data, repoId]);
  const pending = (suggestions.data ?? []).filter((s) => !repoId || s.repositoryId === repoId);
  const recent = useMemo(
    () => [...scoped].sort((a, b) => new Date(b.updatedAt ?? 0).getTime() - new Date(a.updatedAt ?? 0).getTime()).slice(0, 4),
    [scoped],
  );

  // Os status são os do backend. "Em revisão" junta IN_REVIEW e APPROVED (aguardando merge).
  const kpis = [
    { key: 'IN_PROGRESS', label: 'Em andamento', value: countBy(scoped, ['IN_PROGRESS']), line: 'bg-brand', Icon: Loader2 },
    { key: 'IN_REVIEW', label: 'Em revisão', value: countBy(scoped, ['IN_REVIEW', 'APPROVED']), line: 'bg-violet', Icon: GitPullRequest },
    { key: 'CHANGES_REQUESTED', label: 'Mudanças pedidas', value: countBy(scoped, ['CHANGES_REQUESTED']), line: 'bg-danger', Icon: AlertCircle },
    { key: 'DONE', label: 'Concluídas', value: countBy(scoped, ['DONE']), line: 'bg-ok', Icon: CheckCircle2 },
  ];

  if (repos.data && repos.data.length === 0) {
    return (
      <>
        <PageTitle title={`Olá, ${name}!`} text="Acompanhe suas tarefas e sugestões." />
        <Card><EmptyState title="Nenhum repositório conectado." text="Conecte um repositório do GitHub para começar a receber sugestões e tarefas."
          action={<Link to="/repositorios" className="inline-flex items-center gap-2 rounded-md bg-brand px-4 py-2 text-xs font-medium text-white">Conectar repositório <ArrowRight size={14} /></Link>} /></Card>
      </>
    );
  }

  return (
    <>
      <PageTitle title={`Olá, ${name}!`} text="Acompanhe suas tarefas e sugestões." />
      <div className="grid gap-6 lg:grid-cols-[1fr_300px]">
        <div className="min-w-0 space-y-6">
          <div className="grid grid-cols-2 gap-4 xl:grid-cols-4">
            {kpis.map(({ key, label, value, line, Icon }) => (
              <div key={key} className="relative overflow-hidden rounded-xl border border-line bg-card px-5 py-4">
                <span className={`absolute inset-y-4 left-0 w-1 rounded-r-full ${line}`} aria-hidden="true" />
                <div className="flex items-start justify-between">
                  {tasks.loading && !tasks.data ? <Skeleton className="h-8 w-10" /> : <span className="text-3xl font-semibold text-white" data-testid={`kpi-${key}`}>{value}</span>}
                  <Icon size={18} className="text-muted" aria-hidden="true" />
                </div>
                <p className="mt-2 text-sm text-muted">{label}</p>
                <p className="mt-0.5 text-[10px] tracking-wide text-muted/60">{key}</p>
              </div>
            ))}
          </div>

          <Card>
            <SectionHeader icon={<Lightbulb size={18} />} title="Sugestões pendentes"
              action={<Link to="/sugestoes" className="flex items-center gap-1.5 text-xs text-brand hover:underline">Ver todas <ArrowRight size={13} /></Link>} />
            <div className="px-5 pb-5">
              {suggestions.error && !suggestions.data ? <ErrorState what="as sugestões" message={suggestions.error} onRetry={suggestions.reload} />
                : suggestions.loading && !suggestions.data ? <Skeleton className="h-24 w-full" />
                : pending.length > 0 ? (
                  <ul className="space-y-3">
                    {pending.slice(0, 2).map((s) => <SuggestionItem key={s.id} suggestion={s} onChanged={() => { suggestions.reload(); tasks.reload(); activity.reload(); }} />)}
                  </ul>
                ) : <EmptyState title="Nenhuma sugestão pendente." text="Novas sugestões aparecerão aqui quando forem identificadas atividades no GitHub." />}
            </div>
          </Card>

          <Card>
            <SectionHeader icon={<ListChecks size={18} />} title="Tarefas recentes"
              action={<Link to="/tarefas" className="flex items-center gap-1.5 text-xs text-brand hover:underline">Ver todas <ArrowRight size={13} /></Link>} />
            {tasks.error && !tasks.data ? <ErrorState what="as tarefas" message={tasks.error} onRetry={tasks.reload} />
              : tasks.loading && !tasks.data ? <div className="space-y-3 px-5 pb-5"><Skeleton className="h-10 w-full" /><Skeleton className="h-10 w-full" /></div>
              : recent.length > 0 ? <ul>{recent.map((t) => <TaskRow key={t.id} task={t} />)}</ul>
              : <EmptyState title="Nenhuma tarefa ainda." text="Aceite uma sugestão para criar a primeira tarefa." />}
          </Card>
        </div>

        <aside className="space-y-6">
          <RepoSelect repos={repos.data ?? []} value={repoId} onChange={setRepoId} />
          <Card>
            <SectionHeader icon={<History size={18} />} title="Atividade recente" />
            <div className="px-5 pb-5">
              {activity.error && !activity.data ? <p className="text-xs text-muted">Atividade indisponível no momento.</p>
                : activity.loading && !activity.data ? <Skeleton className="h-32 w-full" />
                : activity.data && activity.data.length > 0 ? <ul className="space-y-4">{activity.data.map((e, i) => <ActivityItem key={`${e.type}-${e.at}-${i}`} event={e} />)}</ul>
                : <p className="text-xs text-muted">Nada por aqui ainda. A atividade aparece quando o GitHub avisar o GitExecute.</p>}
            </div>
          </Card>
        </aside>
      </div>
    </>
  );
}
