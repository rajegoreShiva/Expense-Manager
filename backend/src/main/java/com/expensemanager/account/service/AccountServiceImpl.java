package com.expensemanager.account.service;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.expensemanager.account.dto.AccountDTO;
import com.expensemanager.account.dto.CreateAccountRequest;
import com.expensemanager.account.dto.UpdateAccountRequest;
import com.expensemanager.account.entity.Account;
import com.expensemanager.account.exception.AccountNotFoundException;
import com.expensemanager.account.repository.AccountRepository;
import com.expensemanager.common.utils.EMUtils;
import com.expensemanager.user.entity.User;
import com.expensemanager.user.exception.UserNotFoundException;
import com.expensemanager.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public AccountDTO createAccount(CreateAccountRequest request) {

        User user = getAuthenticatedUser();

        Account account = new Account();

        account.setUser(user);
        account.setName(request.getName().trim());
        account.setType(request.getType());
        account.setCurrency(EMUtils.trimAndUppercase(request.getCurrency()));
        account.setBalance(request.getBalance());
        account.setActive(true);
        return AccountDTO.mapTo(accountRepository.save(account));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountDTO> getMyAccounts() {
        User user = getAuthenticatedUser();
        return accountRepository.findByUserId(user.getId())
                .stream()
                .map(AccountDTO::mapTo)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AccountDTO getAccount(UUID accountId) {
        return AccountDTO.mapTo(getAuthenticatedUserAccount(accountId));
    }

    @Override
    @Transactional
    public AccountDTO updateAccount(UUID accountId, UpdateAccountRequest request) {

        Account account = getAuthenticatedUserAccount(accountId);

        account.setName(request.getName().trim());
        account.setType(request.getType());
        account.setCurrency(EMUtils.trimAndUppercase(request.getCurrency()));
        account.setActive(request.getActive());
        return AccountDTO.mapTo(accountRepository.save(account));
    }

    @Override
    @Transactional
    public void deleteAccount(UUID accountId) {
        Account account = getAuthenticatedUserAccount(accountId);
        account.setActive(false);
        accountRepository.save(account);
    }

    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final String email = authentication.getName();
        return userRepository.findByEmail(email).orElseThrow(UserNotFoundException::new);
    }

    private Account getAuthenticatedUserAccount(UUID accountId) {
        User user = getAuthenticatedUser();
        return accountRepository.findById(accountId)
                .filter(existingAccount -> existingAccount.getUser().getId().equals(user.getId()))
                .orElseThrow(AccountNotFoundException::new);
    }

}
