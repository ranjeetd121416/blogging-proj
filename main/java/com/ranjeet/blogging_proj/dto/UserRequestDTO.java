package com.ranjeet.blogging_proj.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRequestDTO {


    @NotBlank(message  = "Name is required")
    @Size(min = 2 , max = 100,message = "Name must be between 2 and 100 Characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid Email address")
    @Size(max = 255)
    private String email;


    @NotBlank(message = "Password is required")
    @Size(min = 15,max = 128,message = "Password must be between 15 and 128 Characters")
    private String password;
}
