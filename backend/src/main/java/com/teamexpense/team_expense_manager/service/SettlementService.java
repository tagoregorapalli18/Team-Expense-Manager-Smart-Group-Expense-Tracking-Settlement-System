
package com.teamexpense.team_expense_manager.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.teamexpense.team_expense_manager.dto.SettlementRequestDTO;
import com.teamexpense.team_expense_manager.dto.SettlementResponseDTO;
import com.teamexpense.team_expense_manager.dto.SettlementUpdateRequestDTO;

import com.teamexpense.team_expense_manager.entity.Event;
import com.teamexpense.team_expense_manager.entity.EventMember;
import com.teamexpense.team_expense_manager.entity.Settlement;
import com.teamexpense.team_expense_manager.entity.User;

import com.teamexpense.team_expense_manager.repository.EventMemberRepository;
import com.teamexpense.team_expense_manager.repository.EventRepository;
import com.teamexpense.team_expense_manager.repository.SettlementRepository;
import com.teamexpense.team_expense_manager.repository.UserRepository;

@Service
public class SettlementService {

    private final SettlementRepository settlementRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final EventMemberRepository eventMemberRepository;

    public SettlementService(
            SettlementRepository settlementRepository,
            EventRepository eventRepository,
            UserRepository userRepository,
            EventMemberRepository eventMemberRepository) {

        this.settlementRepository = settlementRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.eventMemberRepository = eventMemberRepository;
    }

    // --------------------------------------------------
    // CREATE SETTLEMENT
    // --------------------------------------------------

    @Transactional
    public SettlementResponseDTO createSettlement(
            SettlementRequestDTO request) {

        // 1. Find event
        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Event not found"));

        // 2. Find sender
        User fromUser = userRepository.findById(request.getFromUserId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Sender user not found"));

        // 3. Find receiver
        User toUser = userRepository.findById(request.getToUserId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Receiver user not found"));

        // 4. Sender and receiver cannot be same
        if (fromUser.getUserId().equals(toUser.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sender and receiver cannot be the same");
        }

        // 5. Validate event membership
        List<EventMember> members =
                eventMemberRepository.findByEvent_EventId(
                        request.getEventId());

        boolean senderIsMember = members.stream()
                .anyMatch(member ->
                        member.getUser().getUserId()
                                .equals(fromUser.getUserId()));

        boolean receiverIsMember = members.stream()
                .anyMatch(member ->
                        member.getUser().getUserId()
                                .equals(toUser.getUserId()));

        if (!senderIsMember || !receiverIsMember) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Both users must belong to the event");
        }

        // 6. Validate amount
        if (request.getAmount() == null
                || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Settlement amount must be positive");
        }

        if (request.getAmount().scale() > 2) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Settlement amount cannot have more than 2 decimal places");
        }

        // 7. Create settlement entity
        Settlement settlement = new Settlement();

        settlement.setEvent(event);
        settlement.setFromUser(fromUser);
        settlement.setToUser(toUser);
        settlement.setAmount(request.getAmount());
        settlement.setStatus("PENDING");

        // 8. Save settlement
        Settlement savedSettlement =
                settlementRepository.save(settlement);

        // 9. Return response
        return convertToResponse(savedSettlement);
    }

    // --------------------------------------------------
    // GET SETTLEMENTS BY EVENT
    // --------------------------------------------------

    @Transactional(readOnly = true)
    public List<SettlementResponseDTO> getSettlementsByEvent(
            Long eventId) {

        eventRepository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Event not found"));

        return settlementRepository
                .findByEvent_EventId(eventId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }
    

 // --------------------------------------------------
 // UPDATE SETTLEMENT
 // --------------------------------------------------

 @Transactional
 public SettlementResponseDTO updateSettlement(
         Long settlementId,
         SettlementUpdateRequestDTO request) {

     Settlement settlement = settlementRepository.findById(settlementId)
             .orElseThrow(() -> new ResponseStatusException(
                     HttpStatus.NOT_FOUND,
                     "Settlement not found"));

     if (request.getAmount() != null) {
         if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
             throw new ResponseStatusException(
                     HttpStatus.BAD_REQUEST,
                     "Settlement amount must be positive");
         }

         if (request.getAmount().scale() > 2) {
             throw new ResponseStatusException(
                     HttpStatus.BAD_REQUEST,
                     "Settlement amount cannot have more than 2 decimal places");
         }

         settlement.setAmount(request.getAmount());
     }

     if (request.getStatus() != null) {
         if (!request.getStatus().equals("PENDING")
                 && !request.getStatus().equals("COMPLETED")) {
             throw new ResponseStatusException(
                     HttpStatus.BAD_REQUEST,
                     "Status must be PENDING or COMPLETED");
         }

         settlement.setStatus(request.getStatus());
     }

     if (request.getSettlementDate() != null) {
         settlement.setSettlementDate(request.getSettlementDate());
     }

     if (request.getNotes() != null) {
         settlement.setNotes(request.getNotes());
     }

     Settlement updatedSettlement = settlementRepository.save(settlement);

     return convertToResponse(updatedSettlement);
 }
 

 // --------------------------------------------------
 // DELETE SETTLEMENT
 // --------------------------------------------------

 @Transactional
 public void deleteSettlement(Long settlementId) {

     Settlement settlement = settlementRepository.findById(settlementId)
             .orElseThrow(() -> new ResponseStatusException(
                     HttpStatus.NOT_FOUND,
                     "Settlement not found"));

     settlementRepository.delete(settlement);
 }



    // --------------------------------------------------
    // CONVERT ENTITY TO RESPONSE DTO
    // --------------------------------------------------

    private SettlementResponseDTO convertToResponse(
            Settlement settlement) {

        SettlementResponseDTO response =
                new SettlementResponseDTO();

        response.setSettlementId(settlement.getSettlementId());

        response.setEventId(
                settlement.getEvent().getEventId());

        response.setFromUserId(
                settlement.getFromUser().getUserId());

        response.setFromUserName(
                settlement.getFromUser().getFullName());

        response.setToUserId(
                settlement.getToUser().getUserId());

        response.setToUserName(
                settlement.getToUser().getFullName());

        response.setAmount(settlement.getAmount());

        response.setStatus(settlement.getStatus());

        response.setCreatedAt(settlement.getCreatedAt());

        return response;
    }
}
