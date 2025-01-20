package com.election.backendjava.controllers.elections;
import com.election.backendjava.controllers.UserController;
import com.election.backendjava.models.user.ERole;
import com.election.backendjava.models.user.User;
import com.election.backendjava.repositories.user.UserRepository;
import com.election.backendjava.services.user.UserServices;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserServices userServices;

    @InjectMocks
    private UserController userController;

    @Test
    void testGetAllUsersByRole() {
        User user1 = new User("user1", "user1@example.com", "User One", "Region1", "password1");
        user1.setUserId(1L);

        User user2 = new User("user2", "user2@example.com", "User Two", "Region2", "password2");
        user2.setUserId(2L);

        List<User> mockUsers = Arrays.asList(user1, user2);

        // Ensure the correct ERole is used
        when(userRepository.findAllByRoles_Name(ERole.ROLE_USER)).thenReturn(mockUsers);

        ResponseEntity<?> response = userController.getAllUsersByRole("ROLE_USER");

        @SuppressWarnings("unchecked")
        List<User> result = (List<User>) response.getBody();

        assert result != null;
        assertEquals(2, result.size());
        assertEquals("user1", result.get(0).getUsername());
        assertEquals("user2", result.get(1).getUsername());
    }

}
