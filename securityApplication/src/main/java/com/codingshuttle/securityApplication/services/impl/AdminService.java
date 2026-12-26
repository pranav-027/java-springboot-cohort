package com.codingshuttle.securityApplication.services.impl;

import com.codingshuttle.securityApplication.dtos.UserInformationDto;
import com.codingshuttle.securityApplication.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserInformationDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(user -> UserInformationDto.builder()
                        .name(user.getName())
                        .email(user.getUsername())
                        .roles(user.getRoles())
                        .build())
                .toList();
    }

}
