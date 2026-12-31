package com.ranjeet.blogging_proj.Service;

import com.ranjeet.blogging_proj.dto.UserRequestDTO;
import com.ranjeet.blogging_proj.dto.UserResponseDTO;
import com.ranjeet.blogging_proj.entity.User;
import com.ranjeet.blogging_proj.exception.DuplicateEmailException;
import com.ranjeet.blogging_proj.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponseDTO createUser(UserRequestDTO request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Check duplicate email
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(
                    "Email already registered "
            );
        }

        // Convert DTO into Entity
        User user = new User();

        user.setName(request.getName().trim());
        user.setEmail(email);

        // Hash password
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        // Save user
        User savedUser;

        try {
            savedUser = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {

            if (userRepository.existsByEmail(email)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email already registered"
                );
            }

            throw ex;
        }

        // Convert Entity into Response DTO
        return new UserResponseDTO(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail()
        );
    }
}