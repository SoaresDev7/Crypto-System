package com.projeto.crypto.core.domain.entities;

import com.projeto.crypto.core.domain.enums.Role;

public class User {
    private Long id;
    private String username;
    private String email;
    private String passwordHash;
    private Role role;
    private String verificationCode;
    private boolean isActive;

    public User(String username, String email, String passwordHash, String verificationCode) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.verificationCode = verificationCode;
        this.role = Role.USER;
        this.isActive = false;
    }

    public User(Long id, String username, String email, String passwordHash, Role role, boolean isActive, String verificationCode) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.isActive = isActive;
        this.verificationCode = verificationCode;
    }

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

    public String getVerificationCode() {
        return verificationCode;
    }

    public boolean isActive() {
        return isActive;
    }



    public void activate(String code) {
        if (this.verificationCode != null && this.verificationCode.equals(code)) {
            this.isActive = true;
            this.verificationCode = null;
        } else {
            this.isActive = false;
        }
    }

}
