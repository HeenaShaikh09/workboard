package com.heena.backend.list;

import com.heena.backend.board.BoardAccess;
import com.heena.backend.board.BoardMember;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    private ListDtos.ListResponse toResponse(BoardList l) {
        return new ListDtos.ListResponse(l.getId(), l.getTitle(), l.getPosition());
    }
}