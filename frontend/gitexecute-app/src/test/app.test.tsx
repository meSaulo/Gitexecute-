import { fireEvent, screen, waitFor, within } from '@testing-library/react';
import { baseRoutes, card, fail, login, mockApi, prDetail, renderApp, tasks, timeline } from './helpers';
import { timeAgo } from '../lib/format';
import { TOKEN_KEY, api, errorMessage } from '../services/api';

beforeEach(() => { sessionStorage.clear(); localStorage.clear(); });

// Na tela de login há a aba "Entrar" e o botão de envio "Entrar": o de envio é o type=submit.
const submitButton = () => screen.getAllByRole('button', { name: 'Entrar' }).find((b) => (b as HTMLButtonElement).type === 'submit') as HTMLElement;
const kpi = (key: string) => screen.getByTestId(`kpi-${key}`).textContent;

describe('login e sessão', () => {
  it('rotas protegidas mandam para o login quando não há sessão', async () => {
    mockApi(baseRoutes());
    renderApp('/tarefas');
    await screen.findByLabelText('E-mail');
    expect(submitButton()).toBeTruthy();
  });

  it('mostra a mensagem que o backend devolve quando o login falha', async () => {
    mockApi({ 'POST /auth/login': fail(401, 'E-mail ou senha inválidos') });
    renderApp('/entrar');
    fireEvent.change(screen.getByLabelText('E-mail'), { target: { value: 'ana@teste.com' } });
    fireEvent.change(screen.getByLabelText('Senha'), { target: { value: 'errada123' } });
    fireEvent.click(submitButton());
    expect((await screen.findByRole('alert')).textContent).toBe('E-mail ou senha inválidos');
  });

  it('login válido guarda o token e abre o dashboard com o nome vindo de /users/me', async () => {
    const token = `x.${btoa(JSON.stringify({ sub: 'ana@teste.com' }))}.y`;
    mockApi({ ...baseRoutes(), 'POST /auth/login': { token } });
    renderApp('/entrar');
    fireEvent.change(screen.getByLabelText('E-mail'), { target: { value: 'ana@teste.com' } });
    fireEvent.change(screen.getByLabelText('Senha'), { target: { value: 'senha1234' } });
    fireEvent.submit(screen.getByLabelText('Senha').closest('form') as HTMLFormElement);
    expect(await screen.findByText('Olá, Saulo Marcus!')).toBeTruthy();
    expect(sessionStorage.getItem(TOKEN_KEY)).toBe(token);
  });

  it('401 com sessão ativa limpa o token (sessão expirada)', async () => {
    login();
    mockApi({ 'GET /tasks': fail(401, 'expirou') });
    await expect(api.get('/tasks')).rejects.toBeTruthy();
    expect(sessionStorage.getItem(TOKEN_KEY)).toBeNull();
  });
});

describe('dashboard', () => {
  beforeEach(() => login());

  it('indicadores usam os status do backend (sem TODO) e mostram no máximo 2 sugestões', async () => {
    mockApi(baseRoutes());
    renderApp('/');
    await waitFor(() => expect(kpi('IN_PROGRESS')).toBe('2'));
    expect(kpi('IN_REVIEW')).toBe('1');
    expect(kpi('CHANGES_REQUESTED')).toBe('1');
    expect(kpi('DONE')).toBe('1');
    expect(screen.queryByTestId('kpi-TODO')).toBeNull();
    expect(screen.getAllByRole('button', { name: 'Aceitar' })).toHaveLength(2);
  });

  it('a sugestão mostra repositório, branch e há quanto tempo foi identificada', async () => {
    mockApi(baseRoutes());
    renderApp('/');
    expect(await screen.findByText(/meu-app · feature\/perfil/)).toBeTruthy();
    expect(screen.getAllByText('há 12 min').length).toBeGreaterThan(0);
  });

  it('o seletor de repositório filtra indicadores e sugestões', async () => {
    mockApi(baseRoutes());
    renderApp('/');
    await waitFor(() => expect(kpi('DONE')).toBe('1'));
    fireEvent.change(await screen.findByLabelText('Repositório'), { target: { value: 'r2' } });
    await waitFor(() => expect(kpi('IN_PROGRESS')).toBe('1')); // só "Estorno"
    expect(kpi('CHANGES_REQUESTED')).toBe('0');
    expect(screen.getAllByRole('button', { name: 'Aceitar' })).toHaveLength(1); // só a sugestão do api-pagamentos
  });

  it('Atividade recente vem de /activity', async () => {
    const calls = mockApi(baseRoutes());
    renderApp('/');
    expect(await screen.findByText('2 commits enviados')).toBeTruthy();
    expect(screen.getByText('Branch criada')).toBeTruthy();
    expect(calls.some((c) => c.url === '/activity')).toBe(true);
  });

  it('Aceitar envia o POST e atualiza as sugestões', async () => {
    const calls = mockApi({ ...baseRoutes(), 'POST /task-suggestions/s1/accept': {} });
    renderApp('/');
    fireEvent.click((await screen.findAllByRole('button', { name: 'Aceitar' }))[0]);
    await waitFor(() => expect(calls.some((c) => c.method === 'POST' && c.url === '/task-suggestions/s1/accept')).toBe(true));
    await waitFor(() => expect(calls.filter((c) => c.url === '/task-suggestions').length).toBeGreaterThan(1));
  });

  it('Editar abre o modal e aceita com o título e a categoria escolhidos', async () => {
    const calls = mockApi({ ...baseRoutes(), 'POST /task-suggestions/s1/accept': {} });
    renderApp('/');
    fireEvent.click((await screen.findAllByRole('button', { name: 'Editar' }))[0]);
    fireEvent.change(await screen.findByLabelText('Título'), { target: { value: 'Meu título' } });
    fireEvent.change(screen.getByLabelText('Categoria'), { target: { value: 'HOTFIX' } });
    fireEvent.click(screen.getByRole('button', { name: 'Aceitar com alterações' }));
    await waitFor(() => expect(calls.find((c) => c.url === '/task-suggestions/s1/accept')?.data).toEqual({ title: 'Meu título', type: 'HOTFIX' }));
  });

  it('Rejeitar pede confirmação e então envia o POST de rejeição', async () => {
    const calls = mockApi({ ...baseRoutes(), 'POST /task-suggestions/s1/reject': {} });
    renderApp('/');
    fireEvent.click((await screen.findAllByRole('button', { name: 'Rejeitar' }))[0]);
    expect(calls.some((c) => c.url.endsWith('/reject'))).toBe(false); // 1º clique só pede confirmação
    fireEvent.click(await screen.findByRole('button', { name: 'Confirmar rejeição' }));
    await waitFor(() => expect(calls.some((c) => c.method === 'POST' && c.url === '/task-suggestions/s1/reject')).toBe(true));
    await waitFor(() => expect(calls.filter((c) => c.url === '/task-suggestions').length).toBeGreaterThan(1));
  });

  it('se a rejeição falhar, mostra o erro e não esconde a sugestão', async () => {
    mockApi({ ...baseRoutes(), 'POST /task-suggestions/s1/reject': fail(409, 'Esta sugestão já foi tratada') });
    renderApp('/');
    fireEvent.click((await screen.findAllByRole('button', { name: 'Rejeitar' }))[0]);
    fireEvent.click(await screen.findByRole('button', { name: 'Confirmar rejeição' }));
    expect(await screen.findByText('Esta sugestão já foi tratada')).toBeTruthy(); // mensagem do servidor
    expect(screen.getAllByRole('button', { name: 'Aceitar' }).length).toBeGreaterThan(0); // a sugestão continua na tela
  });

  it('mostra erro com "Tentar novamente" quando as tarefas não carregam', async () => {
    mockApi({ ...baseRoutes(), 'GET /tasks': fail(500, 'Erro interno') });
    renderApp('/');
    expect(await screen.findByText('Não foi possível carregar as tarefas.')).toBeTruthy();
    expect(screen.getByRole('button', { name: 'Tentar novamente' })).toBeTruthy();
  });

  it('sem repositórios, convida a conectar um', async () => {
    mockApi({ ...baseRoutes(), 'GET /repositories': [] });
    renderApp('/');
    expect(await screen.findByText('Nenhum repositório conectado.')).toBeTruthy();
  });

  it('a barra lateral mostra a conta do GitHub conectada', async () => {
    mockApi(baseRoutes());
    renderApp('/');
    expect(await screen.findByText('Conectado com GitHub')).toBeTruthy();
    expect(screen.getByText('saulomarcus')).toBeTruthy();
  });
});

describe('sugestões', () => {
  beforeEach(() => login());

  it('as abas buscam cada status e as já tratadas não têm botões de ação', async () => {
    const calls = mockApi(baseRoutes());
    renderApp('/sugestoes');
    expect(await screen.findByText('Implementar Perfil')).toBeTruthy();
    fireEvent.click(screen.getByRole('tab', { name: 'Aceitas' }));
    expect(await screen.findByText('Implementar Home')).toBeTruthy();
    expect(screen.getByText('Aceita')).toBeTruthy();
    expect(screen.queryByRole('button', { name: 'Aceitar' })).toBeNull();
    expect(calls.some((c) => c.url === '/task-suggestions' && (c.params as { status?: string })?.status === 'ACCEPTED')).toBe(true);
    fireEvent.click(screen.getByRole('tab', { name: 'Rejeitadas' }));
    expect(await screen.findByText('Rejeitada')).toBeTruthy();
  });
});

describe('tarefas', () => {
  beforeEach(() => login());

  it('lista com título, repositório, status e atualização', async () => {
    mockApi(baseRoutes());
    renderApp('/tarefas');
    expect(await screen.findByText('Implementar Login')).toBeTruthy();
    expect(screen.getAllByRole('row')).toHaveLength(tasks.length + 1);
    expect(screen.getByRole('columnheader', { name: 'Atualização' })).toBeTruthy();
    expect(screen.getAllByText('há 12 min').length).toBe(tasks.length);
  });

  it('Kanban segue os status do backend: 5 colunas, sem TODO', async () => {
    mockApi(baseRoutes());
    renderApp('/tarefas?view=kanban');
    const review = await screen.findByRole('region', { name: 'IN_REVIEW' });
    expect(review.textContent).toContain('Implementar Cadastro');
    expect(screen.getByRole('region', { name: 'CHANGES_REQUESTED' }).textContent).toContain('Corrigir Carrinho');
    expect(['IN_PROGRESS', 'IN_REVIEW', 'CHANGES_REQUESTED', 'APPROVED', 'DONE'].every((n) => screen.getByRole('region', { name: n }))).toBe(true);
    expect(screen.queryByRole('region', { name: 'TODO' })).toBeNull();
    expect(screen.getByText(/1 tarefa\(s\) cancelada\(s\)/)).toBeTruthy();
  });

  it('a busca do cabeçalho filtra as tarefas', async () => {
    mockApi(baseRoutes());
    renderApp('/tarefas?q=pix');
    expect(await screen.findByText('Implementar Pix')).toBeTruthy();
    expect(screen.queryByText('Implementar Login')).toBeNull();
  });
});

describe('detalhe da tarefa', () => {
  beforeEach(() => login());
  const detail = {
    id: 't1', title: 'Implementar Login', description: 'Task criada via suggestion', type: 'FEATURE', status: 'IN_REVIEW', branch: 'feature/login',
    repository: 'meu-app', repositoryId: 'r1', createdAt: null, updatedAt: null,
    pullRequest: { number: 7, url: 'https://github.com/x/y/pull/7', state: 'open', merged: false, draft: false, review: 'APPROVED' },
    checklist: { done: 1, total: 2, percent: 50, items: [{ id: 's1', number: 1, title: 'Criar tela', status: 'DONE' }, { id: 's2', number: 2, title: 'Validar', status: 'PENDING' }] },
  };
  const routes = () => ({ ...baseRoutes(), 'GET /tasks/t1': detail, 'GET /tasks/t1/timeline': timeline });

  it('mostra repositório, commits e permite renomear e marcar subtarefas', async () => {
    const calls = mockApi({ ...routes(), 'PATCH /tasks/t1': detail, 'PATCH /subtasks/s2/status': {} });
    renderApp('/tarefas/t1');
    expect(await screen.findByText('Task criada via suggestion')).toBeTruthy();
    expect(screen.getByText('meu-app')).toBeTruthy();
    expect(await screen.findByText('fix: ajuste do formulário')).toBeTruthy();
    expect(screen.getByText('ccc3333')).toBeTruthy();
    expect(screen.getByText('Aprovado')).toBeTruthy();
    fireEvent.click(screen.getByRole('button', { name: 'Editar título' }));
    fireEvent.change(screen.getByLabelText('Título da tarefa'), { target: { value: 'Novo título' } });
    fireEvent.click(screen.getByRole('button', { name: 'Salvar' }));
    await waitFor(() => expect(calls.find((c) => c.method === 'PATCH' && c.url === '/tasks/t1')?.data).toEqual({ title: 'Novo título' }));
    fireEvent.click(screen.getByLabelText('#2 Validar'));
    await waitFor(() => expect(calls.find((c) => c.url === '/subtasks/s2/status')?.data).toEqual({ status: 'DONE' }));
  });

  it('trocar a categoria envia só o tipo', async () => {
    const calls = mockApi({ ...routes(), 'PATCH /tasks/t1': detail });
    renderApp('/tarefas/t1');
    fireEvent.change(await screen.findByLabelText('Categoria'), { target: { value: 'BUGFIX' } });
    await waitFor(() => expect(calls.find((c) => c.method === 'PATCH')?.data).toEqual({ type: 'BUGFIX' }));
  });

  it('mostra a mensagem do servidor quando o título é inválido', async () => {
    mockApi({ ...routes(), 'PATCH /tasks/t1': fail(400, 'O título não pode ficar em branco') });
    renderApp('/tarefas/t1');
    fireEvent.click(await screen.findByRole('button', { name: 'Editar título' }));
    fireEvent.click(screen.getByRole('button', { name: 'Salvar' }));
    expect(await screen.findByText('O título não pode ficar em branco')).toBeTruthy();
  });

  it('o link do PR leva ao histórico do Pull Request', async () => {
    mockApi({ ...routes(), 'GET /pull-requests': [{ ...prDetail.pullRequest, taskId: 't1' }] });
    renderApp('/tarefas/t1');
    const link = await screen.findByRole('link', { name: 'Ver histórico' });
    expect(link.getAttribute('href')).toContain('/pull-requests/p1');
  });
});

describe('pull requests', () => {
  beforeEach(() => login());

  it('a lista vem da API, com o título real do PR e o estado', async () => {
    const calls = mockApi(baseRoutes());
    renderApp('/pull-requests');
    expect(await screen.findByText('Login com e-mail')).toBeTruthy();
    expect(screen.getByText('Pix com QR Code')).toBeTruthy();
    expect(screen.getByText('Aberto')).toBeTruthy();
    expect(screen.getAllByText('Com merge').length).toBeGreaterThan(0);
    expect(calls.some((c) => c.url === '/pull-requests')).toBe(true);
  });

  it('o filtro de estado pede à API apenas aquele estado', async () => {
    const calls = mockApi(baseRoutes());
    renderApp('/pull-requests');
    await screen.findByText('Login com e-mail');
    fireEvent.click(screen.getByRole('button', { name: 'Com merge' }));
    await waitFor(() => expect(calls.some((c) => c.url === '/pull-requests' && (c.params as { state?: string })?.state === 'MERGED')).toBe(true));
    expect(await screen.findByText('Pix com QR Code')).toBeTruthy();
    await waitFor(() => expect(screen.queryByText('Login com e-mail')).toBeNull());
  });

  it('o detalhe mostra a linha do tempo com os eventos reais', async () => {
    mockApi({ ...baseRoutes(), 'GET /pull-requests/p1': prDetail });
    renderApp('/pull-requests/p1');
    expect(await screen.findByText('Pull Request #7')).toBeTruthy();
    expect(screen.getByText('Branch criada')).toBeTruthy();
    expect(screen.getByText('Pull Request #7 aberto')).toBeTruthy();
    expect(screen.getByText('Mudanças solicitadas por bia')).toBeTruthy();
  });
});

describe('repositórios', () => {
  beforeEach(() => login());

  it('GitHub não conectado: oferece conectar', async () => {
    mockApi({ ...baseRoutes(), 'GET /repositories/available': fail(409, 'GitHub não conectado') });
    renderApp('/repositorios');
    expect(await screen.findByRole('button', { name: /Conectar GitHub/ })).toBeTruthy();
  });

  it('GitHub conectado: conecta um repositório enviando o id do GitHub', async () => {
    const calls = mockApi({
      ...baseRoutes(),
      'GET /repositories/available': [{ id: 1, name: 'meu-app', full_name: 'ana/meu-app', private: false, html_url: '', description: 'App' }, { id: 42, name: 'novo', full_name: 'ana/novo', private: true, html_url: '' }],
      'POST /repositories/select': 'uuid',
    });
    renderApp('/repositorios');
    fireEvent.click(await screen.findByRole('button', { name: 'Conectar' }));
    await waitFor(() => expect(calls.find((c) => c.url === '/repositories/select')?.data).toEqual({ externalId: '42' }));
    expect(screen.getByText('App')).toBeTruthy();
  });

  it('se o GitHub falhar ao desconectar, oferece desconectar mesmo assim (force)', async () => {
    const calls = mockApi({ ...baseRoutes(), 'GET /repositories/available': fail(409, 'x'), 'DELETE /repositories/r1': (c: { params?: { force?: boolean } }) => (c.params?.force ? {} : fail(502, 'Não foi possível remover o webhook no GitHub')) });
    renderApp('/repositorios');
    fireEvent.click((await screen.findAllByRole('button', { name: 'Desconectar' }))[0]);
    const dialog = await screen.findByRole('dialog');
    fireEvent.click(within(dialog).getByRole('button', { name: 'Desconectar' }));
    expect(await within(dialog).findByText(/Não foi possível remover o webhook/)).toBeTruthy();
    fireEvent.click(screen.getByRole('button', { name: 'Desconectar mesmo assim' }));
    await waitFor(() => expect(calls.some((c) => c.method === 'DELETE' && (c.params as { force?: boolean })?.force === true)).toBe(true));
  });
});

describe('utilitários', () => {
  it('errorMessage usa a mensagem do backend ou um texto padrão', () => {
    expect(errorMessage({ response: { data: { message: 'Já existe' } } })).toBe('Já existe');
    expect(errorMessage({ code: 'ERR_NETWORK' })).toBe('Não foi possível falar com o servidor.');
    expect(errorMessage({}, 'padrão')).toBe('padrão');
  });

  it('timeAgo escreve o tempo em português', () => {
    const now = Date.parse('2026-10-29T12:00:00');
    expect(timeAgo('2026-10-29T11:59:40', now)).toBe('agora');
    expect(timeAgo('2026-10-29T11:48:00', now)).toBe('há 12 min');
    expect(timeAgo('2026-10-29T09:00:00', now)).toBe('há 3 h');
    expect(timeAgo('2026-10-26T12:00:00', now)).toBe('há 3 d');
    expect(timeAgo(null, now)).toBe('');
    expect(timeAgo('lixo', now)).toBe('');
    expect(card({}).status).toBe('IN_PROGRESS');
  });
});
