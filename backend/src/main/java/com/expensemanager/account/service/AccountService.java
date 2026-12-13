package com.expensemanager.account.service;

import java.util.List;
import java.util.UUID;

import com.expensemanager.account.dto.AccountDTO;
import com.expensemanager.account.dto.CreateAccountRequest;
import com.expensemanager.account.dto.UpdateAccountRequest;

public interface AccountService {

    AccountDTO createAccount(CreateAccountRequest request);

    List<AccountDTO> getMyAccounts();

    AccountDTO getAccount(UUID accountId);

    AccountDTO updateAccount(UUID accountId, UpdateAccountRequest request);

    void deleteAccount(UUID accountId);
}