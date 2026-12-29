import { api } from './client';
import type { Card, List } from '../types';

export async function getLists(boardId: number): Promise<List[]> {
  const lists = await api<Omit<List, 'cards'>[]>(`/api/boards/${boardId}/lists`);
  return Promise.all(lists.map(async l => ({
    ...l, cards: await api<Card[]>(`/api/lists/${l.id}/cards`),
  })));
}
export const createList = (boardId: number, title: string) =>
  api<Omit<List, 'cards'>>(`/api/boards/${boardId}/lists`, 'POST', { title });
export const moveList = (boardId: number, listId: number, index: number) =>
  api<null>(`/api/boards/${boardId}/lists/${listId}/move`, 'PATCH', { index });
export const deleteList = (boardId: number, listId: number) =>
  api<null>(`/api/boards/${boardId}/lists/${listId}`, 'DELETE');

export const createCard = (listId: number, title: string) =>
  api<Card>(`/api/lists/${listId}/cards`, 'POST', { title });
export const moveCard = (id: number, listId: number, index: number, version: number) =>
  api<Card>(`/api/cards/${id}/move`, 'PATCH', { listId, index, version });
export const updateCard = (c: Card) => api<Card>(`/api/cards/${c.id}`, 'PUT', {
  title: c.title, description: c.description, dueDate: c.dueDate, version: c.version });
export const deleteCard = (id: number) => api<null>(`/api/cards/${id}`, 'DELETE');