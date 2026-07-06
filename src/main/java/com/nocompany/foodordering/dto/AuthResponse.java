package com.nocompany.foodordering.dto;

public class AuthResponse {
    public Long id;
    public String username;
    public String fullName;
    public String email;

    public AuthResponse() {}
    public AuthResponse(Long id, String username, String fullName, String email) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
    }
}
