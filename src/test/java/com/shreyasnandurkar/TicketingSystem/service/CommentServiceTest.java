package com.shreyasnandurkar.TicketingSystem.service;

import com.github.f4b6a3.uuid.UuidCreator;
import com.shreyasnandurkar.TicketingSystem.dto.CommentRequestDto;
import com.shreyasnandurkar.TicketingSystem.entity.Comment;
import com.shreyasnandurkar.TicketingSystem.entity.Role;
import com.shreyasnandurkar.TicketingSystem.entity.Ticket;
import com.shreyasnandurkar.TicketingSystem.entity.User;
import com.shreyasnandurkar.TicketingSystem.repository.CommentRepository;
import com.shreyasnandurkar.TicketingSystem.repository.TicketRepository;
import com.shreyasnandurkar.TicketingSystem.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CommentServiceTest {

    @Mock
    CommentRepository commentRepository;

    @Mock
    TicketRepository ticketRepository;

    @Mock
    UserRepository userRepository;

    @InjectMocks
    CommentService commentService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void mockUser(String username) {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(username);

        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);

        SecurityContextHolder.setContext(ctx);
    }

    @Test
    void addComment_ownerAllowed() {
        UUID ticketId = UuidCreator.getTimeOrderedEpoch();

        User owner = User.builder()
                .id(UUID.randomUUID())
                .username("owner")
                .role(Role.USER)
                .build();

        Ticket ticket = new Ticket();
        ticket.setUser(owner);

        CommentRequestDto dto = new CommentRequestDto();
        dto.setText("Hello");
        mockUser("owner");

        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(owner));
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(commentRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Comment comment = commentService.addComment(ticketId, dto);

        assertEquals("Hello", comment.getText());
        assertEquals(owner, comment.getUser());
    }

    @Test
    void addComment_randomUserDenied() {
        UUID ticketId = UuidCreator.getTimeOrderedEpoch();

        User owner = User.builder().id(UUID.randomUUID()).build();
        User random = User.builder()
                .id(UUID.randomUUID())
                .username("random")
                .role(Role.USER)
                .build();

        Ticket ticket = new Ticket();
        ticket.setUser(owner);

        mockUser("random");

        when(userRepository.findByUsername("random")).thenReturn(Optional.of(random));
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));

        assertThrows(RuntimeException.class,
                () -> commentService.addComment(
                        ticketId,
                        new CommentRequestDto("hi")
                )
        );

        verify(commentRepository, never()).save(any());
    }

    @Test
    void addComment_adminAllowed() {
        UUID ticketId = UuidCreator.getTimeOrderedEpoch();

        User admin = User.builder()
                .id(UUID.randomUUID())
                .role(Role.ADMIN)
                .username("admin")
                .build();

        User ticketOwner = User.builder()
                .id(UUID.randomUUID())
                .username("owner")
                .role(Role.USER)
                .build();

        Ticket ticket = new Ticket();
        ticket.setUser(ticketOwner);

        mockUser("admin");

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(commentRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Comment comment = commentService.addComment(
                ticketId,
                new CommentRequestDto("admin comment")
        );

        assertEquals(admin, comment.getUser());
    }

    @Test
    void getAllComments_assigneeAllowed() {
        UUID ticketId = UuidCreator.getTimeOrderedEpoch();

        User assignee = User.builder()
                .id(UUID.randomUUID())
                .username("agent")
                .role(Role.SUPPORT_AGENT)
                .build();

        User ticketOwner = User.builder()
                .id(UUID.randomUUID())
                .username("owner")
                .role(Role.USER)
                .build();

        Ticket ticket = new Ticket();
        ticket.setUser(ticketOwner);
        ticket.setAssignee(assignee);

        mockUser("agent");

        when(userRepository.findByUsername("agent")).thenReturn(Optional.of(assignee));
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(commentRepository.findByTicket(ticket)).thenReturn(List.of(new Comment()));

        List<Comment> comments = commentService.getAllComments(ticketId);

        assertEquals(1, comments.size());
    }

    @Test
    void getAllComments_randomUserDenied() {
        UUID ticketId = UuidCreator.getTimeOrderedEpoch();

        User random = User.builder()
                .id(UUID.randomUUID())
                .username("random")
                .role(Role.USER)
                .build();

        Ticket ticket = new Ticket();
        ticket.setUser(new User());

        mockUser("random");

        when(userRepository.findByUsername("random")).thenReturn(Optional.of(random));
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));

        assertThrows(RuntimeException.class,
                () -> commentService.getAllComments(ticketId)
        );

        verify(commentRepository, never()).findByTicket(any());
    }
}
