package com.projeto.crypto.infrastructure.external;

import com.projeto.crypto.core.usecase.services.NotificationProvider;
import com.projeto.crypto.core.usecase.services.UserService;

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
