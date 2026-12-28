export type Role = 'OWNER' | 'MEMBER' | 'VIEWER';
export type Board = { id: number; name: string; role: Role };
export type Card = { id: number; listId: number; title: string; position: number; version: number };
export type List = { id: number; title: string; position: number; cards: Card[] };
export type Member = { userId: number; name: string; email: string; role: Role };