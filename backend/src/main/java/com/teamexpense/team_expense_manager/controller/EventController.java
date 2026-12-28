package com.teamexpense.team_expense_manager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.teamexpense.team_expense_manager.dto.EventRequestDTO;
import com.teamexpense.team_expense_manager.dto.EventResponseDTO;
import com.teamexpense.team_expense_manager.dto.EventUpdateRequestDTO;
import com.teamexpense.team_expense_manager.service.EventService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    // Create Event
    @PostMapping
    public ResponseEntity<EventResponseDTO> createEvent(
            @Valid @RequestBody EventRequestDTO request) {

        EventResponseDTO response = eventService.createEvent(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get All Events
    @GetMapping
    public ResponseEntity<List<EventResponseDTO>> getAllEvents() {

        return ResponseEntity.ok(eventService.getAllEvents());
    }

    // Get Event By ID
    @GetMapping("/{id}")
    public ResponseEntity<EventResponseDTO> getEventById(
            @PathVariable Long id) {

        return ResponseEntity.ok(eventService.getEventById(id));
    }

    // Update Event
    @PutMapping("/{id}")
    public ResponseEntity<EventResponseDTO> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventUpdateRequestDTO request) {

        return ResponseEntity.ok(
                eventService.updateEvent(id, request));
    }

    // Delete Event
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(
            @PathVariable Long id) {

        eventService.deleteEvent(id);

        return ResponseEntity.noContent().build();
    }
}