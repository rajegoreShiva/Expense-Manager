package com.expensemanager.auth.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.expensemanager.auth.dto.LoginRequest;
import com.expensemanager.auth.dto.LoginResponse;
import com.expensemanager.auth.dto.RefreshTokenResponse;
import com.expensemanager.auth.entity.RefreshToken;
import com.expensemanager.common.utils.EMUtils;
import com.expensemanager.user.entity.User;
import com.expensemanager.user.exception.UserNotFoundException;
import com.expensemanager.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;
    private final CustomUserDetailsService customUserDetailsService;

    @Override
    public LoginResponse login(LoginRequest request) {
        String email = EMUtils.trimAndLowercase(request.getEmail());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.getPassword()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(email).orElseThrow(UserNotFoundException::new);

        String accessToken = jwtService.generateToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);
        return new LoginResponse(accessToken, refreshToken.getToken(), "Bearer");
    }

    @Override
    public RefreshTokenResponse refreshAccessToken(String refreshToken) {
        RefreshToken storedToken = refreshTokenService.findValidToken(refreshToken);
        User user = storedToken.getUser();
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(user.getEmail());
        String accessToken = jwtService.generateToken(userDetails);
        return new RefreshTokenResponse(accessToken, "Bearer");
    }

    @Override
    public void logout(String refreshToken) {
        refreshTokenService.revokeToken(refreshToken);
    }

}
