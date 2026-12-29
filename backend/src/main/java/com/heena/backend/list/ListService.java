package com.heena.backend.list;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.heena.backend.board.BoardAccess;
import com.heena.backend.board.BoardMember;

@Service
public class ListService {
    private final BoardListRepository lists;
    private final BoardAccess access;

    public ListService(BoardListRepository lists, BoardAccess access) {
        this.lists = lists;
        this.access = access;
    }

    @Transactional
    public ListDtos.ListResponse create(Long boardId, String email, String title) {
        BoardMember member = access.requireEditor(boardId, email);
        long position = lists.findTopByBoardIdOrderByPositionDesc(boardId)
                .map(l -> l.getPosition() + 1000)
                .orElse(1000L);
        return toResponse(lists.save(new BoardList(member.getBoard(), title, position)));
    }

    @Transactional(readOnly = true)
    public List<ListDtos.ListResponse> all(Long boardId, String email) {
        access.requireMember(boardId, email);
        return lists.findByBoardIdOrderByPositionAsc(boardId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void move(Long boardId, Long listId, String email, int index) {
        access.requireEditor(boardId, email);
        var all = new ArrayList<>(lists.findByBoardIdOrderByPositionAsc(boardId));
        BoardList moving = all.stream().filter(l -> l.getId().equals(listId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        all.remove(moving);
        all.add(Math.min(index, all.size()), moving);
        for (int i = 0; i < all.size(); i++) {
            all.get(i).setPosition((i + 1) * 1000L);
        }
    }

    @Transactional
    public void delete(Long boardId, Long listId, String email) {
        access.requireEditor(boardId, email);
        lists.findById(listId)
                .filter(l -> l.getBoard().getId().equals(boardId))
                .ifPresent(lists::delete);
    }

    private ListDtos.ListResponse toResponse(BoardList l) {
        return new ListDtos.ListResponse(l.getId(), l.getTitle(), l.getPosition());
    }
}