package com.teamexpense.team_expense_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.teamexpense.team_expense_manager.entity.Event;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

}