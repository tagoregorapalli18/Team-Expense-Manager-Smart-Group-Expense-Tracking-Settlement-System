package com.teamexpense.team_expense_manager.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.teamexpense.team_expense_manager.dto.LoginRequestDTO;
import com.teamexpense.team_expense_manager.dto.LoginResponseDTO;
import com.teamexpense.team_expense_manager.dto.UserRequestDTO;
import com.teamexpense.team_expense_manager.dto.UserResponseDTO;
import com.teamexpense.team_expense_manager.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Register User
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> registerUser(
            @Valid @RequestBody UserRequestDTO request) {

        UserResponseDTO response = userService.registerUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Login User

@PostMapping("/login")
public ResponseEntity<LoginResponseDTO> loginUser(
        @Valid @RequestBody LoginRequestDTO request) {

    LoginResponseDTO response = userService.loginUser(request);

    return ResponseEntity.ok(response);
}


    // Get All Users
    @GetMapping
    public List<UserResponseDTO> getAllUsers() {
        return userService.getAllUsers();
    }

    // Get User By ID
    @GetMapping("/{id}")
    public UserResponseDTO getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    // Get User Count
    @GetMapping("/count")
    public long getUserCount() {
        return userService.getUserCount();
    }
}