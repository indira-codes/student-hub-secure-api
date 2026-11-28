package com.student.service;

import com.student.dto.request.AdminLoginRequest;
import com.student.dto.request.AdminRegisterRequest;
import com.student.dto.response.AdminRegisterResponse;
import com.student.dto.response.AuthResponse;

public interface AdminService {

    AdminRegisterResponse register(AdminRegisterRequest request);

    AuthResponse login(AdminLoginRequest request);
}