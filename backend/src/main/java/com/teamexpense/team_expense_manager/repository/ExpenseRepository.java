
package com.teamexpense.team_expense_manager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.teamexpense.team_expense_manager.entity.Expense;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // Find all expenses belonging to a particular event
    List<Expense> findByEvent_EventId(Long eventId);

    // Find expenses paid by a particular user
    List<Expense> findByPaidBy_UserId(Long userId);

    // Find expenses belonging to a particular category
    List<Expense> findByCategory_CategoryId(Long categoryId);

}
