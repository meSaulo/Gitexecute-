import { useState, type FormEvent } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowLeft, ExternalLink, GitPullRequest, Pencil } from 'lucide-react';
import { StatusBadge } from '../components/domain';
import { Button, Card, ErrorState, SectionHeader, Skeleton, inputClass } from '../components/ui';
import { useToast } from '../contexts/ToastContext';
import { useResource } from '../hooks/useResource';
import { TYPES, TYPE_LABEL, safeUrl, timeAgo } from '../lib/format';
import { errorMessage } from '../services/api';
import { pullRequestService } from '../services/pullRequestService';
import { taskService } from '../services/taskService';
import type { TaskType } from '../types';

export function TaskDetailPage() {
  const { id = '' } = useParams();
  const { notify } = useToast();
  const detail = useResource(() => taskService.detail(id), [id], { intervalMs: 15000 });
  const timeline = useResource(() => taskService.timeline(id), [id], { intervalMs: 15000 });
  const prs = useResource(() => pullRequestService.list(), [id]);
  const [editing, setEditing] = useState(false);
  const [draft, setDraft] = useState('');
  const [newItem, setNewItem] = useState('');

  const t = detail.data;
  const prItem = prs.data?.find((p) => p.taskId === id);

  const run = async (action: () => Promise<unknown>, success?: string) => {
    try {
      await action();
      if (success) notify(success);
      detail.reload(); timeline.reload();
    } catch (e) {
      notify(errorMessage(e), 'error');
    }
  };

  const saveTitle = (e: FormEvent) => {
    e.preventDefault();
    void run(async () => { await taskService.update(id, { title: draft }); setEditing(false); }, 'Título atualizado.');
  };
  const addItem = (e: FormEvent) => {
    e.preventDefault();
    if (!newItem.trim()) return;
    void run(async () => { await taskService.addSubtask(id, newItem.trim()); setNewItem(''); });
  };

  const back = <Link to="/tarefas" className="mb-5 inline-flex items-center gap-2 text-xs text-muted hover:text-ink"><ArrowLeft size={14} /> Tarefas</Link>;
  if (detail.error && !t) return <>{back}<Card><ErrorState what="a tarefa" message={detail.error} onRetry={detail.reload} /></Card></>;
  if (!t) return <>{back}<Skeleton className="h-10 w-2/3" /><Skeleton className="mt-6 h-40 w-full" /></>;
  const pr = t.pullRequest;

  return (
    <>
      {back}
      <div className="mb-7">
        {editing ? (
          <form onSubmit={saveTitle} className="flex max-w-xl gap-2">
            <input autoFocus aria-label="Título da tarefa" className={inputClass} value={draft} maxLength={150} onChange={(e) => setDraft(e.target.value)} />
            <Button type="submit">Salvar</Button>
            <Button type="button" variant="ghost" onClick={() => setEditing(false)}>Cancelar</Button>
          </form>
        ) : (
          <h1 className="flex items-center gap-3 text-2xl font-semibold text-white">
            {t.title}
            <button type="button" aria-label="Editar título" onClick={() => { setDraft(t.title); setEditing(true); }} className="text-muted hover:text-ink"><Pencil size={16} /></button>
          </h1>
        )}
        <div className="mt-3 flex flex-wrap items-center gap-3">
          <StatusBadge status={t.status} />
          <select aria-label="Categoria" value={t.type} onChange={(e) => void run(() => taskService.update(id, { type: e.target.value as TaskType }), 'Categoria atualizada.')}
            className="rounded-md border border-line bg-card px-2.5 py-1.5 text-xs text-ink focus:border-brand focus:outline-none">
            {TYPES.map((k) => <option key={k} value={k}>{TYPE_LABEL[k]}</option>)}
          </select>
        </div>
      </div>

      <div className="grid gap-6 lg:grid-cols-[1fr_320px]">
        <div className="space-y-6">
          <Card>
            <SectionHeader title="Detalhes" />
            <dl className="grid gap-4 px-5 pb-5 text-sm sm:grid-cols-2">
              <div><dt className="text-xs text-muted">Repositório</dt><dd className="mt-1 text-ink">{t.repository}</dd></div>
              <div><dt className="text-xs text-muted">Branch</dt><dd className="mt-1 font-mono text-[13px] text-ink">{t.branch}</dd></div>
              <div className="sm:col-span-2"><dt className="text-xs text-muted">Descrição</dt><dd className="mt-1 text-ink/90">{t.description || 'Sem descrição.'}</dd></div>
            </dl>
          </Card>

          <Card>
            <SectionHeader title="Commits" action={<span className="text-xs text-muted">{timeline.data ? timeline.data.commits.length : ''}</span>} />
            <div className="px-5 pb-5">
              {timeline.data && timeline.data.commits.length > 0 ? (
                <ul className="space-y-3">
                  {timeline.data.commits.slice(0, 8).map((c) => (
                    <li key={c.sha} className="flex items-start gap-3 text-sm">
                      {safeUrl(c.url) ? <a href={safeUrl(c.url) as string} target="_blank" rel="noopener noreferrer" className="mt-0.5 font-mono text-xs text-brand hover:underline">{c.sha.slice(0, 7)}</a> : <span className="mt-0.5 font-mono text-xs text-muted">{c.sha.slice(0, 7)}</span>}
                      <span className="min-w-0 flex-1"><span className="block truncate text-ink">{c.message}</span><span className="block text-xs text-muted">{c.author ?? 'autor desconhecido'} · {timeAgo(c.committedAt)}</span></span>
                    </li>
                  ))}
                </ul>
              ) : <p className="text-sm text-muted">Nenhum commit registrado. Só aparecem os commits recebidos depois que o repositório foi conectado.</p>}
            </div>
          </Card>

          <Card>
            <SectionHeader title="Subtarefas" action={<span className="text-xs text-muted">{t.checklist.done}/{t.checklist.total} · {t.checklist.percent}%</span>} />
            <div className="px-5 pb-5">
              <div className="h-1.5 overflow-hidden rounded-full bg-line"><div className="h-full rounded-full bg-brand transition-all" style={{ width: `${t.checklist.percent}%` }} /></div>
              <ul className="mt-4 space-y-2.5">
                {t.checklist.items.length === 0 && <li className="text-sm text-muted">Nenhuma subtarefa ainda.</li>}
                {t.checklist.items.map((s) => (
                  <li key={s.id}>
                    <label className="flex cursor-pointer items-start gap-3 text-sm">
                      <input type="checkbox" checked={s.status === 'DONE'} className="mt-0.5 accent-blue-500"
                        onChange={() => void run(() => taskService.setSubtaskStatus(s.id, s.status === 'DONE' ? 'PENDING' : 'DONE'))} />
                      <span className={s.status === 'DONE' ? 'text-muted line-through' : 'text-ink'}>#{s.number} {s.title}</span>
                    </label>
                  </li>
                ))}
              </ul>
              <form onSubmit={addItem} className="mt-4 flex gap-2">
                <input className={inputClass} aria-label="Nova subtarefa" placeholder="Nova subtarefa" value={newItem} maxLength={150} onChange={(e) => setNewItem(e.target.value)} />
                <Button type="submit" disabled={!newItem.trim()}>Adicionar</Button>
              </form>
            </div>
          </Card>
        </div>

        <Card className="self-start">
          <SectionHeader icon={<GitPullRequest size={17} />} title="Pull Request" />
          <div className="px-5 pb-5 text-sm">
            {!pr ? <p className="text-muted">Ainda não há Pull Request para esta branch.</p> : (
              <dl className="space-y-3">
                <div className="flex justify-between"><dt className="text-muted">Número</dt><dd className="text-ink">#{pr.number}</dd></div>
                <div className="flex justify-between"><dt className="text-muted">Situação</dt><dd className="text-ink">{pr.merged ? 'Com merge' : pr.state.toLowerCase() === 'closed' ? 'Fechado' : pr.draft ? 'Rascunho' : 'Aberto'}</dd></div>
                <div className="flex justify-between"><dt className="text-muted">Revisão</dt><dd className="text-ink">{pr.review === 'APPROVED' ? 'Aprovado' : pr.review === 'CHANGES_REQUESTED' ? 'Mudanças solicitadas' : 'Sem revisão'}</dd></div>
                <div className="flex flex-wrap gap-4 pt-1">
                  {prItem && <Link to={`/pull-requests/${prItem.id}`} className="text-xs text-brand hover:underline">Ver histórico</Link>}
                  {safeUrl(pr.url) && <a href={safeUrl(pr.url) as string} target="_blank" rel="noopener noreferrer" className="inline-flex items-center gap-1.5 text-xs text-brand hover:underline">Abrir no GitHub <ExternalLink size={12} /></a>}
                </div>
              </dl>
            )}
          </div>
        </Card>
      </div>
    </>
  );
}
