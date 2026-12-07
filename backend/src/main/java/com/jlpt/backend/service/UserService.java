package com.jlpt.backend.service;

import com.jlpt.backend.dto.RegisterRequest;
import com.jlpt.backend.dto.RegisterResponse;
import com.jlpt.backend.entity.User;
import com.jlpt.backend.exception.EmailAlreadyExistsException;
import com.jlpt.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public RegisterResponse register(RegisterRequest request) {

        String email = request.email().trim().toLowerCase();

         if(userRepository.findByEmail(email).isPresent()){
            throw new EmailAlreadyExistsException(email);
         }

        User newUser = new User(request.name(),email,passwordEncoder.encode(request.password()),request.level());

        User saved = userRepository.save(newUser);

        return new RegisterResponse(saved.getId(),saved.getName(), saved.getLevel());

    }
}
