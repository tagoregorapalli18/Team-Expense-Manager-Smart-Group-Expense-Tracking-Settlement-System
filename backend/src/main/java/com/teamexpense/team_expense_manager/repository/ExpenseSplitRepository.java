
package com.teamexpense.team_expense_manager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.teamexpense.team_expense_manager.entity.ExpenseSplit;

@Repository
public interface ExpenseSplitRepository
        extends JpaRepository<ExpenseSplit, Long> {

    List<ExpenseSplit> findByExpense_ExpenseId(Long expenseId);
}
