package com.ranjeet.blogging_proj.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor

public class BlogResponseDTO {
    private final Long id;

    private final String title;

    private final String content;

    private final String category;

    private final Long authorId;

    private final String authorName;

    private final LocalDateTime createdAt;

    private final LocalDateTime updatedAt;

    private final LocalDateTime expiresAt;
}
