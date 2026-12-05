import type { GithubRepository, Repository } from '../types';
import { api } from './api';

export const repositoryService = {
  // GET /repositories (só os conectados)
  list: async (): Promise<Repository[]> => (await api.get<Repository[]>('/repositories')).data,
  // GET /repositories/available (responde erro se o GitHub ainda não foi conectado)
  available: async (): Promise<GithubRepository[]> => (await api.get<GithubRepository[]>('/repositories/available')).data,
  // POST /repositories/select -> UUID. Cria o webhook no GitHub.
  select: async (externalId: string): Promise<string> =>
    (await api.post<string>('/repositories/select', { externalId })).data,
  // DELETE /repositories/{id}?force=
  disconnect: async (id: string, force = false): Promise<void> => {
    await api.delete(`/repositories/${id}`, { params: force ? { force: true } : undefined });
  },
};
