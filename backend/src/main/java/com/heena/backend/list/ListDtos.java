package com.heena.backend.list;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ListDtos {
    public record CreateListRequest(@NotBlank @Size(max = 255) String title) {}
    public record MoveListRequest(@Min(0) int index) {}
    public record ListResponse(Long id, String title, Long position) {}
}