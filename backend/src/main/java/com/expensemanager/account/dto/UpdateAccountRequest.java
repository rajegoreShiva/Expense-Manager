package com.expensemanager.account.dto;

import com.expensemanager.account.entity.AccountType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
public class UpdateAccountRequest {

    @NotBlank 
    @Size(max = 100)
    private String name;

    @NotNull 
    private AccountType type;

    @NotBlank
    @Size(min = 3, max = 3)
    private String currency;

    @NotNull
    private Boolean active;
}
