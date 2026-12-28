import { useDroppable } from '@dnd-kit/core';
import { SortableContext, verticalListSortingStrategy } from '@dnd-kit/sortable';
import type { List } from '../types';
import AddForm from './AddForm';
import CardItem from './CardItem';

type Props = {
  list: List;
  canEdit: boolean;
  saving: boolean;
  onAddCard: (title: string) => Promise<void>;
};

export default function ListColumn({ list, canEdit, saving, onAddCard }: Props) {
  const { setNodeRef } = useDroppable({ id: `list-${list.id}`, data: { listId: list.id } });

  return (
    <section ref={setNodeRef} className="column">
      <h3>{list.title}</h3>
      <SortableContext items={list.cards.map(c => `card-${c.id}`)} strategy={verticalListSortingStrategy}>
        {list.cards.map(card => <CardItem key={card.id} card={card} disabled={!canEdit || saving} />)}
      </SortableContext>
      {canEdit && <AddForm placeholder="New card" onAdd={onAddCard} />}
    </section>
  );
}