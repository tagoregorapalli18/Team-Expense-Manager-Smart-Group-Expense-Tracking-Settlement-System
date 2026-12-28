package com.teamexpense.team_expense_manager.service;

import org.springframework.stereotype.Service;

@Service
public class ProjectService {

    public String getProjectInfo() {
        return "Team Expense Manager is running!";
    }

    public String getWelcomeMessage(String username) {
        return "Welcome " + username
                + "! Manage your shared expenses easily.";
    }
}