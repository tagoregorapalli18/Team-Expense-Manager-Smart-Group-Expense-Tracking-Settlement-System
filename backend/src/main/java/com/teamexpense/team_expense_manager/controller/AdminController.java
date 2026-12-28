
package com.teamexpense.team_expense_manager.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/dashboard")
    public Map<String, String> getAdminDashboard() {

        return Map.of(
            "message", "Welcome to Admin Dashboard",
            "access", "ADMIN"
        );
    }
}
