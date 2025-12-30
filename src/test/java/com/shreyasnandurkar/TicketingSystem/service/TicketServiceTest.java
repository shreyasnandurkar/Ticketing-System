package com.shreyasnandurkar.TicketingSystem.service;

import com.shreyasnandurkar.TicketingSystem.dto.TicketRequestDto;
import com.shreyasnandurkar.TicketingSystem.entity.*;
import com.shreyasnandurkar.TicketingSystem.event.TicketCreatedEvent;
import com.shreyasnandurkar.TicketingSystem.repository.TicketRepository;
import com.shreyasnandurkar.TicketingSystem.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private TicketService ticketService;

    private void mockAuthenticatedUser(String username){
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(username);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);

        SecurityContextHolder.setContext(securityContext);
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createTicket_shouldCreateTicketAndPublishEvent() {
        mockAuthenticatedUser("alice");

        User user = User.builder()
                .id(UUID.randomUUID())
                .username("Alice")
                .role(Role.USER)
                .build();

        TicketRequestDto dto = new TicketRequestDto("Login Issue", "My laptop is not logging in", Priority.HIGH);

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));

        Ticket ticket = ticketService.createTicket(dto);

        assertEquals("Login Issue", ticket.getTitle());
        assertEquals(TicketStatus.OPEN, ticket.getStatus());
        assertEquals(user, ticket.getUser());

        verify(ticketRepository).save(any(Ticket.class));
        verify(eventPublisher).publishEvent(any(TicketCreatedEvent.class));
    }

    @Test
    void createTicket_shouldThrowIfUserNotFound() {
        mockAuthenticatedUser("ghost");
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class,
                () -> ticketService.createTicket(
                        new TicketRequestDto("T","D",Priority.LOW)
                )
        );

        verify(ticketRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void getAllTickets_adminGetsAllTickets() throws Exception {
        mockAuthenticatedUser("admin");

        User admin = User.builder()
                .username("admin")
                .role(Role.ADMIN)
                .build();

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(ticketRepository.findAll()).thenReturn(List.of(new Ticket(), new Ticket()));
        List<Ticket> result = ticketService.getAllTickets();

        assertEquals(2, result.size());
        verify(ticketRepository).findAll();
    }

    @Test
    void getAllTickets_agentGetsAssignableTickets() throws Exception {
        mockAuthenticatedUser("agent");

        User agent = User.builder()
                .username("agent")
                .role(Role.SUPPORT_AGENT)
                .build();

        when(userRepository.findByUsername("agent")).thenReturn(Optional.of(agent));
        when(ticketRepository.findByAssigneeOrAssigneeIsNull(agent)).thenReturn(List.of(new Ticket()));
        List<Ticket> result = ticketService.getAllTickets();

        assertEquals(1, result.size());
        verify(ticketRepository).findByAssigneeOrAssigneeIsNull(agent);
    }

    @Test
    void getAllTickets_userGetsOwnTickets() throws Exception {
        mockAuthenticatedUser("user");

        User user = User.builder()
                .username("user")
                .role(Role.USER)
                .build();

        when(userRepository.findByUsername("user")).thenReturn(Optional.of(user));
        when(ticketRepository.findByUser(user)).thenReturn(List.of(new Ticket()));

        List<Ticket> result = ticketService.getAllTickets();

        assertEquals(1, result.size());
        verify(ticketRepository).findByUser(user);
    }

    @Test
    void updateTicketStatus_userCannotUpdate() {
        mockAuthenticatedUser("user");

        User user = User.builder()
                .username("user")
                .role(Role.USER)
                .build();

        Ticket ticket = new Ticket();

        when(userRepository.findByUsername("user")).thenReturn(Optional.of(user));
        when(ticketRepository.findById(any())).thenReturn(Optional.of(ticket));

        assertThrows(RuntimeException.class,
                () -> ticketService.updateTicketStatus(
                        UUID.randomUUID(),
                        TicketStatus.RESOLVED
                )
        );
    }

    @Test
    void claimTicket_nonAgentFails() {
        mockAuthenticatedUser("user");

        User user = User.builder()
                .username("user")
                .role(Role.USER)
                .build();

        when(userRepository.findByUsername("user")).thenReturn(Optional.of(user));

        assertThrows(RuntimeException.class,
                () -> ticketService.claimTicket(UUID.randomUUID())
        );
    }

    @Test
    void claimTicket_agentClaimsSuccessfully() {
        mockAuthenticatedUser("agent");

        User agent = User.builder()
                .username("agent")
                .role(Role.SUPPORT_AGENT)
                .build();

        Ticket ticket = new Ticket();
        ticket.setAssignee(null);

        when(userRepository.findByUsername("agent")).thenReturn(Optional.of(agent));
        when(ticketRepository.findById(any())).thenReturn(Optional.of(ticket));
        when(ticketRepository.save(ticket)).thenReturn(ticket);

        Ticket result = ticketService.claimTicket(UUID.randomUUID());

        assertEquals(agent, result.getAssignee());
        assertEquals(TicketStatus.IN_PROGRESS, result.getStatus());
    }


    @Test
    void claimTicket_alreadyClaimedFails() {
        mockAuthenticatedUser("agent");

        User agent = User.builder()
                .username("agent")
                .role(Role.SUPPORT_AGENT)
                .build();

        Ticket ticket = new Ticket();
        ticket.setAssignee(new User());

        when(userRepository.findByUsername("agent")).thenReturn(Optional.of(agent));
        when(ticketRepository.findById(any())).thenReturn(Optional.of(ticket));

        assertThrows(RuntimeException.class,
                () -> ticketService.claimTicket(UUID.randomUUID())
        );
    }

    @Test
    void assignTicket_onlySupportAgentAllowed() {
        User user = User.builder()
                .role(Role.USER)
                .build();

        when(userRepository.findByUsername("u")).thenReturn(Optional.of(user));

        when(ticketRepository.findById(any())).thenReturn(Optional.of(new Ticket()));

        assertThrows(RuntimeException.class,
                () -> ticketService.assignTicket(
                        UUID.randomUUID(),
                        "u"
                )
        );
    }

    @Test
    void searchTickets_userGetsUserFilteredSpec() throws Exception {
        mockAuthenticatedUser("user");

        User user = User.builder()
                .id(UUID.randomUUID())
                .username("user")
                .role(Role.USER)
                .build();

        when(userRepository.findByUsername("user")).thenReturn(Optional.of(user));
        when(ticketRepository.findAll(ArgumentMatchers.<Specification<Ticket>>any())).thenReturn(List.of(new Ticket()));

        List<Ticket> result = ticketService.searchTickets(
                "OPEN", "HIGH", "login"
        );

        assertEquals(1, result.size());
        verify(ticketRepository).findAll(ArgumentMatchers.<Specification<Ticket>>any());
    }


}
