package com.expensemanager.user.exception;

import com.expensemanager.common.exception.ResourceNotFoundException;

public class UserNotFoundException extends ResourceNotFoundException {

    public UserNotFoundException() {
       super("User not found.");
    }

    public UserNotFoundException(String message) {
        super(message);
    }

}
