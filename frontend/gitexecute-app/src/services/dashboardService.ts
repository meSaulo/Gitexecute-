import type { Dashboard, TaskType } from '../types';
import { api } from './api';

export const dashboardService = {
  // GET /dashboard?repositoryId=&type=&includeProtected=
  get: async (params: { repositoryId?: string; type?: TaskType; includeProtected?: boolean } = {}): Promise<Dashboard> =>
    (await api.get<Dashboard>('/dashboard', { params })).data,
};
