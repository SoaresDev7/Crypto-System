package com.projeto.crypto.infrastructure.external.notifications;

import io.github.cdimascio.dotenv.Dotenv;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.UnsupportedEncodingException;
import java.util.Properties;

public class EmailService {
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private static final Dotenv dotenv = Dotenv.load();
    private final String username = dotenv.get("EMAIL_USERNAME");
    private final String password = dotenv.get("EMAIL_PASSWORD");

    public void sendEmail(String to, String subject, String body) {
        if (username == null || password == null) {
            logger.error("Credenciais de email não encontradas no arquivo .env");
            return;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
        new Thread(() -> {
            try {
                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress("onboarding@resend.dev", "Crypto System"));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
                message.setSubject(subject);
                message.setContent(body, "text/html; charset=utf-8");

                Transport.send(message);
                logger.info("Email enviado com sucesso para: {}", to);
            } catch (MessagingException e) {
                logger.error("Falha ao enviar e-mail para {}: {}", to, e.getMessage());
            } catch (UnsupportedEncodingException e) {
                throw new RuntimeException(e);
            }
        }).start();
    }

    public void sendVerificationCode(String email, String code) {
        sendEmail(email, "Código de Verificação", "Seu código é: " + code);
    }
}