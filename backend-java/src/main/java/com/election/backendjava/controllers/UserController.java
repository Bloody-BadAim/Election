package com.election.backendjava.controllers;

import com.election.backendjava.models.user.EBanPeriod;
import com.election.backendjava.models.user.ERole;
import com.election.backendjava.models.user.User;
import com.election.backendjava.payload.request.EditUserRequest;
import com.election.backendjava.payload.response.MessageResponse;
import com.election.backendjava.repositories.election.RoleRepository;
import com.election.backendjava.repositories.user.UserRepository;
import com.election.backendjava.services.user.UserServices;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/user")
@Tag(name = "User Controller", description = "Handles user-related operations such as role management, banning, and editing user details.")
public class UserController {

    private final UserRepository userRepository;
    private final UserServices userServices;

    public UserController(UserRepository userRepository, UserServices userServices, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.userServices = userServices;
    }

    @Operation(summary = "Get Users by Role", description = "Fetches all users with a specific role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Users fetched successfully."),
            @ApiResponse(responseCode = "403", description = "Access denied.")
    })
    @GetMapping("/findAll/{userRole}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<?> getAllUsersByRole(
            @Parameter(description = "The role of the users to fetch.", required = true) @PathVariable String userRole) {
        ERole role = ERole.valueOf(userRole.toUpperCase());
        List<User> users = userRepository.findAllByRoles_Name(role);
        return ResponseEntity.ok(users);
    }

    @Operation(summary = "Get User Details", description = "Fetches the details of the currently authenticated user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User details fetched successfully."),
            @ApiResponse(responseCode = "403", description = "Access denied.")
    })
    @GetMapping("/getDetails")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getUserDetails() {
        User user = userServices.getUserFromAuthentication();
        return ResponseEntity.ok(userServices.getUserWithComments(user.getUserId()));
    }

    @Operation(summary = "Promote User to Admin", description = "Promotes a user to an admin role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User promoted to admin successfully."),
            @ApiResponse(responseCode = "404", description = "User not found.")
    })
    @PostMapping("/add/admin/{userId}")
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<?> addAdmin(
            @Parameter(description = "The ID of the user to promote.", required = true) @PathVariable Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        userServices.addAdmin(userId);
        return ResponseEntity.ok(new MessageResponse("Admin added Successfully"));
    }

    @Operation(summary = "Demote Admin to User", description = "Demotes an admin to a regular user role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Admin demoted successfully."),
            @ApiResponse(responseCode = "404", description = "User not found.")
    })
    @PostMapping("/demote/admin/{userId}")
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<?> deleteAdmin(
            @Parameter(description = "The ID of the admin to demote.", required = true) @PathVariable Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        userServices.demoteAdminToUser(userId);
        return ResponseEntity.ok(new MessageResponse("Admin deleted Successfully"));
    }

    @Operation(summary = "Disable User", description = "Disables a user account.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User disabled successfully."),
            @ApiResponse(responseCode = "404", description = "User not found.")
    })
    @PostMapping("/disable/{userId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<?> deleteUser(
            @Parameter(description = "The ID of the user to disable.", required = true) @PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.setActive(false);
        userRepository.save(user);
        return ResponseEntity.ok(new MessageResponse("User disabled successfully"));
    }

    @Operation(summary = "Ban User", description = "Bans a user for a specific period based on their ban count.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User banned successfully."),
            @ApiResponse(responseCode = "404", description = "User not found.")
    })
    @PostMapping("/ban/{userId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<?> banUser(
            @Parameter(description = "The ID of the user to ban.", required = true) @PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        int banAmount = user.getBanCount();
        EBanPeriod banPeriod = EBanPeriod.getNextPeriod(banAmount);

        try {
            userServices.banUser(userId, LocalDateTime.now().plusDays(banPeriod.getDays()));
            return ResponseEntity.ok(new MessageResponse("User banned successfully"));
        } catch (Exception e) {
            return ResponseEntity.ok(new MessageResponse("An error occurred while banning the user"));
        }
    }

    @Operation(summary = "Unban User", description = "Removes a ban from a user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User unbanned successfully."),
            @ApiResponse(responseCode = "400", description = "Error occurred while unbanning the user.")
    })
    @PutMapping("/unban/{userId}")
    public ResponseEntity<?> unbanUser(
            @Parameter(description = "The ID of the user to unban.", required = true) @PathVariable Long userId) {
        if (userServices.unbanUser(userId)) {
            return ResponseEntity.ok(new MessageResponse("User unbanned successfully"));
        } else {
            return ResponseEntity.badRequest().body(new MessageResponse("An error occurred while unbanning the user"));
        }
    }

    @Operation(summary = "Edit User", description = "Updates user details.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User updated successfully."),
            @ApiResponse(responseCode = "400", description = "Error occurred while updating the user.")
    })
    @PutMapping("/edit")
    public ResponseEntity<?> editUser(
            @Parameter(description = "User details to update.", required = true) @RequestBody EditUserRequest e) {
        return userServices.updateUserById(
                e.getUserId(),
                e.getUsername(),
                e.getEmail(),
                e.getName(),
                e.getRegion());
    }
}
