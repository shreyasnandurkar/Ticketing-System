package com.shreyasnandurkar.TicketingSystem.service;

import com.shreyasnandurkar.TicketingSystem.dto.TicketRequestDto;
import com.shreyasnandurkar.TicketingSystem.entity.Role;
import com.shreyasnandurkar.TicketingSystem.entity.TicketStatus;
import com.shreyasnandurkar.TicketingSystem.entity.Ticket;
import com.shreyasnandurkar.TicketingSystem.entity.User;
import com.shreyasnandurkar.TicketingSystem.repository.TicketRepository;
import com.shreyasnandurkar.TicketingSystem.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class TicketService {
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public TicketService(TicketRepository ticketRepository, UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    public Ticket createTicket(TicketRequestDto dto){
        String username = Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();

        User user = userRepository.findByUsername(username).orElseThrow(
                () -> new UsernameNotFoundException("User not found with username: " + username)
        );

        Ticket ticket = Ticket.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .priority(dto.getPriority())
                .status(TicketStatus.OPEN)
                .user(user)
                .build();

        return ticketRepository.save(ticket);
    }

    public List<Ticket> getAllTickets() throws Exception {
        String username = Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new Exception("User not found with username: " + username));

        if(user.getRole() == Role.ADMIN)return ticketRepository.findAll();
        else if(user.getRole() == Role.SUPPORT_AGENT)return ticketRepository.findByAssigneeOrAssigneeIsNull(user);
        else return ticketRepository.findByUser(user);
    }

    public Ticket updateTicketStatus(UUID ticketId, TicketStatus newTicketStatus){
        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));

        String username = Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found with username: " + username));

        if(user.getRole() == Role.USER)throw new RuntimeException("User cannot update ticket status");

        ticket.setStatus(newTicketStatus);
        return ticketRepository.save(ticket);
    }

    public Ticket claimTicket(UUID ticketId){
        String username = Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();
        User agent = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("Agent not found " +
                "with username: " + username));
        if(agent.getRole() != Role.SUPPORT_AGENT)throw new RuntimeException("Only support agents can claim tickets");
        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));
        if(ticket.getAssignee() != null)throw new RuntimeException("Ticket already claimed by: " + ticket.getAssignee().getUsername());
        ticket.setAssignee(agent);
        ticket.setStatus(TicketStatus.IN_PROGRESS);
        return ticketRepository.save(ticket);
    }

    public Ticket assignTicket(UUID ticketId, String agentUsername){
        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));
        User agent = userRepository.findByUsername(agentUsername).orElseThrow(() -> new RuntimeException("Agent not found with username: " + agentUsername));

        if(agent.getRole() != Role.SUPPORT_AGENT)throw new RuntimeException( agentUsername +" is not a support agent");

        ticket.setAssignee(agent);
        ticket.setStatus(TicketStatus.IN_PROGRESS);
        return ticketRepository.save(ticket);
    }
}
