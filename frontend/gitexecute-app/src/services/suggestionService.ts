import type { AcceptSuggestionInput, Suggestion, SuggestionStatus } from '../types';
import { api } from './api';

export const suggestionService = {
  // GET /task-suggestions?status= (padrão: pendentes)
  list: async (status: SuggestionStatus = 'SUGGESTED'): Promise<Suggestion[]> =>
    (await api.get<Suggestion[]>('/task-suggestions', { params: { status } })).data,
  // POST /task-suggestions/{id}/accept — título e tipo são opcionais
  accept: async (id: string, input: AcceptSuggestionInput = {}): Promise<void> => {
    await api.post(`/task-suggestions/${id}/accept`, input);
  },
  // POST /task-suggestions/{id}/reject
  reject: async (id: string): Promise<void> => {
    await api.post(`/task-suggestions/${id}/reject`);
  },
};
