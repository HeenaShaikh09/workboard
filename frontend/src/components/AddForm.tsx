import { useState } from 'react';
import type { SyntheticEvent } from 'react';

type Props = { placeholder: string; onAdd: (text: string) => Promise<void> };

export default function AddForm({ placeholder, onAdd }: Props) {
  const [text, setText] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(e: SyntheticEvent) {
    e.preventDefault();
    if (!text.trim()) return;
    setBusy(true);
    try {
      await onAdd(text.trim());
      setText('');
    } catch (err) {
      alert((err as Error).message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <form className="add" onSubmit={submit}>
      <input placeholder={placeholder} value={text} maxLength={255}
        onChange={e => setText(e.target.value)} />
      <button disabled={busy}>Add</button>
    </form>
  );
}