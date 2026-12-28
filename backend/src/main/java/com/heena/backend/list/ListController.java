package com.heena.backend.list;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/boards/{boardId}/lists")
public class ListController {
    private final ListService service;

    public ListController(ListService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ListDtos.ListResponse create(@PathVariable("boardId") Long boardId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ListDtos.CreateListRequest request) {
        return service.create(boardId, jwt.getSubject(), request.title());
    }

    @GetMapping
    public List<ListDtos.ListResponse> all(@PathVariable("boardId") Long boardId,
            @AuthenticationPrincipal Jwt jwt) {
        return service.all(boardId, jwt.getSubject());
    }
}
