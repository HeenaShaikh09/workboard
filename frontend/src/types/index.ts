export type Role = 'OWNER' | 'MEMBER' | 'VIEWER';
export type Board = { id: number; name: string; role: Role };