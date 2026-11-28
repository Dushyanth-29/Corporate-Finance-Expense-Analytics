package com.corporatefinance.auth.dto;

public record AuthResponse(String accessToken, String tokenType, long expiresInSeconds,
                           String username, String role) {
}
