# 🎓 Student Management System

A production-ready **Spring Boot REST API** for managing student records, secured with **JWT Authentication** and **role-based access control (ADMIN only)**.

![Java](https://img.shields.io/badge/Java-25-orange?style=flat-square)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-brightgreen?style=flat-square)
![Spring Security](https://img.shields.io/badge/Spring%20Security-7.x-blue?style=flat-square)
![JWT](https://img.shields.io/badge/JWT-jjwt%200.12.6-purple?style=flat-square)
![MySQL](https://img.shields.io/badge/MySQL-8.x-blue?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)

---

## 📌 Table of Contents

- [Overview](#-overview)
- [Tech Stack](#-tech-stack)
- [Architecture](#-architecture)
- [Authentication Flow](#-authentication-flow)
- [Database Schema](#-database-schema)
- [API Endpoints](#-api-endpoints)
- [Project Structure](#-project-structure)
- [Setup & Installation](#-setup--installation)
- [Configuration](#-configuration)
- [Postman Testing Guide](#-postman-testing-guide)
- [Error Handling](#-error-handling)
- [Security Notes](#-security-notes)

---

## 🔍 Overview

This project provides a secure backend for a **Student Management System** where:

- **Only ADMIN users** can access the system.
- Admins **self-register** via a public API (no default/hardcoded accounts).
- Passwords are hashed using **BCrypt**.
- Authentication is **stateless** using **JWT tokens**.
- Full **CRUD** operations for students.
- Clean layered architecture: Controller → Service → Repository → Entity.
- DTO pattern with **Bean Validation** for request/response separation.

---

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.1.2 |
| Security | Spring Security 7.x + JWT (jjwt 0.12.6) |
| Persistence | Spring Data JPA (Hibernate) |
| Database | MySQL 8.x |
| Validation | Jakarta Bean Validation |
| Build Tool | Maven |
| Utility | Lombok |

---

## 🏗 Architecture

```mermaid
graph TB
    Client[Client / Postman]
    Filter[JwtAuthenticationFilter]
    Security[SecurityConfig]
    Controller[Controllers]
    Service[Services]
    Repo[Repositories]
    DB[(MySQL Database)]

    Client -->|HTTP Request + Bearer Token| Security
    Security --> Filter
    Filter -->|Valid Token| Controller
    Filter -->|Public /api/auth/**| Controller
    Controller --> Service
    Service --> Repo
    Repo --> DB
    DB --> Repo
    Repo --> Service
    Service --> Controller
    Controller -->|JSON Response| Client
```


# 🔐 Admin Authentication System

A secure Admin Authentication System built using **Java, Spring Boot, Spring Security, MySQL, BCrypt Password Encoding, and JWT (JSON Web Token)**.

This module provides secure admin registration, login, and authentication-based access to protected APIs.

## 🚀 Authentication Flow

The authentication process consists of three major steps:

1. Admin Registration
2. Admin Login
3. Accessing Protected Resources

## 📌 System Architecture

```mermaid
sequenceDiagram
    autonumber
    actor Admin
    participant API as AdminController
    participant Svc as AdminService
    participant Repo as AdminRepository
    participant DB as MySQL
    participant BC as BCryptEncoder
    participant JWT as JwtService

    Note over Admin,DB: 1. Registration (Public)

    Admin->>API: POST /api/auth/register
    API->>Svc: register(request)
    Svc->>Repo: existsByUsername / existsByEmail
    Repo->>DB: SELECT
    DB-->>Repo: result

    alt Duplicate Found
        Svc-->>API: throw AdminAlreadyExistsException
        API-->>Admin: 409 Conflict
    else Unique
        Svc->>BC: encode(password)
        BC-->>Svc: Hashed Password
        Svc->>Repo: save(admin)
        Repo->>DB: INSERT
        Svc-->>API: AdminRegisterResponse
        API-->>Admin: 201 Created
    end

    Note over Admin,DB: 2. Login (Public)

    Admin->>API: POST /api/auth/login
    API->>Svc: login(request)
    Svc->>Svc: authenticationManager.authenticate()
    Svc->>JWT: generateToken(userDetails)
    JWT-->>Svc: JWT Token
    Svc-->>API: AuthResponse
    API-->>Admin: 200 OK (Token)

    Note over Admin,DB: 3. Protected Resource

    Admin->>API: GET /api/student (Bearer Token)
    API->>JWT: Extract Username + Validate
    JWT-->>API: Valid
    API-->>Admin: 200 OK (Data)
```

## 🔑 1. Admin Registration

**Endpoint:** `POST /api/auth/register`

Registration is a public API. Admins can register without an existing JWT token.

### Working Process

1. Admin sends registration details.
2. AdminController receives the request.
3. AdminService checks whether the username or email already exists.
4. If duplicate data is found, `AdminAlreadyExistsException` is thrown.
5. If the data is unique, BCryptEncoder hashes the password.
6. AdminRepository saves the admin details in MySQL.
7. A successful registration response is returned.

### Possible Responses

| Status Code | Description |
|---|---|
| 201 Created | Registration successful |
| 409 Conflict | Username or email already exists |
| 400 Bad Request | Invalid request data |

## 🔓 2. Admin Login

**Endpoint:** `POST /api/auth/login`

Login is also a public API.

### Working Process

1. Admin submits username and password.
2. AdminController passes the request to AdminService.
3. AuthenticationManager authenticates the credentials.
4. Spring Security loads the admin details.
5. BCrypt compares the submitted password with the stored hashed password.
6. If authentication succeeds, JwtService generates a JWT token.
7. The token is returned to the client.

### Possible Responses

| Status Code | Description |
|---|---|
| 200 OK | Login successful, JWT token returned |
| 401 Unauthorized | Invalid credentials |

## 🛡️ 3. Accessing Protected Resources

**Endpoint:** `GET /api/student`

Protected APIs require a valid JWT token.

### Request Header

```http
Authorization: Bearer <your-jwt-token>
```

### Working Process

1. Client sends a request with the JWT token.
2. JWT authentication filter extracts the token.
3. JwtService extracts the username from the token.
4. Token signature and expiration are validated.
5. Spring Security establishes the authenticated user in the SecurityContext.
6. If authentication is successful and the user has the required authority, access is granted.
7. Otherwise, an appropriate authentication or authorization error is returned.

### Possible Responses

| Status Code | Description |
|---|---|
| 200 OK | Access granted |
| 401 Unauthorized | Missing or invalid token |
| 403 Forbidden | Insufficient permissions |

## 🔐 Security Features

- **Spring Security:** Secures application endpoints.
- **BCrypt Password Encoding:** Stores passwords in hashed form.
- **JWT Authentication:** Provides stateless authentication.
- **Duplicate Validation:** Prevents duplicate usernames and emails.
- **Protected APIs:** Restricts access to authenticated users.
- **Exception Handling:** Handles authentication and registration errors.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Programming Language |
| Spring Boot | Backend Framework |
| Spring Security | Application Security |
| Spring Data JPA | Database Operations |
| MySQL | Relational Database |
| BCrypt | Password Hashing |
| JWT | Token-Based Authentication |
| Maven | Dependency Management |
| Postman | API Testing |

## 📂 API Summary

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| GET | `/api/student` | Protected |

## ⚙️ How Authentication Works

**Registration:** Password → BCrypt Encoding → MySQL Database

**Login:** Credentials → AuthenticationManager → JWT Generation

**Authorization:** JWT Token → Validation → SecurityContext → Protected Resource

## 🎯 Project Objective

The objective of this module is to implement a secure, token-based authentication mechanism using Spring Security and JWT. It demonstrates password hashing, user authentication, token generation, and authorization of protected REST APIs.
