package com.projeto.crypto.core.usecase.services;

public interface NotificationProvider {
    void send(Integer userId, String message);
}
