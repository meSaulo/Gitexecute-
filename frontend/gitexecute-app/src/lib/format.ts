import type { TaskCard, TaskStatus, TaskType } from '../types';

export const TYPE_LABEL: Record<TaskType, string> = {
  FEATURE: 'Nova funcionalidade', BUGFIX: 'Correção', HOTFIX: 'Correção urgente', RELEASE: 'Release',
  REFACTOR: 'Refatoração', DOCS: 'Documentação', CHORE: 'Manutenção', OTHER: 'Outro',
};
export const TYPES = Object.keys(TYPE_LABEL) as TaskType[];

// O quadro segue os status que o backend realmente usa (sem TODO). CANCELLED aparece só na lista.
export const KANBAN_COLUMNS: { status: TaskStatus; label: string }[] = [
  { status: 'IN_PROGRESS', label: 'IN_PROGRESS' },
  { status: 'IN_REVIEW', label: 'IN_REVIEW' },
  { status: 'CHANGES_REQUESTED', label: 'CHANGES_REQUESTED' },
  { status: 'APPROVED', label: 'APPROVED' },
  { status: 'DONE', label: 'DONE' },
];

export const countBy = (tasks: TaskCard[], statuses: TaskStatus[]) => tasks.filter((t) => statuses.includes(t.status)).length;

const capitalize = (s: string) => (s ? s[0].toUpperCase() + s.slice(1) : s);

export function nameKey(email: string) { return `gx_name:${email.toLowerCase()}`; }

// A API só devolve o e-mail no token; o nome informado no cadastro é guardado neste navegador.
export function displayName(email: string | null): string {
  if (!email) return 'Usuário';
  return localStorage.getItem(nameKey(email)) ?? capitalize(email.split('@')[0]);
}

export function emailFromToken(token: string): string | null {
  try {
    const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
    return typeof payload.sub === 'string' ? payload.sub : null;
  } catch {
    return null;
  }
}

export const safeUrl = (u: string | null | undefined) => (u && /^https?:\/\//i.test(u) ? u : null);

// "há 12 min", "há 2 h", "há 3 d". As datas do servidor vêm sem fuso (horário do servidor).
export function timeAgo(iso: string | null | undefined, now: number = Date.now()): string {
  if (!iso) return '';
  const t = new Date(iso).getTime();
  if (Number.isNaN(t)) return '';
  const minutes = Math.floor((now - t) / 60000);
  if (minutes < 1) return 'agora';
  if (minutes < 60) return `há ${minutes} min`;
  const hours = Math.floor(minutes / 60);
  if (hours < 24) return `há ${hours} h`;
  const days = Math.floor(hours / 24);
  if (days < 30) return `há ${days} d`;
  return new Date(t).toLocaleDateString('pt-BR');
}
