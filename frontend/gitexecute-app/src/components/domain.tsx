import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Check, ChevronDown, ChevronRight, GitBranch, GitCommitHorizontal, GitMerge, GitPullRequest, MessageSquare } from 'lucide-react';
import { useToast } from '../contexts/ToastContext';
import { TYPE_LABEL, TYPES, timeAgo } from '../lib/format';
import { errorMessage } from '../services/api';
import { suggestionService } from '../services/suggestionService';
import type { AcceptSuggestionInput, Repository, Suggestion, TaskCard, TaskStatus, TaskType, TimelineEvent } from '../types';
import { GithubMark } from './Logo';
import { Button, inputClass, Modal } from './ui';

const grey = 'bg-slate-600/40 text-slate-200';
const badge: Record<TaskStatus, string> = {
  SUGGESTED: grey, ACCEPTED: 'bg-emerald-700/60 text-emerald-200', REJECTED: 'bg-danger/20 text-red-300',
  IN_PROGRESS: 'bg-blue-600 text-white',
  IN_REVIEW: 'bg-violet-600 text-white',
  CHANGES_REQUESTED: 'bg-amber-500/25 text-amber-300',
  APPROVED: 'bg-violet-500/25 text-violet-200',
  DONE: 'bg-emerald-700/60 text-emerald-200',
  CANCELLED: 'bg-danger/20 text-red-300',
};

export function StatusBadge({ status }: { status: TaskStatus }) {
  return <span className={`inline-block whitespace-nowrap rounded-md px-2.5 py-1 text-[10px] font-semibold tracking-wide ${badge[status] ?? grey}`}>{status}</span>;
}

export function StatusDot({ status }: { status: TaskStatus }) {
  const color = status === 'DONE' ? 'bg-ok' : status === 'IN_PROGRESS' ? 'bg-brand' : status === 'CANCELLED' ? 'bg-danger' : status === 'CHANGES_REQUESTED' ? 'bg-amber-500' : 'bg-violet';
  return <span className={`flex h-5 w-5 shrink-0 items-center justify-center rounded-full ${color} text-white`} aria-hidden="true"><Check size={12} /></span>;
}

export function TypeChip({ type }: { type: TaskType }) {
  return <span className="inline-block rounded-md bg-brand/15 px-2 py-0.5 text-[11px] font-medium text-blue-300">{TYPE_LABEL[type]}</span>;
}

export function RepoSelect({ repos, value, onChange }: { repos: Repository[]; value: string; onChange: (id: string) => void }) {
  const current = repos.find((r) => r.id === value);
  return (
    <label className="relative flex w-full min-w-[230px] cursor-pointer items-center gap-3 rounded-xl border border-line bg-card px-4 py-3">
      <span className="flex h-9 w-9 items-center justify-center rounded-full border border-line text-ink"><GithubMark size={20} /></span>
      <span className="min-w-0 flex-1 leading-tight">
        <span className="block text-[11px] text-muted">Repositório atual</span>
        <span className="block truncate text-sm font-medium text-ink">{current ? current.name : 'Todos os repositórios'}</span>
      </span>
      <ChevronDown size={16} className="text-muted" aria-hidden="true" />
      <select aria-label="Repositório" value={value} onChange={(e) => onChange(e.target.value)} className="absolute inset-0 h-full w-full cursor-pointer opacity-0">
        <option value="">Todos os repositórios</option>
        {repos.map((r) => <option key={r.id} value={r.id}>{r.name}</option>)}
      </select>
    </label>
  );
}

// Uma sugestão. Pendente: Aceitar, Editar e Rejeitar. Já tratada (readOnly): só mostra o resultado.
export function SuggestionItem({ suggestion, onChanged, readOnly = false }: { suggestion: Suggestion; onChanged: () => void; readOnly?: boolean }) {
  const { notify } = useToast();
  const [busy, setBusy] = useState(false);
  const [editing, setEditing] = useState(false);
  const [confirmingReject, setConfirmingReject] = useState(false);
  const [title, setTitle] = useState(suggestion.title);
  const [type, setType] = useState<TaskType>(suggestion.type);

  const accept = async (input: AcceptSuggestionInput = {}) => {
    setBusy(true);
    try {
      await suggestionService.accept(suggestion.id, input);
      notify('Sugestão aceita. A tarefa foi criada.');
      setEditing(false);
      onChanged();
    } catch (e) {
      notify(errorMessage(e, 'Não foi possível aceitar a sugestão.'), 'error');
    } finally {
      setBusy(false);
    }
  };

  // Rejeitar pede uma segunda confirmação (o botão muda de texto) para evitar clique sem querer.
  const reject = async () => {
    if (!confirmingReject) {
      setConfirmingReject(true);
      window.setTimeout(() => setConfirmingReject(false), 4000);
      return;
    }
    setBusy(true);
    try {
      await suggestionService.reject(suggestion.id);
      notify('Sugestão rejeitada.');
      onChanged();
    } catch (e) {
      notify(errorMessage(e, 'Não foi possível rejeitar a sugestão.'), 'error');
      setConfirmingReject(false);
    } finally {
      setBusy(false);
    }
  };

  return (
    <li className="flex flex-wrap items-center gap-4 rounded-lg border border-line bg-base/40 p-4">
      <span className="flex h-11 w-11 shrink-0 items-center justify-center rounded-lg bg-white/5 text-ink" aria-hidden="true"><GitBranch size={20} /></span>
      <div className="min-w-[200px] flex-1">
        <div className="flex items-start justify-between gap-3">
          <p className="text-sm font-medium text-ink">{suggestion.title}</p>
          <span className="shrink-0 text-xs text-muted">{timeAgo(suggestion.createdAt)}</span>
        </div>
        <p className="mt-1 flex items-center gap-1.5 text-xs text-muted"><GitBranch size={12} aria-hidden="true" /> {suggestion.repository} · {suggestion.branch}</p>
        <span className="mt-2 flex items-center gap-2"><TypeChip type={suggestion.type} />
          {readOnly && <span className={`rounded-md px-2 py-0.5 text-[11px] font-medium ${suggestion.status === 'ACCEPTED' ? 'bg-emerald-700/60 text-emerald-200' : 'bg-danger/20 text-red-300'}`}>{suggestion.status === 'ACCEPTED' ? 'Aceita' : 'Rejeitada'}</span>}
        </span>
      </div>
      {!readOnly && (
        <div className="flex gap-2">
          <Button disabled={busy} onClick={() => accept()}>Aceitar</Button>
          <Button variant="subtle" disabled={busy} onClick={() => setEditing(true)}>Editar</Button>
          <Button variant="danger" disabled={busy} onClick={() => void reject()}>{confirmingReject ? 'Confirmar rejeição' : 'Rejeitar'}</Button>
        </div>
      )}
      {editing && (
        <Modal title="Editar antes de aceitar" onClose={() => setEditing(false)}>
          <form className="space-y-4" onSubmit={(e) => { e.preventDefault(); void accept({ title, type }); }}>
            <label className="block text-xs text-muted">Título
              <input className={`${inputClass} mt-1.5`} value={title} maxLength={150} onChange={(e) => setTitle(e.target.value)} required />
            </label>
            <label className="block text-xs text-muted">Categoria
              <select className={`${inputClass} mt-1.5`} value={type} onChange={(e) => setType(e.target.value as TaskType)}>
                {TYPES.map((t) => <option key={t} value={t}>{TYPE_LABEL[t]}</option>)}
              </select>
            </label>
            <div className="flex justify-end gap-2 pt-1">
              <Button type="button" variant="ghost" onClick={() => setEditing(false)}>Cancelar</Button>
              <Button type="submit" disabled={busy || !title.trim()}>Aceitar com alterações</Button>
            </div>
          </form>
        </Modal>
      )}
    </li>
  );
}

export function TaskRow({ task }: { task: TaskCard }) {
  return (
    <li>
      <Link to={`/tarefas/${task.id}`} className="flex items-center gap-4 border-t border-line px-5 py-3.5 transition-colors hover:bg-white/[0.03]">
        <StatusDot status={task.status} />
        <span className="min-w-0 flex-1">
          <span className="block truncate text-sm text-ink">{task.title}</span>
          <span className="block truncate text-xs text-muted">{task.repository}</span>
        </span>
        <StatusBadge status={task.status} />
        <span className="hidden w-16 text-right text-xs text-muted sm:inline">{timeAgo(task.updatedAt)}</span>
        <ChevronRight size={16} className="text-muted" aria-hidden="true" />
      </Link>
    </li>
  );
}

// Ícone e cor de um item da linha do tempo, conforme o tipo do evento.
export function eventVisual(type: string) {
  if (type.startsWith('BRANCH')) return { Icon: GitBranch, tone: 'bg-brand/20 text-blue-300' };
  if (type.startsWith('COMMITS')) return { Icon: GitCommitHorizontal, tone: 'bg-ok/20 text-emerald-300' };
  if (type === 'MERGED') return { Icon: GitMerge, tone: 'bg-violet/25 text-violet-200' };
  if (type.startsWith('PULL_REQUEST')) return { Icon: GitPullRequest, tone: 'bg-violet/25 text-violet-200' };
  return { Icon: MessageSquare, tone: 'bg-slate-600/40 text-slate-200' };
}

export function ActivityItem({ event }: { event: TimelineEvent }) {
  const { Icon, tone } = eventVisual(event.type);
  return (
    <li className="flex items-start gap-3">
      <span className={`flex h-9 w-9 shrink-0 items-center justify-center rounded-lg ${tone}`} aria-hidden="true"><Icon size={16} /></span>
      <div className="min-w-0 flex-1">
        <div className="flex items-start justify-between gap-2">
          <p className="text-sm text-ink">{event.title}</p>
          <span className="shrink-0 text-[11px] text-muted">{timeAgo(event.at)}</span>
        </div>
        <p className="truncate text-xs text-muted">{event.description || event.branch}</p>
      </div>
    </li>
  );
}
