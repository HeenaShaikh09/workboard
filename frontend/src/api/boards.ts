import { api } from './client';
import type { Board } from '../types';

export const getBoards = () => api<Board[]>('/api/boards');
export const createBoard = (name: string) => api<Board>('/api/boards', 'POST', { name });