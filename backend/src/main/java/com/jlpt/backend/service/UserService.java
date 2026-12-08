package com.jlpt.backend.service;

import com.jlpt.backend.dto.LoginRequest;
import com.jlpt.backend.dto.LoginResponse;
import com.jlpt.backend.dto.RegisterRequest;
import com.jlpt.backend.dto.RegisterResponse;
import com.jlpt.backend.entity.User;
import com.jlpt.backend.exception.EmailAlreadyExistsException;
import com.jlpt.backend.exception.InvalidCredentialsException;
import com.jlpt.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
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

    public LoginResponse login(LoginRequest request){
        String email = request.email().trim().toLowerCase();

        Optional<User> user = userRepository.findByEmail(email);

        if(user.isEmpty()){
            throw new InvalidCredentialsException("Invalid email or password");
        }

        if(!passwordEncoder.matches(request.password(), user.get().getPasswordHash())){
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String token = jwtService.generateJWT(user.get());

        return new LoginResponse(token);
    }
}
