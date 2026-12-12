
package com.example.indus.Service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.indus.Repository.UserRepository;
import com.example.indus.Entity.User;
import com.example.indus.Dto.UserDto;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String registerUser(UserDto userDto) {

        if (userRepository.existsByEmail(userDto.getEmail())) {
            return "Email already exists";
        }

        if (userRepository.existsByMobileNo(userDto.getMobileNo())) {
            return "Mobile number already exists";
        }

        if (!userDto.getPassword().equals(userDto.getConfirmPassword())) {
            return "Passwords do not match";
        }

        User user = new User();

        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        user.setMobileNo(userDto.getMobileNo());

        user.setPassword(
                passwordEncoder.encode(userDto.getPassword())
        );

        // Assign default customer role
        user.setRole("ROLE_USER");

        userRepository.save(user);

        return "Registration successful";
    }
}
