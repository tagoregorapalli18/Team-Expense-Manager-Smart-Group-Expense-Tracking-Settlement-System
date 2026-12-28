
package com.teamexpense.team_expense_manager.dto;

public class LoginResponseDTO {

    private String token;
    private String tokenType;
    private UserResponseDTO user;

    public LoginResponseDTO(
            String token,
            UserResponseDTO user) {

        this.token = token;
        this.tokenType = "Bearer";
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public UserResponseDTO getUser() {
        return user;
    }
}
