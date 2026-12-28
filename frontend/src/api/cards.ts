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
export const createCard = (listId: number, title: string) =>
  api<Card>(`/api/lists/${listId}/cards`, 'POST', { title });
export const moveCard = (id: number, listId: number, index: number, version: number) =>
  api<Card>(`/api/cards/${id}/move`, 'PATCH', { listId, index, version });