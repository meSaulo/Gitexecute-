import { AxiosError, type InternalAxiosRequestConfig } from 'axios';
import { render } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import App from '../App';
import { AuthProvider } from '../contexts/AuthContext';
import { ToastProvider } from '../contexts/ToastContext';
import { TOKEN_KEY, api } from '../services/api';
import type { TaskCard } from '../types';

export const fail = (status: number, message: string) => ({ __fail: true as const, status, message });
type Route = unknown | ((config: InternalAxiosRequestConfig) => unknown);
export interface Call { method: string; url: string; data: unknown; params: unknown }

// Simula o backend na camada do Axios: as chaves são "MÉTODO /caminho".
export function mockApi(routes: Record<string, Route>) {
  const calls: Call[] = [];
  api.defaults.adapter = async (config) => {
    const method = (config.method ?? 'get').toUpperCase();
    const key = `${method} ${config.url}`;
    calls.push({ method, url: config.url ?? '', data: config.data ? JSON.parse(config.data as string) : undefined, params: config.params });
    const route = routes[key];
    const result = typeof route === 'function' ? (route as (c: InternalAxiosRequestConfig) => unknown)(config) : route;
    const respond = (status: number, data: unknown) => ({ data, status, statusText: String(status), headers: {}, config });
    if (result === undefined) throw new AxiosError('sem mock: ' + key, 'ERR_BAD_REQUEST', config, null, respond(404, { message: 'sem mock: ' + key }));
    if (typeof result === 'object' && result !== null && '__fail' in result) {
      const f = result as ReturnType<typeof fail>;
      throw new AxiosError(f.message, 'ERR_BAD_REQUEST', config, null, respond(f.status, { status: f.status, message: f.message }));
    }
    return respond(200, result);
  };
  return calls;
}

export const makeToken = (email = 'ana@teste.com') => `x.${btoa(JSON.stringify({ sub: email }))}.y`;
export const login = (email?: string) => sessionStorage.setItem(TOKEN_KEY, makeToken(email));

export function renderApp(path = '/') {
  return render(
    <MemoryRouter initialEntries={[path]}>
      <AuthProvider><ToastProvider><App /></ToastProvider></AuthProvider>
    </MemoryRouter>,
  );
}

const ago = (minutes: number) => new Date(Date.now() - minutes * 60000).toISOString().replace('Z', '');

export const card = (over: Partial<TaskCard>): TaskCard => ({
  id: 't', title: 'Tarefa', type: 'FEATURE', status: 'IN_PROGRESS', branch: 'feature/x', repository: 'meu-app', repositoryId: 'r1',
  done: 0, total: 0, percent: 0, prNumber: null, prUrl: null, createdAt: ago(120), updatedAt: ago(12), ...over,
});

export const tasks: TaskCard[] = [
  card({ id: 't1', title: 'Implementar Login', status: 'IN_PROGRESS' }),
  card({ id: 't2', title: 'Implementar Cadastro', status: 'IN_REVIEW', prNumber: 7, prUrl: 'https://github.com/x/y/pull/7' }),
  card({ id: 't3', title: 'Corrigir Carrinho', type: 'BUGFIX', status: 'CHANGES_REQUESTED', prNumber: 9, prUrl: 'https://github.com/x/y/pull/9' }),
  card({ id: 't4', title: 'Implementar Pix', status: 'DONE', repository: 'api-pagamentos', repositoryId: 'r2', prNumber: 3 }),
  card({ id: 't5', title: 'Ideia antiga', status: 'CANCELLED' }),
  card({ id: 't6', title: 'Estorno', status: 'IN_PROGRESS', repository: 'api-pagamentos', repositoryId: 'r2' }),
];
const sug = (over: Record<string, unknown>) => ({ type: 'FEATURE', status: 'SUGGESTED', repository: 'meu-app', repositoryId: 'r1', createdAt: ago(12), ...over });
export const suggestions = [
  sug({ id: 's1', title: 'Implementar Perfil', branch: 'feature/perfil' }),
  sug({ id: 's2', title: 'Corrigir Busca', type: 'BUGFIX', branch: 'fix/busca' }),
  sug({ id: 's3', title: 'Documentar Readme', type: 'DOCS', branch: 'docs/readme', repository: 'api-pagamentos', repositoryId: 'r2' }),
];
export const accepted = [sug({ id: 's9', title: 'Implementar Home', status: 'ACCEPTED', branch: 'feature/home' })];
export const rejected = [sug({ id: 's8', title: 'Nova tarefa', status: 'REJECTED', branch: 'minha-ideia', type: 'OTHER' })];
export const repos = [
  { id: 'r1', name: 'meu-app', externalId: '1', provider: 'github', url: 'https://github.com/ana/meu-app' },
  { id: 'r2', name: 'api-pagamentos', externalId: '2', provider: 'github', url: 'https://github.com/ana/api' },
];
export const me = { id: 'u1', name: 'Saulo Marcus', email: 'ana@teste.com', githubConnected: true, githubLogin: 'saulomarcus' };
export const activity = [
  { type: 'BRANCH_CREATED', title: 'Branch criada', description: 'feature/auth', actor: 'ana', at: ago(12), repository: 'meu-app', branch: 'feature/auth' },
  { type: 'COMMITS_PUSHED', title: '2 commits enviados', description: 'feat: valida entrada', actor: 'ana', at: ago(28), repository: 'meu-app', branch: 'feature/auth' },
];
export const prs = [
  { id: 'p1', number: 7, title: 'Login com e-mail', url: 'https://github.com/x/y/pull/7', state: 'OPEN', review: 'NONE', taskId: 't2', taskTitle: 'Implementar Cadastro', repository: 'meu-app', repositoryId: 'r1', branch: 'feature/cadastro', createdAt: ago(60), updatedAt: ago(5) },
  { id: 'p2', number: 3, title: 'Pix com QR Code', url: null, state: 'MERGED', review: 'APPROVED', taskId: 't4', taskTitle: 'Implementar Pix', repository: 'api-pagamentos', repositoryId: 'r2', branch: 'feature/pix', createdAt: ago(600), updatedAt: ago(300) },
];
export const prDetail = { pullRequest: prs[0], events: [
  { type: 'BRANCH_CREATED', title: 'Branch criada', description: 'feature/cadastro', actor: 'ana', at: ago(90), repository: 'meu-app', branch: 'feature/cadastro' },
  { type: 'PULL_REQUEST_OPENED', title: 'Pull Request #7 aberto', description: 'Login com e-mail', actor: 'ana', at: ago(60), repository: 'meu-app', branch: 'feature/cadastro' },
  { type: 'REVIEW_CHANGES_REQUESTED', title: 'Mudanças solicitadas por bia', description: 'Pull Request #7', actor: 'bia', at: ago(30), repository: 'meu-app', branch: 'feature/cadastro' },
] };
export const timeline = { events: prDetail.events, commits: [
  { sha: 'ccc3333333', message: 'fix: ajuste do formulário', author: 'Ana', url: 'https://github.com/x/y/commit/ccc3333', committedAt: ago(20) },
  { sha: 'aaa1111111', message: 'ref #1 início', author: 'Ana', url: null, committedAt: ago(80) },
] };
const stats = { branches: 4, tasks: 6, tasksByStatus: {}, tasksByType: {}, subtasks: { total: 5, done: 2, inProgress: 1, pending: 2, percentDone: 40 }, pullRequests: { open: 2, draft: 1, merged: 1, closed: 1 }, commits: 12 };
export const dashboard = { filters: {}, total: stats, repositories: [{ id: 'r1', name: 'meu-app', url: '', stats: { ...stats, tasks: 4 } }, { id: 'r2', name: 'api-pagamentos', url: '', stats: { ...stats, tasks: 2 } }] };

export const baseRoutes = (): Record<string, Route> => ({
  'GET /tasks': tasks,
  'GET /task-suggestions': (c: { params?: { status?: string } }) => (c.params?.status === 'ACCEPTED' ? accepted : c.params?.status === 'REJECTED' ? rejected : suggestions),
  'GET /repositories': repos, 'GET /dashboard': dashboard, 'GET /users/me': me, 'GET /activity': activity,
  'GET /pull-requests': (c: { params?: { state?: string } }) => (c.params?.state ? prs.filter((p) => p.state === c.params?.state) : prs),
});
