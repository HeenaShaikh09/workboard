import { useEffect, useState } from 'react';
import { closestCenter, closestCorners, DndContext, KeyboardSensor, PointerSensor, useSensor, useSensors } from '@dnd-kit/core';
import type { CollisionDetection, DragEndEvent } from '@dnd-kit/core';
import { arrayMove, horizontalListSortingStrategy, SortableContext, sortableKeyboardCoordinates } from '@dnd-kit/sortable';
import { createCard, createList, deleteCard, deleteList, getLists, moveCard, moveList, updateCard } from '../api/cards';
import type { Board, Card, List } from '../types';
import AddForm from './AddForm';
import CardModal from './CardModal';
import ListColumn from './ListColumn';
import MembersPanel from './MembersPanel';
import AiSummary from  './AiSummary';

const collision: CollisionDetection = args =>
  args.active.data.current?.type === 'list'
    ? closestCenter({ ...args, droppableContainers: args.droppableContainers.filter(c => c.data.current?.type === 'list') })
    : closestCorners(args);

export default function BoardView({ board }: { board: Board }) {
  const [lists, setLists] = useState<List[]>([]);
  const [open, setOpen] = useState<Card | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const canEdit = board.role !== 'VIEWER';
  const sensors = useSensors(
    useSensor(PointerSensor, { activationConstraint: { distance: 5 } }),
    useSensor(KeyboardSensor, { coordinateGetter: sortableKeyboardCoordinates,
      keyboardCodes: { start: ['Space'], cancel: ['Escape'], end: ['Space', 'Enter'] } }),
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

  async function saveCard(card: Card) {
    const saved = await updateCard(card);
    setLists(old => old.map(l => ({ ...l, cards: l.cards.map(c => c.id === saved.id ? saved : c) })));
  }

  async function removeCard(card: Card) {
    await deleteCard(card.id);
    setLists(old => old.map(l => ({ ...l, cards: l.cards.filter(c => c.id !== card.id) })));
  }

  async function removeList(id: number) {
    if (!window.confirm('Delete this list and its cards?')) return;
    try {
      await deleteList(board.id, id);
      setLists(old => old.filter(l => l.id !== id));
    } catch (e) {
      setError((e as Error).message);
    }
  }

  async function dragEnd({ active, over }: DragEndEvent) {
    if (!over || active.id === over.id) return;

    if (active.data.current?.type === 'list') {
      const from = lists.findIndex(l => l.id === active.data.current?.listId);
      const to = lists.findIndex(l => l.id === over.data.current?.listId);
      if (from < 0 || to < 0 || from === to) return;
      const before = lists;
      setLists(arrayMove(lists, from, to));
      setSaving(true);
      setError('');
      try {
        await moveList(board.id, before[from].id, to);
      } catch (e) {
        setLists(before);
        setError((e as Error).message);
      } finally {
        setSaving(false);
      }
      return;
    }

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
      <p>{canEdit ? `Your role: ${board.role}` : 'View only'}</p>
      <MembersPanel boardId={board.id} isOwner={board.role === 'OWNER'} />
       <AiSummary boardId={board.id} />
      {error && <p className="error">{error}</p>}
      {loading ? <p>Loading lists…</p> : (
        <DndContext sensors={sensors} collisionDetection={collision} onDragEnd={dragEnd}>
          <div className="columns">
            <SortableContext items={lists.map(l => `list-${l.id}`)} strategy={horizontalListSortingStrategy}>
              {lists.map(list => (
                <ListColumn key={list.id} list={list} canEdit={canEdit} saving={saving}
                  onAddCard={title => addCard(list.id, title)} onOpen={setOpen}
                  onDelete={() => removeList(list.id)} />
              ))}
            </SortableContext>
            {canEdit && (
              <section className="column">
                <AddForm placeholder="New list" onAdd={addList} />
              </section>
            )}
          </div>
        </DndContext>
      )}
      {open && <CardModal card={open} canEdit={canEdit} onClose={() => setOpen(null)}
        onSave={saveCard} onDelete={removeCard} />}
    </>
  );
}