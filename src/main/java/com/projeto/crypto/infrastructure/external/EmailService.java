package com.projeto.crypto.infrastructure.external;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EmailService {
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    public void sendVerificationCode(String email, String code) {
        logger.info("==========================================");
        logger.info("E-MAIL SIMULADO PARA: {}", email);
        logger.info("SEU CÓDIGO DE ATIVAÇÃO: {}", code);
        logger.info("==========================================");
    }
}