package com.ranjeet.blogging_proj.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

@Setter
@NoArgsConstructor
@Getter
public class BlogRequestDTO {

    @NotBlank(message = "Title is required")
    @Size(max=200,message="Title cannot exceed 200 Characters")
    private String title;


    @NotBlank(message = "Content is required")
    private String content;

    @NotBlank(message = "Category is required")
    @Size(max=100)
    private String category;


    @NotNull(message = "AuthorId is required")
    @Positive(message = "AuthorId must be positive")
    private Long authorId;

}
