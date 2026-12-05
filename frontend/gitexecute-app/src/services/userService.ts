import type { Me } from '../types';
import { api } from './api';

export const userService = {
  // GET /users/me
  me: async (): Promise<Me> => (await api.get<Me>('/users/me')).data,
};
