package com.shreyasnandurkar.TicketingSystem.service;

import com.shreyasnandurkar.TicketingSystem.dto.TicketRequestDto;
import com.shreyasnandurkar.TicketingSystem.entity.TickerStatus;
import com.shreyasnandurkar.TicketingSystem.entity.Ticket;
import com.shreyasnandurkar.TicketingSystem.entity.User;
import com.shreyasnandurkar.TicketingSystem.repository.TicketRepository;
import com.shreyasnandurkar.TicketingSystem.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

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
                .status(TickerStatus.OPEN)
                .user(user)
                .build();

        return ticketRepository.save(ticket);
    }

    public List<Ticket> getAllTickets() throws Exception {
        String username = Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new Exception("User not found with username: " + username));

        return ticketRepository.findByUser(user);
    }
}
