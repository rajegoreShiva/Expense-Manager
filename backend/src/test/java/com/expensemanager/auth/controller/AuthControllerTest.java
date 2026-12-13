package com.expensemanager.auth.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.expensemanager.auth.exception.InvalidRefreshTokenException;
import com.expensemanager.auth.service.AuthService;
import com.expensemanager.auth.service.CustomUserDetailsService;
import com.expensemanager.auth.service.JWTService;
import com.expensemanager.common.exception.GlobalExceptionHandler;
import com.expensemanager.config.security.SecurityConfig;
import com.expensemanager.user.dto.UserDTO;
import com.expensemanager.user.entity.Role;
import com.expensemanager.user.exception.EmailAlreadyExistsException;
import com.expensemanager.user.service.UserService;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JWTService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void registerReturnsCreatedWhenValid() throws Exception {
        UserDTO created = new UserDTO(
                UUID.randomUUID(), "alice@example.com", "Alice", "Smith",
                true, Role.USER, LocalDateTime.now(), LocalDateTime.now());
        when(userService.register(any())).thenReturn(created);

        String payload = """
                {
                  "email": "alice@example.com",
                  "password": "Password123!",
                  "firstName": "Alice",
                  "lastName": "Smith"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("alice@example.com"));
    }

    @Test
    void registerReturnsValidationProblemDetailWhenInvalid() throws Exception {
        String invalidPayload = """
                {
                  "email": "not-an-email",
                  "password": "short",
                  "firstName": "",
                  "lastName": "S"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    void registerReturnsConflictProblemDetailWhenEmailExists() throws Exception {
        when(userService.register(any())).thenThrow(new EmailAlreadyExistsException());

        String payload = """
                {
                  "email": "alice@example.com",
                  "password": "Password123!",
                  "firstName": "Alice",
                  "lastName": "Smith"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflict"))
                .andExpect(jsonPath("$.detail").value("Email already exists."));
    }

    @Test
    void refreshReturnsUnauthorizedProblemDetailWhenTokenInvalid() throws Exception {
        when(authService.refreshAccessToken("bad-token"))
                .thenThrow(new InvalidRefreshTokenException("Refresh token has expired"));

        String payload = """
                {
                  "refreshToken": "bad-token"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"))
                .andExpect(jsonPath("$.detail").value("Refresh token has expired"));
    }
}
