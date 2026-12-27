package com.heena.backend.board;

import com.heena.backend.user.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BoardService {
    private final BoardRepository boards;
    private final BoardMemberRepository members;
    private final UserRepository users;

    public BoardService(BoardRepository boards, BoardMemberRepository members, UserRepository users) {
        this.boards = boards;
        this.members = members;
        this.users = users;
    }

    @Transactional
    public BoardDtos.BoardResponse create(String email, String name) {
        Long userId = userId(email);
        Board board = boards.save(new Board(name));
        members.save(new BoardMember(board, userId, Role.OWNER));
        return new BoardDtos.BoardResponse(board.getId(), board.getName(), Role.OWNER);
    }

    @Transactional(readOnly = true)
    public List<BoardDtos.BoardResponse> list(String email) {
        return members.findByUserIdOrderByIdAsc(userId(email)).stream()
                .map(m -> new BoardDtos.BoardResponse(
                        m.getBoard().getId(), m.getBoard().getName(), m.getRole()))
                .toList();
    }

    private Long userId(String email) {
        return users.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED))
                .getId();
    }
}