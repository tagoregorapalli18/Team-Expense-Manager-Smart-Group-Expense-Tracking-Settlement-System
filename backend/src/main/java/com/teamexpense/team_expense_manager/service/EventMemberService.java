
package com.teamexpense.team_expense_manager.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.teamexpense.team_expense_manager.dto.EventMemberResponseDTO;
import com.teamexpense.team_expense_manager.entity.Event;
import com.teamexpense.team_expense_manager.entity.EventMember;
import com.teamexpense.team_expense_manager.entity.EventMemberId;
import com.teamexpense.team_expense_manager.entity.User;
import com.teamexpense.team_expense_manager.repository.EventMemberRepository;
import com.teamexpense.team_expense_manager.repository.EventRepository;
import com.teamexpense.team_expense_manager.repository.UserRepository;

@Service
public class EventMemberService {

    private final EventMemberRepository eventMemberRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public EventMemberService(
            EventMemberRepository eventMemberRepository,
            EventRepository eventRepository,
            UserRepository userRepository) {

        this.eventMemberRepository = eventMemberRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    // Add Member to Event
    @Transactional
    public EventMemberResponseDTO addMember(Long eventId, Long userId) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        EventMemberId memberId =
                new EventMemberId(eventId, userId);

        if (eventMemberRepository.existsById(memberId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User is already a member of this event");
        }

        EventMember member = new EventMember();

        member.setId(memberId);
        member.setEvent(event);
        member.setUser(user);
        member.setJoinedAt(LocalDateTime.now());
        member.setMemberRole("MEMBER");

        EventMember savedMember =
                eventMemberRepository.save(member);

        return convertToDTO(savedMember);
    }

    // Get All Members of an Event
    @Transactional(readOnly = true)
    public List<EventMemberResponseDTO> getEventMembers(Long eventId) {

        if (!eventRepository.existsById(eventId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Event not found");
        }

        return eventMemberRepository.findByEvent_EventId(eventId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Remove Member from Event
    @Transactional
    public void removeMember(Long eventId, Long userId) {

        if (!eventRepository.existsById(eventId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Event not found");
        }

        EventMemberId memberId =
                new EventMemberId(eventId, userId);

        // Check whether the user is a member
        if (!eventMemberRepository.existsById(memberId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User is not a member of this event");
        }

        // Remove the member
        eventMemberRepository.deleteById(memberId);
    }

    // Convert Entity to DTO
    private EventMemberResponseDTO convertToDTO(EventMember member) {

        return new EventMemberResponseDTO(
                member.getEvent().getEventId(),
                member.getUser().getUserId(),
                member.getUser().getFullName(),
                member.getUser().getEmail(),
                member.getMemberRole(),
                member.getJoinedAt()
        );
    }
}
