package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.core.domain.User;
import com.projeto.crypto.core.exceptions.DomainException;
import com.projeto.crypto.infrastructure.db.repository.UserRepository;
import com.projeto.crypto.infrastructure.external.EmailService;
import com.projeto.crypto.infrastructure.security.PasswordHasher;

import java.util.Random;

public class UserService {

    private final UserRepository userRepository;
    private final EmailService emailService;

    public UserService(UserRepository userRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    public void execute(String username, String email, String password) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new DomainException("Este e-mail já está cadastrado no sistema.");
        }

        String verificationCode = String.format("%06d", new Random().nextInt(1000000));

        String hash = PasswordHasher.hashPassword(password);

        User newUser = new User(username, email, hash, verificationCode);

        userRepository.save(newUser);

        emailService.sendVerificationCode(email, verificationCode);
    }

    public void activateUser(String email, String code) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new DomainException("Usuário não encontrado."));

        if (user.isActive()) {
            throw new DomainException("Esta conta já está ativa.");
        }

        user.activate(code);

        if (!user.isActive()) {
            throw new DomainException("Código de verificação incorreto.");
        }

        userRepository.update(user);
    }

    public User findById(Integer id) {
        User user = userRepository.findById(id);
        if (user == null) {
            throw new RuntimeException("Usuário não encontrado!");
        }
        return user;
    }
}