import axios, { type AxiosError } from 'axios';

export const TOKEN_KEY = 'gx_token';

// Única instância HTTP do app. Nenhum componente conhece URLs nem cabeçalhos.
export const api = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL ?? '' });

api.interceptors.request.use((config) => {
  const token = sessionStorage.getItem(TOKEN_KEY);
  if (token) config.headers.set('Authorization', `Bearer ${token}`);
  return config;
});

// Sessão expirada (401 com token): limpa a sessão e avisa a aplicação.
api.interceptors.response.use(
  (response) => {
    // Se o servidor de desenvolvimento devolver a página HTML no lugar da API, o proxy não cobre essa rota.
    if (typeof response.data === 'string' && /^\s*<(!doctype|html)/i.test(response.data)) {
      return Promise.reject(new Error('A resposta não veio da API (veio uma página HTML). Confira o proxy do Vite e o VITE_API_BASE_URL.'));
    }
    return response;
  },
  (error: AxiosError) => {
    if (error.response?.status === 401 && sessionStorage.getItem(TOKEN_KEY)) {
      sessionStorage.removeItem(TOKEN_KEY);
      window.dispatchEvent(new Event('gx:unauthorized'));
    }
    return Promise.reject(error);
  },
);

// O backend responde erros como { status, error, message, timestamp }.
export function errorMessage(error: unknown, fallback = 'Algo deu errado. Tente novamente.'): string {
  const e = error as AxiosError<{ message?: string }>;
  if (e?.response?.data?.message) return e.response.data.message;
  if (error instanceof Error && error.message.startsWith('A resposta não veio da API')) return error.message;
  if (e?.code === 'ERR_NETWORK') return 'Não foi possível falar com o servidor.';
  return fallback;
}
