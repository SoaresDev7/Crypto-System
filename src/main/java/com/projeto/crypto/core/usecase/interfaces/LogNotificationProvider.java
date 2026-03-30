package com.projeto.crypto.core.usecase.interfaces;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogNotificationProvider implements NotificationProvider {

    private static final Logger logger = LoggerFactory.getLogger(LogNotificationProvider.class);


    @Override
    public void send(Integer userId, String message) {
        logger.info("[NOTIFICAÇÃO USUÁRIO {}: {}", userId, message);
    }
}
