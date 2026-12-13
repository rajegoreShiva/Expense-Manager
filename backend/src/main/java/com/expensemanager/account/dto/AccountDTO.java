package com.expensemanager.account.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.expensemanager.account.entity.Account;
import com.expensemanager.account.entity.AccountType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountDTO {

    private UUID id;
    private String name;
    private AccountType type;
    private String currency;
    private BigDecimal balance;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static AccountDTO mapTo(Account account) {

        return new AccountDTO(
                account.getId(),
                account.getName(),
                account.getType(),
                account.getCurrency(),
                account.getBalance(),
                account.getActive(),
                account.getCreatedAt(),
                account.getUpdatedAt());
    }
}
