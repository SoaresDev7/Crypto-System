package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.core.domain.entities.User;
import com.projeto.crypto.core.exceptions.DomainException;
import com.projeto.crypto.infrastructure.db.repository.UserRepository;
import com.projeto.crypto.infrastructure.db.repository.WalletRepository;
import com.projeto.crypto.infrastructure.external.notifications.EmailService;
import com.projeto.crypto.infrastructure.security.PasswordHasher;
import com.projeto.crypto.infrastructure.security.ValidationUtils;

import java.util.List;
import java.util.Map;
import java.util.Random;

public class UserService {

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final WalletRepository walletRepository;

    public UserService(UserRepository userRepository, EmailService emailService, WalletRepository walletRepository) {
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.walletRepository = walletRepository;
    }

    public void execute(String username, String email, String password) {
        ValidationUtils.validateUserName(username);
        ValidationUtils.validateEmail(email);
        ValidationUtils.validatePassword(password);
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
        ValidationUtils.validateEmail(email);
        ValidationUtils.validateAuthCode(code);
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

    public List<User> findAll() {
        return userRepository.findAllUsers();
    }

    public void setUserStatus(Integer userId, Integer adminId, boolean active) {
        ValidationUtils.validateId(userId);
        ValidationUtils.validateId(adminId);
        if (userId.equals(adminId)) {
            throw new IllegalArgumentException("Um administrador não pode desativar a própria conta!");
        }

        userRepository.updateUserStatus(userId, active);
    }

    public Map<String, Object> getUserFullProfile(Integer id) {
        User user = userRepository.findById(id);
        if (user == null) {
            throw new RuntimeException("Usuário não encontrado");
        }
        var balances = walletRepository.findAllBalancesByUser(id);

        return Map.of("user", user, "wallets", balances);
    }

}