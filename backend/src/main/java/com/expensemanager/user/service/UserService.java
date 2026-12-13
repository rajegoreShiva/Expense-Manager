package com.expensemanager.user.service;

import com.expensemanager.user.dto.RegisterUserRequest;
import com.expensemanager.user.dto.UserDTO;

public interface UserService {
    
    UserDTO register(RegisterUserRequest request);
}
