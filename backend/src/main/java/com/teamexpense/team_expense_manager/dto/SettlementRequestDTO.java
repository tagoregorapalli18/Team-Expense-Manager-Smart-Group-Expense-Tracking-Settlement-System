
package com.teamexpense.team_expense_manager.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class SettlementRequestDTO {

    @NotNull(message = "Event ID is required")
    @Positive(message = "Event ID must be positive")
    private Long eventId;

    @NotNull(message = "From User ID is required")
    @Positive(message = "From User ID must be positive")
    private Long fromUserId;

    @NotNull(message = "To User ID is required")
    @Positive(message = "To User ID must be positive")
    private Long toUserId;

    @NotNull(message = "Settlement amount is required")
    @Positive(message = "Settlement amount must be positive")
    private BigDecimal amount;

    public SettlementRequestDTO() {
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public Long getFromUserId() {
        return fromUserId;
    }

    public void setFromUserId(Long fromUserId) {
        this.fromUserId = fromUserId;
    }

    public Long getToUserId() {
        return toUserId;
    }

    public void setToUserId(Long toUserId) {
        this.toUserId = toUserId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
