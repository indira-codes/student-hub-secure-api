package com.student.controller;

import com.student.dto.request.AdminLoginRequest;
import com.student.dto.request.AdminRegisterRequest;
import com.student.dto.response.AdminRegisterResponse;
import com.student.dto.response.AuthResponse;
import com.student.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/register")
    public ResponseEntity<AdminRegisterResponse> register(
            @Valid @RequestBody AdminRegisterRequest request) {

        AdminRegisterResponse response = adminService.register(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody AdminLoginRequest request) {

        AuthResponse response = adminService.login(request);
        return ResponseEntity.ok(response);
    }
}