package com.ranjeet.blogging_proj.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor

public class UserResponseDTO {

    private final Long id;
    private final String name;
    private final String email;
}
