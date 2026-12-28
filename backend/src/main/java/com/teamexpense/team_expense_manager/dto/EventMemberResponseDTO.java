
package com.teamexpense.team_expense_manager.dto;

import java.time.LocalDateTime;

public class EventMemberResponseDTO {

    private Long eventId;
    private Long userId;
    private String fullName;
    private String email;
    private String memberRole;
    private LocalDateTime joinedAt;

    public EventMemberResponseDTO() {
    }

    public EventMemberResponseDTO(
            Long eventId,
            Long userId,
            String fullName,
            String email,
            String memberRole,
            LocalDateTime joinedAt) {

        this.eventId = eventId;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.memberRole = memberRole;
        this.joinedAt = joinedAt;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMemberRole() {
        return memberRole;
    }

    public void setMemberRole(String memberRole) {
        this.memberRole = memberRole;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
