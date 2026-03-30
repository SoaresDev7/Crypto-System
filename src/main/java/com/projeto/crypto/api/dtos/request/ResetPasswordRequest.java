package com.projeto.crypto.api.dtos.request;

public record ResetPasswordRequest(String email, String code, String newPassword) {
}
