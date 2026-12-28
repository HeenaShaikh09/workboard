package com.heena.backend.card;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class CardController {
    private final CardService service;

    public CardController(CardService service) { this.service = service; }

    @GetMapping("/lists/{listId}/cards")
    public List<CardDtos.CardResponse> all(@PathVariable("listId") Long listId,
            @AuthenticationPrincipal Jwt jwt) {
        return service.all(listId, jwt.getSubject());
    }

    @PostMapping("/lists/{listId}/cards")
    @ResponseStatus(HttpStatus.CREATED)
    public CardDtos.CardResponse create(@PathVariable("listId") Long listId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CardDtos.CreateCardRequest r) {
        return service.create(listId, jwt.getSubject(), r.title());
    }

    @PutMapping("/cards/{id}")
    public CardDtos.CardResponse update(@PathVariable("id") Long id,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CardDtos.UpdateCardRequest r) {
        return service.update(id, jwt.getSubject(), r);
    }

    @PatchMapping("/cards/{id}/move")
    public CardDtos.CardResponse move(@PathVariable("id") Long id,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CardDtos.MoveCardRequest r) {
        return service.move(id, jwt.getSubject(), r);
    }

    @DeleteMapping("/cards/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        service.delete(id, jwt.getSubject());
    }
}