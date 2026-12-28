import { useEffect, useState } from 'react';
import { closestCorners, DndContext, KeyboardSensor, PointerSensor, useSensor, useSensors } from '@dnd-kit/core';
import type { DragEndEvent } from '@dnd-kit/core';
import { sortableKeyboardCoordinates } from '@dnd-kit/sortable';
import { createCard, createList, getLists, moveCard } from '../api/cards';
import type { Board, List } from '../types';
import AddForm from './AddForm';
import ListColumn from './ListColumn';
import MembersPanel from './MembersPanel';

export default function BoardView({ board }: { board: Board }) {
  const [lists, setLists] = useState<List[]>([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const canEdit = board.role !== 'VIEWER';
  const sensors = useSensors(
    useSensor(PointerSensor, { activationConstraint: { distance: 5 } }),
    useSensor(KeyboardSensor, { coordinateGetter: sortableKeyboardCoordinates }),
  );

  useEffect(() => {
    getLists(board.id)
      .then(setLists)
      .catch((e: Error) => setError(e.message))
      .finally(() => setLoading(false));
  }, [board.id]);

  async function addList(title: string) {
    const list = await createList(board.id, title);
    setLists(old => [...old, { ...list, cards: [] }]);
  }

  async function addCard(listId: number, title: string) {
    const card = await createCard(listId, title);
    setLists(old => old.map(l => l.id === listId ? { ...l, cards: [...l.cards, card] } : l));
  }

  async function dragEnd({ active, over }: DragEndEvent) {
    if (!over || active.id === over.id) return;
    const card = lists.flatMap(l => l.cards).find(c => `card-${c.id}` === active.id);
    const target = lists.find(l => l.id === over.data.current?.listId);
    if (!card || !target) return;

    const others = target.cards.filter(c => c.id !== card.id);
    const overIndex = target.cards.findIndex(c => `card-${c.id}` === over.id);
    const index = overIndex === -1 ? others.length : overIndex;
    const moved = [...others.slice(0, index), { ...card, listId: target.id }, ...others.slice(index)];

    const previous = lists;
    setLists(lists.map(l => l.id === target.id ? { ...l, cards: moved }
      : { ...l, cards: l.cards.filter(c => c.id !== card.id) }));
    setSaving(true);
    setError('');
    try {
      const saved = await moveCard(card.id, target.id, index, card.version);
      setLists(old => old.map(l => ({ ...l, cards: l.cards.map(c => c.id === saved.id ? saved : c) })));
    } catch (e) {
      setLists(previous);
      setError((e as Error).message);
      getLists(board.id).then(setLists).catch(() => {});
    } finally {
      setSaving(false);
    }
  }

  return (
    <>
      <h1>{board.name}</h1>
        <MembersPanel boardId={board.id} isOwner={board.role === 'OWNER'} />
      <p>{canEdit ? `Your role: ${board.role}` : 'View only'}</p>
      {error && <p className="error">{error}</p>}
      {loading ? <p>Loading lists…</p> : (
        <DndContext sensors={sensors} collisionDetection={closestCorners} onDragEnd={dragEnd}>
          <div className="columns">
            {lists.map(list => (
              <ListColumn key={list.id} list={list} canEdit={canEdit} saving={saving}
                onAddCard={title => addCard(list.id, title)} />
            ))}
            {canEdit && (
              <section className="column">
                <AddForm placeholder="New list" onAdd={addList} />
              </section>
            )}
          </div>
        </DndContext>
      )}
    </>
  );
}