// Contratos reais da API do GitExecute (DTOs do backend Spring Boot, v9).
export type TaskStatus =
  | 'SUGGESTED' | 'ACCEPTED' | 'REJECTED' | 'IN_PROGRESS' | 'IN_REVIEW'
  | 'CHANGES_REQUESTED' | 'APPROVED' | 'DONE' | 'CANCELLED';
export type TaskType = 'FEATURE' | 'BUGFIX' | 'HOTFIX' | 'RELEASE' | 'REFACTOR' | 'DOCS' | 'CHORE' | 'OTHER';
export type SubtaskStatus = 'PENDING' | 'IN_PROGRESS' | 'DONE';
export type ReviewState = 'NONE' | 'APPROVED' | 'CHANGES_REQUESTED';
export type SuggestionStatus = 'SUGGESTED' | 'ACCEPTED' | 'REJECTED';
export type PullRequestState = 'OPEN' | 'DRAFT' | 'MERGED' | 'CLOSED';

// GET /users/me
export interface Me { id: string; name: string; email: string; githubConnected: boolean; githubLogin: string | null }
// GET /repositories
export interface Repository { id: string; name: string; externalId: string; provider: string; url: string }
// GET /repositories/available (JSON do GitHub, repassado pelo backend)
export interface GithubRepository { id: number; name: string; full_name: string; private: boolean; html_url: string; description?: string | null }
// GET /task-suggestions?status=
export interface Suggestion {
  id: string; title: string; type: TaskType; status: TaskStatus; branch: string;
  repository: string; repositoryId: string; createdAt: string | null;
}
// GET /tasks
export interface TaskCard {
  id: string; title: string; type: TaskType; status: TaskStatus; branch: string; repository: string; repositoryId: string;
  done: number; total: number; percent: number; prNumber: number | null; prUrl: string | null;
  createdAt: string | null; updatedAt: string | null;
}
export interface PullRequestInfo { number: number; url: string; state: string; merged: boolean; draft: boolean; review: ReviewState }
export interface Subtask { id: string; number: number; title: string; status: SubtaskStatus }
export interface Checklist { done: number; total: number; percent: number; items: Subtask[] }
// GET /tasks/{id}
export interface TaskDetail {
  id: string; title: string; description: string | null; type: TaskType; status: TaskStatus; branch: string;
  repository: string; repositoryId: string; pullRequest: PullRequestInfo | null; checklist: Checklist;
  createdAt: string | null; updatedAt: string | null;
}
// GET /tasks/{id}/timeline, /pull-requests/{id}, /activity
export interface TimelineEvent {
  type: string; title: string; description: string | null; actor: string | null; at: string | null;
  repository: string | null; branch: string | null;
}
export interface Commit { sha: string; message: string; author: string | null; url: string | null; committedAt: string | null }
export interface TaskTimeline { events: TimelineEvent[]; commits: Commit[] }
// GET /pull-requests
export interface PullRequestSummary {
  id: string; number: number; title: string | null; url: string | null; state: PullRequestState; review: ReviewState;
  taskId: string; taskTitle: string; repository: string; repositoryId: string; branch: string;
  createdAt: string | null; updatedAt: string | null;
}
export interface PullRequestDetail { pullRequest: PullRequestSummary; events: TimelineEvent[] }
// GET /dashboard
export interface DashboardStats {
  branches: number; tasks: number;
  tasksByStatus: Partial<Record<TaskStatus, number>>; tasksByType: Partial<Record<TaskType, number>>;
  subtasks: { total: number; done: number; inProgress: number; pending: number; percentDone: number };
  pullRequests: { open: number; draft: number; merged: number; closed: number };
  commits: number;
}
export interface Dashboard {
  filters: { repositoryId: string | null; type: TaskType | null; includeProtected: boolean; protectedBranches: string[] };
  total: DashboardStats;
  repositories: { id: string; name: string; url: string; stats: DashboardStats }[];
}
export interface UpdateTaskInput { title?: string; type?: TaskType }
export interface AcceptSuggestionInput { title?: string; type?: TaskType }
