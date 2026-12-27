package com.heena.backend.board;

import jakarta.validation.constraints.*;

public class BoardDtos {
    public record CreateBoardRequest(@NotBlank @Size(max = 255) String name) {}
    public record BoardResponse(Long id, String name, Role role) {}
}