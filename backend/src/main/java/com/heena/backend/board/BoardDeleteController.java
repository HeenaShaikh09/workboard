package com.heena.backend.board;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BoardDeleteController {
    private final BoardAccess access;
    private final BoardRepository boards;

    public BoardDeleteController(BoardAccess access, BoardRepository boards) {
        this.access = access;
        this.boards = boards;
    }

    @DeleteMapping("/api/boards/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        access.requireOwner(id, jwt.getSubject());
        boards.deleteById(id);
    }
}
