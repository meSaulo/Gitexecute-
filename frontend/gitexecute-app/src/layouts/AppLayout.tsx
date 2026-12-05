import { useState, type FormEvent } from 'react';
import { NavLink, Outlet, useNavigate, useOutletContext, useSearchParams } from 'react-router-dom';
import { Bell, FolderGit2, GitPullRequest, LayoutDashboard, Lightbulb, ListChecks, LogOut, Search, Settings } from 'lucide-react';
import { GithubMark, Logo } from '../components/Logo';
import { useAuth } from '../contexts/AuthContext';
import { useResource, type Resource } from '../hooks/useResource';
import { suggestionService } from '../services/suggestionService';
import { userService } from '../services/userService';
import type { Me, Suggestion } from '../types';

export interface AppContext { suggestions: Resource<Suggestion[]>; me: Resource<Me> }
export const useAppContext = () => useOutletContext<AppContext>();

const nav = [
  { to: '/', label: 'Dashboard', Icon: LayoutDashboard, end: true },
  { to: '/repositorios', label: 'Repositórios', Icon: FolderGit2 },
  { to: '/tarefas', label: 'Tarefas', Icon: ListChecks },
  { to: '/sugestoes', label: 'Sugestões', Icon: Lightbulb, badge: true },
  { to: '/pull-requests', label: 'Pull Requests', Icon: GitPullRequest },
  { to: '/configuracoes', label: 'Configurações', Icon: Settings },
];

export function AppLayout() {
  const { name: tokenName, email, logout } = useAuth();
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const [q, setQ] = useState(params.get('q') ?? '');
  const suggestions = useResource(() => suggestionService.list('SUGGESTED'), [], { intervalMs: 15000 });
  const me = useResource(userService.me, []);
  const name = me.data?.name ?? tokenName;
  const pending = suggestions.data?.length ?? 0;

  // A busca filtra as tarefas já carregadas (a API não tem rota de busca).
  const search = (e: FormEvent) => {
    e.preventDefault();
    navigate(q.trim() ? `/tarefas?q=${encodeURIComponent(q.trim())}` : '/tarefas');
  };

  return (
    <div className="min-h-screen bg-base text-ink">
      <aside className="fixed inset-y-0 left-0 z-20 flex w-16 flex-col border-r border-line bg-sidebar lg:w-64">
        <div className="flex h-16 items-center gap-3 border-b border-line px-4 lg:px-5">
          <Logo size={30} />
          <span className="hidden text-lg font-semibold text-white lg:inline">GitExecute</span>
        </div>
        <nav className="flex-1 space-y-1 p-3" aria-label="Principal">
          {nav.map(({ to, label, Icon, end, badge }) => (
            <NavLink
              key={to} to={to} end={end} title={label}
              className={({ isActive }) => `flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm transition-colors ${isActive ? 'bg-brand/25 text-white' : 'text-muted hover:bg-white/5 hover:text-ink'}`}
            >
              <Icon size={18} className="shrink-0" aria-hidden="true" />
              <span className="hidden flex-1 lg:inline">{label}</span>
              {badge && pending > 0 && <span className="hidden rounded-full bg-brand px-2 py-0.5 text-[10px] font-semibold text-white lg:inline">{pending}</span>}
            </NavLink>
          ))}
        </nav>
        <div className="space-y-3 border-t border-line p-4">
          <div className="flex items-center gap-3">
            <span className="text-ink"><GithubMark size={26} /></span>
            <div className="hidden min-w-0 leading-tight lg:block">
              <p className="text-xs text-ink">{me.data?.githubConnected ? 'Conectado com GitHub' : 'GitHub não conectado'}</p>
              <p className="truncate text-[11px] text-muted">{me.data?.githubLogin ?? email ?? name}</p>
            </div>
          </div>
          <button type="button" onClick={() => { logout(); navigate('/entrar'); }} className="flex items-center gap-3 text-sm text-muted hover:text-ink">
            <LogOut size={18} aria-hidden="true" /> <span className="hidden lg:inline">Sair</span>
          </button>
        </div>
      </aside>

      <div className="pl-16 lg:pl-64">
        <header className="sticky top-0 z-10 flex h-16 items-center justify-between gap-4 border-b border-line bg-base/90 px-6 backdrop-blur">
          <form onSubmit={search} role="search" className="relative w-full max-w-lg">
            <Search size={16} className="absolute left-3.5 top-1/2 -translate-y-1/2 text-muted" aria-hidden="true" />
            <input
              value={q} onChange={(e) => setQ(e.target.value)} aria-label="Buscar"
              placeholder="Buscar repositórios, tarefas ou branches..."
              className="w-full rounded-lg border border-line bg-card py-2.5 pl-10 pr-3 text-sm text-ink placeholder:text-muted/70 focus:border-brand focus:outline-none"
            />
          </form>
          <div className="flex items-center gap-4">
            <button type="button" onClick={() => navigate('/sugestoes')} aria-label={pending ? `${pending} sugestões pendentes` : 'Sugestões'} className="relative text-muted hover:text-ink">
              <Bell size={19} />
              {pending > 0 && <span className="absolute -right-0.5 -top-0.5 h-2 w-2 rounded-full bg-brand" />}
            </button>
            <button type="button" onClick={() => navigate('/configuracoes')} className="flex items-center gap-2.5 text-sm text-ink">
              <span className="flex h-8 w-8 items-center justify-center rounded-full bg-violet/30 text-xs font-semibold text-white" aria-hidden="true">{name[0]?.toUpperCase()}</span>
              <span className="hidden sm:inline">{name}</span>
            </button>
          </div>
        </header>
        <main className="mx-auto max-w-6xl px-6 py-8">
          <Outlet context={{ suggestions, me } satisfies AppContext} />
        </main>
      </div>
    </div>
  );
}
