package com.shreyasnandurkar.TicketingSystem.service;

import com.shreyasnandurkar.TicketingSystem.dto.CommentRequestDto;
import com.shreyasnandurkar.TicketingSystem.entity.Comment;
import com.shreyasnandurkar.TicketingSystem.entity.Role;
import com.shreyasnandurkar.TicketingSystem.entity.Ticket;
import com.shreyasnandurkar.TicketingSystem.entity.User;
import com.shreyasnandurkar.TicketingSystem.repository.CommentRepository;
import com.shreyasnandurkar.TicketingSystem.repository.TicketRepository;
import com.shreyasnandurkar.TicketingSystem.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class CommentService {
    private static final Logger log = LoggerFactory.getLogger(CommentService.class);

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    CommentService(CommentRepository c, TicketRepository t, UserRepository u) {
        this.commentRepository = c;
        this.ticketRepository = t;
        this.userRepository = u;
    }

    public Comment addComment(UUID ticketId, CommentRequestDto dto){
        String username = Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));

        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow(() -> new RuntimeException("Ticket not found"));

        authorizeCommentAccess(user, ticket);

        Comment comment = new Comment();
        comment.setText(dto.getText());
        comment.setTicket(ticket);
        comment.setUser(user);
        return commentRepository.save(comment);
    }

    public List<Comment> getAllComments(UUID ticketId){
        String username = Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));

        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow(() -> new RuntimeException("Ticket not found"));

        log.debug("JWT username = {}", username);
        log.debug("DB user role = {}", user.getRole());
        log.debug("Ticket owner = {}", ticket.getUser().getUsername());
        log.debug("Ticket assignee = {}", ticket.getAssignee() != null ? ticket.getAssignee().getUsername() : "none");

        authorizeCommentAccess(user, ticket);
        return commentRepository.findByTicket(ticket);
    }

    private void authorizeCommentAccess(User user, Ticket ticket) {
        boolean isOwner = ticket.getUser().getId().equals(user.getId());
        boolean isAssignee = ticket.getAssignee() != null
                && ticket.getAssignee().getId().equals(user.getId());
        boolean isAdmin = user.getRole() == Role.ADMIN;

        if (!isOwner && !isAssignee && !isAdmin) {
            log.warn(
                    "Unauthorized comment access attempt: user={}, ticketId={}",
                    user.getUsername(),
                    ticket.getTicketId()
            );
            throw new RuntimeException("You are not authorized to comment on this ticket");
        }
    }

}
