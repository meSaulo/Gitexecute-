import { GithubMark } from '../components/Logo';
import { Button, Card, PageTitle, SectionHeader } from '../components/ui';
import { useAuth } from '../contexts/AuthContext';
import { useToast } from '../contexts/ToastContext';
import { errorMessage } from '../services/api';
import { authService } from '../services/authService';
import { useAppContext } from '../layouts/AppLayout';

export function SettingsPage() {
  const { name: tokenName, email: tokenEmail, logout } = useAuth();
  const { me } = useAppContext();
  const name = me.data?.name ?? tokenName;
  const email = me.data?.email ?? tokenEmail;
  const github = !me.data ? 'checking' : me.data.githubConnected ? 'connected' : 'disconnected';
  const { notify } = useToast();
  const reconnect = async () => {
    try { window.location.href = await authService.githubAuthorizeUrl(); }
    catch (e) { notify(errorMessage(e, 'Não foi possível iniciar a conexão com o GitHub.'), 'error'); }
  };

  return (
    <>
      <PageTitle title="Configurações" text="Sua conta e a conexão com o GitHub." />
      <div className="grid max-w-2xl gap-6">
        <Card>
          <SectionHeader title="Conta" />
          <dl className="space-y-3 px-5 pb-5 text-sm">
            <div className="flex justify-between"><dt className="text-muted">Nome</dt><dd className="text-ink">{name}</dd></div>
            <div className="flex justify-between"><dt className="text-muted">E-mail</dt><dd className="text-ink">{email ?? '—'}</dd></div>
          </dl>
        </Card>
        <Card>
          <SectionHeader icon={<GithubMark size={16} />} title="GitHub" />
          <div className="flex flex-wrap items-center justify-between gap-4 px-5 pb-5">
            <p className="text-sm text-muted">{github === 'checking' ? 'Verificando…' : github === 'connected' ? `Conta do GitHub conectada${me.data?.githubLogin ? ` (${me.data.githubLogin})` : ''}.` : 'Nenhuma conta do GitHub conectada.'}</p>
            <Button variant="ghost" onClick={reconnect}>{github === 'connected' ? 'Reconectar' : 'Conectar GitHub'}</Button>
          </div>
        </Card>
        <div><Button variant="danger" onClick={logout}>Sair da conta</Button></div>
      </div>
    </>
  );
}
