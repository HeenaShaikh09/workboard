package com.heena.backend.card;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.heena.backend.board.BoardAccess;
import com.heena.backend.list.BoardList;
import com.heena.backend.list.BoardListRepository;

@Service
@Transactional
public class CardService {
    private final CardRepository cards;
    private final BoardListRepository lists;
    private final BoardAccess access;

    public CardService(CardRepository cards, BoardListRepository lists, BoardAccess access) {
        this.cards = cards;
        this.lists = lists;
        this.access = access;
    }

    public List<CardDtos.CardResponse> all(Long listId, String email) {
        access.requireMember(findList(listId).getBoard().getId(), email);
        return cards.findByListIdOrderByPositionAsc(listId).stream().map(this::toResponse).toList();
    }

    public CardDtos.CardResponse create(Long listId, String email, String title) {
        BoardList list = findList(listId);
        access.requireEditor(list.getBoard().getId(), email);
        List<Card> existing = cards.findByListIdOrderByPositionAsc(listId);
        long position = existing.isEmpty() ? 1000 : existing.getLast().getPosition() + 1000;
        return toResponse(cards.saveAndFlush(new Card(list, title, position)));
    }

    public CardDtos.CardResponse update(Long cardId, String email, CardDtos.UpdateCardRequest r) {
        Card card = editableCard(cardId, email, r.version());
        card.edit(r.title(), r.description(), r.dueDate());
        cards.flush();
        return toResponse(card);
    }

    public CardDtos.CardResponse move(Long cardId, String email, CardDtos.MoveCardRequest r) {
        Card card = editableCard(cardId, email, r.version());
        BoardList target = findList(r.listId());
        if (!target.getBoard().getId().equals(card.getList().getBoard().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "List is on another board");
        }
        List<Card> others = cards.findByListIdOrderByPositionAsc(target.getId()).stream()
                .filter(c -> !c.getId().equals(cardId))
                .toList();
        int index = Math.min(r.index(), others.size());
        long before = index == 0 ? 0 : others.get(index - 1).getPosition();
        long after = index == others.size() ? before + 2000 : others.get(index).getPosition();

        if (after - before < 2) { // no gap left: renumber the list
            for (int i = 0; i < others.size(); i++) {
                others.get(i).setPosition((i + 1) * 1000L);
            }
            before = index * 1000L;
            after = before + 1000;
            if (index < others.size()) after = others.get(index).getPosition();
        }
        card.moveTo(target, (before + after) / 2);
        cards.flush();
        return toResponse(card);
    }

    public void delete(Long cardId, String email) {
        Card card = findCard(cardId);
        access.requireEditor(card.getList().getBoard().getId(), email);
        cards.delete(card);
    }

    private Card editableCard(Long cardId, String email, Long version) {
        Card card = findCard(cardId);
        access.requireEditor(card.getList().getBoard().getId(), email);
        if (!card.getVersion().equals(version)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Card changed, please refresh");
        }
        return card;
    }

    private Card findCard(Long id) {
        return cards.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private BoardList findList(Long id) {
        return lists.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private CardDtos.CardResponse toResponse(Card c) {
        return new CardDtos.CardResponse(c.getId(), c.getList().getId(), c.getTitle(),
                c.getDescription(), c.getDueDate(), c.getPosition(), c.getVersion());
    }
}
