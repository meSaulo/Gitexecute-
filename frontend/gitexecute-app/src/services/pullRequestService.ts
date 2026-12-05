import type { PullRequestDetail, PullRequestState, PullRequestSummary } from '../types';
import { api } from './api';

export const pullRequestService = {
  // GET /pull-requests?repositoryId=&state=
  list: async (params: { repositoryId?: string; state?: PullRequestState } = {}): Promise<PullRequestSummary[]> =>
    (await api.get<PullRequestSummary[]>('/pull-requests', { params })).data,
  // GET /pull-requests/{id} — o PR e a linha do tempo da branch
  detail: async (id: string): Promise<PullRequestDetail> => (await api.get<PullRequestDetail>(`/pull-requests/${id}`)).data,
};
