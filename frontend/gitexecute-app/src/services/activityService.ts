import type { TimelineEvent } from '../types';
import { api } from './api';

export const activityService = {
  // GET /activity?repositoryId=&limit=
  recent: async (params: { repositoryId?: string; limit?: number } = {}): Promise<TimelineEvent[]> =>
    (await api.get<TimelineEvent[]>('/activity', { params })).data,
};
