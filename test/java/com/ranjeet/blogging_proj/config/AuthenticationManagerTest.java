package com.ranjeet.blogging_proj.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationManagerTest {

    @Test
    void testAuthentication() {

        PasswordEncoder encoder =
                new PasswordConfig().passwordEncoder();

        String password = "Testing@123456789";

        String encodedPassword = encoder.encode(password);

        UserDetailsService userDetailsService = email ->
                User.withUsername(email)
                        .password(encodedPassword)
                        .roles("USER")
                        .build();

        AuthenticationManager manager =
                new SecurityConfig().authenticationManager(
                        userDetailsService, encoder
                );

        Authentication result = manager.authenticate(
                UsernamePasswordAuthenticationToken
                        .unauthenticated(
                                "test@example.com",
                                password
                        )
        );

        assertTrue(result.isAuthenticated());

        assertThrows(BadCredentialsException.class, () ->
                manager.authenticate(
                        UsernamePasswordAuthenticationToken
                                .unauthenticated(
                                        "test@example.com",
                                        "WrongPassword"
                                )
                )
        );
    }
}