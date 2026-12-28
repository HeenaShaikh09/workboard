package com.heena.backend.board;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.heena.backend.user.UserRepository;

@Component
public class BoardAccess {
    private final BoardMemberRepository members;
    private final UserRepository users;

    public BoardAccess(BoardMemberRepository members, UserRepository users) {
        this.members = members;
        this.users = users;
    }

    public BoardMember requireMember(Long boardId, String email) {
        Long userId = users.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED))
                .getId();
        return members.findByBoardIdAndUserId(boardId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public BoardMember requireEditor(Long boardId, String email) {
        BoardMember member = requireMember(boardId, email);
        if (member.getRole() == Role.VIEWER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You can view this board, but only owners and members can make changes.");
        }
        return member;
    }

        public BoardMember requireOwner(Long boardId, String email) {
        BoardMember member = requireMember(boardId, email);
        if (member.getRole() != Role.OWNER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the board owner can manage members.");

        }
        return member;
    }
}