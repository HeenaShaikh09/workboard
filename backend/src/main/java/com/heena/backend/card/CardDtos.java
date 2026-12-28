package com.heena.backend.card;

import java.time.LocalDate;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CardDtos {
    public record CreateCardRequest(@NotBlank @Size(max = 255) String title) {}

    public record UpdateCardRequest(@NotBlank @Size(max = 255) String title,
            @Size(max = 2000) String description, LocalDate dueDate,
            @NotNull Long version) {}

    public record MoveCardRequest(@NotNull Long listId, @Min(0) int index,
            @NotNull Long version) {}

    public record CardResponse(Long id, Long listId, String title, String description,
            LocalDate dueDate, Long position, Long version) {}
}
