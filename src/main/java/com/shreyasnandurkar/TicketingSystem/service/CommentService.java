package com.shreyasnandurkar.TicketingSystem.service;

import com.shreyasnandurkar.TicketingSystem.dto.CommentRequestDto;
import com.shreyasnandurkar.TicketingSystem.entity.Comment;
import com.shreyasnandurkar.TicketingSystem.entity.Role;
import com.shreyasnandurkar.TicketingSystem.entity.Ticket;
import com.shreyasnandurkar.TicketingSystem.entity.User;
import com.shreyasnandurkar.TicketingSystem.repository.CommentRepository;
import com.shreyasnandurkar.TicketingSystem.repository.TicketRepository;
import com.shreyasnandurkar.TicketingSystem.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class CommentService {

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

        boolean isOwner = ticket.getUser().getId().equals(user.getId());
        boolean isAssignee = ticket.getAssignee() != null && ticket.getAssignee().getId().equals(user.getId());
        boolean isAdmin = user.getRole() == Role.ADMIN;

        if(!isOwner && !isAssignee && !isAdmin)throw new RuntimeException("You are not authorized to comment on this " +
                "ticket");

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

        System.out.println("JWT username = " +
                SecurityContextHolder.getContext().getAuthentication().getName());

        System.out.println("DB user role = " + user.getRole());
        System.out.println("Ticket owner = " + ticket.getUser().getUsername());
        System.out.println("Ticket assignee = " +
                (ticket.getAssignee() != null ? ticket.getAssignee().getUsername() : "none"));


        boolean isOwner = ticket.getUser().getId().equals(user.getId());
        boolean isAssignee = ticket.getAssignee() != null && ticket.getAssignee().getId().equals(user.getId());
        boolean isAdmin = user.getRole() == Role.ADMIN;

        if(!isOwner && !isAssignee && !isAdmin)throw new RuntimeException("You are not authorized to comment on this " +
                "ticket");

        return commentRepository.findByTicket(ticket);
    }
}
