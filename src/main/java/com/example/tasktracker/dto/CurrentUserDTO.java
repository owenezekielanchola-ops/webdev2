package com.example.tasktracker.dto;

public class CurrentUserDTO {

    private boolean authenticated;
    private String username;
    private String role;

    public CurrentUserDTO() {
    }

    public CurrentUserDTO(boolean authenticated, String username, String role) {
        this.authenticated = authenticated;
        this.username = username;
        this.role = role;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }
}
