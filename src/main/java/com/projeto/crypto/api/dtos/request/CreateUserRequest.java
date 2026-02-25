package com.projeto.crypto.api.dtos.request;

public record CreateUserRequest(
        String username,
        String email,
        String password
) {
}
