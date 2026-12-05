import { Component, type ErrorInfo, type ReactNode } from 'react';

interface State { error: Error | null }

// Se uma tela quebrar, mostra uma mensagem com opção de recarregar em vez de deixar só o fundo.
export class ErrorBoundary extends Component<{ children: ReactNode }, State> {
  state: State = { error: null };

  static getDerivedStateFromError(error: Error): State {
    return { error };
  }

  componentDidCatch(error: Error, info: ErrorInfo) {
    console.error('Erro na tela:', error, info.componentStack);
  }

  render() {
    if (!this.state.error) return this.props.children;
    return (
      <div role="alert" className="flex min-h-screen flex-col items-center justify-center gap-4 bg-base px-6 text-center text-ink">
        <h1 className="text-xl font-semibold text-white">Algo deu errado nesta tela.</h1>
        <p className="max-w-md text-sm text-muted">{this.state.error.message}</p>
        <button type="button" onClick={() => { window.location.hash = '#/'; window.location.reload(); }} className="rounded-md bg-brand px-4 py-2 text-xs font-medium text-white">Recarregar</button>
      </div>
    );
  }
}
