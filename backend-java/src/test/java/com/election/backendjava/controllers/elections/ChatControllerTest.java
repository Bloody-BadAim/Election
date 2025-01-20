package com.election.backendjava.controllers.elections;

import com.election.backendjava.controllers.ChatController;
import com.election.backendjava.dto.CommentDTO;
import com.election.backendjava.models.form.Comment;
import com.election.backendjava.models.user.User;
import com.election.backendjava.repositories.form.CommentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ChatControllerTest {

    @InjectMocks
    private ChatController chatController;

    @Mock
    private CommentRepository commentRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllComments() {
        // Arrange
        List<Comment> comments = new ArrayList<>();
        Comment comment = new Comment();
        comment.setCommentId(1);
        comment.setCommentText("This is a test comment");
        comment.setCommentTitle("Test Title");
        comment.setCreatedAt(LocalDateTime.now());

        User user = new User();
        user.setUserId(1L);
        user.setUsername("testuser");
        comment.setUser(user);

        comments.add(comment);

        Page<Comment> commentPage = new PageImpl<>(comments);
        when(commentRepository.findAll(any(Pageable.class))).thenReturn(commentPage);

        // Act
        ResponseEntity<Page<CommentDTO>> response = chatController.getAllComments(0, 10);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().getContent().size());
        assertEquals("This is a test comment", response.getBody().getContent().get(0).getCommentText());
        assertEquals("testuser", response.getBody().getContent().get(0).getUserName());
    }
}
