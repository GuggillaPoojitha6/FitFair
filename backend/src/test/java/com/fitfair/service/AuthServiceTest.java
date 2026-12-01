package com.fitfair.service;

import com.fitfair.dto.RegisterRequest;
import com.fitfair.dto.UserDto;
import com.fitfair.entity.User;
import com.fitfair.enums.Role;
import com.fitfair.exception.ConflictException;
import com.fitfair.repository.MembershipRepository;
import com.fitfair.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private MembershipRepository membershipRepository;

    @Mock
    private com.fitfair.repository.MembershipHistoryRepository historyRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest(
                "newmember",
                "secretPassword123",
                "New Member",
                "newmember@fitfair.com",
                "9876543210"
        );
    }

    @Test
    @DisplayName("Registration hashes password with BCrypt and forces ROLE_MEMBER")
    void testRegistration_HashesPasswordAndForcesMemberRole() {
        when(userRepository.existsByUsername("newmember")).thenReturn(false);
        when(userRepository.existsByEmail("newmember@fitfair.com")).thenReturn(false);
        when(passwordEncoder.encode("secretPassword123")).thenReturn("$2a$10$hashedBCryptValue");

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(50L);
            return u;
        });

        UserDto created = authService.register(registerRequest);

        assertNotNull(created);
        assertEquals("newmember", created.getUsername());
        assertEquals("New Member", created.getFullName());
        assertEquals(Role.ROLE_MEMBER, created.getRole());

        // Verify password was hashed and never saved in plaintext
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertEquals("$2a$10$hashedBCryptValue", savedUser.getPassword());
        assertEquals(Role.ROLE_MEMBER, savedUser.getRole());

        // Verify initial membership created
        verify(membershipRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Registration rejects duplicate username")
    void testRegistration_RejectsDuplicateUsername() {
        when(userRepository.existsByUsername("newmember")).thenReturn(true);

        ConflictException ex = assertThrows(ConflictException.class, () -> authService.register(registerRequest));
        assertTrue(ex.getMessage().contains("already taken"));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Registration rejects duplicate email")
    void testRegistration_RejectsDuplicateEmail() {
        when(userRepository.existsByUsername("newmember")).thenReturn(false);
        when(userRepository.existsByEmail("newmember@fitfair.com")).thenReturn(true);

        ConflictException ex = assertThrows(ConflictException.class, () -> authService.register(registerRequest));
        assertTrue(ex.getMessage().contains("already registered"));
        verify(userRepository, never()).save(any());
    }
}
