package com.shreyasnandurkar.TicketingSystem.controller;

import com.shreyasnandurkar.TicketingSystem.dto.CommentRequestDto;
import com.shreyasnandurkar.TicketingSystem.entity.Comment;
import com.shreyasnandurkar.TicketingSystem.service.CommentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/tickets/{ticketId}/comments")
public class CommentController {

    private final CommentService commentService;

    CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<Comment> addComment(@PathVariable UUID ticketId,@RequestBody CommentRequestDto dto){
        return ResponseEntity.ok(commentService.addComment(ticketId, dto));
    }

    @GetMapping
    public ResponseEntity<Iterable<Comment>> getAllComments(@PathVariable UUID ticketId){
        return ResponseEntity.ok(commentService.getAllComments(ticketId));
    }
}
