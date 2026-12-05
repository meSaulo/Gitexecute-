import { Link } from 'react-router-dom';

export function Footer() {
  return (
    <footer className="border-t border-line bg-base">
      <div className="mx-auto flex max-w-6xl flex-col items-center justify-between gap-3 px-6 py-8 text-sm text-muted sm:flex-row">
        <span>GitExecute © 2026</span>
        <nav className="flex gap-6" aria-label="Rodapé">
          <Link to="/docs" className="hover:text-ink">Documentação</Link>
          <a href="https://github.com" target="_blank" rel="noopener noreferrer" className="hover:text-ink">GitHub</a>
          <Link to="/docs/introducao" className="hover:text-ink">Sobre</Link>
        </nav>
      </div>
    </footer>
  );
}
