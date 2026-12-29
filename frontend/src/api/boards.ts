import { api } from './client';
import type { Board, Member, Role } from '../types';

export const getBoards = () => api<Board[]>('/api/boards');
export const createBoard = (name: string) => api<Board>('/api/boards', 'POST', { name });
export const deleteBoard = (id: number) => api<null>(`/api/boards/${id}`, 'DELETE');

export const getMembers = (boardId: number) =>
  api<Member[]>(`/api/boards/${boardId}/members`);
export const inviteMember = (boardId: number, email: string, role: Role) =>
  api<Member>(`/api/boards/${boardId}/members`, 'POST', { email, role });
export const removeMember = (boardId: number, userId: number) =>
  api<null>(`/api/boards/${boardId}/members/${userId}`, 'DELETE');