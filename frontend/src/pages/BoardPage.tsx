import { useEffect, useState } from 'react';
import { createBoard, deleteBoard, getBoards } from '../api/boards';
import BoardView from '../components/BoardView';
import Sidebar from '../components/Sidebar';
import { useAuth } from '../context/AuthContext';
import type { Board } from '../types';

export default function BoardPage() {
  const { logout } = useAuth();
  const [boards, setBoards] = useState<Board[]>([]);
  const [selectedId, setSelectedId] = useState<number>();
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getBoards()
      .then(list => { setBoards(list); setSelectedId(list[0]?.id); })
      .catch((e: Error) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  async function add(name: string) {
    try {
      const board = await createBoard(name);
      setBoards(old => [...old, board]);
      setSelectedId(board.id);
      setError('');
    } catch (e) {
      setError((e as Error).message);
    }
  }

  async function removeBoard(id: number) {
    if (!window.confirm('Delete this board and everything in it?')) return;
    try {
      await deleteBoard(id);
      const rest = boards.filter(b => b.id !== id);
      setBoards(rest);
      setSelectedId(rest[0]?.id);
    } catch (e) {
      setError((e as Error).message);
    }
  }

  const board = boards.find(b => b.id === selectedId);

  return (
    <div className="layout">
      <Sidebar boards={boards} selectedId={selectedId} onSelect={setSelectedId}
        onCreate={add} onLogout={logout} />
      <main className="content">
        {board?.role === 'OWNER' && <button onClick={() => removeBoard(board.id)}>Delete board</button>}
        {error && <p className="error">{error}</p>}
        {loading ? <p>Loading your boards…</p>
          : board ? <BoardView key={board.id} board={board} />
          : <p>Create your first board to get started.</p>}
      </main>
    </div>
  );
}