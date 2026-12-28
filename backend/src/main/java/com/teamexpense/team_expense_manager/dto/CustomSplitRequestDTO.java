
package com.teamexpense.team_expense_manager.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class CustomSplitRequestDTO {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Share amount is required")
    @Positive(message = "Share amount must be greater than zero")
    private BigDecimal shareAmount;

    public CustomSplitRequestDTO() {
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public BigDecimal getShareAmount() {
        return shareAmount;
    }

    public void setShareAmount(BigDecimal shareAmount) {
        this.shareAmount = shareAmount;
    }
}
