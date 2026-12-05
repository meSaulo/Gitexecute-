import { readFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';
import { fireEvent, render, screen } from '@testing-library/react';
import { ErrorBoundary } from '../components/ErrorBoundary';
import { baseRoutes, login, mockApi, renderApp } from './helpers';

// Toda rota que um serviço chama precisa estar na lista do proxy do Vite (senão o Vite devolve HTML em vez da API).
describe('proxy do Vite', () => {
  it('cobre todas as rotas usadas pelos serviços', () => {
    const dir = join(__dirname, '..', 'services');
    const used = new Set<string>();
    for (const file of readdirSync(dir).filter((f) => f.endsWith('Service.ts'))) {
      for (const m of readFileSync(join(dir, file), 'utf8').matchAll(/api\.(?:get|post|patch|delete)(?:<[^>]*>)?\(\s*[`'](\/[a-z-]+)/g)) used.add(m[1]);
    }
    const config = readFileSync(join(__dirname, '..', '..', 'vite.config.ts'), 'utf8');
    expect([...used].length).toBeGreaterThan(8);
    const missing = [...used].filter((p) => !config.includes(`'${p}'`));
    expect(missing).toEqual([]);
  });
});

describe('resposta que não é da API', () => {
  beforeEach(() => { sessionStorage.clear(); login(); });

  it('uma página HTML no lugar da atividade vira erro legível e o dashboard não quebra', async () => {
    mockApi({ ...baseRoutes(), 'GET /activity': '<!doctype html><html><body>app</body></html>' });
    renderApp('/');
    expect(await screen.findByText('Atividade indisponível no momento.')).toBeTruthy();
    expect(screen.getByText('Em andamento')).toBeTruthy(); // o resto do painel continua funcionando
  });

  it('uma página HTML no lugar da lista de PRs mostra o estado de erro', async () => {
    mockApi({ ...baseRoutes(), 'GET /pull-requests': '<!doctype html><html></html>' });
    renderApp('/pull-requests');
    expect(await screen.findByText('Não foi possível carregar os Pull Requests.')).toBeTruthy();
    expect(screen.getByText(/veio uma página HTML/)).toBeTruthy();
  });
});

describe('ErrorBoundary', () => {
  it('mostra a mensagem e o botão de recarregar quando a tela quebra', () => {
    const Boom = () => { throw new Error('falha de teste'); };
    const spy = vi.spyOn(console, 'error').mockImplementation(() => undefined);
    render(<ErrorBoundary><Boom /></ErrorBoundary>);
    expect(screen.getByText('Algo deu errado nesta tela.')).toBeTruthy();
    expect(screen.getByText('falha de teste')).toBeTruthy();
    expect(screen.getByRole('button', { name: 'Recarregar' })).toBeTruthy();
    fireEvent.click(screen.getByRole('button', { name: 'Recarregar' }) as HTMLElement, { bubbles: false });
    spy.mockRestore();
  });
});
