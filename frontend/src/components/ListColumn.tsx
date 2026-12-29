import { SortableContext, useSortable, verticalListSortingStrategy } from '@dnd-kit/sortable';
import { CSS } from '@dnd-kit/utilities';
import type { Card, List } from '../types';
import AddForm from './AddForm';
import CardItem from './CardItem';

type Props = { list: List; canEdit: boolean; saving: boolean;
  onAddCard: (title: string) => Promise<void>; onOpen: (card: Card) => void; onDelete: () => void };

export default function ListColumn({ list, canEdit, saving, onAddCard, onOpen, onDelete }: Props) {
  const { attributes, listeners, setNodeRef, setActivatorNodeRef, transform, transition } =
    useSortable({ id: `list-${list.id}`, data: { type: 'list', listId: list.id },
      disabled: { draggable: !canEdit || saving } });

  return (
    <section ref={setNodeRef} className="column"
      style={{ transform: CSS.Translate.toString(transform), transition }}>
      <h3>
        <span ref={setActivatorNodeRef} {...(canEdit ? { ...attributes, ...listeners } : {})}
          className={canEdit ? 'handle' : undefined}>{list.title}</span>
        {canEdit && <button className="x" aria-label="Delete list" onClick={onDelete}>✕</button>}
      </h3>
      <SortableContext items={list.cards.map(c => `card-${c.id}`)} strategy={verticalListSortingStrategy}>
        {list.cards.map(card =>
          <CardItem key={card.id} card={card} disabled={!canEdit || saving} onOpen={onOpen} />)}
      </SortableContext>
      {canEdit && <AddForm placeholder="New card" onAdd={onAddCard} />}
    </section>
  );
}