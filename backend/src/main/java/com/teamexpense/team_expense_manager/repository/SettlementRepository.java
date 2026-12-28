
package com.teamexpense.team_expense_manager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.teamexpense.team_expense_manager.entity.Settlement;

@Repository
public interface SettlementRepository
        extends JpaRepository<Settlement, Long> {

    List<Settlement> findByEvent_EventId(Long eventId);
}
