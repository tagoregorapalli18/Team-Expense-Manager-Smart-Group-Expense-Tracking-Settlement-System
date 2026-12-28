
package com.teamexpense.team_expense_manager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.teamexpense.team_expense_manager.dto.BalanceResponseDTO;
import com.teamexpense.team_expense_manager.dto.CustomSplitRequestDTO;
import com.teamexpense.team_expense_manager.dto.ExpenseRequestDTO;
import com.teamexpense.team_expense_manager.dto.ExpenseResponseDTO;
import com.teamexpense.team_expense_manager.dto.ExpenseSplitResponseDTO;
import com.teamexpense.team_expense_manager.dto.ExpenseUpdateRequestDTO;
import com.teamexpense.team_expense_manager.dto.UserBalanceResponseDTO;
import com.teamexpense.team_expense_manager.dto.SettlementSuggestionDTO;

import com.teamexpense.team_expense_manager.service.ExpenseService;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    // --------------------------------------------------
    // CREATE EXPENSE
    // --------------------------------------------------

    @PostMapping
    public ResponseEntity<ExpenseResponseDTO> createExpense(
            @Valid @RequestBody ExpenseRequestDTO request) {

        ExpenseResponseDTO response =
                expenseService.createExpense(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // --------------------------------------------------
    // GET ALL EXPENSES
    // --------------------------------------------------

    @GetMapping
    public ResponseEntity<List<ExpenseResponseDTO>> getAllExpenses() {

        List<ExpenseResponseDTO> expenses =
                expenseService.getAllExpenses();

        return ResponseEntity.ok(expenses);
    }

    // --------------------------------------------------
    // GET EXPENSE BY ID
    // --------------------------------------------------

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseResponseDTO> getExpenseById(
            @PathVariable Long id) {

        ExpenseResponseDTO response =
                expenseService.getExpenseById(id);

        return ResponseEntity.ok(response);
    }

    // --------------------------------------------------
    // UPDATE EXPENSE
    // --------------------------------------------------

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseResponseDTO> updateExpense(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseUpdateRequestDTO request) {

        ExpenseResponseDTO response =
                expenseService.updateExpense(id, request);

        return ResponseEntity.ok(response);
    }

    // --------------------------------------------------
    // DELETE EXPENSE
    // --------------------------------------------------

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteExpense(
            @PathVariable Long id) {

        expenseService.deleteExpense(id);

        return ResponseEntity.ok("Expense deleted successfully");
    }

    // --------------------------------------------------
    // CALCULATE EQUAL EXPENSE SPLIT
    // --------------------------------------------------

    @PostMapping("/{id}/split/equal")
    public ResponseEntity<List<ExpenseSplitResponseDTO>> calculateEqualSplit(
            @PathVariable Long id) {

        List<ExpenseSplitResponseDTO> splits =
                expenseService.calculateEqualSplit(id);

        return ResponseEntity.ok(splits);
    }

    // --------------------------------------------------
    // CALCULATE CUSTOM EXPENSE SPLIT
    // --------------------------------------------------

    @PostMapping("/{id}/split/custom")
    public ResponseEntity<List<ExpenseSplitResponseDTO>> calculateCustomSplit(
            @PathVariable Long id,
            @Valid @RequestBody List<CustomSplitRequestDTO> requests) {

        List<ExpenseSplitResponseDTO> splits =
                expenseService.calculateCustomSplit(id, requests);

        return ResponseEntity.ok(splits);
    }

    // --------------------------------------------------
    // GET EVENT MEMBER BALANCES
    // --------------------------------------------------

    @GetMapping("/events/{eventId}/balances")
    public ResponseEntity<List<BalanceResponseDTO>> getEventBalances(
            @PathVariable Long eventId) {

        List<BalanceResponseDTO> balances =
                expenseService.calculateEventBalances(eventId);

        return ResponseEntity.ok(balances);
    }

    // --------------------------------------------------
    // GET INDIVIDUAL USER BALANCE IN AN EVENT
    // STEP 32.5
    // --------------------------------------------------

    @GetMapping("/events/{eventId}/users/{userId}/balance")
    public ResponseEntity<UserBalanceResponseDTO> getUserBalance(
            @PathVariable Long eventId,
            @PathVariable Long userId) {

        UserBalanceResponseDTO balance =
                expenseService.calculateUserBalance(eventId, userId);

        return ResponseEntity.ok(balance);
    }
 // --------------------------------------------------
 // GENERATE SETTLEMENT SUGGESTIONS
 // STEP 33.5
 // --------------------------------------------------

 @GetMapping("/events/{eventId}/settlements/suggestions")
 public ResponseEntity<List<SettlementSuggestionDTO>> getSettlementSuggestions(
         @PathVariable Long eventId) {

     List<SettlementSuggestionDTO> suggestions =
             expenseService.generateSettlementSuggestions(eventId);

     return ResponseEntity.ok(suggestions);
 }
}
