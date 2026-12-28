
package com.teamexpense.team_expense_manager.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.teamexpense.team_expense_manager.dto.EventRequestDTO;
import com.teamexpense.team_expense_manager.dto.EventResponseDTO;
import com.teamexpense.team_expense_manager.dto.EventUpdateRequestDTO;
import com.teamexpense.team_expense_manager.entity.Event;
import com.teamexpense.team_expense_manager.entity.User;
import com.teamexpense.team_expense_manager.repository.EventRepository;
import com.teamexpense.team_expense_manager.repository.UserRepository;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public EventService(EventRepository eventRepository,
                        UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    // Create Event
    @Transactional
    public EventResponseDTO createEvent(EventRequestDTO request) {

        User creator = userRepository.findById(request.getCreatedBy())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Creator not found"));

        validateDates(request.getStartDate(), request.getEndDate());

        Event event = new Event();

        event.setEventName(request.getEventName());
        event.setDescription(request.getDescription());
        event.setStartDate(request.getStartDate());
        event.setEndDate(request.getEndDate());
        event.setCreatedBy(creator);

        Event savedEvent = eventRepository.save(event);

        return convertToDTO(savedEvent);
    }

    // Get All Events
    @Transactional(readOnly = true)
    public List<EventResponseDTO> getAllEvents() {

        return eventRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Get Event By ID
    @Transactional(readOnly = true)
    public EventResponseDTO getEventById(Long id) {

        Event event = findEventById(id);

        return convertToDTO(event);
    }

    // Update Event
    @Transactional
    public EventResponseDTO updateEvent(
            Long id, EventUpdateRequestDTO request) {

        Event event = findEventById(id);

        validateDates(request.getStartDate(), request.getEndDate());

        event.setEventName(request.getEventName());
        event.setDescription(request.getDescription());
        event.setStartDate(request.getStartDate());
        event.setEndDate(request.getEndDate());

        Event updatedEvent = eventRepository.save(event);

        return convertToDTO(updatedEvent);
    }

    // Delete Event
    @Transactional
    public void deleteEvent(Long id) {

        Event event = findEventById(id);

        eventRepository.delete(event);
    }

    // Find Event
    private Event findEventById(Long id) {

        return eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));
    }

    // Validate Event Dates
    private void validateDates(LocalDate startDate, LocalDate endDate) {

        if (startDate != null && endDate != null
                && endDate.isBefore(startDate)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End date cannot be before start date");
        }
    }

    // Convert Entity to DTO
    private EventResponseDTO convertToDTO(Event event) {

        return new EventResponseDTO(
                event.getEventId(),
                event.getEventName(),
                event.getDescription(),
                event.getStartDate(),
                event.getEndDate(),
                event.getCreatedBy().getUserId(),
                event.getCreatedBy().getFullName(),
                event.getCreatedAt()
        );
    }
}
