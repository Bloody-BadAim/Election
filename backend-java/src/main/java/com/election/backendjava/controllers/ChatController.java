package com.election.backendjava.controllers;

import com.election.backendjava.dto.CommentDTO;
import com.election.backendjava.dto.ReplyDTO;
import com.election.backendjava.models.form.Comment;
import com.election.backendjava.models.form.Reply;
import com.election.backendjava.models.form.Topic;
import com.election.backendjava.models.user.User;
import com.election.backendjava.payload.request.CommentRequest;
import com.election.backendjava.payload.request.ReplyRequest;
import com.election.backendjava.repositories.form.CommentRepository;
import com.election.backendjava.repositories.form.ReplyRepository;
import com.election.backendjava.repositories.form.TopicRepository;
import com.election.backendjava.repositories.user.UserRepository;
import com.election.backendjava.security.services.UserDetailsImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/chat")
@Tag(name = "Chat Controller", description = "Manages comments, replies, and topics in the forum.")
public class ChatController {

    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final ReplyRepository replyRepository;
    private final TopicRepository topicRepository;

    public ChatController(UserRepository userRepository, CommentRepository commentRepository, ReplyRepository replyRepository, TopicRepository topicRepository) {
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
        this.replyRepository = replyRepository;
        this.topicRepository = topicRepository;
    }

    @Operation(summary = "Get All Comments", description = "Fetches all comments with pagination.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comments retrieved successfully.")
    })
    @GetMapping("/comments")
    public ResponseEntity<Page<CommentDTO>> getAllComments(
            @Parameter(description = "Page number for pagination.", required = false) @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page.", required = false) @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Comment> comments = commentRepository.findAll(pageable);

        Page<CommentDTO> commentDTOs = comments.map(comment -> {
            CommentDTO commentDTO = new CommentDTO();
            commentDTO.setCommentId(comment.getCommentId());
            commentDTO.setCommentText(comment.getCommentText());
            commentDTO.setCommentTitle(comment.getCommentTitle());
            commentDTO.setCreatedAt(comment.getCreatedAt());
            commentDTO.setUserName(comment.getUser().getUsername());
            commentDTO.setUserId(comment.getUser().getUserId());
            commentDTO.setReplies(comment.getReplies().stream()
                    .filter(reply -> reply.getParentReply() == null)
                    .map(this::mapReply)
                    .toList());
            return commentDTO;
        });

        return ResponseEntity.ok(commentDTOs);
    }

    private ReplyDTO mapReply(Reply reply) {
        ReplyDTO replyDTO = new ReplyDTO();
        replyDTO.setReplyId(reply.getReplyId());
        replyDTO.setReplyText(reply.getReplyText());
        replyDTO.setCreatedAt(reply.getCreatedAt());
        replyDTO.setUserName(reply.getUser().getUsername());
        replyDTO.setUserId(reply.getUser().getUserId());
        replyDTO.setChildReplies(reply.getChildReplies().stream()
                .map(this::mapReply)
                .toList());
        return replyDTO;
    }

    @Operation(summary = "Get Current User", description = "Fetches details of the currently authenticated user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User details retrieved successfully."),
            @ApiResponse(responseCode = "401", description = "User not authenticated.")
    })
    @GetMapping("/user/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetailsImpl)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
        }

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        return ResponseEntity.ok(user);
    }

    @Operation(summary = "Add Comment to Topic", description = "Adds a comment to a specific topic.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comment added successfully."),
            @ApiResponse(responseCode = "404", description = "Topic not found.")
    })
    @PostMapping("/topic/{topicId}/comment/post")
    public ResponseEntity<?> addComment(
            @Parameter(description = "ID of the topic.", required = true) @PathVariable Long topicId,
            @Parameter(description = "Comment details.", required = true) @RequestBody CommentRequest commentRequest) {
        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic not found"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication.getPrincipal() instanceof UserDetailsImpl)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid user authentication");
        }

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Comment comment = new Comment();
        comment.setCommentText(commentRequest.getCommentText());
        comment.setCommentTitle(commentRequest.getTitle());
        comment.setUser(user);
        comment.setTopic(topic);

        Comment savedComment = commentRepository.save(comment);

        return ResponseEntity.ok(savedComment);
    }

    @Operation(summary = "Add Reply to Comment", description = "Adds a reply to a specific comment.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reply added successfully."),
            @ApiResponse(responseCode = "404", description = "Comment not found.")
    })
    @PostMapping("/comment/{commentId}/reply/post")
    public ResponseEntity<?> addReply(
            @Parameter(description = "ID of the comment.", required = true) @PathVariable Long commentId,
            @Parameter(description = "Reply details.", required = true) @RequestBody ReplyRequest replyRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found"));

        Reply reply = new Reply();
        reply.setReplyText(replyRequest.getReplyText());
        reply.setComment(comment);
        reply.setUser(user);
        Reply savedReply = replyRepository.save(reply);

        return ResponseEntity.ok(savedReply);
    }
}
