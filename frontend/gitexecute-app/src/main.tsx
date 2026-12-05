import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { HashRouter } from 'react-router-dom';
import App from './App';
import { ErrorBoundary } from './components/ErrorBoundary';
import { AuthProvider } from './contexts/AuthContext';
import { ToastProvider } from './contexts/ToastContext';
import './index.css';

// Volta do GitHub: o backend redireciona para /?github=connected. Guardamos o aviso e abrimos Repositórios.
if (window.location.search.includes('github=')) {
  sessionStorage.setItem('gx_github_connected', '1');
  window.history.replaceState(null, '', `${window.location.pathname}#/repositorios`);
}

// HashRouter: funciona em hospedagem estática (GitHub Pages) sem configurar redirecionamentos.
createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <HashRouter>
      <AuthProvider>
        <ToastProvider>
          <ErrorBoundary>
            <App />
          </ErrorBoundary>
        </ToastProvider>
      </AuthProvider>
    </HashRouter>
  </StrictMode>,
);
