import { Link, Navigate, useParams } from 'react-router-dom';
import { docs } from '../data/docs';

export function DocsPage() {
  const { slug } = useParams();
  if (!slug) return <Navigate to="/docs/introducao" replace />;

  const index = docs.findIndex((d) => d.slug === slug);
  if (index < 0) return <Navigate to="/docs/introducao" replace />;
  const doc = docs[index];
  const next = docs[index + 1];

  return (
    <div className="mx-auto grid max-w-6xl gap-10 px-6 py-12 lg:grid-cols-[220px_1fr]">
      <nav aria-label="Documentação" className="lg:sticky lg:top-24 lg:self-start">
        <p className="mb-3 text-[11px] font-medium uppercase tracking-[0.18em] text-muted">Documentação</p>
        <ul className="flex gap-1 overflow-x-auto lg:flex-col">
          {docs.map((d) => (
            <li key={d.slug} className="shrink-0">
              <Link
                to={`/docs/${d.slug}`}
                className={`block rounded-md px-3 py-2 text-sm transition-colors ${d.slug === slug ? 'bg-brand/15 text-white' : 'text-muted hover:text-ink'}`}
              >
                {d.title}
              </Link>
            </li>
          ))}
        </ul>
      </nav>

      <article className="min-w-0 max-w-3xl">
        <h1 className="text-3xl font-semibold text-white">{doc.title}</h1>
        <p className="mt-2 text-muted">{doc.summary}</p>
        <div className="mt-8 space-y-6">
          {doc.blocks.map((b, i) => (
            <section key={i} className="space-y-3">
              {b.h && <h2 className="text-lg font-semibold text-ink">{b.h}</h2>}
              {b.p && <p className="leading-relaxed text-ink/80">{b.p}</p>}
              {b.list && (
                <ul className="list-disc space-y-1.5 pl-5 text-ink/80 marker:text-brand">
                  {b.list.map((item) => <li key={item}>{item}</li>)}
                </ul>
              )}
              {b.code && <pre className="overflow-x-auto rounded-lg border border-line bg-card p-4 text-sm text-ink"><code>{b.code}</code></pre>}
              {b.table && (
                <div className="overflow-x-auto rounded-lg border border-line">
                  <table className="w-full text-left text-sm">
                    <thead className="bg-card text-xs uppercase tracking-wide text-muted">
                      <tr>{b.table.head.map((h) => <th key={h} className="px-4 py-2.5 font-medium">{h}</th>)}</tr>
                    </thead>
                    <tbody>
                      {b.table.rows.map((row, r) => (
                        <tr key={r} className="border-t border-line text-ink/80">
                          {row.map((cell, c) => <td key={c} className={`px-4 py-2.5 ${c === 0 ? 'font-mono text-[13px] text-ink' : ''}`}>{cell}</td>)}
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </section>
          ))}
        </div>
        {next && (
          <Link to={`/docs/${next.slug}`} className="mt-10 inline-flex items-center gap-2 text-sm text-brand hover:underline">
            Próximo: {next.title} →
          </Link>
        )}
      </article>
    </div>
  );
}
