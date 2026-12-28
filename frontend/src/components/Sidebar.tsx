import { useState } from 'react';
import type { SyntheticEvent } from 'react';
import type { Board } from '../types';

type Props = {
  boards: Board[];
  selectedId?: number;
  onSelect: (id: number) => void;
  onCreate: (name: string) => Promise<void>;
  onLogout: () => void;
};

export default function Sidebar({ boards, selectedId, onSelect, onCreate, onLogout }: Props) {
  const [name, setName] = useState('');

  async function submit(e: SyntheticEvent) {
    e.preventDefault();
    if (!name.trim()) return;
    await onCreate(name.trim());
    setName('');
  }

  return (
    <aside className="sidebar">
      <h2>WorkBoard</h2>
      {boards.map(b => (
        <button key={b.id} className={b.id === selectedId ? 'item active' : 'item'}
          onClick={() => onSelect(b.id)}>
          {b.name}
        </button>
      ))}
      <form onSubmit={submit}>
        <input placeholder="New board name" value={name} onChange={e => setName(e.target.value)} />
        <button>Create board</button>
      </form>
      <button className="item" onClick={onLogout}>Log out</button>
    </aside>
  );
}