package com.heena.backend.board;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.heena.backend.user.User;
import com.heena.backend.user.UserRepository;

@Service
@Transactional
public class MemberService {
    private final BoardMemberRepository members;
    private final UserRepository users;
    private final BoardAccess access;

    public MemberService(BoardMemberRepository members, UserRepository users, BoardAccess access) {
        this.members = members;
        this.users = users;
        this.access = access;
    }

    public List<MemberDtos.MemberResponse> all(Long boardId, String email) {
        access.requireMember(boardId, email);
        return members.findByBoardIdOrderByIdAsc(boardId).stream()
                .map(m -> toResponse(m, users.findById(m.getUserId()).orElseThrow()))
                .toList();
    }

    // invites a new person, or changes the role of an existing one
    public MemberDtos.MemberResponse invite(Long boardId, String ownerEmail,
            MemberDtos.InviteRequest request) {
        BoardMember owner = access.requireOwner(boardId, ownerEmail);
        if (request.role() == Role.OWNER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose MEMBER or VIEWER");
        }
        User user = users.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No user with that email"));
        BoardMember member = members.findByBoardIdAndUserId(boardId, user.getId())
                .orElseGet(() -> new BoardMember(owner.getBoard(), user.getId(), request.role()));
        if (member.getRole() == Role.OWNER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Can't change the owner");
        }
        member.changeRole(request.role());
        return toResponse(members.save(member), user);
    }

    public void remove(Long boardId, String ownerEmail, Long userId) {
        access.requireOwner(boardId, ownerEmail);
        BoardMember member = members.findByBoardIdAndUserId(boardId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (member.getRole() == Role.OWNER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Can't remove the owner");
        }
        members.delete(member);
    }

    private MemberDtos.MemberResponse toResponse(BoardMember m, User u) {
        return new MemberDtos.MemberResponse(u.getId(), u.getName(), u.getEmail(), m.getRole());
    }
}