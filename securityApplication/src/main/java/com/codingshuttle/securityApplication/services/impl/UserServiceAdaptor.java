package com.codingshuttle.securityApplication.services.impl;

import com.codingshuttle.securityApplication.entities.User;
import com.codingshuttle.securityApplication.repository.UserRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserServiceAdaptor implements UserDetailsService {


    private final UserRepository userRepository;

    public UserServiceAdaptor(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @Override
    public User loadUserByUsername(@NonNull String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }

    public User getUserById(@NonNull Long userId) throws UsernameNotFoundException {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + userId));
    }

    public User getUserByEmail(@NonNull String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public User saveUser(@NonNull User user) {
        return userRepository.save(user);
    }

}
