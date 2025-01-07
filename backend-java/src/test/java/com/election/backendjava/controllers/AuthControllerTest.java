package com.election.backendjava.controllers;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import com.election.backendjava.models.user.*;
import com.election.backendjava.payload.request.LoginRequest;
import com.election.backendjava.payload.request.RegisterRequest;
import com.election.backendjava.payload.response.JwtResponse;
import com.election.backendjava.payload.response.MessageResponse;
import com.election.backendjava.repositories.user.UserRepository;
import com.election.backendjava.repositories.election.RoleRepository;
import com.election.backendjava.security.jwt.JwtUtils;
import com.election.backendjava.security.services.UserDetailsImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

public class AuthControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testAuthenticateUser_Success() {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testUser");
        loginRequest.setPassword("testPassword");

        Authentication authentication = mock(Authentication.class);
        UserDetailsImpl userDetails = new UserDetailsImpl(1L, "testUser", "testUser@example.com", "testPassword", false, new ArrayList<>());

        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(jwtUtils.generateJwtToken(authentication)).thenReturn("testJwt");
        when(userRepository.findById(userDetails.getId())).thenReturn(Optional.of(new User()));

        // Act
        ResponseEntity<?> response = authController.authenticateUser(loginRequest, null);

        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        JwtResponse jwtResponse = (JwtResponse) response.getBody();
        assertNotNull(jwtResponse);
        assertEquals("testJwt", jwtResponse.getToken());
        assertEquals("testUser", jwtResponse.getUsername());
    }

    @Test
    public void testRegisterUser_Success() {
        // Arrange
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("newUser");
        registerRequest.setEmail("newUser@example.com");
        registerRequest.setPassword("StrongPassword!1");
        registerRequest.setRole(Set.of("user"));

        UserDetailsImpl userDetails = new UserDetailsImpl(1L, "newUser", "newUser@example.com", "StrongPassword!1", false, new ArrayList<>());

        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);

        when(userRepository.existsByUsername("newUser")).thenReturn(false);
        when(userRepository.existsByEmail("newUser@example.com")).thenReturn(false);
        when(roleRepository.findByName(ERole.ROLE_USER)).thenReturn(Optional.of(new Role(ERole.ROLE_USER)));
        when(jwtUtils.generateJwtToken(authentication)).thenReturn("testJwt");

        // Act
        ResponseEntity<?> response = authController.registerUser(registerRequest, null);

        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        JwtResponse jwtResponse = (JwtResponse) response.getBody();
        assertNotNull(jwtResponse);
        assertEquals("testJwt", jwtResponse.getToken());
        assertEquals("newUser", jwtResponse.getUsername());
    }

    @Test
    public void testSignOut_Success() {
        // Act
        ResponseEntity<?> response = authController.signOut(null);

        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        MessageResponse messageResponse = (MessageResponse) response.getBody();
        assertNotNull(messageResponse);
        assertEquals("Signed out successfully!", messageResponse.getMessage());
    }

    @Test
    public void testAuthenticateUser_BannedUser() {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("bannedUser");
        loginRequest.setPassword("testPassword");

        Authentication authentication = mock(Authentication.class);
        UserDetailsImpl userDetails = new UserDetailsImpl(2L, "bannedUser", "bannedUser@example.com", "testPassword", true, new ArrayList<>());

        User bannedUser = new User();
        bannedUser.setUserId(2L);
        bannedUser.setUsername("bannedUser");
        bannedUser.setBanned(true);

        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userRepository.findById(userDetails.getId())).thenReturn(Optional.of(bannedUser));

        // Act
        ResponseEntity<?> response = authController.authenticateUser(loginRequest, null);

        // Assert
        assertNotNull(response);
        assertEquals(403, response.getStatusCodeValue());
        MessageResponse messageResponse = (MessageResponse) response.getBody();
        assertNotNull(messageResponse);
        assertEquals("User is banned", messageResponse.getMessage());
    }
}
