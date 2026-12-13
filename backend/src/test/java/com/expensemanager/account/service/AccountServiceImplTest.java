package com.expensemanager.account.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.expensemanager.account.dto.AccountDTO;
import com.expensemanager.account.dto.CreateAccountRequest;
import com.expensemanager.account.entity.Account;
import com.expensemanager.account.entity.AccountType;
import com.expensemanager.account.exception.AccountNotFoundException;
import com.expensemanager.account.repository.AccountRepository;
import com.expensemanager.user.entity.Role;
import com.expensemanager.user.entity.User;
import com.expensemanager.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    private User currentUser;

    @BeforeEach
    void setUp() {
        currentUser = new User();
        currentUser.setId(UUID.randomUUID());
        currentUser.setEmail("owner@example.com");
        currentUser.setRole(Role.USER);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("owner@example.com", null));
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(currentUser));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createAccountTrimsNameNormalizesCurrencyAndSetsActive() {
        CreateAccountRequest request = new CreateAccountRequest(
                "  Main Bank  ", AccountType.BANK, " usd ", new BigDecimal("250.00"));

        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account saved = invocation.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });

        AccountDTO dto = accountService.createAccount(request);

        assertThat(dto.getName()).isEqualTo("Main Bank");
        assertThat(dto.getCurrency()).isEqualTo("USD");
        assertThat(dto.getBalance()).isEqualByComparingTo("250.00");
        assertThat(dto.getActive()).isTrue();
    }

    @Test
    void getAccountThrowsNotFoundWhenOwnedByDifferentUser() {
        User otherUser = new User();
        otherUser.setId(UUID.randomUUID());

        UUID accountId = UUID.randomUUID();
        Account otherAccount = new Account();
        otherAccount.setId(accountId);
        otherAccount.setUser(otherUser);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(otherAccount));

        assertThatThrownBy(() -> accountService.getAccount(accountId))
                .isInstanceOf(AccountNotFoundException.class);
    }

    @Test
    void deleteAccountSoftDeactivatesAccount() {
        UUID accountId = UUID.randomUUID();
        Account account = new Account();
        account.setId(accountId);
        account.setUser(currentUser);
        account.setActive(true);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

        accountService.deleteAccount(accountId);

        assertThat(account.getActive()).isFalse();
        verify(accountRepository).save(account);
    }
}
