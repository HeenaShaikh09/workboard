import { useState } from 'react';
import { api } from '../api/client';

export default function AiSummary({ boardId }: { boardId: number }) {
  const [text, setText] = useState('');
  const [busy, setBusy] = useState(false);

  async function run() {
    setBusy(true);
    try {
      const data = await api<{ summary: string }>(`/api/boards/${boardId}/summary`, 'POST');
      setText(data.summary);
    } catch (e) {
      setText((e as Error).message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="summary">
      <button onClick={run} disabled={busy}>{busy ? 'Summarizing…' : '✨ Summarize board'}</button>
      {text && <p>{text}</p>}
    </div>
  );
}