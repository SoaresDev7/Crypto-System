package com.projeto.crypto.core.domain;

import com.projeto.crypto.infrastructure.security.PasswordHasher;

public class User {
    private Long id;
    private String username;
    private String email;
    private String passwordHash;
    private Role role;

    //CONSTRUTOR
    public User(Long id, String username, String email, String password, Role role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = password;
        this.role = role;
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

    public void updatePassword(String newPassword) {
        this.passwordHash = PasswordHasher.hashPassword(newPassword);
    }
}
