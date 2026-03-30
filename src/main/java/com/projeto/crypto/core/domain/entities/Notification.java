package com.projeto.crypto.core.domain.entities;

import java.time.LocalDateTime;

public record Notification(
        Integer id,
        Integer userId,
        String message,
        boolean isRead,
        LocalDateTime createdAt
) {
}
