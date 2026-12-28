package com.teamexpense.team_expense_manager.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.teamexpense.team_expense_manager.service.ProjectService;

@RestController
@RequestMapping("/api/project")
public class ProjectController {

    private final ProjectService projectService;

    // Constructor Injection
    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public String getProjectInfo() {
        return projectService.getProjectInfo();
    }

    @GetMapping("/welcome/{username}")
    public String welcomeUser(@PathVariable String username) {
        return projectService.getWelcomeMessage(username);
    }
}