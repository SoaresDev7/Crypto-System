package com.projeto.crypto.core.domain;

import com.projeto.crypto.infrastructure.security.PasswordHasher;

public class User {
    private Long id;
    private String username;
    private String email;
    private String passwordHash;
    private Role role;
    private String verificationCode;
    private boolean isActive;

    // CONSTRUTOR PARA NOVOS REGISTROS (Usado no UserService)
    public User( String username, String email, String passwordHash, String verificationCode) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.verificationCode = verificationCode;
        this.role = Role.USER;
        this.isActive = false;
    }

    // CONSTRUTOR COMPLETO (Usado pelo UserRepositoryImpl ao ler do banco)
    public User(Long id, String username,String email, String passwordHash, Role role, boolean isActive, String verificationCode) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.isActive = isActive;
        this.verificationCode = verificationCode;
    }

    //GETTERS E SETTERS
    public Long getId() {
        return id;
    }
    public String getUsername() {
        return username;
    }
    public String getEmail() {
        return email;
    }
    public String getPassword() {
        return passwordHash;
    }
    public Role getRole() {
        return role;
    }
    public String getVerificationCode() {return verificationCode;}
    public boolean isActive() {return isActive;}

    //todo: esse updatePassword n era melhor so ser um setPassword e na classe que vai mudar a senha no coloca a regra e tals?
    public void updatePassword(String newPassword) {
        this.passwordHash = PasswordHasher.hashPassword(newPassword);
    }

    // REGRA DE NEGOCIO

    public void activate(String code) {
        if (this.verificationCode != null && this.verificationCode.equals(code)) {
            this.isActive = true;
            this.verificationCode = null; // Limpa o código após o uso
        } else {
            this.isActive = false;
        }
    }

}
