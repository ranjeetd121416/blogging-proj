package com.ranjeet.blogging_proj.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateBlogRequestDTO {

    @NotBlank(message = "Title is required")
    @Size(max=200)
    private String title;

    @NotBlank(message= "Content is must")
    private String content;

    @NotBlank(message = "Category is must")
    @Size(max=100)
    private String category;
}
