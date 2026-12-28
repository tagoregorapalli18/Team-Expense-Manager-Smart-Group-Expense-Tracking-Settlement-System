
package com.teamexpense.team_expense_manager.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Comparator;
import com.teamexpense.team_expense_manager.dto.SettlementSuggestionDTO;

import com.teamexpense.team_expense_manager.dto.BalanceResponseDTO;
import com.teamexpense.team_expense_manager.dto.CustomSplitRequestDTO;
import com.teamexpense.team_expense_manager.dto.ExpenseRequestDTO;
import com.teamexpense.team_expense_manager.dto.ExpenseResponseDTO;
import com.teamexpense.team_expense_manager.dto.ExpenseSplitResponseDTO;
import com.teamexpense.team_expense_manager.dto.ExpenseUpdateRequestDTO;
import com.teamexpense.team_expense_manager.dto.UserBalanceResponseDTO;

import com.teamexpense.team_expense_manager.entity.Event;
import com.teamexpense.team_expense_manager.entity.EventMember;
import com.teamexpense.team_expense_manager.entity.Expense;
import com.teamexpense.team_expense_manager.entity.ExpenseSplit;
import com.teamexpense.team_expense_manager.entity.User;

import com.teamexpense.team_expense_manager.repository.CategoryRepository;
import com.teamexpense.team_expense_manager.repository.EventMemberRepository;
import com.teamexpense.team_expense_manager.repository.EventRepository;
import com.teamexpense.team_expense_manager.repository.ExpenseRepository;
import com.teamexpense.team_expense_manager.repository.ExpenseSplitRepository;
import com.teamexpense.team_expense_manager.repository.UserRepository;

import jakarta.validation.Valid;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final EventMemberRepository eventMemberRepository;
    private final ExpenseSplitRepository expenseSplitRepository;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            EventRepository eventRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            EventMemberRepository eventMemberRepository,
            ExpenseSplitRepository expenseSplitRepository) {

        this.expenseRepository = expenseRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.eventMemberRepository = eventMemberRepository;
        this.expenseSplitRepository = expenseSplitRepository;
    }

    // --------------------------------------------------
    // EXPENSE CRUD OPERATIONS
    // --------------------------------------------------

    @Transactional
    public ExpenseResponseDTO createExpense(ExpenseRequestDTO request) {

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));

        User paidBy = userRepository.findById(request.getPaidBy())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        if (eventMemberRepository.findByEvent_EventId(event.getEventId())
                .stream()
                .noneMatch(member -> member.getUser().getUserId()
                        .equals(paidBy.getUserId()))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payer is not a member of this event");
        }

        var category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Category not found"));

        Expense expense = new Expense();
        expense.setEvent(event);
        expense.setPaidBy(paidBy);
        expense.setCategory(category);
        expense.setDescription(request.getDescription());
        expense.setAmount(request.getAmount());
        expense.setExpenseDate(request.getExpenseDate());

        Expense saved = expenseRepository.save(expense);

        return convertToExpenseResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponseDTO> getAllExpenses() {

        return expenseRepository.findAll()
                .stream()
                .map(this::convertToExpenseResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExpenseResponseDTO getExpenseById(Long expenseId) {

        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Expense not found with ID: " + expenseId));

        return convertToExpenseResponse(expense);
    }

    @Transactional
    public ExpenseResponseDTO updateExpense(
            Long expenseId, @Valid ExpenseUpdateRequestDTO request) {

        // 1. Find existing expense
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Expense not found with ID: " + expenseId));

        // 2. Find event
        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));

        // 3. Find payer
        User paidBy = userRepository.findById(request.getPaidBy())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        // 4. Validate payer membership in selected event
        boolean isPayerMember =
                eventMemberRepository.findByEvent_EventId(event.getEventId())
                        .stream()
                        .anyMatch(member ->
                                member.getUser().getUserId()
                                        .equals(paidBy.getUserId()));

        if (!isPayerMember) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payer is not a member of this event");
        }

        // 5. Find category
        var category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Category not found"));

        // 6. Check whether event or amount changed
        boolean eventChanged =
                !expense.getEvent().getEventId()
                        .equals(event.getEventId());

        boolean amountChanged =
                expense.getAmount().compareTo(request.getAmount()) != 0;

        // 7. Remove old splits if event or amount changes
        if (eventChanged || amountChanged) {
            List<ExpenseSplit> existingSplits =
                    expenseSplitRepository.findByExpense_ExpenseId(expenseId);

            expenseSplitRepository.deleteAll(existingSplits);
            expenseSplitRepository.flush();
        }

        // 8. Update expense details
        expense.setEvent(event);
        expense.setPaidBy(paidBy);
        expense.setCategory(category);
        expense.setDescription(request.getDescription());
        expense.setAmount(request.getAmount());
        expense.setExpenseDate(request.getExpenseDate());

        // 9. Save updated expense
        Expense updated = expenseRepository.save(expense);

        // 10. Return response DTO
        return convertToExpenseResponse(updated);
    }

    @Transactional
    public void deleteExpense(Long expenseId) {

        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Expense not found with ID: " + expenseId));

        List<ExpenseSplit> splits =
                expenseSplitRepository.findByExpense_ExpenseId(expenseId);

        expenseSplitRepository.deleteAll(splits);
        expenseSplitRepository.flush();

        expenseRepository.delete(expense);
    }

    // --------------------------------------------------
    // EQUAL SPLIT
    // --------------------------------------------------

    @Transactional
    public List<ExpenseSplitResponseDTO> calculateEqualSplit(Long expenseId) {

        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Expense not found"));

        List<EventMember> members =
                eventMemberRepository.findByEvent_EventId(
                        expense.getEvent().getEventId());

        if (members.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Event has no members");
        }

        BigDecimal amount = expense.getAmount();

        BigDecimal[] result = amount.divideAndRemainder(
                BigDecimal.valueOf(members.size()));

        BigDecimal baseShare = amount.divide(
                BigDecimal.valueOf(members.size()),
                2,
                RoundingMode.DOWN);

        BigDecimal remaining = amount.subtract(
                baseShare.multiply(BigDecimal.valueOf(members.size())));

        List<ExpenseSplit> existingSplits =
                expenseSplitRepository.findByExpense_ExpenseId(expenseId);

        expenseSplitRepository.deleteAll(existingSplits);
        expenseSplitRepository.flush();

        List<ExpenseSplit> savedSplits = new ArrayList<>();

        for (int i = 0; i < members.size(); i++) {

            BigDecimal share = baseShare;

            if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                share = share.add(new BigDecimal("0.01"));
                remaining = remaining.subtract(new BigDecimal("0.01"));
            }

            ExpenseSplit split = new ExpenseSplit();
            split.setExpense(expense);
            split.setUser(members.get(i).getUser());
            split.setShareAmount(share);

            savedSplits.add(expenseSplitRepository.save(split));
        }

        return savedSplits.stream()
                .map(this::convertToSplitResponse)
                .toList();
    }
    

 // --------------------------------------------------
 // GREEDY SETTLEMENT ALGORITHM - STEP 33.4
 // --------------------------------------------------

 @Transactional(readOnly = true)
 public List<SettlementSuggestionDTO> generateSettlementSuggestions(
         Long eventId) {

     // 1. Calculate all event member balances
     List<BalanceResponseDTO> balances =
             calculateEventBalances(eventId);

     // 2. Separate creditors and debtors
     List<BalanceResponseDTO> creditors = new ArrayList<>();
     List<BalanceResponseDTO> debtors = new ArrayList<>();

     BigDecimal totalBalance = BigDecimal.ZERO;

     for (BalanceResponseDTO balance : balances) {

         BigDecimal amount = balance.getBalance();

         totalBalance = totalBalance.add(amount);

         if (amount.compareTo(BigDecimal.ZERO) > 0) {
             creditors.add(balance);
         } else if (amount.compareTo(BigDecimal.ZERO) < 0) {
             debtors.add(balance);
         }
     }

     // 3. Validate that all event balances are settled collectively
     if (totalBalance.compareTo(BigDecimal.ZERO) != 0) {
         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Event balances do not add up to zero. "
                 + "Please verify all expense splits.");
     }

     // 4. Create mutable balance copies
     Map<Long, BigDecimal> creditorBalances = new HashMap<>();
     Map<Long, BigDecimal> debtorBalances = new HashMap<>();

     for (BalanceResponseDTO creditor : creditors) {
         creditorBalances.put(
                 creditor.getUserId(),
                 creditor.getBalance());
     }

     for (BalanceResponseDTO debtor : debtors) {
         debtorBalances.put(
                 debtor.getUserId(),
                 debtor.getBalance().abs());
     }

     // 5. Prepare settlement suggestions
     List<SettlementSuggestionDTO> suggestions =
             new ArrayList<>();

     // 6. Greedy matching
     while (!creditorBalances.isEmpty()
             && !debtorBalances.isEmpty()) {

         // Find creditor with highest positive balance
         BalanceResponseDTO creditor = creditors.stream()
                 .filter(c -> creditorBalances.containsKey(c.getUserId()))
                 .max(Comparator.comparing(
                         c -> creditorBalances.get(c.getUserId())))
                 .orElseThrow();

         // Find debtor with highest outstanding debt
         BalanceResponseDTO debtor = debtors.stream()
                 .filter(d -> debtorBalances.containsKey(d.getUserId()))
                 .max(Comparator.comparing(
                         d -> debtorBalances.get(d.getUserId())))
                 .orElseThrow();

         BigDecimal creditorAmount =
                 creditorBalances.get(creditor.getUserId());

         BigDecimal debtorAmount =
                 debtorBalances.get(debtor.getUserId());

         // 7. Calculate minimum settlement amount
         BigDecimal settlementAmount =
                 creditorAmount.min(debtorAmount);

         // 8. Create settlement suggestion
         SettlementSuggestionDTO suggestion =
                 new SettlementSuggestionDTO();

         suggestion.setFromUserId(debtor.getUserId());
         suggestion.setFromUserName(debtor.getUserName());

         suggestion.setToUserId(creditor.getUserId());
         suggestion.setToUserName(creditor.getUserName());

         suggestion.setAmount(settlementAmount);

         suggestions.add(suggestion);

         // 9. Update creditor balance
         BigDecimal remainingCredit =
                 creditorAmount.subtract(settlementAmount);

         // 10. Update debtor balance
         BigDecimal remainingDebt =
                 debtorAmount.subtract(settlementAmount);

         // 11. Remove users whose balances become zero
         if (remainingCredit.compareTo(BigDecimal.ZERO) == 0) {
             creditorBalances.remove(creditor.getUserId());
         } else {
             creditorBalances.put(
                     creditor.getUserId(),
                     remainingCredit);
         }

         if (remainingDebt.compareTo(BigDecimal.ZERO) == 0) {
             debtorBalances.remove(debtor.getUserId());
         } else {
             debtorBalances.put(
                     debtor.getUserId(),
                     remainingDebt);
         }
     }

     // 12. Return settlement suggestions
     return suggestions;
 }


    // --------------------------------------------------
    // CUSTOM SPLIT
    // --------------------------------------------------

    @Transactional
    public List<ExpenseSplitResponseDTO> calculateCustomSplit(
            Long expenseId, List<CustomSplitRequestDTO> requests) {

        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Expense not found"));

        if (requests == null || requests.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Split requests cannot be empty");
        }

        List<EventMember> members =
                eventMemberRepository.findByEvent_EventId(
                        expense.getEvent().getEventId());

        Set<Long> memberIds = new HashSet<>();

        for (EventMember member : members) {
            memberIds.add(member.getUser().getUserId());
        }

        Set<Long> requestUserIds = new HashSet<>();
        BigDecimal totalSplit = BigDecimal.ZERO;

        for (CustomSplitRequestDTO request : requests) {

            if (request.getUserId() == null
                    || request.getShareAmount() == null
                    || request.getShareAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid split details");
            }

            if (request.getShareAmount().scale() > 2) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Share amount cannot have more than 2 decimal places");
            }

            if (!requestUserIds.add(request.getUserId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate user ID in split requests");
            }

            if (!memberIds.contains(request.getUserId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "User is not a member of this event");
            }

            totalSplit = totalSplit.add(request.getShareAmount());
        }

        if (totalSplit.compareTo(expense.getAmount()) != 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Total split amount must equal expense amount");
        }

        List<ExpenseSplit> existingSplits =
                expenseSplitRepository.findByExpense_ExpenseId(expenseId);

        expenseSplitRepository.deleteAll(existingSplits);
        expenseSplitRepository.flush();

        List<ExpenseSplit> savedSplits = new ArrayList<>();

        for (CustomSplitRequestDTO request : requests) {

            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "User not found"));

            ExpenseSplit split = new ExpenseSplit();
            split.setExpense(expense);
            split.setUser(user);
            split.setShareAmount(request.getShareAmount());

            savedSplits.add(expenseSplitRepository.save(split));
        }

        return savedSplits.stream()
                .map(this::convertToSplitResponse)
                .toList();
    }

    // --------------------------------------------------
    // EVENT BALANCE CALCULATION - STEP 31
    // --------------------------------------------------

    @Transactional(readOnly = true)
    public List<BalanceResponseDTO> calculateEventBalances(Long eventId) {

        eventRepository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));

        List<EventMember> members =
                eventMemberRepository.findByEvent_EventId(eventId);

        if (members.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Event has no members");
        }

        Map<Long, BigDecimal> totalPaidMap = new HashMap<>();
        Map<Long, BigDecimal> totalShareMap = new HashMap<>();

        for (EventMember member : members) {
            Long userId = member.getUser().getUserId();
            totalPaidMap.put(userId, BigDecimal.ZERO);
            totalShareMap.put(userId, BigDecimal.ZERO);
        }

        List<Expense> expenses = expenseRepository.findAll();

        for (Expense expense : expenses) {

            if (!expense.getEvent().getEventId().equals(eventId)) {
                continue;
            }

            Long paidById = expense.getPaidBy().getUserId();

            if (totalPaidMap.containsKey(paidById)) {
                totalPaidMap.put(
                        paidById,
                        totalPaidMap.get(paidById).add(expense.getAmount()));
            }

            List<ExpenseSplit> splits =
                    expenseSplitRepository.findByExpense_ExpenseId(
                            expense.getExpenseId());

            for (ExpenseSplit split : splits) {

                Long userId = split.getUser().getUserId();

                if (totalShareMap.containsKey(userId)) {
                    totalShareMap.put(
                            userId,
                            totalShareMap.get(userId)
                                    .add(split.getShareAmount()));
                }
            }
        }

        List<BalanceResponseDTO> responseList = new ArrayList<>();

        for (EventMember member : members) {

            User user = member.getUser();
            Long userId = user.getUserId();

            BigDecimal totalPaid = totalPaidMap.get(userId);
            BigDecimal totalShare = totalShareMap.get(userId);
            BigDecimal balance = totalPaid.subtract(totalShare);

            String status;

            if (balance.compareTo(BigDecimal.ZERO) > 0) {
                status = "GETS_BACK";
            } else if (balance.compareTo(BigDecimal.ZERO) < 0) {
                status = "OWES";
            } else {
                status = "SETTLED";
            }

            BalanceResponseDTO dto = new BalanceResponseDTO();
            dto.setUserId(userId);
            dto.setUserName(user.getFullName());
            dto.setTotalPaid(totalPaid);
            dto.setTotalShare(totalShare);
            dto.setBalance(balance);
            dto.setBalanceStatus(status);

            responseList.add(dto);
        }

        return responseList;
    }

    // --------------------------------------------------
    // USER BALANCE CALCULATION - STEP 32.4
    // --------------------------------------------------

    @Transactional(readOnly = true)
    public UserBalanceResponseDTO calculateUserBalance(
            Long eventId, Long userId) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Event not found with ID: " + eventId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found with ID: " + userId));

        List<EventMember> members =
                eventMemberRepository.findByEvent_EventId(eventId);

        boolean isMember = members.stream()
                .anyMatch(member ->
                        member.getUser().getUserId().equals(userId));

        if (!isMember) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User is not a member of this event");
        }

        BigDecimal totalPaid = BigDecimal.ZERO;
        BigDecimal totalShare = BigDecimal.ZERO;

        List<Expense> expenses = expenseRepository.findAll();

        for (Expense expense : expenses) {

            if (!expense.getEvent().getEventId().equals(eventId)) {
                continue;
            }

            if (expense.getPaidBy().getUserId().equals(userId)) {
                totalPaid = totalPaid.add(expense.getAmount());
            }

            List<ExpenseSplit> splits =
                    expenseSplitRepository.findByExpense_ExpenseId(
                            expense.getExpenseId());

            for (ExpenseSplit split : splits) {

                if (split.getUser().getUserId().equals(userId)) {
                    totalShare = totalShare.add(split.getShareAmount());
                }
            }
        }

        BigDecimal balance = totalPaid.subtract(totalShare);

        String balanceStatus;

        if (balance.compareTo(BigDecimal.ZERO) > 0) {
            balanceStatus = "GETS_BACK";
        } else if (balance.compareTo(BigDecimal.ZERO) < 0) {
            balanceStatus = "OWES";
        } else {
            balanceStatus = "SETTLED";
        }

        UserBalanceResponseDTO response = new UserBalanceResponseDTO();

        response.setUserId(user.getUserId());
        response.setUserName(user.getFullName());
        response.setEventId(event.getEventId());
        response.setTotalPaid(totalPaid);
        response.setTotalShare(totalShare);
        response.setBalance(balance);
        response.setBalanceStatus(balanceStatus);

        return response;
    }

    // --------------------------------------------------
    // RESPONSE DTO CONVERSION METHODS
    // --------------------------------------------------

    private ExpenseResponseDTO convertToExpenseResponse(Expense expense) {

        ExpenseResponseDTO dto = new ExpenseResponseDTO();

        dto.setExpenseId(expense.getExpenseId());
        dto.setEventId(expense.getEvent().getEventId());
        dto.setPaidBy(expense.getPaidBy().getUserId());
        dto.setCategoryId(expense.getCategory().getCategoryId());
        dto.setDescription(expense.getDescription());
        dto.setAmount(expense.getAmount());
        dto.setExpenseDate(expense.getExpenseDate());

        return dto;
    }

    private ExpenseSplitResponseDTO convertToSplitResponse(
            ExpenseSplit split) {

        ExpenseSplitResponseDTO dto = new ExpenseSplitResponseDTO();

        dto.setSplitId(split.getSplitId());
        dto.setExpenseId(split.getExpense().getExpenseId());
        dto.setUserId(split.getUser().getUserId());
        dto.setShareAmount(split.getShareAmount());

        return dto;
    }
}
