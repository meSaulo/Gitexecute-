import { Check, GitBranch, GitCommitHorizontal, GitMerge, GitPullRequest } from 'lucide-react';
import { GithubMark, Logo } from './Logo';

// Ilustração demonstrativa (não usa dados reais): GitHub → GitExecute → Tarefa
const rows = [
  { Icon: GitBranch, title: 'Branch detectada', sub: 'feature/auth' },
  { Icon: GitCommitHorizontal, title: 'Commit realizado', sub: 'a3f8c2e' },
  { Icon: GitPullRequest, title: 'Pull Request aberto', sub: '#12' },
  { Icon: GitMerge, title: 'Merge realizado', sub: 'main' },
];

export function HeroIllustration() {
  return (
    <div className="relative mx-auto aspect-[560/380] w-full max-w-[560px]" aria-hidden="true">
      <div className="absolute left-[24%] top-0 h-full w-[74%] rounded-full bg-brand/[0.06]" />

      <svg className="absolute inset-0 h-full w-full" viewBox="0 0 560 380" fill="none">
        <g stroke="#3B82F6" strokeOpacity="0.7" strokeWidth="1.2" strokeDasharray="4 4">
          <path d="M179 112H206V190H243" />
          <path d="M179 158H212V190H243" />
          <path d="M179 204H218V190H243" />
          <path d="M179 250H224V190H243" />
        </g>
        <path d="M317 190H350V138H380" stroke="#3B82F6" strokeOpacity="0.7" strokeWidth="1.2" strokeDasharray="2 4" />
        <circle cx="243" cy="190" r="2.2" fill="#3B82F6" />
        <circle cx="380" cy="138" r="2.2" fill="#3B82F6" />
      </svg>

      <div className="absolute left-0 top-[6%] w-[32%] rounded-xl border border-line bg-card/90 p-4 shadow-2xl [transform:perspective(1000px)_rotateY(9deg)_rotateZ(-1.5deg)]">
        <div className="mb-4 text-ink"><GithubMark size={26} /></div>
        <ul className="space-y-3.5">
          {rows.map(({ Icon, title, sub }) => (
            <li key={title} className="flex items-center gap-3">
              <Icon size={15} className="shrink-0 text-muted" />
              <div className="min-w-0 leading-tight">
                <div className="truncate text-[11px] font-medium text-ink">{title}</div>
                <div className="truncate text-[10px] text-muted">{sub}</div>
              </div>
            </li>
          ))}
        </ul>
      </div>

      <div className="absolute left-1/2 top-1/2 flex h-[19%] w-[13%] -translate-x-1/2 -translate-y-1/2 items-center justify-center rounded-full border border-line bg-card">
        <Logo size={30} />
      </div>
      <span className="absolute left-1/2 top-[71%] -translate-x-1/2 whitespace-nowrap text-[10px] text-muted">Sugestão criada</span>

      <div className="absolute left-[68%] top-[18%] w-[32%] rounded-xl border border-line bg-card/90 p-3.5 shadow-2xl">
        <div className="flex items-center gap-2.5">
          <span className="flex h-6 w-6 items-center justify-center rounded-md bg-brand text-white"><Check size={14} /></span>
          <span className="text-[11px] font-semibold text-ink">Tarefa aceita</span>
        </div>
        <div className="mt-2 text-[10px] text-muted">Implementar autenticação</div>
        <span className="mt-2.5 inline-block rounded-md bg-brand/20 px-2 py-0.5 text-[9px] font-semibold text-brand">IN_PROGRESS</span>
        <div className="mt-3 space-y-1.5">
          <div className="h-1.5 w-full rounded-full bg-line" />
          <div className="h-1.5 w-2/5 rounded-full bg-line" />
        </div>
      </div>
    </div>
  );
}
