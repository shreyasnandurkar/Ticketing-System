package com.shreyasnandurkar.TicketingSystem.service;

import com.github.f4b6a3.uuid.UuidCreator;
import com.shreyasnandurkar.TicketingSystem.dto.UserRegistrationDTO;
import com.shreyasnandurkar.TicketingSystem.entity.Role;
import com.shreyasnandurkar.TicketingSystem.entity.User;
import com.shreyasnandurkar.TicketingSystem.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUser_successfullyCreatesUserWithEncodedPassword() {
        UserRegistrationDTO dto = new UserRegistrationDTO();
        dto.setUsername("john");
        dto.setEmail("john@mail.com");
        dto.setPassword("plainPassword");

        when(userRepository.findByUsername("john")).thenReturn(Optional.empty());
        when(userRepository.existsByEmail("john@mail.com")).thenReturn(false);
        when(passwordEncoder.encode("plainPassword")).thenReturn("ENCODED");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User user = userService.registerUser(dto);

        assertEquals("john", user.getUsername());
        assertEquals("ENCODED", user.getPassword());
        assertEquals("john@mail.com", user.getEmail());
        assertEquals(Role.USER, user.getRole());

        verify(passwordEncoder).encode("plainPassword");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerUser_throwsIfUsernameExists() {
        UserRegistrationDTO dto = new UserRegistrationDTO();
        dto.setUsername("john");

        when(userRepository.findByUsername("john")).thenReturn(Optional.of(new User()));

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> userService.registerUser(dto)
        );

        assertTrue(ex.getMessage().contains("Username already exists"));

        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void registerUser_throwsIfEmailExists() {
        UserRegistrationDTO dto = new UserRegistrationDTO();
        dto.setUsername("john");
        dto.setEmail("john@mail.com");

        when(userRepository.findByUsername("john")).thenReturn(Optional.empty());
        when(userRepository.existsByEmail("john@mail.com")).thenReturn(true);

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> userService.registerUser(dto)
        );

        assertTrue(ex.getMessage().contains("Email already registered"));

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUserRole_updatesRoleAndSaves() {
        UUID id = UuidCreator.getTimeOrderedEpoch();

        User user = User.builder()
                .id(id)
                .role(Role.USER)
                .build();

        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        User updated = userService.updateUserRole(id, Role.ADMIN);

        assertEquals(Role.ADMIN, updated.getRole());
        verify(userRepository).save(user);
    }

    @Test
    void updateUserRole_throwsIfUserNotFound() {
        UUID id = UuidCreator.getTimeOrderedEpoch();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> userService.updateUserRole(id, Role.ADMIN)
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void getUserById_throwsIfNotFound() {
        UUID id = UUID.randomUUID();

        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> userService.getUserById(id)
        );
    }

}
