
package com.teamexpense.team_expense_manager.dto;

import jakarta.validation.constraints.NotNull;

public class EventMemberRequestDTO {

    @NotNull(message = "User ID is required")
    private Long userId;

    public EventMemberRequestDTO() {
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
