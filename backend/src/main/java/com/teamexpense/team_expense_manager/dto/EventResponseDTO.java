package com.teamexpense.team_expense_manager.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class EventResponseDTO {

    private Long eventId;
    private String eventName;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long createdBy;
    private String creatorName;
    private LocalDateTime createdAt;

    public EventResponseDTO() {
    }

    public EventResponseDTO(
            Long eventId,
            String eventName,
            String description,
            LocalDate startDate,
            LocalDate endDate,
            Long createdBy,
            String creatorName,
            LocalDateTime createdAt) {

        this.eventId = eventId;
        this.eventName = eventName;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdBy = createdBy;
        this.creatorName = creatorName;
        this.createdAt = createdAt;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public String getCreatorName() {
        return creatorName;
    }

    public void setCreatorName(String creatorName) {
        this.creatorName = creatorName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}