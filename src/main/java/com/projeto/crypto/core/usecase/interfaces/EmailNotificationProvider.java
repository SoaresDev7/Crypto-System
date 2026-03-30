package com.projeto.crypto.core.usecase.interfaces;

import com.projeto.crypto.core.usecase.services.UserService;
import com.projeto.crypto.infrastructure.external.notifications.EmailService;

public class EmailNotificationProvider implements NotificationProvider {

    private final EmailService emailService;
    private final UserService userService;

    public EmailNotificationProvider(EmailService emailService, final UserService userService) {
        this.emailService = emailService;
        this.userService = userService;
    }

    @Override
    public void send(Integer userId, String message) {
        String userEmail = userService.findById(userId).getEmail();
        emailService.sendEmail(userEmail, "Atualização de Conta - CryptoSystem", message);
    }
}
