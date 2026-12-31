package com.ranjeet.blogging_proj.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponseDTO {

    private String message;

    private String email;

    private String accessToken;
}
