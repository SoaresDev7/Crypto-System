package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.core.domain.entities.User;
import com.projeto.crypto.infrastructure.db.repository.UserRepository;
import com.projeto.crypto.infrastructure.external.notifications.EmailService;
import com.projeto.crypto.infrastructure.security.JwtProvider;
import com.projeto.crypto.infrastructure.security.PasswordHasher;
import io.javalin.http.BadRequestResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private AuthService authService;
    private UserRepository userRepositoryMock;
    private JwtProvider jwtProviderMock;
    private EmailService emailServiceMock;

    @BeforeEach
    void setup() {
        userRepositoryMock = mock(UserRepository.class);
        jwtProviderMock = mock(JwtProvider.class);
        emailServiceMock = mock(EmailService.class);
        authService = new AuthService(userRepositoryMock, jwtProviderMock, emailServiceMock);
    }

    @Test
    @DisplayName("Deve falhar ao redefinir senha com código que não possui 6 dígitos")
    void deveFalharResetComCodigoInvalido() {
        assertThrows(BadRequestResponse.class, () ->
                authService.resetPassword("teste@email.com", "123", "SenhaForte123!")
        );
    }

    @Test
    @DisplayName("Deve falhar ao redefinir senha se a nova senha for fraca")
    void deveFalharResetComSenhaFraca() {
        when(userRepositoryMock.validateCode(anyString(), anyString())).thenReturn(Optional.of(1));

        assertThrows(BadRequestResponse.class, () ->
                authService.resetPassword("teste@email.com", "123456", "123")
        );
    }

    @Test
    @DisplayName("Deve autenticar com sucesso quando dados são válidos")
    void deveAutenticarComSucesso() {
        String email = "gabriel@teste.com";
        String senhaPura = "SenhaForte123!";
        String hash = PasswordHasher.hashPassword(senhaPura);
        User user = new User("gabriel", email, hash, "123456");
        user.activate("123456");

        when(userRepositoryMock.findByEmail(email)).thenReturn(Optional.of(user));
        when(jwtProviderMock.generateToken(any())).thenReturn("token-valido");

        var result = authService.authenticate(email, senhaPura);
        assertEquals("token-valido", result.get("token"));
    }
}