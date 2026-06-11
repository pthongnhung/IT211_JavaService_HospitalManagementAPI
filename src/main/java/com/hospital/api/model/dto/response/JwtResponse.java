package com.hospital.api.model.dto.response;

public class JwtResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
    private Long userId;
    private String username;
    private String role;

    public JwtResponse(String accessToken, String refreshToken, Long userId, String username, String role) {
        this.accessToken = accessToken; this.refreshToken = refreshToken; this.userId = userId; this.username = username; this.role = role;
    }
    public String getAccessToken() { return accessToken; }
    public String getRefreshToken() { return refreshToken; }
    public String getTokenType() { return tokenType; }
    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
}
