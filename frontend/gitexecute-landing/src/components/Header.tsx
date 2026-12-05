import { Link, NavLink, useLocation, useNavigate } from 'react-router-dom';
import { LOGIN_URL } from '../config';
import { Logo } from './Logo';

export function Header() {
  const { pathname } = useLocation();
  const navigate = useNavigate();

  const goToSection = (id: string) => {
    if (pathname !== '/') navigate('/');
    window.setTimeout(() => document.getElementById(id)?.scrollIntoView({ behavior: 'smooth' }), pathname === '/' ? 0 : 120);
  };

  const item = 'relative py-5 text-sm text-ink/90 transition-colors hover:text-white';
  const active = "after:absolute after:inset-x-0 after:bottom-0 after:h-0.5 after:rounded-full after:bg-brand after:content-['']";

  return (
    <header className="sticky top-0 z-30 border-b border-line/70 bg-base/95 backdrop-blur">
      <div className="mx-auto flex max-w-6xl items-center justify-between gap-6 px-6">
        <Link to="/" className="flex items-center gap-2.5 py-3 text-lg font-semibold text-white">
          <Logo /> GitExecute
        </Link>
        <nav className="hidden items-center gap-10 md:flex" aria-label="Principal">
          <NavLink to="/" end className={({ isActive }) => `${item} ${isActive ? active : ''}`}>Início</NavLink>
          <button type="button" onClick={() => goToSection('como-funciona')} className={item}>Como funciona</button>
          <NavLink to="/docs" className={({ isActive }) => `${item} ${isActive ? active : ''}`}>Documentação</NavLink>
        </nav>
        <a href={LOGIN_URL} className="inline-flex items-center gap-2 rounded-lg border border-line px-4 py-2 text-xs font-medium text-ink transition-colors hover:border-brand/60 hover:text-white">
          Entrar
        </a>
      </div>
    </header>
  );
}
