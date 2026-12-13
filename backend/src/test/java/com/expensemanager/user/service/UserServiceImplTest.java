package com.expensemanager.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.expensemanager.user.dto.RegisterUserRequest;
import com.expensemanager.user.dto.UserDTO;
import com.expensemanager.user.entity.Role;
import com.expensemanager.user.entity.User;
import com.expensemanager.user.exception.EmailAlreadyExistsException;
import com.expensemanager.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void registerNormalizesEmailEncodesPasswordAndAssignsUserRole() {
        RegisterUserRequest request = new RegisterUserRequest("  User@Example.COM ", "Password123!", "Jane", "Doe");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Password123!")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });

        UserDTO result = userService.register(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User persisted = userCaptor.getValue();
        assertThat(persisted.getEmail()).isEqualTo("user@example.com");
        assertThat(persisted.getPassword()).isEqualTo("encoded-password");
        assertThat(persisted.getRole()).isEqualTo(Role.USER);
        assertThat(persisted.getActive()).isTrue();
        assertThat(result.getEmail()).isEqualTo("user@example.com");
        assertThat(result.getRole()).isEqualTo(Role.USER);
    }

    @Test
    void registerThrowsWhenEmailAlreadyExists() {
        RegisterUserRequest request = new RegisterUserRequest("User@Example.com", "Password123!", "Jane", "Doe");
        User existing = new User();
        existing.setId(UUID.randomUUID());
        existing.setEmail("user@example.com");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> userService.register(request))
                .isInstanceOf(EmailAlreadyExistsException.class);

        verify(userRepository, never()).save(any());
    }
}
