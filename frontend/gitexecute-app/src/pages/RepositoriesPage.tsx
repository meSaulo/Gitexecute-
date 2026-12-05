import { useCallback, useEffect, useState } from 'react';
import { ExternalLink, FolderGit2 } from 'lucide-react';
import { GithubMark } from '../components/Logo';
import { Button, Card, EmptyState, ErrorState, Modal, PageTitle, SectionHeader, Skeleton } from '../components/ui';
import { useToast } from '../contexts/ToastContext';
import { useResource } from '../hooks/useResource';
import { safeUrl } from '../lib/format';
import { errorMessage } from '../services/api';
import { authService } from '../services/authService';
import { dashboardService } from '../services/dashboardService';
import { repositoryService } from '../services/repositoryService';
import type { GithubRepository, Repository } from '../types';

type Github = { status: 'checking' } | { status: 'disconnected' } | { status: 'connected'; repos: GithubRepository[] };

export function RepositoriesPage() {
  const { notify } = useToast();
  const repos = useResource(repositoryService.list, []);
  const dash = useResource(() => dashboardService.get({}), []);
  const [github, setGithub] = useState<Github>({ status: 'checking' });
  const [busy, setBusy] = useState<string | null>(null);
  const [removing, setRemoving] = useState<Repository | null>(null);
  const [removeError, setRemoveError] = useState<string | null>(null);

  // /repositories/available só responde se o GitHub já foi conectado.
  const loadGithub = useCallback(() => {
    repositoryService.available()
      .then((list) => setGithub({ status: 'connected', repos: list }))
      .catch(() => setGithub({ status: 'disconnected' }));
  }, []);
  useEffect(() => { loadGithub(); }, [loadGithub]);

  // Volta do GitHub (o backend redireciona para o app com ?github=connected; o main.tsx guarda o aviso)
  useEffect(() => {
    if (sessionStorage.getItem('gx_github_connected')) {
      sessionStorage.removeItem('gx_github_connected');
      notify('GitHub conectado.');
    }
  }, [notify]);

  const connectGithub = async () => {
    try {
      window.location.href = await authService.githubAuthorizeUrl();
    } catch (e) {
      notify(errorMessage(e, 'Não foi possível iniciar a conexão com o GitHub.'), 'error');
    }
  };

  const connectRepo = async (r: GithubRepository) => {
    setBusy(String(r.id));
    try {
      await repositoryService.select(String(r.id));
      notify(`${r.name} conectado.`);
      repos.reload(); dash.reload(); loadGithub();
    } catch (e) {
      notify(errorMessage(e, `Não foi possível conectar ${r.name}.`), 'error');
    } finally {
      setBusy(null);
    }
  };

  const disconnect = async (force: boolean) => {
    if (!removing) return;
    try {
      await repositoryService.disconnect(removing.id, force);
      notify(`${removing.name} desconectado.`);
      setRemoving(null); setRemoveError(null);
      repos.reload(); dash.reload(); loadGithub();
    } catch (e) {
      setRemoveError(errorMessage(e, 'Não foi possível desconectar.'));
    }
  };

  const connected = repos.data ?? [];
  const available = github.status === 'connected'
    ? github.repos.filter((g) => !connected.some((c) => c.externalId === String(g.id))) : [];
  const description = (r: Repository) => (github.status === 'connected' ? github.repos.find((g) => String(g.id) === r.externalId)?.description : null);
  const taskCount = (r: Repository) => dash.data?.repositories.find((x) => x.id === r.id)?.stats.tasks;

  return (
    <>
      <PageTitle title="Repositórios" text="Os repositórios que o GitExecute acompanha." />

      {repos.error && !repos.data ? <Card><ErrorState what="os repositórios" message={repos.error} onRetry={repos.reload} /></Card>
        : repos.loading && !repos.data ? <div className="grid gap-4 sm:grid-cols-2"><Skeleton className="h-28 w-full" /><Skeleton className="h-28 w-full" /></div>
        : connected.length === 0 ? <Card><EmptyState title="Nenhum repositório conectado." text="Conecte um repositório abaixo para começar a receber sugestões." /></Card>
        : (
          <div className="grid gap-4 sm:grid-cols-2">
            {connected.map((r) => (
              <Card key={r.id} className="p-5">
                <div className="flex items-start gap-3">
                  <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-white/5 text-ink"><FolderGit2 size={20} /></span>
                  <div className="min-w-0 flex-1">
                    <h2 className="truncate text-sm font-semibold text-ink">{r.name}</h2>
                    <p className="mt-1 line-clamp-2 text-xs text-muted">{description(r) || 'Sem descrição.'}</p>
                  </div>
                </div>
                <div className="mt-4 flex items-center justify-between">
                  <span className="text-xs text-muted">{taskCount(r) === undefined ? '—' : `${taskCount(r)} tarefa(s)`}</span>
                  <div className="flex items-center gap-3">
                    {safeUrl(r.url) && <a href={safeUrl(r.url) as string} target="_blank" rel="noopener noreferrer" aria-label={`Abrir ${r.name} no GitHub`} className="text-muted hover:text-ink"><ExternalLink size={15} /></a>}
                    <Button variant="subtle" onClick={() => { setRemoving(r); setRemoveError(null); }}>Desconectar</Button>
                  </div>
                </div>
              </Card>
            ))}
          </div>
        )}

      <Card className="mt-8">
        <SectionHeader title="Conectar um repositório" />
        <div className="px-5 pb-5">
          {github.status === 'checking' ? <Skeleton className="h-16 w-full" />
            : github.status === 'disconnected' ? (
              <div className="flex flex-wrap items-center justify-between gap-4">
                <p className="max-w-md text-sm text-muted">Conecte a sua conta do GitHub para escolher os repositórios. O GitExecute pede a permissão necessária para criar o webhook.</p>
                <Button onClick={connectGithub}><GithubMark size={15} /> Conectar GitHub</Button>
              </div>
            ) : available.length === 0 ? <p className="text-sm text-muted">Todos os seus repositórios já estão conectados.</p>
            : (
              <ul className="divide-y divide-line">
                {available.map((g) => (
                  <li key={g.id} className="flex items-center justify-between gap-4 py-3">
                    <span className="min-w-0"><span className="block truncate text-sm text-ink">{g.full_name}{g.private && <em className="ml-2 rounded bg-white/5 px-1.5 py-0.5 text-[10px] not-italic text-muted">privado</em>}</span>
                      {g.description && <span className="block truncate text-xs text-muted">{g.description}</span>}</span>
                    <Button disabled={busy === String(g.id)} onClick={() => void connectRepo(g)}>Conectar</Button>
                  </li>
                ))}
              </ul>
            )}
        </div>
      </Card>

      {removing && (
        <Modal title={`Desconectar ${removing.name}?`} onClose={() => setRemoving(null)}>
          <p className="text-sm text-muted">O webhook será removido do GitHub e as tarefas deste repositório deixam de aparecer. Se você conectar de novo, elas voltam.</p>
          {removeError && (
            <p role="alert" className="mt-4 rounded-md border border-danger/40 bg-danger/10 p-3 text-xs text-red-300">
              {removeError} Você pode desconectar mesmo assim, mas então precisará apagar o webhook manualmente no GitHub (Settings → Webhooks).
            </p>
          )}
          <div className="mt-6 flex justify-end gap-2">
            <Button variant="ghost" onClick={() => setRemoving(null)}>Cancelar</Button>
            {removeError ? <Button variant="danger" onClick={() => void disconnect(true)}>Desconectar mesmo assim</Button>
              : <Button variant="danger" onClick={() => void disconnect(false)}>Desconectar</Button>}
          </div>
        </Modal>
      )}
    </>
  );
}
