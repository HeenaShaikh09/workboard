package com.heena.backend.board;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class MemberDtos {
    public record InviteRequest(@NotBlank @Email String email, @NotNull Role role) {}
    public record MemberResponse(Long userId, String name, String email, Role role) {}
}
