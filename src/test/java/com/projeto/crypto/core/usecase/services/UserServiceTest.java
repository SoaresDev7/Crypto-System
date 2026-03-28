package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.infrastructure.db.repository.UserRepository;
import com.projeto.crypto.infrastructure.db.repository.WalletRepository;
import com.projeto.crypto.infrastructure.external.notifications.EmailService;
import io.javalin.http.BadRequestResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class UserServiceTest {

    private UserService userService;
    private UserRepository userRepositoryMock;
    private EmailService emailMock;
    private WalletRepository walletMock;

    @BeforeEach
    void setup() {
        userRepositoryMock = mock(UserRepository.class);
        emailMock = mock(EmailService.class);
        walletMock = mock(WalletRepository.class);
        userService = new UserService(userRepositoryMock, emailMock, walletMock);
    }

    @Test
    @DisplayName("Deve rejeitar cadastro com nome muito curto")
    void deveRejeitarNomeCurto() {
        assertThrows(BadRequestResponse.class, () ->
                userService.execute("Ab", "teste@email.com", "SenhaForte123!")
        );
    }

    @Test
    @DisplayName("Deve rejeitar cadastro com e-mail inválido")
    void deveRejeitarEmailMalformado() {
        assertThrows(BadRequestResponse.class, () ->
                userService.execute("Gabriel", "email-sem-formato", "SenhaForte123!")
        );
    }

    @Test
    @DisplayName("Admin não deve conseguir desativar a própria conta")
    void adminNaoPodeSeDesativar() {
        Integer adminId = 99;
        assertThrows(RuntimeException.class, () ->
                userService.setUserStatus(adminId, adminId, false)
        );
    }

    @Test
    @DisplayName("Deve impedir ações de Admin com IDs inválidos")
    void deveValidarIdsNoStatus() {
        assertThrows(BadRequestResponse.class, () ->
                userService.setUserStatus(-1, 99, true)
        );
    }
}