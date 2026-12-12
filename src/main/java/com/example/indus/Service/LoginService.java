
package com.example.indus.Service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.indus.Repository.UserRepository;
import com.example.indus.Entity.User;
import com.example.indus.Dto.LoginRequest;
import com.example.indus.Dto.LoginResponse;
import com.example.indus.config.JwtService;

@Service
public class LoginService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse loginUser(LoginRequest loginRequest) {

        if (loginRequest.getEmail() == null ||
                loginRequest.getEmail().isBlank() ||
                loginRequest.getPassword() == null ||
                loginRequest.getPassword().isBlank()) {

            return new LoginResponse(
                    "Email and password are required", false, null);
        }

        User user = userRepository
                .findByEmail(loginRequest.getEmail())
                .orElse(null);

        if (user == null) {
            return new LoginResponse("User not found", false, null);
        }

        if (!passwordEncoder.matches(
                loginRequest.getPassword(),
                user.getPassword())) {

            return new LoginResponse("Invalid password", false, null);
        }

        // Generate JWT after successful login
        String token = jwtService.generateToken(user.getEmail());


        return new LoginResponse(
                "Login successful",
                true,
                token
        );
    }
}
