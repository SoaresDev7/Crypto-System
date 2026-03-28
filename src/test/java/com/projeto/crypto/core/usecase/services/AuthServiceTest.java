package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.core.domain.Role;
import com.projeto.crypto.core.domain.User;
import com.projeto.crypto.infrastructure.db.repository.UserRepository;
import com.projeto.crypto.infrastructure.security.JwtProvider;
import com.projeto.crypto.infrastructure.security.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private AuthService authService;
    private UserRepository userRepositoryMock;
    private JwtProvider jwtProviderMock;

    @BeforeEach
    void setup() {
        userRepositoryMock = mock(UserRepository.class);
        jwtProviderMock = mock(JwtProvider.class);
        authService = new AuthService(userRepositoryMock, jwtProviderMock);
    }

    @Test
    @DisplayName("Deve autenticar com sucesso e retornar token e username")
    void deveAutenticarComSucesso() {
        // GIVEN
        String email = "user@teste.com";
        String senhaPura = "123456";
        // Criamos o hash real para que o PasswordHasher.checkPassword funcione no teste
        String senhaHash = PasswordHasher.hashPassword(senhaPura);

        // Usuário ativo
        User userAtivo = new User(1L, "gabriel", email, senhaHash, Role.USER, true, null);

        when(userRepositoryMock.findByEmail(email)).thenReturn(Optional.of(userAtivo));
        when(jwtProviderMock.generateToken(userAtivo)).thenReturn("token-fake-123");

        // WHEN
        Map<String, String> resultado = authService.authenticate(email, senhaPura);

        // THEN
        assertNotNull(resultado);
        assertEquals("token-fake-123", resultado.get("token"));
        assertEquals("gabriel", resultado.get("username"));
        verify(jwtProviderMock).generateToken(userAtivo);
    }

    @Test
    @DisplayName("Deve falhar se a conta não estiver ativa")
    void deveFalharSeContaInativa() {
        // GIVEN
        String email = "inativo@teste.com";
        String senhaPura = "123456";
        String senhaHash = PasswordHasher.hashPassword(senhaPura);

        // isActive = false
        User userInativo = new User(1L, "inativo", email, senhaHash, Role.USER, false, "CODE123");

        when(userRepositoryMock.findByEmail(email)).thenReturn(Optional.of(userInativo));

        // WHEN & THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                authService.authenticate(email, senhaPura)
        );

        assertEquals("Esta conta ainda não foi ativada.", exception.getMessage());
    }

    @Test
    @DisplayName("Deve falhar se a senha estiver incorreta")
    void deveFalharSenhaIncorreta() {
        // GIVEN
        String email = "user@teste.com";
        String senhaCerta = "123456";
        String senhaErrada = "654321";
        String senhaHash = PasswordHasher.hashPassword(senhaCerta);

        User user = new User(1L, "gabriel", email, senhaHash, Role.USER, true, null);
        when(userRepositoryMock.findByEmail(email)).thenReturn(Optional.of(user));

        // WHEN & THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                authService.authenticate(email, senhaErrada)
        );

        assertEquals("Senha incorreta!", exception.getMessage());
    }

    @Test
    @DisplayName("Deve falhar se o usuário não existir")
    void deveFalharUsuarioNaoExistente() {
        // GIVEN
        when(userRepositoryMock.findByEmail(anyString())).thenReturn(Optional.empty());

        // WHEN & THEN
        assertThrows(RuntimeException.class, () ->
                authService.authenticate("naoexiste@email.com", "senha")
        );
    }
}