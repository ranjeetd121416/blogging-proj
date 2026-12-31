package com.ranjeet.blogging_proj.Controller;

import com.ranjeet.blogging_proj.Service.AuthService;
import com.ranjeet.blogging_proj.dto.LoginRequestDTO;
import com.ranjeet.blogging_proj.dto.LoginResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request ){
        LoginResponseDTO response =
                authService.login(request);

        return ResponseEntity.ok(response);
    }
}
