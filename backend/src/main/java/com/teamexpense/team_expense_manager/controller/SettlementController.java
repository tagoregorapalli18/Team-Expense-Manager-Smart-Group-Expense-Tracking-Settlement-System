package com.teamexpense.team_expense_manager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.teamexpense.team_expense_manager.dto.SettlementRequestDTO;
import com.teamexpense.team_expense_manager.dto.SettlementResponseDTO;
import com.teamexpense.team_expense_manager.dto.SettlementUpdateRequestDTO;
import com.teamexpense.team_expense_manager.service.SettlementService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/settlements")
public class SettlementController {

    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    // Create Settlement
    @PostMapping
    public ResponseEntity<SettlementResponseDTO> createSettlement(
            @Valid @RequestBody SettlementRequestDTO request) {

        SettlementResponseDTO response =
                settlementService.createSettlement(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Get Settlements By Event
    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<SettlementResponseDTO>> getSettlementsByEvent(
            @PathVariable Long eventId) {

        List<SettlementResponseDTO> settlements =
                settlementService.getSettlementsByEvent(eventId);

        return ResponseEntity.ok(settlements);
    }
    @PutMapping("/{settlementId}")
    public ResponseEntity<SettlementResponseDTO> updateSettlement(
            @PathVariable Long settlementId,
            @Valid @RequestBody SettlementUpdateRequestDTO request) {

        SettlementResponseDTO response =
                settlementService.updateSettlement(settlementId, request);

        return ResponseEntity.ok(response);
    }

    // Delete Settlement
    @DeleteMapping("/{settlementId}")
    public ResponseEntity<Void> deleteSettlement(
            @PathVariable Long settlementId) {

        settlementService.deleteSettlement(settlementId);

        return ResponseEntity.noContent().build();
    }

}