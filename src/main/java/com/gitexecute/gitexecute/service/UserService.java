package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.exception.ConflictException;

import com.gitexecute.gitexecute.exception.ResourceNotFoundException;

import com.gitexecute.gitexecute.dto.response.UserResponse;
import com.gitexecute.gitexecute.entity.UserEntity;
import com.gitexecute.gitexecute.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UUID createUser(String name, String email, String password) {

        String normalized = email.trim().toLowerCase();

        userRepository.findByEmail(normalized).ifPresent(user -> {
            throw new ConflictException("E-mail já cadastrado");
        });

        UserEntity user = new UserEntity();
        user.setName(name.trim());
        user.setEmail(normalized);
        user.setPassword(passwordEncoder.encode(password));
        user.setCreateAt(LocalDateTime.now());

        userRepository.save(user);

        return user.getId();
    }

    public UserResponse findById(UUID id) {

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException());

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }
}