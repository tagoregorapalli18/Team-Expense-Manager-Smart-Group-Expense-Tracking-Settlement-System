
package com.teamexpense.team_expense_manager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.teamexpense.team_expense_manager.dto.EventMemberRequestDTO;
import com.teamexpense.team_expense_manager.dto.EventMemberResponseDTO;
import com.teamexpense.team_expense_manager.service.EventMemberService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/events/{eventId}/members")
public class EventMemberController {

    private final EventMemberService eventMemberService;

    public EventMemberController(
            EventMemberService eventMemberService) {
        this.eventMemberService = eventMemberService;
    }

    // Add Member
    @PostMapping
    public ResponseEntity<EventMemberResponseDTO> addMember(
            @PathVariable Long eventId,
            @Valid @RequestBody EventMemberRequestDTO request) {

        EventMemberResponseDTO response =
                eventMemberService.addMember(
                        eventId, request.getUserId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // Get Event Members
    @GetMapping
    public ResponseEntity<List<EventMemberResponseDTO>> getEventMembers(
            @PathVariable Long eventId) {

        return ResponseEntity.ok(
                eventMemberService.getEventMembers(eventId));
    }

    // Remove Member
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long eventId,
            @PathVariable Long userId) {

        eventMemberService.removeMember(eventId, userId);

        return ResponseEntity.noContent().build();
    }
}
