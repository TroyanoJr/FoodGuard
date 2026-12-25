package com.troyadev.foodguard.dto;
import jakarta.validation.constraints.*;
public final class AuthDtos {
    private AuthDtos() {}
    public record Credentials(@NotBlank @Pattern(regexp="[\\p{L}\\p{N}_]{3,32}") String username,
                              @NotBlank @Size(min=8,max=72) String password) {}
    public record AuthResponse(String token, String tokenType, long expiresIn, Long userId, String username) {}
}
