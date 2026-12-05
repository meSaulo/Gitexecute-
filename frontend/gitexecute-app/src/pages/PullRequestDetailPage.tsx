import { Link, useParams } from 'react-router-dom';
import { ArrowLeft, ExternalLink } from 'lucide-react';
import { eventVisual } from '../components/domain';
import { Card, ErrorState, SectionHeader, Skeleton } from '../components/ui';
import { useResource } from '../hooks/useResource';
import { safeUrl, timeAgo } from '../lib/format';
import { pullRequestService } from '../services/pullRequestService';
import { prState } from './PullRequestsPage';

export function PullRequestDetailPage() {
  const { id = '' } = useParams();
  const detail = useResource(() => pullRequestService.detail(id), [id], { intervalMs: 15000 });
  const back = <Link to="/pull-requests" className="mb-5 inline-flex items-center gap-2 text-xs text-muted hover:text-ink"><ArrowLeft size={14} /> Pull Requests</Link>;

  if (detail.error && !detail.data) return <>{back}<Card><ErrorState what="o Pull Request" message={detail.error} onRetry={detail.reload} /></Card></>;
  if (!detail.data) return <>{back}<Skeleton className="h-10 w-1/2" /><Skeleton className="mt-6 h-48 w-full" /></>;
  const { pullRequest: pr, events } = detail.data;
  const review = pr.review === 'APPROVED' ? 'Aprovado' : pr.review === 'CHANGES_REQUESTED' ? 'Mudanças solicitadas' : 'Sem revisão';

  return (
    <>
      {back}
      <div className="flex flex-wrap items-center gap-3">
        <h1 className="text-2xl font-semibold text-white">Pull Request #{pr.number}</h1>
        <span className={`rounded-md px-2.5 py-1 text-[10px] font-semibold ${prState[pr.state][1]}`}>{prState[pr.state][0]}</span>
      </div>
      {pr.title && <p className="mt-1 text-ink/90">{pr.title}</p>}
      <p className="mt-1 text-sm text-muted">
        <Link to={`/tarefas/${pr.taskId}`} className="text-brand hover:underline">{pr.taskTitle}</Link> · {pr.repository} · {pr.branch} · {review}
      </p>
      {safeUrl(pr.url) && <a href={safeUrl(pr.url) as string} target="_blank" rel="noopener noreferrer" className="mt-3 inline-flex items-center gap-1.5 text-xs text-brand hover:underline">Abrir no GitHub <ExternalLink size={12} /></a>}

      <Card className="mt-7 max-w-2xl">
        <SectionHeader title="Linha do tempo" />
        {events.length === 0 ? <p className="px-5 pb-5 text-sm text-muted">Nenhum evento registrado. Só aparecem os eventos recebidos depois que o repositório foi conectado.</p> : (
          <ol className="px-6 pb-6">
            {events.map((e, i) => {
              const { Icon, tone } = eventVisual(e.type);
              return (
                <li key={`${e.type}-${e.at}-${i}`} className="relative flex gap-4 pb-6 last:pb-0">
                  {i < events.length - 1 && <span className="absolute left-[15px] top-8 h-full w-px bg-line" aria-hidden="true" />}
                  <span className={`z-[1] flex h-8 w-8 shrink-0 items-center justify-center rounded-lg ${tone}`} aria-hidden="true"><Icon size={15} /></span>
                  <div className="min-w-0 flex-1">
                    <div className="flex items-start justify-between gap-3"><p className="text-sm text-ink">{e.title}</p><span className="shrink-0 text-[11px] text-muted">{timeAgo(e.at)}</span></div>
                    {(e.description || e.actor) && <p className="truncate text-xs text-muted">{[e.description, e.actor].filter(Boolean).join(' · ')}</p>}
                  </div>
                </li>
              );
            })}
          </ol>
        )}
      </Card>
    </>
  );
}
