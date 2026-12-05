import type { SubtaskStatus, TaskCard, TaskDetail, TaskTimeline, UpdateTaskInput } from '../types';
import { api } from './api';

export const taskService = {
  // GET /tasks (tarefas dos repositórios conectados)
  list: async (): Promise<TaskCard[]> => (await api.get<TaskCard[]>('/tasks')).data,
  // GET /tasks/{id}
  detail: async (id: string): Promise<TaskDetail> => (await api.get<TaskDetail>(`/tasks/${id}`)).data,
  // GET /tasks/{id}/timeline — eventos do GitHub e commits da branch
  timeline: async (id: string): Promise<TaskTimeline> => (await api.get<TaskTimeline>(`/tasks/${id}/timeline`)).data,
  // PATCH /tasks/{id} — título e/ou tipo. O status é automático e não pode ser alterado.
  update: async (id: string, input: UpdateTaskInput): Promise<TaskDetail> =>
    (await api.patch<TaskDetail>(`/tasks/${id}`, input)).data,
  // POST /tasks/{id}/subtasks
  addSubtask: async (taskId: string, title: string): Promise<void> => {
    await api.post(`/tasks/${taskId}/subtasks`, { title });
  },
  // PATCH /subtasks/{id}/status
  setSubtaskStatus: async (subtaskId: string, status: SubtaskStatus): Promise<void> => {
    await api.patch(`/subtasks/${subtaskId}/status`, { status });
  },
};
