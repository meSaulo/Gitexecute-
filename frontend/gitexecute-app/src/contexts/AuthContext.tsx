import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import { displayName, emailFromToken, nameKey } from '../lib/format';
import { TOKEN_KEY } from '../services/api';
import { authService } from '../services/authService';

interface AuthState {
  token: string | null;
  email: string | null;
  name: string;
  login: (email: string, password: string) => Promise<void>;
  register: (name: string, email: string, password: string) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthState | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() => sessionStorage.getItem(TOKEN_KEY));
  const email = useMemo(() => (token ? emailFromToken(token) : null), [token]);

  const login = useCallback(async (e: string, password: string) => {
    const t = await authService.login(e, password);
    sessionStorage.setItem(TOKEN_KEY, t);
    setToken(t);
  }, []);

  const register = useCallback(async (name: string, e: string, password: string) => {
    await authService.register(name, e, password);
    localStorage.setItem(nameKey(e.trim()), name.trim());
    await login(e, password);
  }, [login]);

  const logout = useCallback(() => {
    sessionStorage.removeItem(TOKEN_KEY);
    setToken(null);
  }, []);

  // Sessão expirada: o interceptor do Axios dispara este evento.
  useEffect(() => {
    const expired = () => setToken(null);
    window.addEventListener('gx:unauthorized', expired);
    return () => window.removeEventListener('gx:unauthorized', expired);
  }, []);

  const value = useMemo(() => ({ token, email, name: displayName(email), login, register, logout }), [token, email, login, register, logout]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthState {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth precisa estar dentro de AuthProvider');
  return ctx;
}
