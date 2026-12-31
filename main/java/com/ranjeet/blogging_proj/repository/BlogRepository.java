package com.ranjeet.blogging_proj.repository;

import com.ranjeet.blogging_proj.entity.Blog;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BlogRepository
        extends JpaRepository<Blog, Long> {

    @EntityGraph(attributePaths = "author")
    List<Blog> findByExpiresAtAfterOrderByCreatedAtDesc(
            LocalDateTime currentTime
    );

    @EntityGraph(attributePaths = "author")
    Optional<Blog> findByIdAndExpiresAtAfter(
            Long id,
            LocalDateTime currentTime
    );

    @EntityGraph(attributePaths = "author")
    List<Blog> findByAuthor_NameContainingIgnoreCaseAndExpiresAtAfterOrderByCreatedAtDesc(
            String name,
            LocalDateTime currentTime
    );

    long deleteByExpiresAtLessThanEqual(
            LocalDateTime currentTime
    );
}