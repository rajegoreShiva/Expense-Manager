package com.expensemanager.user.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.expensemanager.common.utils.EMUtils;
import com.expensemanager.user.dto.RegisterUserRequest;
import com.expensemanager.user.dto.UserDTO;
import com.expensemanager.user.entity.Role;
import com.expensemanager.user.entity.User;
import com.expensemanager.user.exception.EmailAlreadyExistsException;
import com.expensemanager.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserDTO register(RegisterUserRequest request) {
        final String normalizeEmail = EMUtils.trimAndLowercase(request.getEmail());
        userRepository.findByEmail(normalizeEmail).ifPresent(user -> {
            throw new EmailAlreadyExistsException();
        });
        User user = new User();
        user.setEmail(normalizeEmail);
        // Encrypt the password
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setActive(true);
        user.setRole(Role.USER);
        User savedUser = userRepository.save(user);
        return UserDTO.mapTo(savedUser);
    }
}
