package com.ranjeet.blogging_proj.Service;

import com.ranjeet.blogging_proj.dto.LoginRequestDTO;
import com.ranjeet.blogging_proj.dto.LoginResponseDTO;
import com.ranjeet.blogging_proj.security.JwtService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    public LoginResponseDTO login(LoginRequestDTO request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getEmail(),
                                request.getPassword()
                        )
                );

        String email = authentication.getName();

        String token = jwtService.generateToken(email);

        return new LoginResponseDTO(
                "Login successful",
                email,
                token
        );
    }
}