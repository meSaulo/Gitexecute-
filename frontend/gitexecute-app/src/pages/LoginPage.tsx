import { useState, type FormEvent } from 'react';
import { Navigate, useNavigate } from 'react-router-dom';
import { Logo } from '../components/Logo';
import { Button, inputClass } from '../components/ui';
import { useAuth } from '../contexts/AuthContext';
import { errorMessage } from '../services/api';

export function LoginPage() {
  const { token, login, register } = useAuth();
  const navigate = useNavigate();
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  if (token) return <Navigate to="/" replace />;

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null); setBusy(true);
    try {
      if (mode === 'register') await register(name, email, password); else await login(email, password);
      navigate('/', { replace: true });
    } catch (err) {
      setError(errorMessage(err, mode === 'register' ? 'Não foi possível criar a conta.' : 'Não foi possível entrar.'));
    } finally {
      setBusy(false);
    }
  };

  const tab = (m: 'login' | 'register', label: string) => (
    <button type="button" onClick={() => { setMode(m); setError(null); }} aria-pressed={mode === m}
      className={`flex-1 rounded-md py-2 text-sm transition-colors ${mode === m ? 'bg-brand/25 text-white' : 'text-muted hover:text-ink'}`}>{label}</button>
  );

  return (
    <div className="flex min-h-screen items-center justify-center bg-base px-4">
      <div className="w-full max-w-sm">
        <div className="mb-8 flex items-center justify-center gap-3 text-2xl font-semibold text-white"><Logo size={36} /> GitExecute</div>
        <form onSubmit={submit} className="space-y-4 rounded-xl border border-line bg-card p-6">
          <div className="flex gap-1 rounded-lg border border-line bg-base p-1">{tab('login', 'Entrar')}{tab('register', 'Criar conta')}</div>
          {mode === 'register' && <label className="block text-xs text-muted">Nome<input className={`${inputClass} mt-1.5`} value={name} onChange={(e) => setName(e.target.value)} required maxLength={100} autoComplete="name" /></label>}
          <label className="block text-xs text-muted">E-mail<input type="email" className={`${inputClass} mt-1.5`} value={email} onChange={(e) => setEmail(e.target.value)} required autoComplete="username" /></label>
          <label className="block text-xs text-muted">Senha
            <input type="password" className={`${inputClass} mt-1.5`} value={password} onChange={(e) => setPassword(e.target.value)} required minLength={mode === 'register' ? 8 : undefined} maxLength={72} autoComplete={mode === 'register' ? 'new-password' : 'current-password'} />
          </label>
          {mode === 'register' && <p className="text-xs text-muted">Use de 8 a 72 caracteres. Depois de criar a conta, você conecta o GitHub.</p>}
          {error && <p role="alert" className="text-xs text-red-300">{error}</p>}
          <Button type="submit" disabled={busy} className="w-full py-2.5">{busy ? 'Aguarde…' : mode === 'register' ? 'Criar conta' : 'Entrar'}</Button>
        </form>
      </div>
    </div>
  );
}
