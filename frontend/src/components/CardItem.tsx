import { useSortable } from '@dnd-kit/sortable';
import { CSS } from '@dnd-kit/utilities';
import type { Card } from '../types';

export default function CardItem({ card, disabled }: { card: Card; disabled: boolean }) {
  const { attributes, listeners, setNodeRef, transform, transition, isDragging } =
    useSortable({ id: `card-${card.id}`, data: { listId: card.listId }, disabled });

  return (
    <div ref={setNodeRef} {...attributes} {...listeners}
      className={disabled ? 'card' : 'card draggable'}
      style={{ transform: CSS.Translate.toString(transform), transition, opacity: isDragging ? 0.5 : 1 }}>
      {card.title}
    </div>
  );
}