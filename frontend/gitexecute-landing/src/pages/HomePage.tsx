import { ArrowRight, BookOpen, ListChecks } from 'lucide-react';
import { Link } from 'react-router-dom';
import { HeroIllustration } from '../components/HeroIllustration';
import { GithubMark, Logo } from '../components/Logo';
import { LOGIN_URL } from '../config';

const flow = [
  { icon: <GithubMark size={30} />, title: 'GitHub', text: 'Detecta eventos como branches, commits e PRs.' },
  { icon: <Logo size={32} />, title: 'GitExecute', text: 'Processa os eventos e sugere/atualiza tarefas.' },
  { icon: <ListChecks size={30} className="text-brand" />, title: 'Tarefas', text: 'Acompanhe o progresso no seu painel.' },
];

const steps = [
  { title: 'Conectar GitHub', text: 'Autorize o GitExecute em sua conta.' },
  { title: 'Selecionar repositório', text: 'Escolha o projeto que deseja acompanhar.' },
  { title: 'Criar uma branch', text: 'O sistema detecta e sugere uma tarefa automaticamente.' },
  { title: 'Acompanhar o progresso', text: 'Veja os commits, PRs e o status da tarefa em tempo real.' },
];

const eyebrow = 'text-[11px] font-medium uppercase tracking-[0.18em]';

export function HomePage() {
  return (
    <>
      <section className="bg-base">
        <div className="mx-auto grid max-w-6xl items-center gap-12 px-6 py-20 lg:grid-cols-2 lg:py-24">
          <div>
            <p className={`${eyebrow} text-muted`}>Do GitHub às suas tarefas</p>
            <h1 className="mt-4 text-5xl font-semibold leading-tight text-white">GitExecute</h1>
            <p className="mt-1 bg-gradient-to-r from-brand to-violet bg-clip-text text-4xl font-semibold leading-tight text-transparent">
              Automatize o fluxo do seu desenvolvimento.
            </p>
            <p className="mt-6 max-w-lg leading-relaxed text-ink/80">
              O GitExecute conecta o GitHub ao gerenciamento de tarefas, transformando branches, commits, Pull Requests e revisões em um fluxo organizado e rastreável.
            </p>
            <div className="mt-9 flex flex-wrap gap-3">
              <a href={LOGIN_URL} className="inline-flex items-center gap-2.5 rounded-lg bg-brand px-6 py-3 text-sm font-semibold text-white transition-colors hover:bg-blue-500">
                Entrar
              </a>
              <Link to="/docs" className="inline-flex items-center gap-2.5 rounded-lg border border-line px-6 py-3 text-sm font-medium text-ink transition-colors hover:border-brand/60 hover:text-white">
                Ver documentação
              </Link>
            </div>
          </div>
          <HeroIllustration />
        </div>
      </section>

      <section id="como-funciona" className="bg-slate-50 text-slate-900">
        <div className="mx-auto grid max-w-6xl items-center gap-12 px-6 py-20 lg:grid-cols-2">
          <div>
            <p className={`${eyebrow} text-slate-500`}>Como funciona</p>
            <h2 className="mt-3 text-3xl font-semibold">Do código à tarefa, automaticamente.</h2>
            <p className="mt-5 max-w-md leading-relaxed text-slate-600">
              O GitExecute identifica os eventos no GitHub e transforma cada etapa do desenvolvimento em uma tarefa, mantendo tudo organizado e atualizado.
            </p>
          </div>
          <ol className="flex items-start justify-between gap-2 sm:gap-4">
            {flow.map((step, i) => (
              <li key={step.title} className="relative flex flex-1 flex-col items-center text-center">
                <span className="flex h-16 w-16 items-center justify-center rounded-2xl border border-slate-200 bg-white text-slate-800 shadow-sm">{step.icon}</span>
                <span className="mt-4 text-sm font-semibold">{step.title}</span>
                <span className="mt-1 max-w-[9rem] text-xs leading-relaxed text-slate-500">{step.text}</span>
                {i < flow.length - 1 && <ArrowRight size={16} className="absolute -right-3 top-6 hidden text-brand/70 sm:block" aria-hidden="true" />}
              </li>
            ))}
          </ol>
        </div>
      </section>

      <section id="tutorial" className="bg-slate-100 text-slate-900">
        <div className="mx-auto grid max-w-6xl gap-12 px-6 py-20 lg:grid-cols-[1fr_1.4fr]">
          <div>
            <p className={`${eyebrow} text-slate-500`}>Tutorial para iniciantes</p>
            <h2 className="mt-3 text-3xl font-semibold">Comece em poucos minutos.</h2>
            <p className="mt-5 max-w-md leading-relaxed text-slate-600">
              Siga o passo a passo e veja como é simples conectar seu GitHub, criar um repositório e acompanhar sua primeira tarefa.
            </p>
            <Link to="/docs/primeiros-passos" className="mt-7 inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-xs font-medium text-slate-800 transition-colors hover:border-brand">
              Ver tutorial completo <ArrowRight size={14} />
            </Link>
          </div>
          <ol className="grid gap-8 sm:grid-cols-4 sm:gap-0">
            {steps.map((step, i) => (
              <li key={step.title} className={`sm:px-5 ${i > 0 ? 'sm:border-l sm:border-slate-300' : 'sm:pl-0'}`}>
                <span className="flex h-7 w-7 items-center justify-center rounded-full bg-blue-100 text-xs font-semibold text-brand">{i + 1}</span>
                <h3 className="mt-3 text-sm font-semibold">{step.title}</h3>
                <p className="mt-1.5 text-xs leading-relaxed text-slate-500">{step.text}</p>
              </li>
            ))}
          </ol>
        </div>
        <div className="mx-auto max-w-6xl px-6 pb-16">
          <div className="flex flex-col items-start justify-between gap-5 rounded-xl border border-slate-200 bg-slate-50 px-7 py-6 sm:flex-row sm:items-center">
            <div className="flex items-center gap-5">
              <BookOpen size={30} className="shrink-0 text-brand" aria-hidden="true" />
              <div>
                <h3 className="text-sm font-semibold">Documentação completa</h3>
                <p className="mt-1 text-xs text-slate-500">Tire suas dúvidas, explore todos os recursos e tenha acesso a guias detalhados.</p>
              </div>
            </div>
            <Link to="/docs" className="inline-flex shrink-0 items-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-xs font-medium text-slate-800 transition-colors hover:border-brand">
              Acessar documentação <ArrowRight size={14} />
            </Link>
          </div>
        </div>
      </section>
    </>
  );
}
