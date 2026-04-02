package com.ecommerce.afood.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    private String message;

    public AuthResponse(String access, String refresh) {
        this.accessToken = access;
        this.refreshToken = refresh;
        this.message = null;
    }
}
