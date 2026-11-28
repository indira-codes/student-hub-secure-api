package com.student.service.impl;

import com.student.dto.request.AdminLoginRequest;
import com.student.dto.request.AdminRegisterRequest;
import com.student.dto.response.AdminRegisterResponse;
import com.student.dto.response.AuthResponse;
import com.student.entity.Admin;
import com.student.exception.AdminAlreadyExistsException;
import com.student.repository.AdminRepository;
import com.student.security.CustomAdminDetailsService;
import com.student.security.JwtService;
import com.student.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomAdminDetailsService adminDetailsService;

    @Override
    public AdminRegisterResponse register(AdminRegisterRequest request) {

        if (adminRepository.existsByUsername(request.getUsername())) {
            throw new AdminAlreadyExistsException(
                    "Admin already exists with username: " + request.getUsername());
        }

        if (adminRepository.existsByEmail(request.getEmail())) {
            throw new AdminAlreadyExistsException(
                    "Admin already exists with email: " + request.getEmail());
        }

        Admin admin = Admin.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("ADMIN")
                .build();

        adminRepository.save(admin);

        return AdminRegisterResponse.builder()
                .message("Admin registered successfully")
                .username(admin.getUsername())
                .email(admin.getEmail())
                .role(admin.getRole())
                .build();
    }

    @Override
    public AuthResponse login(AdminLoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        UserDetails userDetails = adminDetailsService.loadUserByUsername(request.getUsername());
        String token = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .username(userDetails.getUsername())
                .role(userDetails.getAuthorities().iterator().next().getAuthority())
                .expiresIn(jwtService.getJwtExpirationMs())
                .build();
    }
}