package com.heena.backend.board;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/boards/{boardId}/members")
public class MemberController {
    private final MemberService service;

    public MemberController(MemberService service) { this.service = service; }

    @GetMapping
    public List<MemberDtos.MemberResponse> all(@PathVariable("boardId") Long boardId,
            @AuthenticationPrincipal Jwt jwt) {
        return service.all(boardId, jwt.getSubject());
    }

    @PostMapping
    public MemberDtos.MemberResponse invite(@PathVariable("boardId") Long boardId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody MemberDtos.InviteRequest request) {
        return service.invite(boardId, jwt.getSubject(), request);
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable("boardId") Long boardId,
            @PathVariable("userId") Long userId, @AuthenticationPrincipal Jwt jwt) {
        service.remove(boardId, jwt.getSubject(), userId);
    }
}