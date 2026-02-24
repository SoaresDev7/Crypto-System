package com.projeto.crypto.core.domain;

public class User {
    private Long id;
    private String username;
    private String email;
    private String password;
    private Role role;

    //CONSTRUTOR
    public User(Long id, String username, String email, String password, Role role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    //GETTERS E SETTERS
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
}
