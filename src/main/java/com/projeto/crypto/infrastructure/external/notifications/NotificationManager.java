package com.projeto.crypto.infrastructure.external.notifications;

import com.projeto.crypto.core.usecase.interfaces.NotificationProvider;

import java.util.List;

public class NotificationManager implements NotificationProvider {

    private final List<NotificationProvider> providers;

    public NotificationManager(List<NotificationProvider> providers) {
        this.providers = providers;
    }

    @Override
    public void send(Integer userId, String message) {
        providers.forEach(provider -> provider.send(userId, message));
    }
}
