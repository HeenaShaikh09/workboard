package com.heena.backend.board;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/boards")
public class BoardController {
    private final BoardService service;

    public BoardController(BoardService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BoardDtos.BoardResponse create(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody BoardDtos.CreateBoardRequest request) {
        return service.create(jwt.getSubject(), request.name());
    }

    @GetMapping
    public List<BoardDtos.BoardResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return service.list(jwt.getSubject());
    }
}