package com.green.lunchtetris.service;

import com.green.lunchtetris.domain.AppUser;
import com.green.lunchtetris.domain.Role;
import com.green.lunchtetris.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(String username, String rawPassword) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("이미 존재하는 아이디입니다.");
        }
        String hash = passwordEncoder.encode(rawPassword);
        userRepository.save(new AppUser(username, hash, Role.USER));
    }
}
