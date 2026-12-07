package com.codingshuttle.securityApplication.services.impl;

import com.codingshuttle.securityApplication.Role;
import com.codingshuttle.securityApplication.dtos.LoginDto;
import com.codingshuttle.securityApplication.dtos.LoginResponse;
import com.codingshuttle.securityApplication.dtos.SignUpDto;
import com.codingshuttle.securityApplication.dtos.UserDto;
import com.codingshuttle.securityApplication.entities.User;
import com.codingshuttle.securityApplication.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class AuthService {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SessionsService sessionsService;

    public AuthService(JwtService jwtService, UserRepository userRepository, ModelMapper modelMapper, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, SessionsService sessionsService) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.sessionsService = sessionsService;
    }

    public UserDto signUp(SignUpDto request) {

        User user = userRepository.findByEmail(request.getEmail()).orElse(null);
        if (user != null) {
            throw new BadCredentialsException("User with email " + request.getEmail() + " already exists");
        }

       User toCreate = modelMapper.map(request, User.class);
       toCreate.setPassword(passwordEncoder.encode(request.getPassword()));
       User createdUser = userRepository.save(toCreate);

        return modelMapper.map(createdUser, UserDto.class);
    }

    public LoginResponse login(LoginDto request) {
        Authentication authentication = authenticationManager
                .authenticate(
                        UsernamePasswordAuthenticationToken.unauthenticated(
                                request.getEmail(), request.getPassword()
                        )
                );

        User user = (User) authentication.getPrincipal();

        if (!authentication.isAuthenticated() && user == null) {
            throw new BadCredentialsException("Invalid email or password");
        }

        assert user != null;
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        sessionsService.saveSession(user, refreshToken);

        return LoginResponse.builder()
                .id(user.getId())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public LoginResponse refreshToken(String refreshToken) {

        sessionsService.validateSession(refreshToken);

        Long userId = jwtService.getUserIdFromToken(refreshToken);
        User user = userRepository.findById(userId).orElseThrow(() -> new BadCredentialsException("User not found"));

        String newAccessToken = jwtService.generateAccessToken(user);

        return LoginResponse.builder()
                .id(user.getId())
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public void logout(String refreshToken) {
        sessionsService.deleteSession(refreshToken);

    }

    public void logoutAll(String refreshToken) {
        Long userId = jwtService.getUserIdFromToken(refreshToken);
        User user = userRepository.findById(userId).orElseThrow(() -> new BadCredentialsException("User not found"));

        sessionsService.deleteAllSessionsForUser(user);
    }
}
