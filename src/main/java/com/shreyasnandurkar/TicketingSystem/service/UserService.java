package com.shreyasnandurkar.TicketingSystem.service;

import com.shreyasnandurkar.TicketingSystem.dto.UserRegistrationDTO;
import com.shreyasnandurkar.TicketingSystem.entity.Role;
import com.shreyasnandurkar.TicketingSystem.entity.User;
import com.shreyasnandurkar.TicketingSystem.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(UserRegistrationDTO dto){
        if(userRepository.findByUsername(dto.getUsername()).isPresent()){
            throw new RuntimeException("Username already exists");
        }

        if(userRepository.existsByEmail(dto.getEmail())){
            throw new RuntimeException("Email already registered");
        }

        String encodedPassword = passwordEncoder.encode(dto.getPasswUser ord());

        User user = User.builder()
                .username(dto.getUsername())
                .password(dto.getPassword())
                .email(dto.getEmail())
                .role(Role.USER)
                .build();

        return userRepository.save(user);
    }
}
