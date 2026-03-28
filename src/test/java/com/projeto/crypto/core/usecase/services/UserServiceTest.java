package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.core.domain.User;
import com.projeto.crypto.core.domain.Role;
import com.projeto.crypto.infrastructure.db.repository.UserRepository;
import com.projeto.crypto.infrastructure.db.repository.WalletRepository;
import com.projeto.crypto.infrastructure.external.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class UserServiceTest {

    private UserService userService;
    private UserRepository userRepositoryMock;
    private EmailService emailServiceMock;
    private WalletRepository walletRepositoryMock;

    @BeforeEach
    void setup() {
        userRepositoryMock = mock(UserRepository.class);
        emailServiceMock = mock(EmailService.class);
        walletRepositoryMock = mock(WalletRepository.class);

        // Ajustado para o seu construtor real
        userService = new UserService(userRepositoryMock, emailServiceMock, walletRepositoryMock);
    }

    @Test
    @DisplayName("Deve salvar um novo usuário e enviar e-mail de verificação")
    void deveCriarUsuarioComSucesso() {
        // GIVEN
        String email = "teste@email.com";
        when(userRepositoryMock.findByEmail(email)).thenReturn(Optional.empty());

        // WHEN: Seu método se chama 'execute'
        assertDoesNotThrow(() ->
                userService.execute("gabriel", email, "senha123")
        );

        // THEN: Verifica se salvou no banco e se tentou enviar o e-mail
        verify(userRepositoryMock).save(any(User.class));
        verify(emailServiceMock).sendVerificationCode(eq(email), anyString());
    }

    @Test
    @DisplayName("Deve ativar o usuário quando o código for correto")
    void deveAtivarUsuarioComSucesso() {
        // GIVEN: Usuário existente e inativo
        String email = "tobias@email.com";
        String codigoCorreto = "123456";
        User userInativo = new User("tobias", email, "hash", codigoCorreto);

        when(userRepositoryMock.findByEmail(email)).thenReturn(Optional.of(userInativo));

        // WHEN: Ativando
        userService.activateUser(email, codigoCorreto);

        // THEN: O usuário deve estar ativo e o repositório deve ter sido atualizado
        assertTrue(userInativo.isActive());
        verify(userRepositoryMock).update(userInativo);
    }

    @Test
    @DisplayName("Deve alterar status do usuário via admin")
    void deveAlterarStatusPeloAdmin() {
        // GIVEN
        Integer userId = 1;
        Integer adminId = 99; // IDs diferentes para não dar erro de auto-desativação

        // WHEN: Admin desativando conta
        userService.setUserStatus(userId, adminId, false);

        // THEN: Verifica se chamou o método correto do repositório
        verify(userRepositoryMock).updateUserStatus(userId, false);
    }

    @Test
    @DisplayName("Não deve permitir que admin desative a própria conta")
    void naoDevePermitirAutoDesativacao() {
        // GIVEN
        Integer adminId = 10;

        // WHEN & THEN
        assertThrows(IllegalArgumentException.class, () ->
                userService.setUserStatus(adminId, adminId, false)
        );
    }
}