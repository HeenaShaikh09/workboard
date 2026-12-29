import { useState } from 'react';
import type { SyntheticEvent } from 'react';
import type { Card } from '../types';

type Props = { card: Card; canEdit: boolean; onClose: () => void;
  onSave: (card: Card) => Promise<void>; onDelete: (card: Card) => Promise<void> };

export default function CardModal({ card, canEdit, onClose, onSave, onDelete }: Props) {
  const [title, setTitle] = useState(card.title);
  const [description, setDescription] = useState(card.description ?? '');
  const [dueDate, setDueDate] = useState(card.dueDate ?? '');

  async function run(action: () => Promise<void>) {
    try { await action(); onClose(); } catch (e) { alert((e as Error).message); }
  }

  function save(e: SyntheticEvent) {
    e.preventDefault();
    run(() => onSave({ ...card, title, description, dueDate: dueDate || null }));
  }

  return (
    <div className="overlay">
      <form className="panel" onSubmit={save}>
        <input aria-label="Title" value={title} maxLength={255} required disabled={!canEdit}
          onChange={e => setTitle(e.target.value)} />
        <textarea aria-label="Description" placeholder="Description" rows={5} maxLength={2000}
          value={description} disabled={!canEdit} onChange={e => setDescription(e.target.value)} />
        <input type="date" aria-label="Due date" value={dueDate} disabled={!canEdit}
          onChange={e => setDueDate(e.target.value)} />
        {canEdit && <button>Save</button>}
        {canEdit && <button type="button"
          onClick={() => window.confirm('Delete this card?') && run(() => onDelete(card))}>Delete card</button>}
        <button type="button" onClick={onClose}>Close</button>
      </form>
    </div>
  );
}