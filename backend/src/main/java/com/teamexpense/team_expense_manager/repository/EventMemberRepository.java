
package com.teamexpense.team_expense_manager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.teamexpense.team_expense_manager.entity.EventMember;
import com.teamexpense.team_expense_manager.entity.EventMemberId;

@Repository
public interface EventMemberRepository
        extends JpaRepository<EventMember, EventMemberId> {

    List<EventMember> findByEvent_EventId(Long eventId);
}
