import { useSortable } from '@dnd-kit/sortable';
import { CSS } from '@dnd-kit/utilities';
import type { Card } from '../types';

type Props = { card: Card; disabled: boolean; onOpen: (card: Card) => void };

export default function CardItem({ card, disabled, onOpen }: Props) {
  const { attributes, listeners, setNodeRef, transform, transition, isDragging } =
    useSortable({ id: `card-${card.id}`, data: { listId: card.listId }, disabled });

  return (
    <div ref={setNodeRef} {...attributes} {...listeners} role="button" tabIndex={0} aria-disabled={false}
      className={disabled ? 'card' : 'card draggable'}
      style={{ transform: CSS.Translate.toString(transform), transition, opacity: isDragging ? 0.5 : 1 }}
      onClick={() => onOpen(card)}
      onKeyDown={e => {
        if (e.key === 'Enter' && !isDragging) onOpen(card);
        else listeners?.onKeyDown?.(e);
      }}>
      {card.title}
      {card.dueDate && <small className="due">Due {card.dueDate}</small>}
    </div>
  );
}