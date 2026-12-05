import { api } from './api';

export const authService = {
  // POST /auth/login -> { token }
  async login(email: string, password: string): Promise<string> {
    return (await api.post<{ token: string }>('/auth/login', { email, password })).data.token;
  },
  // POST /users -> UUID do usuário criado
  async register(name: string, email: string, password: string): Promise<void> {
    await api.post('/users', { name, email, password });
  },
  // GET /oauth/github/connect -> URL de autorização do GitHub (texto). Exige o token da sessão.
  // Depois de autorizar, o backend redireciona de volta para app.frontend-url.
  async githubAuthorizeUrl(): Promise<string> {
    return (await api.get<string>('/oauth/github/connect', { responseType: 'text' })).data;
  },
};
