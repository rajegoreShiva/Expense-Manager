package com.expensemanager.account.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.expensemanager.account.dto.AccountDTO;
import com.expensemanager.account.entity.AccountType;
import com.expensemanager.account.exception.AccountNotFoundException;
import com.expensemanager.account.service.AccountService;
import com.expensemanager.auth.service.CustomUserDetailsService;
import com.expensemanager.auth.service.JWTService;
import com.expensemanager.common.exception.GlobalExceptionHandler;
import com.expensemanager.config.security.SecurityConfig;

@WebMvcTest(AccountController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @MockitoBean
    private JWTService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void getMyAccountsReturnsUnauthorizedProblemDetailWhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/accounts"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"));
    }

    @Test
    @WithMockUser(username = "alice@example.com")
    void createAccountReturnsCreatedWhenValid() throws Exception {
        AccountDTO created = new AccountDTO(
                UUID.randomUUID(), "Cash Wallet", AccountType.CASH, "USD",
                new BigDecimal("100.00"), true, LocalDateTime.now(), LocalDateTime.now());
        when(accountService.createAccount(any())).thenReturn(created);

        String payload = """
                {
                  "name": "Cash Wallet",
                  "type": "CASH",
                  "currency": "USD",
                  "balance": 100.00
                }
                """;

        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Cash Wallet"));
    }

    @Test
    @WithMockUser(username = "alice@example.com")
    void getAccountByIdReturnsNotFoundProblemDetailWhenMissing() throws Exception {
        UUID accountId = UUID.randomUUID();
        when(accountService.getAccount(accountId)).thenThrow(new AccountNotFoundException());

        mockMvc.perform(get("/api/v1/accounts/" + accountId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail").value("Account not found"));
    }
}
