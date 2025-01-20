package com.election.backendjava.controllers;

import com.election.backendjava.services.user.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import com.election.backendjava.payload.request.LoginRequest;
import com.election.backendjava.payload.request.RegisterRequest;
import com.election.backendjava.payload.response.MessageResponse;

@SuppressWarnings("DuplicatedCode")
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication Controller", description = "Handles user authentication and authorization processes")
public class AuthController {
    private final AuthService authService;

    private AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Authenticate User", description = "Authenticates a user based on provided credentials")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Authentication successful"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(
            @Parameter(description = "The login credentials of the user", required = true)
            @Valid @RequestBody LoginRequest loginRequest,
            @Parameter(description = "HTTP response to set cookies or headers") HttpServletResponse response) {
        return authService.authenticateUser(loginRequest, response);
    }

    @Operation(summary = "Register User", description = "Registers a new user in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid registration details")
    })
    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(
            @Parameter(description = "The registration details of the new user", required = true)
            @Valid @RequestBody RegisterRequest signUpRequest,
            @Parameter(description = "HTTP response to set cookies or headers") HttpServletResponse response) {
        return authService.registerUser(signUpRequest, response);
    }

    @Operation(summary = "Logout User", description = "Logs out the current user by clearing their security context")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logout successful")
    })
    @PostMapping("/logout")
    public ResponseEntity<?> signOut(
            @Parameter(description = "HTTP response to handle logout-specific actions") HttpServletResponse response) {
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(new MessageResponse("Signed out successfully!"));
    }
}
