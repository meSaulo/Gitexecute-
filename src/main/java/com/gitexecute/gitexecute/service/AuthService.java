package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.exception.InvalidCredentialsException;

import com.gitexecute.gitexecute.entity.UserEntity;
import com.gitexecute.gitexecute.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       JwtService jwtService,
                       BCryptPasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public String login(String email, String password) {

        String normalized = email == null ? "" : email.trim().toLowerCase();

        // a mesma resposta para "e-mail não existe" e "senha errada"
        UserEntity user = userRepository.findByEmail(normalized)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        return jwtService.generateToken(user.getEmail());
    }
}